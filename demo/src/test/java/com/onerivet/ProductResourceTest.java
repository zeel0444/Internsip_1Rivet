package com.onerivet;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.notNullValue;

import java.math.BigDecimal;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import com.onerivet.entity.Product;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;

@QuarkusTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ProductResourceTest {

    private static Long createdId;

    @Test
    @Order(1)
    void testCreateProduct() {
        Product product = new Product("Headphones", "Noise cancelling", new BigDecimal("149.99"));

        createdId = Long.valueOf(
            given()
                .contentType(ContentType.JSON)
                .body(product)
            .when()
                .post("/products")
            .then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("name", equalTo("Headphones"))
                .body("price", equalTo(149.99f))
                .extract().path("id").toString()
        );
    }

    @Test
    @Order(2)
    void testGetAllProducts() {
        given()
        .when()
            .get("/products")
        .then()
            .statusCode(200)
            .body("size()", notNullValue());
    }

    @Test
    @Order(3)
    void testGetProductById() {
        given()
        .when()
            .get("/products/" + createdId)
        .then()
            .statusCode(200)
            .body("id", equalTo(createdId.intValue()))
            .body("name", equalTo("Headphones"));
    }

    @Test
    @Order(4)
    void testGetProductByIdNotFound() {
        given()
        .when()
            .get("/products/999999")
        .then()
            .statusCode(404)
            .body("status", equalTo(404))
            .body("message", equalTo("Product not found with id: 999999"));
    }

    @Test
    @Order(5)
    void testUpdateProduct() {
        Product updated = new Product("Headphones Pro", "Wireless ANC", new BigDecimal("199.99"));

        given()
            .contentType(ContentType.JSON)
            .body(updated)
        .when()
            .put("/products/" + createdId)
        .then()
            .statusCode(200)
            .body("name", equalTo("Headphones Pro"))
            .body("price", equalTo(199.99f));
    }

    @Test
    @Order(6)
    void testUpdateProductNotFound() {
        Product updated = new Product("Ghost", "Ghost", new BigDecimal("1.00"));

        given()
            .contentType(ContentType.JSON)
            .body(updated)
        .when()
            .put("/products/999999")
        .then()
            .statusCode(404)
            .body("status", equalTo(404));
    }

    @Test
    @Order(7)
    void testDeleteProduct() {
        given()
        .when()
            .delete("/products/" + createdId)
        .then()
            .statusCode(204);

        // Verify exception handler returns 404
        given()
        .when()
            .get("/products/" + createdId)
        .then()
            .statusCode(404);
    }

    @Test
    @Order(8)
    void testDeleteProductNotFound() {
        given()
        .when()
            .delete("/products/999999")
        .then()
            .statusCode(404)
            .body("status", equalTo(404));
    }
}
