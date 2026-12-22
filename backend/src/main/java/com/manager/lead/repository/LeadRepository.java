package com.manager.lead.repository;

import com.manager.lead.entity.Lead;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LeadRepository extends JpaRepository<Lead, Long> {

	List<Lead> findByStatus(Lead.Status status);

	List<Lead> findByAiCategoryIgnoreCase(String aiCategory);

	boolean existsByEmailIgnoreCase(String email);
}
