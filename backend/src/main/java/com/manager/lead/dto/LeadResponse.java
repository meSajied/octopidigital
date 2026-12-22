package com.manager.lead.dto;

import com.manager.lead.entity.Lead;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class LeadResponse {

	private Long id;
	private String name;
	private String email;
	private String phone;
	private String company;
	private String message;
	private Lead.Status status;
	private String aiCategory;
	private String aiSummary;
	private String aiNextAction;
	private Instant createdAt;
	private Instant updatedAt;

	public static LeadResponse from(Lead lead) {
		return LeadResponse.builder()
				.id(lead.getId())
				.name(lead.getName())
				.email(lead.getEmail())
				.phone(lead.getPhone())
				.company(lead.getCompany())
				.message(lead.getMessage())
				.status(lead.getStatus())
				.aiCategory(lead.getAiCategory())
				.aiSummary(lead.getAiSummary())
				.aiNextAction(lead.getAiNextAction())
				.createdAt(lead.getCreatedAt())
				.updatedAt(lead.getUpdatedAt())
				.build();
	}
}
