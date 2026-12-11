package com.devsuperior.dsmovie.controllers;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThan;

import org.json.JSONException;
import org.json.JSONObject;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devsuperior.dsmovie.tests.TokenUtil;

import io.restassured.RestAssured;

public class MovieControllerRA {

	@BeforeAll
	public static void setUp() {
		RestAssured.baseURI = "http://localhost:8080";
	}

	@Test
	public void findAllShouldReturnOkWhenMovieNoArgumentsGiven() {
		given()
		.when()
			.get("/movies")
		.then()
			.statusCode(200)
			.body("content.size()", greaterThan(0))
			.body("totalElements", greaterThan(0));
	}

	@Test
	public void findAllShouldReturnPagedMoviesWhenMovieTitleParamIsNotEmpty() {
		given()
			.param("title", "The Witcher")
		.when()
			.get("/movies")
		.then()
			.statusCode(200)
			.body("totalElements", equalTo(1))
			.body("content[0].title", equalTo("The Witcher"));
	}

	@Test
	public void findByIdShouldReturnMovieWhenIdExists() {
		given()
		.when()
			.get("/movies/1")
		.then()
			.statusCode(200)
			.body("id", equalTo(1))
			.body("title", equalTo("The Witcher"));
	}

	@Test
	public void findByIdShouldReturnNotFoundWhenIdDoesNotExist() {
		given()
		.when()
			.get("/movies/1000")
		.then()
			.statusCode(404);
	}

	@Test
	public void insertShouldReturnUnprocessableEntityWhenAdminLoggedAndBlankTitle() throws JSONException {
		String adminToken = TokenUtil.obtainAccessToken("maria@gmail.com", "123456");

		JSONObject movie = new JSONObject();
		movie.put("title", "");
		movie.put("score", 0.0);
		movie.put("count", 0);
		movie.put("image", "https://example.com/image.jpg");

		given()
			.header("Content-Type", "application/json")
			.header("Authorization", "Bearer " + adminToken)
			.body(movie.toString())
		.when()
			.post("/movies")
		.then()
			.statusCode(422);
	}

	@Test
	public void insertShouldReturnForbiddenWhenClientLogged() throws Exception {
		String clientToken = TokenUtil.obtainAccessToken("alex@gmail.com", "123456");

		JSONObject movie = new JSONObject();
		movie.put("title", "Novo Filme Teste");
		movie.put("score", 0.0);
		movie.put("count", 0);
		movie.put("image", "https://example.com/image.jpg");

		given()
			.header("Content-Type", "application/json")
			.header("Authorization", "Bearer " + clientToken)
			.body(movie.toString())
		.when()
			.post("/movies")
		.then()
			.statusCode(403);
	}

	@Test
	public void insertShouldReturnUnauthorizedWhenInvalidToken() throws Exception {
		JSONObject movie = new JSONObject();
		movie.put("title", "Novo Filme Teste");
		movie.put("score", 0.0);
		movie.put("count", 0);
		movie.put("image", "https://example.com/image.jpg");

		given()
			.header("Content-Type", "application/json")
			.header("Authorization", "Bearer invalid-token")
			.body(movie.toString())
		.when()
			.post("/movies")
		.then()
			.statusCode(401);
	}
}
