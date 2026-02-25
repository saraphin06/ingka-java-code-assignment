package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.core.IsNot.not;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

@QuarkusTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class WarehouseEndpointTest {

  private static final String PATH = "warehouse";

  @Test
  @Order(1)
  public void testListAllWarehouses() {
    given()
        .when()
        .get(PATH)
        .then()
        .statusCode(200)
        .body(
            containsString("MWH.001"),
            containsString("MWH.012"),
            containsString("MWH.023"),
            containsString("ZWOLLE-001"),
            containsString("AMSTERDAM-001"),
            containsString("TILBURG-001"));
  }

  @Test
  @Order(2)
  public void testGetWarehouseById() {
    given()
        .when()
        .get(PATH + "/MWH.001")
        .then()
        .statusCode(200)
        .body("id", equalTo("MWH.001"))
        .body("location", equalTo("ZWOLLE-001"))
        .body("capacity", is(100))
        .body("stock", is(10));
  }

  @Test
  @Order(3)
  public void testGetWarehouseNotFound() {
    given()
        .when()
        .get(PATH + "/NONEXISTENT")
        .then()
        .statusCode(404);
  }

  @Test
  @Order(4)
  public void testCreateWarehouse() {
    given()
        .contentType(ContentType.JSON)
        .body("{\"id\":\"MWH.NEW\",\"location\":\"AMSTERDAM-001\",\"capacity\":10,\"stock\":2}")
        .when()
        .post(PATH)
        .then()
        .statusCode(200)
        .body("id", equalTo("MWH.NEW"))
        .body("location", equalTo("AMSTERDAM-001"))
        .body("capacity", is(10))
        .body("stock", is(2));

    // Verify it appears in the list
    given()
        .when()
        .get(PATH)
        .then()
        .statusCode(200)
        .body(containsString("MWH.NEW"));
  }

  @Test
  @Order(5)
  public void testCreateWarehouseDuplicateCode() {
    given()
        .contentType(ContentType.JSON)
        .body("{\"id\":\"MWH.012\",\"location\":\"AMSTERDAM-001\",\"capacity\":10,\"stock\":2}")
        .when()
        .post(PATH)
        .then()
        .statusCode(500);
  }

  @Test
  @Order(6)
  public void testCreateWarehouseInvalidLocation() {
    given()
        .contentType(ContentType.JSON)
        .body("{\"id\":\"MWH.BAD\",\"location\":\"NOWHERE\",\"capacity\":10,\"stock\":2}")
        .when()
        .post(PATH)
        .then()
        .statusCode(500);
  }

  @Test
  @Order(7)
  public void testArchiveWarehouse() {
    given()
        .when()
        .delete(PATH + "/MWH.023")
        .then()
        .statusCode(204);

    // Should no longer appear in listing
    given()
        .when()
        .get(PATH)
        .then()
        .statusCode(200)
        .body(not(containsString("MWH.023")));

    // Should no longer be found by ID
    given()
        .when()
        .get(PATH + "/MWH.023")
        .then()
        .statusCode(404);
  }

  @Test
  @Order(8)
  public void testArchiveWarehouseNotFound() {
    given()
        .when()
        .delete(PATH + "/NONEXISTENT")
        .then()
        .statusCode(500);
  }
}
