package com.manager.lead.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.manager.lead.dto.AiAnalysisResult;
import com.manager.lead.entity.Lead;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Uses Spring AI (OpenAI) to categorize a lead as Hot/Warm/Cold,
 * produce a short summary, and recommend a next action.
 */
@Service
public class AiLeadAnalysisService {

	private static final Logger log = LoggerFactory.getLogger(AiLeadAnalysisService.class);

	private final ChatClient chatClient;
	private final ObjectMapper objectMapper;
	private final boolean apiKeyConfigured;

	public AiLeadAnalysisService(ChatClient.Builder chatClientBuilder,
			ObjectMapper objectMapper,
			@Value("${spring.ai.openai.api-key:}") String apiKey) {
		this.chatClient = chatClientBuilder.build();
		this.objectMapper = objectMapper;
		this.apiKeyConfigured = apiKey != null && !apiKey.isBlank();
	}

	public AiAnalysisResult analyze(Lead lead) {
		if (!apiKeyConfigured) {
			log.warn("OPENAI_API_KEY not set; returning heuristic analysis");
			return heuristic(lead);
		}

		String system = """
				You are a sales lead qualification assistant.
				Analyze the lead and respond with ONLY valid JSON (no markdown, no code fences) in this exact shape:
				{"category":"HOT|WARM|COLD","summary":"one or two sentences","nextAction":"one concrete next step"}
				Rules:
				- HOT: clear buying intent, budget/timeline signals, decision-maker language, urgent need.
				- WARM: interested, exploring options, some fit but not urgent.
				- COLD: vague, low engagement, poor fit, or spam-like.
				Keep summary under 200 characters and nextAction under 120 characters.
				""";

		String user = """
				Name: %s
				Email: %s
				Phone: %s
				Company: %s
				Message: %s
				""".formatted(
				nullToEmpty(lead.getName()),
				nullToEmpty(lead.getEmail()),
				nullToEmpty(lead.getPhone()),
				nullToEmpty(lead.getCompany()),
				nullToEmpty(lead.getMessage())
		);

		try {
			String content = chatClient.prompt()
					.system(system)
					.user(user)
					.call()
					.content();

			return parse(content);
		} catch (Exception e) {
			log.error("AI analysis failed, falling back to heuristic: {}", e.getMessage());
			return heuristic(lead);
		}
	}

	private AiAnalysisResult parse(String content) {
		try {
			String json = content == null ? "" : content.trim();
			if (json.startsWith("```")) {
				int start = json.indexOf('{');
				int end = json.lastIndexOf('}');
				if (start >= 0 && end > start) {
					json = json.substring(start, end + 1);
				}
			}
			JsonNode node = objectMapper.readTree(json);
			String category = normalizeCategory(node.path("category").asText("WARM"));
			String summary = node.path("summary").asText("Lead requires manual review.");
			String nextAction = node.path("nextAction").asText("Follow up within 48 hours.");
			return AiAnalysisResult.builder()
					.category(category)
					.summary(truncate(summary, 1000))
					.nextAction(truncate(nextAction, 500))
					.build();
		} catch (Exception e) {
			log.warn("Failed to parse AI JSON: {}", e.getMessage());
			return AiAnalysisResult.builder()
					.category("WARM")
					.summary("AI response could not be parsed; treat as warm lead.")
					.nextAction("Review lead manually and contact if appropriate.")
					.build();
		}
	}

	private AiAnalysisResult heuristic(Lead lead) {
		String msg = (lead.getMessage() == null ? "" : lead.getMessage()).toLowerCase();
		String category = "WARM";
		if (msg.contains("urgent") || msg.contains("budget") || msg.contains("demo")
				|| msg.contains("buy") || msg.contains("purchase") || msg.contains("asap")) {
			category = "HOT";
		} else if (msg.isBlank() || msg.length() < 20 || msg.contains("newsletter") || msg.contains("unsubscribe")) {
			category = "COLD";
		}
		return AiAnalysisResult.builder()
				.category(category)
				.summary("Heuristic classification based on message content (AI key not configured or unavailable).")
				.nextAction(category.equals("HOT")
						? "Call within 24 hours and offer a product demo."
						: category.equals("COLD")
						? "Add to nurture sequence; no immediate outreach."
						: "Send a personalized email within 48 hours.")
				.build();
	}

	private static String normalizeCategory(String raw) {
		if (raw == null) {
			return "WARM";
		}
		String c = raw.trim().toUpperCase();
		if (c.contains("HOT")) {
			return "HOT";
		}
		if (c.contains("COLD")) {
			return "COLD";
		}
		return "WARM";
	}

	private static String nullToEmpty(String s) {
		return s == null ? "" : s;
	}

	private static String truncate(String s, int max) {
		if (s == null) {
			return "";
		}
		return s.length() <= max ? s : s.substring(0, max);
	}
}
