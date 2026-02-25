package com.fulfilment.application.monolith.warehouses.adapters.database;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;

@ApplicationScoped
public class WarehouseRepository implements WarehouseStore, PanacheRepository<DbWarehouse> {

  @Override
  public void create(Warehouse warehouse) {
    DbWarehouse db = toDB(warehouse);
    persist(db);
  }

  @Override
  public void update(Warehouse warehouse) {
    DbWarehouse db =
        find("businessUnitCode", warehouse.businessUnitCode).firstResult();
    if (db == null) {
      throw new IllegalArgumentException(
          "Warehouse not found: " + warehouse.businessUnitCode);
    }
    db.location = warehouse.location;
    db.capacity = warehouse.capacity;
    db.stock = warehouse.stock;
    db.createdAt = toLocalDateTime(warehouse.creationAt);
    db.archivedAt = toLocalDateTime(warehouse.archivedAt);
    persist(db);
  }

  @Override
  public void remove(Warehouse warehouse) {
    DbWarehouse db =
        find("businessUnitCode", warehouse.businessUnitCode).firstResult();
    if (db != null) {
      delete(db);
    }
  }

  @Override
  public Warehouse findByBusinessUnitCode(String buCode) {
    DbWarehouse db = find("businessUnitCode", buCode).firstResult();
    if (db == null || db.archivedAt != null) {
      return null;
    }
    return toDomain(db);
  }

  @Override
  public List<Warehouse> findActiveByLocation(String location) {
    return find("location = ?1 and archivedAt is null", location).list().stream()
        .map(this::toDomain)
        .toList();
  }

  @Override
  public List<Warehouse> listAllActive() {
    return find("archivedAt is null").list().stream()
        .map(this::toDomain)
        .toList();
  }

  private DbWarehouse toDB(Warehouse w) {
    DbWarehouse db = new DbWarehouse();
    db.businessUnitCode = w.businessUnitCode;
    db.location = w.location;
    db.capacity = w.capacity;
    db.stock = w.stock;
    db.createdAt = toLocalDateTime(w.creationAt);
    db.archivedAt = toLocalDateTime(w.archivedAt);
    return db;
  }

  private Warehouse toDomain(DbWarehouse db) {
    Warehouse w = new Warehouse();
    w.businessUnitCode = db.businessUnitCode;
    w.location = db.location;
    w.capacity = db.capacity;
    w.stock = db.stock;
    w.creationAt = toZonedDateTime(db.createdAt);
    w.archivedAt = toZonedDateTime(db.archivedAt);
    return w;
  }

  private LocalDateTime toLocalDateTime(ZonedDateTime zdt) {
    return zdt != null ? zdt.toLocalDateTime() : null;
  }

  private ZonedDateTime toZonedDateTime(LocalDateTime ldt) {
    return ldt != null ? ldt.atZone(ZoneId.systemDefault()) : null;
  }
}
