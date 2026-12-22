package com.manager.lead.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "leads")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Lead {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotBlank(message = "Name is required")
	@Size(max = 120)
	@Column(nullable = false, length = 120)
	private String name;

	@NotBlank(message = "Email is required")
	@Email(message = "Email must be valid")
	@Size(max = 180)
	@Column(nullable = false, length = 180)
	private String email;

	@Size(max = 40)
	@Column(length = 40)
	private String phone;

	@Size(max = 180)
	@Column(length = 180)
	private String company;

	@Size(max = 4000)
	@Column(length = 4000)
	private String message;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	@Builder.Default
	private Status status = Status.NEW;

	/** AI category: HOT, WARM, or COLD */
	@Size(max = 10)
	@Column(length = 10)
	private String aiCategory;

	@Size(max = 1000)
	@Column(length = 1000)
	private String aiSummary;

	@Size(max = 500)
	@Column(length = 500)
	private String aiNextAction;

	@Column(nullable = false, updatable = false)
	private Instant createdAt;

	private Instant updatedAt;

	@PrePersist
	void onCreate() {
		createdAt = Instant.now();
		updatedAt = createdAt;
		if (status == null) {
			status = Status.NEW;
		}
	}

	@PreUpdate
	void onUpdate() {
		updatedAt = Instant.now();
	}

	/**
	 * Lead lifecycle status. Kept as a static nested enum on the entity
	 * so it lives with the domain model it belongs to.
	 */
	public enum Status {
		NEW,
		CONTACTED,
		QUALIFIED,
		CLOSED
	}
}
