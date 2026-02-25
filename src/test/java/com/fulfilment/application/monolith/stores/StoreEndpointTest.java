package com.fulfilment.application.monolith.stores;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.is;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

@QuarkusTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class StoreEndpointTest {

  private static final String PATH = "stores";

  @Test
  @Order(1)
  public void testListStores() {
    given()
        .when()
        .get(PATH)
        .then()
        .statusCode(200)
        .body(
            containsString("TONSTAD"),
            containsString("KALLAX"));
  }

  @Test
  @Order(2)
  public void testGetSingleStore() {
    given()
        .when()
        .get(PATH + "/1")
        .then()
        .statusCode(200)
        .body("name", equalTo("TONSTAD"))
        .body("quantityProductsInStock", is(10));
  }

  @Test
  @Order(3)
  public void testGetStoreNotFound() {
    given()
        .when()
        .get(PATH + "/999")
        .then()
        .statusCode(404)
        .body("code", is(404));
  }

  @Test
  @Order(4)
  public void testCreateStore() {
    given()
        .contentType(ContentType.JSON)
        .body("{\"name\":\"NEWSTORE\",\"quantityProductsInStock\":7}")
        .when()
        .post(PATH)
        .then()
        .statusCode(201)
        .body("name", equalTo("NEWSTORE"))
        .body("quantityProductsInStock", is(7));
  }

  @Test
  @Order(5)
  public void testCreateStoreWithIdFails() {
    given()
        .contentType(ContentType.JSON)
        .body("{\"id\":99,\"name\":\"BAD\",\"quantityProductsInStock\":1}")
        .when()
        .post(PATH)
        .then()
        .statusCode(422);
  }

  @Test
  @Order(6)
  public void testUpdateStore() {
    given()
        .contentType(ContentType.JSON)
        .body("{\"name\":\"UPDATED\",\"quantityProductsInStock\":20}")
        .when()
        .put(PATH + "/2")
        .then()
        .statusCode(200)
        .body("name", equalTo("UPDATED"))
        .body("quantityProductsInStock", is(20));
  }

  @Test
  @Order(7)
  public void testUpdateStoreNotFound() {
    given()
        .contentType(ContentType.JSON)
        .body("{\"name\":\"X\",\"quantityProductsInStock\":1}")
        .when()
        .put(PATH + "/999")
        .then()
        .statusCode(404);
  }

  @Test
  @Order(8)
  public void testUpdateStoreNoName() {
    given()
        .contentType(ContentType.JSON)
        .body("{\"quantityProductsInStock\":1}")
        .when()
        .put(PATH + "/2")
        .then()
        .statusCode(422);
  }

  @Test
  @Order(9)
  public void testPatchStore() {
    given()
        .contentType(ContentType.JSON)
        .body("{\"name\":\"PATCHED\",\"quantityProductsInStock\":15}")
        .when()
        .patch(PATH + "/2")
        .then()
        .statusCode(200)
        .body("name", equalTo("PATCHED"));
  }

  @Test
  @Order(10)
  public void testPatchStoreNotFound() {
    given()
        .contentType(ContentType.JSON)
        .body("{\"name\":\"X\",\"quantityProductsInStock\":1}")
        .when()
        .patch(PATH + "/999")
        .then()
        .statusCode(404);
  }

  @Test
  @Order(11)
  public void testPatchStoreNoName() {
    given()
        .contentType(ContentType.JSON)
        .body("{\"quantityProductsInStock\":1}")
        .when()
        .patch(PATH + "/2")
        .then()
        .statusCode(422);
  }

  @Test
  @Order(12)
  public void testDeleteStore() {
    given()
        .when()
        .delete(PATH + "/3")
        .then()
        .statusCode(204);
  }

  @Test
  @Order(13)
  public void testDeleteStoreNotFound() {
    given()
        .when()
        .delete(PATH + "/999")
        .then()
        .statusCode(404);
  }
}
