package com.fulfilment.application.monolith.fulfilment;

import com.fulfilment.application.monolith.products.Product;
import com.fulfilment.application.monolith.stores.Store;
import com.fulfilment.application.monolith.warehouses.adapters.database.DbWarehouse;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
    name = "fulfilment",
    uniqueConstraints =
        @UniqueConstraint(columnNames = {"product_id", "warehouse_id", "store_id"}))
public class Fulfilment {

  @Id @GeneratedValue public Long id;

  @ManyToOne public Product product;

  @ManyToOne public DbWarehouse warehouse;

  @ManyToOne public Store store;

  public Fulfilment() {}
}
