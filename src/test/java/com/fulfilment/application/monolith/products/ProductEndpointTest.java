package com.fulfilment.application.monolith.products;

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
public class ProductEndpointTest {

  private static final String PATH = "product";

  @Test
  @Order(1)
  public void testListProducts() {
    given()
        .when()
        .get(PATH)
        .then()
        .statusCode(200)
        .body(containsString("TONSTAD"), containsString("KALLAX"), containsString("BESTÅ"));
  }

  @Test
  @Order(2)
  public void testGetSingleProduct() {
    given()
        .when()
        .get(PATH + "/2")
        .then()
        .statusCode(200)
        .body("name", equalTo("KALLAX"))
        .body("stock", is(5));
  }

  @Test
  @Order(3)
  public void testGetProductNotFound() {
    given()
        .when()
        .get(PATH + "/999")
        .then()
        .statusCode(404);
  }

  @Test
  @Order(4)
  public void testCreateProduct() {
    given()
        .contentType(ContentType.JSON)
        .body("{\"name\":\"MALM\",\"stock\":12}")
        .when()
        .post(PATH)
        .then()
        .statusCode(201)
        .body("name", equalTo("MALM"))
        .body("stock", is(12));
  }

  @Test
  @Order(5)
  public void testCreateProductWithIdFails() {
    given()
        .contentType(ContentType.JSON)
        .body("{\"id\":99,\"name\":\"BAD\",\"stock\":1}")
        .when()
        .post(PATH)
        .then()
        .statusCode(422);
  }

  @Test
  @Order(6)
  public void testUpdateProduct() {
    given()
        .contentType(ContentType.JSON)
        .body("{\"name\":\"KALLAX-V2\",\"stock\":20}")
        .when()
        .put(PATH + "/2")
        .then()
        .statusCode(200)
        .body("name", equalTo("KALLAX-V2"))
        .body("stock", is(20));
  }

  @Test
  @Order(7)
  public void testUpdateProductNotFound() {
    given()
        .contentType(ContentType.JSON)
        .body("{\"name\":\"X\",\"stock\":1}")
        .when()
        .put(PATH + "/999")
        .then()
        .statusCode(404);
  }

  @Test
  @Order(8)
  public void testUpdateProductNoName() {
    given()
        .contentType(ContentType.JSON)
        .body("{\"stock\":1}")
        .when()
        .put(PATH + "/2")
        .then()
        .statusCode(422);
  }

  @Test
  @Order(9)
  public void testDeleteProduct() {
    given().when().delete(PATH + "/3").then().statusCode(204);

    given()
        .when()
        .get(PATH)
        .then()
        .statusCode(200)
        .body(not(containsString("BESTÅ")));
  }

  @Test
  @Order(10)
  public void testDeleteProductNotFound() {
    given().when().delete(PATH + "/999").then().statusCode(404);
  }
}
