package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import io.quarkus.test.junit.QuarkusIntegrationTest;

// Runs the same endpoint tests against the packaged application (native profile).
@QuarkusIntegrationTest
public class WarehouseEndpointIT extends WarehouseEndpointTest {}
