package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.ReplaceWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import jakarta.enterprise.context.ApplicationScoped;
import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import jakarta.ws.rs.WebApplicationException;
import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class ReplaceWarehouseUseCase implements ReplaceWarehouseOperation {

  private final WarehouseStore warehouseStore;
  private final LocationResolver locationResolver;

  public ReplaceWarehouseUseCase(WarehouseStore warehouseStore, LocationResolver locationResolver) {
    this.warehouseStore = warehouseStore;
    this.locationResolver = locationResolver;
  }

  @Override
  public void replace(Warehouse newWarehouse) {
    CreateWarehouseUseCase.validateRequiredFields(newWarehouse);

    // The warehouse being replaced must exist and be active.
    Warehouse current = warehouseStore.findByBusinessUnitCode(newWarehouse.businessUnitCode);
    if (current == null) {
      throw new WebApplicationException(
          "Warehouse with business unit code " + newWarehouse.businessUnitCode + " does not exist.",
          404);
    }

    // New capacity must accommodate the stock of the replaced warehouse.
    if (newWarehouse.capacity < current.stock) {
      throw new WebApplicationException(
          "New warehouse capacity cannot accommodate the stock of the replaced warehouse.", 400);
    }

    // New stock must match the stock of the replaced warehouse.
    if (!newWarehouse.stock.equals(current.stock)) {
      throw new WebApplicationException(
          "New warehouse stock must match the stock of the replaced warehouse.", 400);
    }

    // Location must be an existing, valid location.
    Location location = locationResolver.resolveByIdentifier(newWarehouse.location);
    if (location == null) {
      throw new WebApplicationException(
          "Location " + newWarehouse.location + " is not valid.", 400);
    }

    // Other active warehouses at the location; the replaced one is excluded as it
    // gets archived.
    List<Warehouse> otherWarehouses = warehouseStore.findActiveByLocation(location.identification).stream()
        .filter(w -> !w.businessUnitCode.equals(current.businessUnitCode))
        .toList();

    // Location must not have reached its maximum number of warehouses.
    if (otherWarehouses.size() >= location.maxNumberOfWarehouses) {
      throw new WebApplicationException(
          "Location " + location.identification + " has reached its maximum number of warehouses.",
          400);
    }

    // Total capacity at the location must not exceed the location's maximum.
    int usedCapacity = otherWarehouses.stream().mapToInt(w -> w.capacity).sum();
    if (usedCapacity + newWarehouse.capacity > location.maxCapacity) {
      throw new WebApplicationException(
          "Warehouse capacity exceeds the maximum capacity of location "
              + location.identification + ".",
          400);
    }

    // Archive the current warehouse, then create the new one in its place.
    current.archivedAt = LocalDateTime.now();
    warehouseStore.update(current);

    newWarehouse.createdAt = LocalDateTime.now();
    newWarehouse.archivedAt = null;
    warehouseStore.create(newWarehouse);

  }
}
