package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.not;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

// Tests share one database, so they run in a fixed order (archiving changes the data).
@QuarkusTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class WarehouseEndpointTest {

  @Test
  @Order(1)
  public void testSimpleListWarehouses() {

    final String path = "warehouse";

    // List all, should have all 3 products the database has initially:
    given()
        .when()
        .get(path)
        .then()
        .statusCode(200)
        .body(containsString("MWH.001"), containsString("MWH.012"), containsString("MWH.023"));
  }

  @Test
  @Order(2)
  public void testSimpleCheckingArchivingWarehouses() {

    final String path = "warehouse";

    // List all, should have all 3 products the database has initially:
    given()
        .when()
        .get(path)
        .then()
        .statusCode(200)
        .body(
            containsString("MWH.001"),
            containsString("MWH.012"),
            containsString("MWH.023"),
            containsString("ZWOLLE-001"),
            containsString("AMSTERDAM-001"),
            containsString("TILBURG-001"));

    // Archive the ZWOLLE-001:
    given().when().delete(path + "/1").then().statusCode(204);

    // List all, ZWOLLE-001 should be missing now:
    given()
        .when()
        .get(path)
        .then()
        .statusCode(200)
        .body(
            not(containsString("ZWOLLE-001")),
            containsString("AMSTERDAM-001"),
            containsString("TILBURG-001"));

    // An archived warehouse can no longer be found or archived again:
    given().when().get(path + "/1").then().statusCode(404);
    given().when().delete(path + "/1").then().statusCode(404);
  }

  @Test
  @Order(3)
  public void testGetUnknownWarehouseReturnsNotFound() {
    given().when().get("warehouse/9999").then().statusCode(404);
  }

  @Test
  @Order(4)
  public void testCreateWarehouse() {
    // AMSTERDAM-001 allows 5 warehouses and 100 capacity; MWH.012 already uses 50.
    given()
        .contentType(ContentType.JSON)
        .body(
            "{\"businessUnitCode\":\"MWH.200\",\"location\":\"AMSTERDAM-001\","
                + "\"capacity\":20,\"stock\":5}")
        .when()
        .post("warehouse")
        .then()
        .statusCode(200)
        .body("businessUnitCode", is("MWH.200"));

    // Same business unit code again is rejected:
    given()
        .contentType(ContentType.JSON)
        .body(
            "{\"businessUnitCode\":\"MWH.200\",\"location\":\"AMSTERDAM-001\","
                + "\"capacity\":20,\"stock\":5}")
        .when()
        .post("warehouse")
        .then()
        .statusCode(400);
  }

  @Test
  @Order(5)
  public void testCreateWarehouseWithInvalidLocationIsRejected() {
    given()
        .contentType(ContentType.JSON)
        .body(
            "{\"businessUnitCode\":\"MWH.300\",\"location\":\"UNKNOWN-001\","
                + "\"capacity\":20,\"stock\":5}")
        .when()
        .post("warehouse")
        .then()
        .statusCode(400);
  }

  @Test
  @Order(6)
  public void testReplaceWarehouse() {
    // MWH.023 is at TILBURG-001 with stock 27; the new one keeps the stock and fits in 40.
    given()
        .contentType(ContentType.JSON)
        .body("{\"location\":\"TILBURG-001\",\"capacity\":35,\"stock\":27}")
        .when()
        .post("warehouse/MWH.023/replacement")
        .then()
        .statusCode(200)
        .body("businessUnitCode", is("MWH.023"), "capacity", is(35));

    // Stock that doesn't match the replaced warehouse is rejected:
    given()
        .contentType(ContentType.JSON)
        .body("{\"location\":\"TILBURG-001\",\"capacity\":35,\"stock\":20}")
        .when()
        .post("warehouse/MWH.023/replacement")
        .then()
        .statusCode(400);
  }

  @Test
  @Order(7)
  public void testReplaceUnknownWarehouseReturnsNotFound() {
    given()
        .contentType(ContentType.JSON)
        .body("{\"location\":\"TILBURG-001\",\"capacity\":35,\"stock\":27}")
        .when()
        .post("warehouse/MWH.999/replacement")
        .then()
        .statusCode(404);
  }
}
