package com.fulfilment.application.monolith.warehouses.domain.usecases;

import static org.junit.jupiter.api.Assertions.*;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import java.time.ZonedDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class ArchiveWarehouseUseCaseTest {

  private InMemoryWarehouseStore warehouseStore;
  private ArchiveWarehouseUseCase useCase;

  @BeforeEach
  void setUp() {
    warehouseStore = new InMemoryWarehouseStore();
    useCase = new ArchiveWarehouseUseCase(warehouseStore);
  }

  @Test
  void shouldArchiveWarehouseSuccessfully() {
    Warehouse existing = new Warehouse();
    existing.businessUnitCode = "MWH.001";
    existing.location = "ZWOLLE-001";
    existing.capacity = 50;
    existing.stock = 10;
    existing.creationAt = ZonedDateTime.now().minusDays(30);
    warehouseStore.create(existing);

    Warehouse toArchive = new Warehouse();
    toArchive.businessUnitCode = "MWH.001";
    useCase.archive(toArchive);

    // After archiving, findByBusinessUnitCode should return null (it filters archived)
    Warehouse result = warehouseStore.findByBusinessUnitCode("MWH.001");
    assertNull(result);
  }

  @Test
  void shouldFailWhenWarehouseNotFound() {
    Warehouse toArchive = new Warehouse();
    toArchive.businessUnitCode = "NONEXISTENT";

    assertThrows(IllegalArgumentException.class, () -> useCase.archive(toArchive));
  }
}
