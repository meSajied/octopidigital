package com.manager.lead.controller;

import com.manager.lead.dto.LeadRequest;
import com.manager.lead.dto.LeadResponse;
import com.manager.lead.service.LeadService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Unauthenticated intake endpoint so external forms can post leads
 * without requiring login. Protected admin APIs remain under /api/leads.
 */
@RestController
@RequestMapping("/api/public")
public class PublicLeadController {

	private final LeadService leadService;

	public PublicLeadController(LeadService leadService) {
		this.leadService = leadService;
	}

	@PostMapping("/leads")
	public ResponseEntity<LeadResponse> submit(@Valid @RequestBody LeadRequest request) {
		// Public intake always starts as NEW regardless of client-supplied status
		request.setStatus(null);
		LeadResponse created = leadService.create(request);
		return ResponseEntity.status(HttpStatus.CREATED).body(created);
	}
}
