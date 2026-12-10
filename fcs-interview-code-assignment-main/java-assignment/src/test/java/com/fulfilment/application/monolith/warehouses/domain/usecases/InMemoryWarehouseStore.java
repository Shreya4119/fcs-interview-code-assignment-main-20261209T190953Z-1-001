package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import java.util.ArrayList;
import java.util.List;

// Simple in-memory WarehouseStore so the use cases can be tested without a database.
class InMemoryWarehouseStore implements WarehouseStore {

  final List<Warehouse> warehouses = new ArrayList<>();

  @Override
  public List<Warehouse> getAll() {
    return new ArrayList<>(warehouses);
  }

  @Override
  public void create(Warehouse warehouse) {
    warehouses.add(copy(warehouse));
  }

  @Override
  public void update(Warehouse warehouse) {
    Warehouse stored = findActive(warehouse.businessUnitCode);
    if (stored == null) {
      throw new IllegalArgumentException("No active warehouse " + warehouse.businessUnitCode);
    }
    stored.location = warehouse.location;
    stored.capacity = warehouse.capacity;
    stored.stock = warehouse.stock;
    stored.archivedAt = warehouse.archivedAt;
  }

  @Override
  public void remove(Warehouse warehouse) {
    warehouses.remove(findActive(warehouse.businessUnitCode));
  }

  @Override
  public Warehouse findByBusinessUnitCode(String buCode) {
    Warehouse stored = findActive(buCode);
    return stored != null ? copy(stored) : null;
  }

  @Override
  public List<Warehouse> findActiveByLocation(String location) {
    return warehouses.stream()
        .filter(w -> w.archivedAt == null && w.location.equals(location))
        .map(InMemoryWarehouseStore::copy)
        .toList();
  }

  // Test helper: all warehouses with this code, archived ones included.
  List<Warehouse> findAllByBusinessUnitCode(String buCode) {
    return warehouses.stream().filter(w -> w.businessUnitCode.equals(buCode)).toList();
  }

  private Warehouse findActive(String buCode) {
    return warehouses.stream()
        .filter(w -> w.archivedAt == null && w.businessUnitCode.equals(buCode))
        .findFirst()
        .orElse(null);
  }

  // Copies are returned so tests behave like a real database (no shared references).
  private static Warehouse copy(Warehouse source) {
    Warehouse target = new Warehouse();
    target.businessUnitCode = source.businessUnitCode;
    target.location = source.location;
    target.capacity = source.capacity;
    target.stock = source.stock;
    target.createdAt = source.createdAt;
    target.archivedAt = source.archivedAt;
    return target;
  }
}
