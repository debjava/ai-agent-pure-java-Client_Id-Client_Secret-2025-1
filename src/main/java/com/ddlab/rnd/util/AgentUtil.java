package com.ddlab.rnd.util;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Base64;

import com.ddlab.rnd.input.model.OAuthTokenModel;

import tools.jackson.databind.ObjectMapper;

public class AgentUtil {
	
	public static String getAccessToken(String clientId, String clientSecret, String tokenUrl) throws Exception {
		String credentials = clientId + ":" + clientSecret;

		String encodedCredentials = Base64.getEncoder().encodeToString(credentials.getBytes());

		String authHeaderValue = "Basic " + encodedCredentials;

		HttpClient client = HttpClient.newHttpClient();

		HttpRequest request = HttpRequest.newBuilder().uri(URI.create(tokenUrl))
				.header("Content-Type", "application/x-www-form-urlencoded").header("Authorization", authHeaderValue)
				.POST(HttpRequest.BodyPublishers.ofString("grant_type=client_credentials")).build();

		HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
		String responseBody = response.body();
//		System.out.println("Response Body: "+responseBody);
		ObjectMapper mapper = new ObjectMapper();
		OAuthTokenModel model = mapper.readValue(responseBody, OAuthTokenModel.class);
		return model.getAccessToken();
	}

	public static String askAI(String aiAPIUrl, String bearerToken, String promptString) throws Exception {

		HttpClient client = HttpClient.newHttpClient();
		HttpRequest request = HttpRequest.newBuilder().uri(URI.create(aiAPIUrl)) // Target URI
				.header("Content-Type", "application/json").header("Authorization", bearerToken)
				.POST(HttpRequest.BodyPublishers.ofString(promptString)).build();

		HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
		String responseBody = response.body();
		System.out.println("Response Body: " + responseBody);

		return responseBody;
	}

}
