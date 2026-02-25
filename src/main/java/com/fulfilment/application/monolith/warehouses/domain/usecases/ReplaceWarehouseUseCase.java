package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import com.fulfilment.application.monolith.warehouses.domain.ports.ReplaceWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class ReplaceWarehouseUseCase implements ReplaceWarehouseOperation {

  private final WarehouseStore warehouseStore;
  private final LocationResolver locationResolver;

  public ReplaceWarehouseUseCase(WarehouseStore warehouseStore, LocationResolver locationResolver) {
    this.warehouseStore = warehouseStore;
    this.locationResolver = locationResolver;
  }

  @Override
  public void replace(Warehouse newWarehouse) {
    // 1. Existing warehouse must exist
    Warehouse existing = warehouseStore.findByBusinessUnitCode(newWarehouse.businessUnitCode);
    if (existing == null) {
      throw new IllegalArgumentException(
          "Warehouse with business unit code '" + newWarehouse.businessUnitCode + "' not found");
    }

    // 2. New capacity must accommodate old stock
    if (newWarehouse.capacity < existing.stock) {
      throw new IllegalArgumentException(
          "New capacity (" + newWarehouse.capacity + ") must accommodate existing stock ("
              + existing.stock + ")");
    }

    // 3. Stock must match
    if (newWarehouse.stock != null && !newWarehouse.stock.equals(existing.stock)) {
      throw new IllegalArgumentException(
          "New stock (" + newWarehouse.stock + ") must match existing stock ("
              + existing.stock + ")");
    }

    // 4. Location must exist
    Location location = locationResolver.resolveByIdentifier(newWarehouse.location);
    if (location == null) {
      throw new IllegalArgumentException(
          "Location '" + newWarehouse.location + "' does not exist");
    }

    // 5. Location capacity validation (exclude existing warehouse from sums)
    List<Warehouse> activeAtLocation = warehouseStore.findActiveByLocation(newWarehouse.location);

    long countExcludingSelf = activeAtLocation.stream()
        .filter(w -> !w.businessUnitCode.equals(newWarehouse.businessUnitCode))
        .count();

    // If changing location, check max warehouses count
    if (!newWarehouse.location.equals(existing.location)) {
      if (countExcludingSelf >= location.maxNumberOfWarehouses) {
        throw new IllegalArgumentException(
            "Location '" + newWarehouse.location + "' has reached maximum number of warehouses ("
                + location.maxNumberOfWarehouses + ")");
      }
    }

    // Check capacity excluding self
    int totalCapacityExcludingSelf = activeAtLocation.stream()
        .filter(w -> !w.businessUnitCode.equals(newWarehouse.businessUnitCode))
        .mapToInt(w -> w.capacity)
        .sum();
    if (totalCapacityExcludingSelf + newWarehouse.capacity > location.maxCapacity) {
      throw new IllegalArgumentException(
          "Replacing warehouse would exceed location max capacity of " + location.maxCapacity);
    }

    // Preserve creation timestamp
    newWarehouse.creationAt = existing.creationAt;

    warehouseStore.update(newWarehouse);
  }
}
