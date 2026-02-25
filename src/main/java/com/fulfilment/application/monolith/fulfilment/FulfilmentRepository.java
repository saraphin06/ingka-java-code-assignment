package com.fulfilment.application.monolith.fulfilment;

import com.fulfilment.application.monolith.products.Product;
import com.fulfilment.application.monolith.stores.Store;
import com.fulfilment.application.monolith.warehouses.adapters.database.DbWarehouse;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class FulfilmentRepository implements PanacheRepository<Fulfilment> {

  public List<Fulfilment> findByProductAndStore(Product product, Store store) {
    return find("product = ?1 and store = ?2", product, store).list();
  }

  public List<Fulfilment> findByStore(Store store) {
    return find("store", store).list();
  }

  public List<Fulfilment> findByWarehouse(DbWarehouse warehouse) {
    return find("warehouse", warehouse).list();
  }

  public long countDistinctWarehousesByStore(Store store) {
    return find("store", store).list().stream()
        .map(f -> f.warehouse.id)
        .distinct()
        .count();
  }

  public long countDistinctProductsByWarehouse(DbWarehouse warehouse) {
    return find("warehouse", warehouse).list().stream()
        .map(f -> f.product.id)
        .distinct()
        .count();
  }
}
