package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import com.fulfilment.application.monolith.warehouses.adapters.database.WarehouseRepository;
import com.warehouse.api.WarehouseResource;
import com.warehouse.api.beans.Warehouse;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import com.fulfilment.application.monolith.warehouses.adapters.database.DbWarehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.ArchiveWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.CreateWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.ReplaceWarehouseOperation;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.WebApplicationException;

@RequestScoped
public class WarehouseResourceImpl implements WarehouseResource {

  @Inject
  private WarehouseRepository warehouseRepository;
  @Inject
  private CreateWarehouseOperation createWarehouseOperation;
  @Inject
  private ReplaceWarehouseOperation replaceWarehouseOperation;
  @Inject
  private ArchiveWarehouseOperation archiveWarehouseOperation;

  // Lists only active (non-archived) warehouses.
  @Override
  public List<Warehouse> listAllWarehousesUnits() {
    return warehouseRepository.getAll().stream()
        .filter(warehouse -> warehouse.archivedAt == null)
        .map(this::toWarehouseResponse)
        .toList();
  }

  // Creates a new warehouse after all validations pass.
  @Override
  @Transactional
  public Warehouse createANewWarehouseUnit(@NotNull Warehouse data) {
    var warehouse = toDomain(data);
    createWarehouseOperation.create(warehouse);
    return toWarehouseResponse(warehouse);
  }

  // Returns an active warehouse by its id.
  @Override
  public Warehouse getAWarehouseUnitByID(String id) {
    var response = toWarehouseResponse(findActiveById(id).toWarehouse());
    response.setId(id);
    return response;
  }

  // Archives an active warehouse by its id (returns 204).
  @Override
  @Transactional
  public void archiveAWarehouseUnitByID(String id) {
    archiveWarehouseOperation.archive(findActiveById(id).toWarehouse());
  }

  // Replaces the active warehouse that has the given business unit code.
  @Override
  @Transactional
  public Warehouse replaceTheCurrentActiveWarehouse(
      String businessUnitCode, @NotNull Warehouse data) {
    var warehouse = toDomain(data);
    warehouse.businessUnitCode = businessUnitCode;
    replaceWarehouseOperation.replace(warehouse);
    return toWarehouseResponse(warehouse);
  }

  // Finds an active warehouse by id, or throws 404.
  private DbWarehouse findActiveById(String id) {
    DbWarehouse entity = null;
    try {
      entity = warehouseRepository.findById(Long.valueOf(id));
    } catch (NumberFormatException e) {
      // A non-numeric id can't match any warehouse; handled as not found below.
    }
    if (entity == null || entity.archivedAt != null) {
      throw new WebApplicationException("Warehouse with id of " + id + " does not exist.", 404);
    }
    return entity;
  }

  // Maps the API request body to the domain model.
  private com.fulfilment.application.monolith.warehouses.domain.models.Warehouse toDomain(
      Warehouse data) {
    var warehouse = new com.fulfilment.application.monolith.warehouses.domain.models.Warehouse();
    warehouse.businessUnitCode = data.getBusinessUnitCode();
    warehouse.location = data.getLocation();
    warehouse.capacity = data.getCapacity();
    warehouse.stock = data.getStock();
    return warehouse;
  }

  // Maps the domain model to the API response body.
  private Warehouse toWarehouseResponse(
      com.fulfilment.application.monolith.warehouses.domain.models.Warehouse warehouse) {
    var response = new Warehouse();
    response.setBusinessUnitCode(warehouse.businessUnitCode);
    response.setLocation(warehouse.location);
    response.setCapacity(warehouse.capacity);
    response.setStock(warehouse.stock);

    return response;
  }
}
