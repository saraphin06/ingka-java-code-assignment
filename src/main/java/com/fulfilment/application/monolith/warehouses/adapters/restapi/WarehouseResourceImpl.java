package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import com.fulfilment.application.monolith.warehouses.domain.ports.ArchiveWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.CreateWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import com.warehouse.api.WarehouseResource;
import com.warehouse.api.beans.Warehouse;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.WebApplicationException;
import java.util.List;

@ApplicationScoped
@Transactional
public class WarehouseResourceImpl implements WarehouseResource {

  @Inject CreateWarehouseOperation createOperation;

  @Inject ArchiveWarehouseOperation archiveOperation;

  @Inject WarehouseStore warehouseStore;

  @Override
  public List<Warehouse> listAllWarehousesUnits() {
    return warehouseStore.listAllActive().stream()
        .map(this::toApi)
        .toList();
  }

  @Override
  public Warehouse createANewWarehouseUnit(@NotNull Warehouse data) {
    var domain = toDomain(data);
    createOperation.create(domain);
    return toApi(domain);
  }

  @Override
  public Warehouse getAWarehouseUnitByID(String id) {
    var domain = warehouseStore.findByBusinessUnitCode(id);
    if (domain == null) {
      throw new WebApplicationException("Warehouse with id '" + id + "' not found", 404);
    }
    return toApi(domain);
  }

  @Override
  public void archiveAWarehouseUnitByID(String id) {
    var domain = new com.fulfilment.application.monolith.warehouses.domain.models.Warehouse();
    domain.businessUnitCode = id;
    archiveOperation.archive(domain);
  }

  private Warehouse toApi(
      com.fulfilment.application.monolith.warehouses.domain.models.Warehouse domain) {
    Warehouse api = new Warehouse();
    api.setId(domain.businessUnitCode);
    api.setLocation(domain.location);
    api.setCapacity(domain.capacity);
    api.setStock(domain.stock);
    return api;
  }

  private com.fulfilment.application.monolith.warehouses.domain.models.Warehouse toDomain(
      Warehouse api) {
    var domain = new com.fulfilment.application.monolith.warehouses.domain.models.Warehouse();
    domain.businessUnitCode = api.getId();
    domain.location = api.getLocation();
    domain.capacity = api.getCapacity();
    domain.stock = api.getStock();
    return domain;
  }
}
