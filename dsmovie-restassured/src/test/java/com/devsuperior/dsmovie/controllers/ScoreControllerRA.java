package com.devsuperior.dsmovie.controllers;

import static io.restassured.RestAssured.given;

import org.json.JSONObject;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devsuperior.dsmovie.tests.TokenUtil;

import io.restassured.RestAssured;

public class ScoreControllerRA {

	@BeforeAll
	public static void setUp() {
		RestAssured.baseURI = "http://localhost:8080";
	}

	@Test
	public void saveScoreShouldReturnNotFoundWhenMovieIdDoesNotExist() throws Exception {
		String clientToken = TokenUtil.obtainAccessToken("alex@gmail.com", "123456");

		JSONObject score = new JSONObject();
		score.put("movieId", 1000);
		score.put("score", 4.0);

		given()
			.header("Content-Type", "application/json")
			.header("Authorization", "Bearer " + clientToken)
			.body(score.toString())
		.when()
			.put("/scores")
		.then()
			.statusCode(404);
	}

	@Test
	public void saveScoreShouldReturnUnprocessableEntityWhenMissingMovieId() throws Exception {
		String clientToken = TokenUtil.obtainAccessToken("alex@gmail.com", "123456");

		JSONObject score = new JSONObject();
		score.put("score", 4.0);

		given()
			.header("Content-Type", "application/json")
			.header("Authorization", "Bearer " + clientToken)
			.body(score.toString())
		.when()
			.put("/scores")
		.then()
			.statusCode(422);
	}

	@Test
	public void saveScoreShouldReturnUnprocessableEntityWhenScoreIsLessThanZero() throws Exception {
		String clientToken = TokenUtil.obtainAccessToken("alex@gmail.com", "123456");

		JSONObject score = new JSONObject();
		score.put("movieId", 1);
		score.put("score", -1.0);

		given()
			.header("Content-Type", "application/json")
			.header("Authorization", "Bearer " + clientToken)
			.body(score.toString())
		.when()
			.put("/scores")
		.then()
			.statusCode(422);
	}
}
