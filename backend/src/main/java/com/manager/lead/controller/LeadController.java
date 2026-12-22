package com.manager.lead.controller;

import com.manager.lead.dto.LeadRequest;
import com.manager.lead.dto.LeadResponse;
import com.manager.lead.entity.Lead;
import com.manager.lead.service.LeadService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/leads")
public class LeadController {

	private final LeadService leadService;

	public LeadController(LeadService leadService) {
		this.leadService = leadService;
	}

	@GetMapping
	public List<LeadResponse> list(@RequestParam(required = false) Lead.Status status) {
		if (status != null) {
			return leadService.findByStatus(status);
		}
		return leadService.findAll();
	}

	@GetMapping("/{id}")
	public LeadResponse get(@PathVariable Long id) {
		return leadService.findById(id);
	}

	@PostMapping
	public ResponseEntity<LeadResponse> create(@Valid @RequestBody LeadRequest request) {
		LeadResponse created = leadService.create(request);
		return ResponseEntity.status(HttpStatus.CREATED).body(created);
	}

	@PutMapping("/{id}")
	public LeadResponse update(@PathVariable Long id, @Valid @RequestBody LeadRequest request) {
		return leadService.update(id, request);
	}

	@PatchMapping("/{id}/status")
	public LeadResponse updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
		String raw = body.get("status");
		if (raw == null || raw.isBlank()) {
			throw new com.manager.lead.exception.BadRequestException("Field 'status' is required");
		}
		Lead.Status status;
		try {
			status = Lead.Status.valueOf(raw.trim().toUpperCase());
		} catch (IllegalArgumentException e) {
			throw new com.manager.lead.exception.BadRequestException(
					"Invalid status. Allowed: NEW, CONTACTED, QUALIFIED, CLOSED");
		}
		return leadService.updateStatus(id, status);
	}

	@PostMapping("/{id}/reanalyze")
	public LeadResponse reanalyze(@PathVariable Long id) {
		return leadService.reanalyze(id);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long id) {
		leadService.delete(id);
	}
}
