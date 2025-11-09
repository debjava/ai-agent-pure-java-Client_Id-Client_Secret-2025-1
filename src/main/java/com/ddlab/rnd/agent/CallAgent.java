package com.ddlab.rnd.agent;

import java.text.MessageFormat;
import java.util.Arrays;
import java.util.Properties;

import com.ddlab.rnd.input.model.AIPromptModel;
import com.ddlab.rnd.input.model.PromptMessageModel;
import com.ddlab.rnd.output.model.AIResponseModel;
import com.ddlab.rnd.util.AgentUtil;
import com.ddlab.rnd.util.ConfigUtil;

import tools.jackson.databind.ObjectMapper;

public class CallAgent {

	public static String callAIAgent() throws Exception {
		String countryName = "Denmark";

		Properties properties = ConfigUtil.getConfig();
		String client_id = properties.getProperty("client.id");
		String client_secret = properties.getProperty("client.secret");
		String tokenUrl = properties.getProperty("oauth.token.api.url");

		String aiApiUrl = properties.getProperty("ai.api.url");

		String promptMsg = properties.getProperty("prompt.msg");

		String dynamicMsgPrompt = MessageFormat.format(promptMsg, countryName);

		String apiToken = AgentUtil.getAccessToken(client_id, client_secret, tokenUrl);
		String bearerToken = "Bearer " + apiToken;
		
		AIPromptModel aiPromptModel = getAiInputModel(properties, countryName);
		
		String aiInputJsonText = getAiInputJsonText(aiPromptModel);
		
		String response = AgentUtil.askAI(aiApiUrl, bearerToken, aiInputJsonText);
		
		return  getActualResponse(response);
	}
	
	public static String getAiInputJsonText(AIPromptModel aiPromptModel) {
		ObjectMapper mapper = new ObjectMapper();
		String json = mapper.writeValueAsString(aiPromptModel);
		return json;
	}
	
	public static String getActualResponse(String jsonResponse) {
		ObjectMapper mapper = new ObjectMapper();
		AIResponseModel apiResponseModel = mapper.readValue(jsonResponse, AIResponseModel.class);
		return apiResponseModel.getChoices().get(0).getMessage().getContent();
	}

	public static AIPromptModel getAiInputModel(Properties properties, String countryName) {
		String role = properties.getProperty("role");
		
		String llmModel = properties.getProperty("llm.model");
		
		String maxTokens = properties.getProperty("max.tokens");
		
		String promptMsg = properties.getProperty("prompt.msg");

		String dynamicMsgPrompt = MessageFormat.format(promptMsg, countryName);
		
		PromptMessageModel promptMessageModel = new PromptMessageModel();
		promptMessageModel.setRole(role);
		promptMessageModel.setContent(dynamicMsgPrompt);

		AIPromptModel aiPromptModel = new AIPromptModel();
		aiPromptModel.setModel(llmModel);
		aiPromptModel.setMessages(Arrays.asList(promptMessageModel));
		aiPromptModel.setMaxTokens(Integer.parseInt(maxTokens));
		
		return aiPromptModel;
	}

	public static void main(String[] args) throws Exception {
		String responseFromAiAgent = callAIAgent();
		System.out.println("Final Response: "+responseFromAiAgent);
	}

}
