package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import java.util.Map;

// Shared test data for the warehouse use case tests.
final class TestData {

  // ZWOLLE-001: max 1 warehouse, capacity 40. AMSTERDAM-001: max 5 warehouses, capacity 100.
  static final LocationResolver LOCATIONS =
      Map.of(
              "ZWOLLE-001", new Location("ZWOLLE-001", 1, 40),
              "AMSTERDAM-001", new Location("AMSTERDAM-001", 5, 100))
          ::get;

  private TestData() {}

  static Warehouse warehouse(String buCode, String location, int capacity, int stock) {
    Warehouse warehouse = new Warehouse();
    warehouse.businessUnitCode = buCode;
    warehouse.location = location;
    warehouse.capacity = capacity;
    warehouse.stock = stock;
    return warehouse;
  }
}
