package com.fulfilment.application.monolith.warehouses.domain.usecases;

import static org.junit.jupiter.api.Assertions.*;

import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import java.time.ZonedDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class ReplaceWarehouseUseCaseTest {

  private InMemoryWarehouseStore warehouseStore;
  private ReplaceWarehouseUseCase useCase;

  @BeforeEach
  void setUp() {
    warehouseStore = new InMemoryWarehouseStore();
    LocationResolver locationResolver =
        identifier -> {
          if ("ZWOLLE-001".equals(identifier)) {
            return new Location("ZWOLLE-001", 2, 100);
          }
          if ("AMSTERDAM-001".equals(identifier)) {
            return new Location("AMSTERDAM-001", 5, 200);
          }
          return null;
        };
    useCase = new ReplaceWarehouseUseCase(warehouseStore, locationResolver);
  }

  @Test
  void shouldReplaceWarehouseSuccessfully() {
    Warehouse existing = newWarehouse("MWH.001", "AMSTERDAM-001", 50, 10);
    existing.creationAt = ZonedDateTime.now().minusDays(30);
    warehouseStore.create(existing);

    Warehouse replacement = newWarehouse("MWH.001", "AMSTERDAM-001", 80, 10);
    useCase.replace(replacement);

    Warehouse updated = warehouseStore.findByBusinessUnitCode("MWH.001");
    assertEquals(80, updated.capacity);
    assertNotNull(updated.creationAt);
  }

  @Test
  void shouldFailWhenWarehouseNotFound() {
    Warehouse replacement = newWarehouse("NONEXISTENT", "AMSTERDAM-001", 50, 10);

    assertThrows(IllegalArgumentException.class, () -> useCase.replace(replacement));
  }

  @Test
  void shouldFailWhenNewCapacityCannotAccommodateOldStock() {
    Warehouse existing = newWarehouse("MWH.001", "AMSTERDAM-001", 50, 40);
    existing.creationAt = ZonedDateTime.now();
    warehouseStore.create(existing);

    Warehouse replacement = newWarehouse("MWH.001", "AMSTERDAM-001", 30, 40);

    assertThrows(IllegalArgumentException.class, () -> useCase.replace(replacement));
  }

  @Test
  void shouldFailWhenStockDoesNotMatch() {
    Warehouse existing = newWarehouse("MWH.001", "AMSTERDAM-001", 50, 10);
    existing.creationAt = ZonedDateTime.now();
    warehouseStore.create(existing);

    Warehouse replacement = newWarehouse("MWH.001", "AMSTERDAM-001", 50, 20);

    assertThrows(IllegalArgumentException.class, () -> useCase.replace(replacement));
  }

  @Test
  void shouldFailWhenLocationDoesNotExist() {
    Warehouse existing = newWarehouse("MWH.001", "AMSTERDAM-001", 50, 10);
    existing.creationAt = ZonedDateTime.now();
    warehouseStore.create(existing);

    Warehouse replacement = newWarehouse("MWH.001", "NONEXISTENT", 50, 10);

    assertThrows(IllegalArgumentException.class, () -> useCase.replace(replacement));
  }

  @Test
  void shouldFailWhenCapacityExceedsLocationMax() {
    Warehouse existing = newWarehouse("MWH.001", "AMSTERDAM-001", 50, 10);
    existing.creationAt = ZonedDateTime.now();
    warehouseStore.create(existing);

    Warehouse other = newWarehouse("MWH.002", "AMSTERDAM-001", 180, 5);
    other.creationAt = ZonedDateTime.now();
    warehouseStore.create(other);

    Warehouse replacement = newWarehouse("MWH.001", "AMSTERDAM-001", 50, 10);

    assertThrows(IllegalArgumentException.class, () -> useCase.replace(replacement));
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
