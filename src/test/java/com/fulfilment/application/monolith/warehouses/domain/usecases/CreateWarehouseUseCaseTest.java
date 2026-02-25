package com.fulfilment.application.monolith.warehouses.domain.usecases;

import static org.junit.jupiter.api.Assertions.*;

import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class CreateWarehouseUseCaseTest {

  private InMemoryWarehouseStore warehouseStore;
  private CreateWarehouseUseCase useCase;

  @BeforeEach
  void setUp() {
    warehouseStore = new InMemoryWarehouseStore();
    LocationResolver locationResolver =
        identifier -> {
          if ("ZWOLLE-001".equals(identifier)) {
            return new Location("ZWOLLE-001", 2, 100);
          }
          if ("AMSTERDAM-001".equals(identifier)) {
            return new Location("AMSTERDAM-001", 5, 100);
          }
          return null;
        };
    useCase = new CreateWarehouseUseCase(warehouseStore, locationResolver);
  }

  @Test
  void shouldCreateWarehouseSuccessfully() {
    Warehouse warehouse = newWarehouse("MWH.100", "AMSTERDAM-001", 50, 10);

    useCase.create(warehouse);

    Warehouse stored = warehouseStore.findByBusinessUnitCode("MWH.100");
    assertNotNull(stored);
    assertEquals("MWH.100", stored.businessUnitCode);
    assertNotNull(stored.creationAt);
  }

  @Test
  void shouldFailWhenBusinessUnitCodeAlreadyExists() {
    Warehouse existing = newWarehouse("MWH.001", "AMSTERDAM-001", 30, 5);
    warehouseStore.create(existing);

    Warehouse duplicate = newWarehouse("MWH.001", "AMSTERDAM-001", 20, 5);

    assertThrows(IllegalArgumentException.class, () -> useCase.create(duplicate));
  }

  @Test
  void shouldFailWhenLocationDoesNotExist() {
    Warehouse warehouse = newWarehouse("MWH.100", "NONEXISTENT", 50, 10);

    assertThrows(IllegalArgumentException.class, () -> useCase.create(warehouse));
  }

  @Test
  void shouldFailWhenLocationReachesMaxWarehouses() {
    warehouseStore.create(newWarehouse("MWH.001", "ZWOLLE-001", 20, 5));
    warehouseStore.create(newWarehouse("MWH.002", "ZWOLLE-001", 20, 5));

    Warehouse warehouse = newWarehouse("MWH.003", "ZWOLLE-001", 10, 5);

    assertThrows(IllegalArgumentException.class, () -> useCase.create(warehouse));
  }

  @Test
  void shouldFailWhenCapacityExceedsLocationMax() {
    warehouseStore.create(newWarehouse("MWH.001", "AMSTERDAM-001", 80, 5));

    Warehouse warehouse = newWarehouse("MWH.002", "AMSTERDAM-001", 30, 5);

    assertThrows(IllegalArgumentException.class, () -> useCase.create(warehouse));
  }

  @Test
  void shouldFailWhenCapacityLessThanStock() {
    Warehouse warehouse = newWarehouse("MWH.100", "AMSTERDAM-001", 5, 10);

    assertThrows(IllegalArgumentException.class, () -> useCase.create(warehouse));
  }

  private Warehouse newWarehouse(String code, String location, int capacity, int stock) {
    Warehouse w = new Warehouse();
    w.businessUnitCode = code;
    w.location = location;
    w.capacity = capacity;
    w.stock = stock;
    return w;
  }
}
