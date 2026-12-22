package com.manager.lead.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Structured AI output: category (Hot/Warm/Cold), short summary, recommended next action.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiAnalysisResult {

	/** HOT, WARM, or COLD */
	private String category;

	private String summary;

	private String nextAction;
}
