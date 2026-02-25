package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import java.util.ArrayList;
import java.util.List;

/**
 * In-memory test double for WarehouseStore used in unit tests.
 */
class InMemoryWarehouseStore implements WarehouseStore {

  private final List<Warehouse> warehouses = new ArrayList<>();

  @Override
  public void create(Warehouse warehouse) {
    Warehouse copy = copy(warehouse);
    warehouses.add(copy);
  }

  @Override
  public void update(Warehouse warehouse) {
    warehouses.removeIf(w -> w.businessUnitCode.equals(warehouse.businessUnitCode));
    warehouses.add(copy(warehouse));
  }

  @Override
  public void remove(Warehouse warehouse) {
    warehouses.removeIf(w -> w.businessUnitCode.equals(warehouse.businessUnitCode));
  }

  @Override
  public Warehouse findByBusinessUnitCode(String buCode) {
    return warehouses.stream()
        .filter(w -> w.businessUnitCode.equals(buCode) && w.archivedAt == null)
        .findFirst()
        .orElse(null);
  }

  @Override
  public List<Warehouse> findActiveByLocation(String location) {
    return warehouses.stream()
        .filter(w -> w.location.equals(location) && w.archivedAt == null)
        .toList();
  }

  @Override
  public List<Warehouse> listAllActive() {
    return warehouses.stream()
        .filter(w -> w.archivedAt == null)
        .toList();
  }

  private Warehouse copy(Warehouse src) {
    Warehouse w = new Warehouse();
    w.businessUnitCode = src.businessUnitCode;
    w.location = src.location;
    w.capacity = src.capacity;
    w.stock = src.stock;
    w.creationAt = src.creationAt;
    w.archivedAt = src.archivedAt;
    return w;
  }
}
