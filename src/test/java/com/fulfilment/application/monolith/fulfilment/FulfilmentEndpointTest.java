package com.fulfilment.application.monolith.fulfilment;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.Matchers.hasSize;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

@QuarkusTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class FulfilmentEndpointTest {

  private static final String PATH = "fulfilment";

  @Test
  @Order(1)
  public void testListEmptyFulfilments() {
    given()
        .when()
        .get(PATH)
        .then()
        .statusCode(200)
        .body("$", hasSize(0));
  }

  @Test
  @Order(2)
  public void testCreateFulfilment() {
    given()
        .contentType(ContentType.JSON)
        .body("{\"productId\":1,\"warehouseId\":\"MWH.001\",\"storeId\":1}")
        .when()
        .post(PATH)
        .then()
        .statusCode(201)
        .body("productName", equalTo("TONSTAD"))
        .body("warehouseId", equalTo("MWH.001"))
        .body("storeName", equalTo("TONSTAD"));
  }

  @Test
  @Order(3)
  public void testListFulfilmentsAfterCreate() {
    given()
        .when()
        .get(PATH)
        .then()
        .statusCode(200)
        .body("$", hasSize(1));
  }

  @Test
  @Order(4)
  public void testCreateFulfilmentProductNotFound() {
    given()
        .contentType(ContentType.JSON)
        .body("{\"productId\":999,\"warehouseId\":\"MWH.001\",\"storeId\":1}")
        .when()
        .post(PATH)
        .then()
        .statusCode(404);
  }

  @Test
  @Order(5)
  public void testCreateFulfilmentStoreNotFound() {
    given()
        .contentType(ContentType.JSON)
        .body("{\"productId\":1,\"warehouseId\":\"MWH.001\",\"storeId\":999}")
        .when()
        .post(PATH)
        .then()
        .statusCode(404);
  }

  @Test
  @Order(6)
  public void testCreateFulfilmentWarehouseNotFound() {
    given()
        .contentType(ContentType.JSON)
        .body("{\"productId\":1,\"warehouseId\":\"NONEXISTENT\",\"storeId\":1}")
        .when()
        .post(PATH)
        .then()
        .statusCode(404);
  }

  @Test
  @Order(7)
  public void testConstraintMaxTwoWarehousesPerProductPerStore() {
    // Second warehouse for product 1, store 1
    given()
        .contentType(ContentType.JSON)
        .body("{\"productId\":1,\"warehouseId\":\"MWH.012\",\"storeId\":1}")
        .when()
        .post(PATH)
        .then()
        .statusCode(201);

    // Third warehouse for product 1, store 1 — should fail
    given()
        .contentType(ContentType.JSON)
        .body("{\"productId\":1,\"warehouseId\":\"MWH.023\",\"storeId\":1}")
        .when()
        .post(PATH)
        .then()
        .statusCode(422);
  }

  @Test
  @Order(8)
  public void testDeleteFulfilment() {
    // Get the list to find an ID
    int id =
        given()
            .when()
            .get(PATH)
            .then()
            .statusCode(200)
            .extract()
            .jsonPath()
            .getInt("[0].id");

    given()
        .when()
        .delete(PATH + "/" + id)
        .then()
        .statusCode(204);
  }

  @Test
  @Order(9)
  public void testDeleteFulfilmentNotFound() {
    given()
        .when()
        .delete(PATH + "/999999")
        .then()
        .statusCode(404);
  }
}
