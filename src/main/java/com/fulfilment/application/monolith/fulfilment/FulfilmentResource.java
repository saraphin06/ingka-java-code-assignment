package com.fulfilment.application.monolith.fulfilment;

import com.fulfilment.application.monolith.products.Product;
import com.fulfilment.application.monolith.products.ProductRepository;
import com.fulfilment.application.monolith.stores.Store;
import com.fulfilment.application.monolith.warehouses.adapters.database.DbWarehouse;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("fulfilment")
@ApplicationScoped
@Produces("application/json")
@Consumes("application/json")
public class FulfilmentResource {

  @Inject FulfilmentRepository fulfilmentRepository;

  @Inject ProductRepository productRepository;

  @Inject DbWarehouseRepository dbWarehouseRepository;

  @GET
  public List<FulfilmentResponse> list() {
    return fulfilmentRepository.listAll().stream()
        .map(this::toResponse)
        .toList();
  }

  @POST
  @Transactional
  public Response create(FulfilmentRequest request) {
    Product product = productRepository.findById(request.productId);
    if (product == null) {
      throw new WebApplicationException("Product not found: " + request.productId, 404);
    }

    Store store = Store.findById(request.storeId);
    if (store == null) {
      throw new WebApplicationException("Store not found: " + request.storeId, 404);
    }

    DbWarehouse warehouse = dbWarehouseRepository.find("businessUnitCode", request.warehouseId)
        .firstResult();
    if (warehouse == null) {
      throw new WebApplicationException("Warehouse not found: " + request.warehouseId, 404);
    }

    // Constraint 1: Each product can be fulfilled by max 2 different warehouses per store
    List<Fulfilment> productStoreEntries = fulfilmentRepository.findByProductAndStore(product, store);
    long distinctWarehousesForProductStore = productStoreEntries.stream()
        .map(f -> f.warehouse.id)
        .distinct()
        .count();
    boolean warehouseAlreadyLinked = productStoreEntries.stream()
        .anyMatch(f -> f.warehouse.id.equals(warehouse.id));
    if (!warehouseAlreadyLinked && distinctWarehousesForProductStore >= 2) {
      throw new WebApplicationException(
          "Product can be fulfilled by max 2 different warehouses per store", 422);
    }

    // Constraint 2: Each store can be fulfilled by max 3 different warehouses
    long distinctWarehousesForStore = fulfilmentRepository.countDistinctWarehousesByStore(store);
    boolean warehouseAlreadyServesStore = fulfilmentRepository.findByStore(store).stream()
        .anyMatch(f -> f.warehouse.id.equals(warehouse.id));
    if (!warehouseAlreadyServesStore && distinctWarehousesForStore >= 3) {
      throw new WebApplicationException(
          "Store can be fulfilled by max 3 different warehouses", 422);
    }

    // Constraint 3: Each warehouse can store max 5 types of products
    long distinctProductsInWarehouse = fulfilmentRepository.countDistinctProductsByWarehouse(warehouse);
    boolean productAlreadyInWarehouse = fulfilmentRepository.findByWarehouse(warehouse).stream()
        .anyMatch(f -> f.product.id.equals(product.id));
    if (!productAlreadyInWarehouse && distinctProductsInWarehouse >= 5) {
      throw new WebApplicationException(
          "Warehouse can store max 5 types of products", 422);
    }

    Fulfilment fulfilment = new Fulfilment();
    fulfilment.product = product;
    fulfilment.warehouse = warehouse;
    fulfilment.store = store;
    fulfilmentRepository.persist(fulfilment);

    return Response.ok(toResponse(fulfilment)).status(201).build();
  }

  @DELETE
  @Path("{id}")
  @Transactional
  public Response delete(Long id) {
    Fulfilment fulfilment = fulfilmentRepository.findById(id);
    if (fulfilment == null) {
      throw new WebApplicationException("Fulfilment not found: " + id, 404);
    }
    fulfilmentRepository.delete(fulfilment);
    return Response.status(204).build();
  }

  private FulfilmentResponse toResponse(Fulfilment f) {
    FulfilmentResponse r = new FulfilmentResponse();
    r.id = f.id;
    r.productId = f.product.id;
    r.productName = f.product.name;
    r.warehouseId = f.warehouse.businessUnitCode;
    r.storeId = f.store.id;
    r.storeName = f.store.name;
    return r;
  }

  public static class FulfilmentRequest {
    public Long productId;
    public String warehouseId;
    public Long storeId;
  }

  public static class FulfilmentResponse {
    public Long id;
    public Long productId;
    public String productName;
    public String warehouseId;
    public Long storeId;
    public String storeName;
  }
}
