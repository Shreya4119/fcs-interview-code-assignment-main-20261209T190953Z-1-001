package com.fulfilment.application.monolith.warehouses.adapters.database;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class WarehouseRepository implements WarehouseStore, PanacheRepository<DbWarehouse> {

  @Override
  public List<Warehouse> getAll() {
    return this.listAll().stream().map(DbWarehouse::toWarehouse).toList();
  }

  // Persists a new warehouse, setting its creation time if missing.
  @Override
  public void create(Warehouse warehouse) {
    DbWarehouse entity = new DbWarehouse();
    entity.businessUnitCode = warehouse.businessUnitCode;
    entity.location = warehouse.location;
    entity.capacity = warehouse.capacity;
    entity.stock = warehouse.stock;
    entity.createdAt = warehouse.createdAt != null ? warehouse.createdAt : LocalDateTime.now();
    entity.archivedAt = warehouse.archivedAt;
    persist(entity);
  }

  // Updates the active warehouse that has the same business unit code.
  @Override
  public void update(Warehouse warehouse) {
    DbWarehouse entity = findActiveEntity(warehouse.businessUnitCode);
    if (entity == null) {
      throw new IllegalArgumentException(
          "No active warehouse with business unit code " + warehouse.businessUnitCode);
    }
    entity.location = warehouse.location;
    entity.capacity = warehouse.capacity;
    entity.stock = warehouse.stock;
    entity.archivedAt = warehouse.archivedAt;
  }

  // Deletes the active warehouse with the same business unit code.
  @Override
  public void remove(Warehouse warehouse) {
    DbWarehouse entity = findActiveEntity(warehouse.businessUnitCode);
    if (entity != null) {
      delete(entity);
    }
  }

  // Returns the active warehouse with this business unit code, or null.
  @Override
  public Warehouse findByBusinessUnitCode(String buCode) {
    DbWarehouse entity = findActiveEntity(buCode);
    return entity != null ? entity.toWarehouse() : null;
  }

  // Returns all active warehouses at the given location.
  @Override
  public List<Warehouse> findActiveByLocation(String location) {
    return list("location = ?1 and archivedAt is null", location).stream()
        .map(DbWarehouse::toWarehouse)
        .toList();
  }

  // Archived warehouses are ignored, so a replaced code can be reused.
  private DbWarehouse findActiveEntity(String buCode) {
    return find("businessUnitCode = ?1 and archivedAt is null", buCode).firstResult();
  }
}
