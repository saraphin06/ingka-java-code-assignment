package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.CreateWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import jakarta.enterprise.context.ApplicationScoped;
import java.time.ZonedDateTime;
import java.util.List;

@ApplicationScoped
public class CreateWarehouseUseCase implements CreateWarehouseOperation {

  private final WarehouseStore warehouseStore;
  private final LocationResolver locationResolver;

  public CreateWarehouseUseCase(WarehouseStore warehouseStore, LocationResolver locationResolver) {
    this.warehouseStore = warehouseStore;
    this.locationResolver = locationResolver;
  }

  @Override
  public void create(Warehouse warehouse) {
    // 1. Business unit code uniqueness
    Warehouse existing = warehouseStore.findByBusinessUnitCode(warehouse.businessUnitCode);
    if (existing != null) {
      throw new IllegalArgumentException(
          "Warehouse with business unit code '" + warehouse.businessUnitCode + "' already exists");
    }

    // 2. Location must exist
    Location location = locationResolver.resolveByIdentifier(warehouse.location);
    if (location == null) {
      throw new IllegalArgumentException(
          "Location '" + warehouse.location + "' does not exist");
    }

    // 3. Max warehouses at location
    List<Warehouse> activeAtLocation = warehouseStore.findActiveByLocation(warehouse.location);
    if (activeAtLocation.size() >= location.maxNumberOfWarehouses) {
      throw new IllegalArgumentException(
          "Location '" + warehouse.location + "' has reached maximum number of warehouses ("
              + location.maxNumberOfWarehouses + ")");
    }

    // 4. Capacity within location max
    int totalCapacity = activeAtLocation.stream()
        .mapToInt(w -> w.capacity)
        .sum();
    if (totalCapacity + warehouse.capacity > location.maxCapacity) {
      throw new IllegalArgumentException(
          "Adding warehouse would exceed location max capacity of " + location.maxCapacity);
    }

    // 5. Capacity >= stock
    if (warehouse.stock != null && warehouse.capacity < warehouse.stock) {
      throw new IllegalArgumentException(
          "Warehouse capacity (" + warehouse.capacity + ") must be >= stock ("
              + warehouse.stock + ")");
    }

    // Set creation timestamp
    warehouse.creationAt = ZonedDateTime.now();

    warehouseStore.create(warehouse);
  }
}
