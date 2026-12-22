package com.manager.lead.dto;

import com.manager.lead.entity.Lead;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class LeadRequest {

	@NotBlank(message = "Name is required")
	@Size(max = 120, message = "Name must be at most 120 characters")
	private String name;

	@NotBlank(message = "Email is required")
	@Email(message = "Email must be valid")
	@Size(max = 180)
	private String email;

	@Size(max = 40)
	private String phone;

	@Size(max = 180)
	private String company;

	@Size(max = 4000)
	private String message;

	/** Optional on create; defaults to NEW. Allowed: NEW, CONTACTED, QUALIFIED, CLOSED */
	private Lead.Status status;
}
