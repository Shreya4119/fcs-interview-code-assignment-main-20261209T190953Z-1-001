package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.CreateWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.WebApplicationException;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import java.time.LocalDateTime;
import java.util.List;
import com.fulfilment.application.monolith.warehouses.domain.models.Location;

@ApplicationScoped
public class CreateWarehouseUseCase implements CreateWarehouseOperation {

  private final WarehouseStore warehouseStore;
  private final LocationResolver locationResolver;

  public CreateWarehouseUseCase(WarehouseStore warehouseStore,
      LocationResolver locationResolver) {
    this.warehouseStore = warehouseStore;
    this.locationResolver = locationResolver;
  }

  @Override
  public void create(Warehouse warehouse) {
    validateRequiredFields(warehouse);

    // Business unit code must not already exist.
    if (warehouseStore.findByBusinessUnitCode(warehouse.businessUnitCode) != null) {
      throw new WebApplicationException(
          "Warehouse with business unit code " + warehouse.businessUnitCode + " already exists.",
          400);
    }

    // Location must be an existing, valid location.
    Location location = locationResolver.resolveByIdentifier(warehouse.location);
    if (location == null) {
      throw new WebApplicationException("Location " + warehouse.location + " is not valid.", 400);
    }

    List<Warehouse> warehousesAtLocation = warehouseStore.findActiveByLocation(location.identification);

    // Location must not have reached its maximum number of warehouses.
    if (warehousesAtLocation.size() >= location.maxNumberOfWarehouses) {
      throw new WebApplicationException(
          "Location " + location.identification + " has reached its maximum number of warehouses.",
          400);
    }

    // Total capacity at the location must not exceed the location's maximum.
    int usedCapacity = warehousesAtLocation.stream().mapToInt(w -> w.capacity).sum();
    if (usedCapacity + warehouse.capacity > location.maxCapacity) {
      throw new WebApplicationException(
          "Warehouse capacity exceeds the maximum capacity of location "
              + location.identification + ".",
          400);
    }

    // Warehouse must be able to hold the stock informed.
    if (warehouse.stock > warehouse.capacity) {
      throw new WebApplicationException("Warehouse stock exceeds its capacity.", 400);
    }

    warehouse.createdAt = LocalDateTime.now();

    warehouseStore.create(warehouse);
  }

  // this method rejects requests with missing or negative values (shared with
  // replace).
  static void validateRequiredFields(Warehouse warehouse) {
    if (warehouse.businessUnitCode == null
        || warehouse.location == null
        || warehouse.capacity == null
        || warehouse.stock == null) {
      throw new WebApplicationException(
          "businessUnitCode, location, capacity and stock are required.", 400);
    }
    if (warehouse.capacity < 0 || warehouse.stock < 0) {
      throw new WebApplicationException("Capacity and stock must not be negative.", 400);
    }
  }
}
