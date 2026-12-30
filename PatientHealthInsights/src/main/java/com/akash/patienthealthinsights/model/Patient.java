package com.akash.patienthealthinsights.model;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "patients")
@Getter
@Setter
public class Patient {

	@Id
	@JsonProperty(access = JsonProperty.Access.READ_ONLY)
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@NotBlank(message = "Patient name is required")
	@Size(max = 255, message = "Patient name cannot exceed 255 characters")
	@Column(nullable = false)
	private String name;

	@NotNull(message = "Age is required")
	@Column(nullable = false)
	@Min(value = 1, message = "Age must be at least 1")
	@Max(value = 150, message = "Age cannot exceed 150")
	private Integer age;

	@NotBlank(message = "Disease or condition is required")
	@Size(max = 255, message = "Disease or condition cannot exceed 255 characters")
	@Column(nullable = false)
	private String disease;

	@Setter(lombok.AccessLevel.NONE)
	@JsonProperty(access = JsonProperty.Access.READ_ONLY)
	@Column(nullable = false, updatable = false)
	private LocalDateTime registrationDate;

	public void setName(String name) {
		this.name = name == null ? null : name.strip();
	}

	public void setDisease(String disease) {
		this.disease = disease == null ? null : disease.strip();
	}

	@PrePersist
	public void setRegistrationDate() {
		if (registrationDate == null) {
			registrationDate = LocalDateTime.now();
		}
	}

}
