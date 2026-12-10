package com.fulfilment.application.monolith.warehouses.domain.usecases;

import static com.fulfilment.application.monolith.warehouses.domain.usecases.TestData.LOCATIONS;
import static com.fulfilment.application.monolith.warehouses.domain.usecases.TestData.warehouse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import jakarta.ws.rs.WebApplicationException;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class ReplaceWarehouseUseCaseTest {

  private InMemoryWarehouseStore store;
  private ReplaceWarehouseUseCase useCase;

  @BeforeEach
  void setUp() {
    store = new InMemoryWarehouseStore();
    useCase = new ReplaceWarehouseUseCase(store, LOCATIONS);
    // Existing active warehouse that will be replaced.
    store.create(warehouse("MWH.001", "ZWOLLE-001", 30, 10));
  }

  @Test
  void archivesOldWarehouseAndCreatesNewOneWithSameCode() {
    useCase.replace(warehouse("MWH.001", "ZWOLLE-001", 40, 10));

    List<Warehouse> all = store.findAllByBusinessUnitCode("MWH.001");
    assertEquals(2, all.size());
    assertNotNull(all.get(0).archivedAt, "old warehouse should be archived");

    Warehouse active = store.findByBusinessUnitCode("MWH.001");
    assertNull(active.archivedAt);
    assertEquals(40, active.capacity);
  }

  @Test
  void replacedWarehouseDoesNotCountTowardsLocationLimit() {
    // ZWOLLE-001 allows only 1 warehouse; replacing it in the same location must still work.
    useCase.replace(warehouse("MWH.001", "ZWOLLE-001", 35, 10));

    assertEquals(35, store.findByBusinessUnitCode("MWH.001").capacity);
  }

  @Test
  void canMoveToAnotherValidLocation() {
    useCase.replace(warehouse("MWH.001", "AMSTERDAM-001", 50, 10));

    assertEquals("AMSTERDAM-001", store.findByBusinessUnitCode("MWH.001").location);
  }

  @Test
  void returnsNotFoundWhenNoActiveWarehouseHasTheCode() {
    assertRejected(warehouse("MWH.999", "ZWOLLE-001", 30, 10), 404);
  }

  @Test
  void rejectsWhenNewCapacityCannotHoldOldStock() {
    assertRejected(warehouse("MWH.001", "ZWOLLE-001", 9, 10), 400);
  }

  @Test
  void rejectsWhenStockDoesNotMatch() {
    assertRejected(warehouse("MWH.001", "ZWOLLE-001", 30, 11), 400);
  }

  @Test
  void rejectsUnknownLocation() {
    assertRejected(warehouse("MWH.001", "UNKNOWN-001", 30, 10), 400);
  }

  @Test
  void rejectsWhenCapacityExceedsLocationMaximum() {
    assertRejected(warehouse("MWH.001", "ZWOLLE-001", 41, 10), 400);
  }

  @Test
  void keepsOldWarehouseActiveWhenValidationFails() {
    assertRejected(warehouse("MWH.001", "ZWOLLE-001", 30, 11), 400);

    Warehouse active = store.findByBusinessUnitCode("MWH.001");
    assertNotNull(active);
    assertEquals(30, active.capacity);
  }

  private void assertRejected(Warehouse warehouse, int expectedStatus) {
    WebApplicationException exception =
        assertThrows(WebApplicationException.class, () -> useCase.replace(warehouse));
    assertEquals(expectedStatus, exception.getResponse().getStatus());
  }
}
