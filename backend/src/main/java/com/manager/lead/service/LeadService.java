package com.manager.lead.service;

import com.manager.lead.dto.AiAnalysisResult;
import com.manager.lead.dto.LeadRequest;
import com.manager.lead.dto.LeadResponse;
import com.manager.lead.entity.Lead;
import com.manager.lead.exception.BadRequestException;
import com.manager.lead.exception.ResourceNotFoundException;
import com.manager.lead.repository.LeadRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.List;

@Service
public class LeadService {

	private final LeadRepository leadRepository;
	private final AiLeadAnalysisService aiLeadAnalysisService;
	private final ResendEmailService resendEmailService;

	public LeadService(LeadRepository leadRepository,
			AiLeadAnalysisService aiLeadAnalysisService,
			ResendEmailService resendEmailService) {
		this.leadRepository = leadRepository;
		this.aiLeadAnalysisService = aiLeadAnalysisService;
		this.resendEmailService = resendEmailService;
	}

	@Transactional(readOnly = true)
	public List<LeadResponse> findAll() {
		return leadRepository.findAll().stream().map(LeadResponse::from).toList();
	}

	@Transactional(readOnly = true)
	public LeadResponse findById(Long id) {
		return LeadResponse.from(getLeadOrThrow(id));
	}

	@Transactional(readOnly = true)
	public List<LeadResponse> findByStatus(Lead.Status status) {
		return leadRepository.findByStatus(status).stream().map(LeadResponse::from).toList();
	}

	@Transactional
	public LeadResponse create(LeadRequest request) {
		Lead lead = Lead.builder()
				.name(request.getName().trim())
				.email(request.getEmail().trim().toLowerCase())
				.phone(trimToNull(request.getPhone()))
				.company(trimToNull(request.getCompany()))
				.message(trimToNull(request.getMessage()))
				.status(request.getStatus() != null ? request.getStatus() : Lead.Status.NEW)
				.build();

		applyAiAnalysis(lead);
		Lead saved = leadRepository.save(lead);

		// Best-effort side effects; failures are logged inside the email service
		TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
			@Override
			public void afterCommit() {
				resendEmailService.sendNewLeadNotification(saved);
				resendEmailService.sendLeadAcknowledgement(saved);
			}
		});

		return LeadResponse.from(saved);
	}

	@Transactional
	public LeadResponse update(Long id, LeadRequest request) {
		Lead lead = getLeadOrThrow(id);

		lead.setName(request.getName().trim());
		lead.setEmail(request.getEmail().trim().toLowerCase());
		lead.setPhone(trimToNull(request.getPhone()));
		lead.setCompany(trimToNull(request.getCompany()));
		lead.setMessage(trimToNull(request.getMessage()));
		if (request.getStatus() != null) {
			lead.setStatus(request.getStatus());
		}

		applyAiAnalysis(lead);
		return LeadResponse.from(leadRepository.save(lead));
	}

	@Transactional
	public LeadResponse updateStatus(Long id, Lead.Status status) {
		if (status == null) {
			throw new BadRequestException("Status is required");
		}
		Lead lead = getLeadOrThrow(id);
		lead.setStatus(status);
		return LeadResponse.from(leadRepository.save(lead));
	}

	@Transactional
	public void delete(Long id) {
		if (!leadRepository.existsById(id)) {
			throw new ResourceNotFoundException("Lead not found with id: " + id);
		}
		leadRepository.deleteById(id);
	}

	@Transactional
	public LeadResponse reanalyze(Long id) {
		Lead lead = getLeadOrThrow(id);
		applyAiAnalysis(lead);
		return LeadResponse.from(leadRepository.save(lead));
	}

	private void applyAiAnalysis(Lead lead) {
		AiAnalysisResult result = aiLeadAnalysisService.analyze(lead);
		lead.setAiCategory(result.getCategory());
		lead.setAiSummary(result.getSummary());
		lead.setAiNextAction(result.getNextAction());
	}

	private Lead getLeadOrThrow(Long id) {
		return leadRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Lead not found with id: " + id));
	}

	private static String trimToNull(String s) {
		if (s == null) {
			return null;
		}
		String t = s.trim();
		return t.isEmpty() ? null : t;
	}
}
