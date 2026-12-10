package com.fulfilment.application.monolith.warehouses.domain.usecases;

import static com.fulfilment.application.monolith.warehouses.domain.usecases.TestData.warehouse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import jakarta.ws.rs.WebApplicationException;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class ArchiveWarehouseUseCaseTest {

  private InMemoryWarehouseStore store;
  private ArchiveWarehouseUseCase useCase;

  @BeforeEach
  void setUp() {
    store = new InMemoryWarehouseStore();
    useCase = new ArchiveWarehouseUseCase(store);
    store.create(warehouse("MWH.001", "ZWOLLE-001", 30, 10));
  }

  @Test
  void archivesActiveWarehouse() {
    useCase.archive(store.findByBusinessUnitCode("MWH.001"));

    // No longer active, but still kept (soft delete).
    assertNull(store.findByBusinessUnitCode("MWH.001"));
    Warehouse archived = store.findAllByBusinessUnitCode("MWH.001").get(0);
    assertNotNull(archived.archivedAt);
  }

  @Test
  void rejectsAlreadyArchivedWarehouse() {
    Warehouse alreadyArchived = warehouse("MWH.001", "ZWOLLE-001", 30, 10);
    alreadyArchived.archivedAt = LocalDateTime.now();

    WebApplicationException exception =
        assertThrows(WebApplicationException.class, () -> useCase.archive(alreadyArchived));
    assertEquals(400, exception.getResponse().getStatus());
  }
}
