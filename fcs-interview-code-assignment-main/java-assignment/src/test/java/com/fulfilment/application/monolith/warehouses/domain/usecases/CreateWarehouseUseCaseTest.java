package com.fulfilment.application.monolith.warehouses.domain.usecases;

import static com.fulfilment.application.monolith.warehouses.domain.usecases.TestData.LOCATIONS;
import static com.fulfilment.application.monolith.warehouses.domain.usecases.TestData.warehouse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import jakarta.ws.rs.WebApplicationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class CreateWarehouseUseCaseTest {

  private InMemoryWarehouseStore store;
  private CreateWarehouseUseCase useCase;

  @BeforeEach
  void setUp() {
    store = new InMemoryWarehouseStore();
    useCase = new CreateWarehouseUseCase(store, LOCATIONS);
  }

  @Test
  void createsWarehouseWhenAllRulesPass() {
    useCase.create(warehouse("MWH.100", "AMSTERDAM-001", 50, 20));

    Warehouse created = store.findByBusinessUnitCode("MWH.100");
    assertNotNull(created);
    assertNotNull(created.createdAt);
    assertEquals(50, created.capacity);
  }

  @Test
  void rejectsDuplicateBusinessUnitCode() {
    store.create(warehouse("MWH.100", "AMSTERDAM-001", 20, 5));

    assertRejected(warehouse("MWH.100", "AMSTERDAM-001", 20, 5), 400);
  }

  @Test
  void rejectsUnknownLocation() {
    assertRejected(warehouse("MWH.100", "UNKNOWN-001", 20, 5), 400);
  }

  @Test
  void rejectsWhenLocationHasMaxNumberOfWarehouses() {
    store.create(warehouse("MWH.001", "ZWOLLE-001", 10, 5));

    assertRejected(warehouse("MWH.100", "ZWOLLE-001", 10, 5), 400);
  }

  @Test
  void rejectsWhenTotalCapacityExceedsLocationMaximum() {
    store.create(warehouse("MWH.001", "AMSTERDAM-001", 80, 10));

    assertRejected(warehouse("MWH.100", "AMSTERDAM-001", 30, 10), 400);
  }

  @Test
  void acceptsCapacityExactlyAtLocationMaximum() {
    store.create(warehouse("MWH.001", "AMSTERDAM-001", 80, 10));

    useCase.create(warehouse("MWH.100", "AMSTERDAM-001", 20, 10));

    assertNotNull(store.findByBusinessUnitCode("MWH.100"));
  }

  @Test
  void rejectsWhenStockExceedsCapacity() {
    assertRejected(warehouse("MWH.100", "AMSTERDAM-001", 10, 11), 400);
  }

  @Test
  void rejectsMissingFields() {
    Warehouse incomplete = warehouse("MWH.100", "AMSTERDAM-001", 10, 5);
    incomplete.location = null;

    assertRejected(incomplete, 400);
  }

  @Test
  void rejectsNegativeValues() {
    assertRejected(warehouse("MWH.100", "AMSTERDAM-001", -1, 0), 400);
  }

  private void assertRejected(Warehouse warehouse, int expectedStatus) {
    WebApplicationException exception =
        assertThrows(WebApplicationException.class, () -> useCase.create(warehouse));
    assertEquals(expectedStatus, exception.getResponse().getStatus());
  }
}
