package com.manager.lead.service;

import com.manager.lead.entity.Lead;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.List;
import java.util.Map;

/**
 * Sends transactional emails via the Resend HTTP API.
 * Handles missing API key, HTTP errors, and edge cases without failing the main flow.
 */
@Service
public class ResendEmailService {

	private static final Logger log = LoggerFactory.getLogger(ResendEmailService.class);
	private static final String RESEND_URL = "https://api.resend.com/emails";

	private final RestClient restClient;
	private final String apiKey;
	private final String fromEmail;
	private final String notifyTo;

	public ResendEmailService(
			@Value("${resend.api-key:}") String apiKey,
			@Value("${resend.from-email:onboarding@resend.dev}") String fromEmail,
			@Value("${resend.notify-to:}") String notifyTo) {
		this.apiKey = apiKey == null ? "" : apiKey.trim();
		this.fromEmail = fromEmail;
		this.notifyTo = notifyTo == null ? "" : notifyTo.trim();
		this.restClient = RestClient.builder()
				.baseUrl(RESEND_URL)
				.build();
	}

	/**
	 * Notify the internal team that a new lead was created.
	 * No-op when API key or notify-to is missing; never throws to the caller.
	 */
	public void sendNewLeadNotification(Lead lead) {
		if (apiKey.isBlank()) {
			log.warn("RESEND_API_KEY not set; skipping email notification for lead id={}", lead.getId());
			return;
		}
		if (notifyTo.isBlank()) {
			log.warn("RESEND_NOTIFY_TO not set; skipping email notification for lead id={}", lead.getId());
			return;
		}

		String subject = "[Lead] New " + nullSafe(lead.getAiCategory(), "UNKNOWN") + " lead: " + lead.getName();
		String html = """
				<h2>New lead received</h2>
				<ul>
				  <li><strong>Name:</strong> %s</li>
				  <li><strong>Email:</strong> %s</li>
				  <li><strong>Phone:</strong> %s</li>
				  <li><strong>Company:</strong> %s</li>
				  <li><strong>Status:</strong> %s</li>
				  <li><strong>AI Category:</strong> %s</li>
				  <li><strong>AI Summary:</strong> %s</li>
				  <li><strong>Recommended action:</strong> %s</li>
				</ul>
				<p><strong>Message:</strong></p>
				<p>%s</p>
				""".formatted(
				esc(lead.getName()),
				esc(lead.getEmail()),
				esc(lead.getPhone()),
				esc(lead.getCompany()),
				lead.getStatus() != null ? lead.getStatus().name() : "",
				esc(lead.getAiCategory()),
				esc(lead.getAiSummary()),
				esc(lead.getAiNextAction()),
				esc(lead.getMessage())
		);

		send(notifyTo, subject, html);
	}

	/**
	 * Optional confirmation email to the lead (only if Resend is configured).
	 */
	public void sendLeadAcknowledgement(Lead lead) {
		if (apiKey.isBlank() || lead.getEmail() == null || lead.getEmail().isBlank()) {
			return;
		}
		String subject = "We received your inquiry";
		String html = """
				<p>Hi %s,</p>
				<p>Thanks for reaching out. Our team will review your message and get back to you soon.</p>
				<p>— Lead Management</p>
				""".formatted(esc(lead.getName()));
		send(lead.getEmail(), subject, html);
	}

	private void send(String to, String subject, String html) {
		Map<String, Object> body = Map.of(
				"from", fromEmail,
				"to", List.of(to),
				"subject", subject,
				"html", html
		);

		try {
			String response = restClient.post()
					.contentType(MediaType.APPLICATION_JSON)
					.header("Authorization", "Bearer " + apiKey)
					.body(body)
					.retrieve()
					.body(String.class);
			log.info("Resend email accepted for to={}: {}", to, response);
		} catch (RestClientResponseException e) {
			log.error("Resend API error status={} body={}", e.getStatusCode().value(), e.getResponseBodyAsString());
		} catch (Exception e) {
			log.error("Failed to send Resend email to={}: {}", to, e.getMessage());
		}
	}

	private static String nullSafe(String s, String fallback) {
		return s == null || s.isBlank() ? fallback : s;
	}

	private static String esc(String s) {
		if (s == null) {
			return "";
		}
		return s
				.replace("&", "&amp;")
				.replace("<", "&lt;")
				.replace(">", "&gt;")
				.replace("\"", "&quot;");
	}
}
