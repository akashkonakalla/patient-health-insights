package com.akash.PatientHealthInsights;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.akash.patienthealthinsights.dto.CreateFollowUpRequest;
import com.akash.patienthealthinsights.model.Patient;

import jakarta.validation.Validation;

class PatientValidationTest {

	@Test
	void patientAgeIsRequiredAndMustBeWithinInclusiveBounds() {
		try (var factory = Validation.buildDefaultValidatorFactory()) {
			var validator = factory.getValidator();
			assertEquals(1, validator.validateValue(Patient.class, "age", null).size());
			assertEquals(1, validator.validateValue(Patient.class, "age", 0).size());
			assertEquals(0, validator.validateValue(Patient.class, "age", 1).size());
			assertEquals(0, validator.validateValue(Patient.class, "age", 150).size());
			assertEquals(1, validator.validateValue(Patient.class, "age", 151).size());
		}
	}

	@Test
	void followUpRequiresPositivePatientId() {
		try (var factory = Validation.buildDefaultValidatorFactory()) {
			var validator = factory.getValidator();
			assertEquals(1, validator.validateValue(CreateFollowUpRequest.class, "patientId", -1).size());
			assertEquals(1, validator.validateValue(CreateFollowUpRequest.class, "patientId", 0).size());
			assertEquals(0, validator.validateValue(CreateFollowUpRequest.class, "patientId", 1).size());
		}
	}

	@Test
	void patientTextFieldsRespectColumnLength() {
		try (var factory = Validation.buildDefaultValidatorFactory()) {
			var validator = factory.getValidator();
			for (String field : new String[] { "name", "disease" }) {
				assertEquals(0, validator.validateValue(Patient.class, field, "a".repeat(255)).size(), field);
				assertEquals(1, validator.validateValue(Patient.class, field, "a".repeat(256)).size(), field);
			}
		}
	}
}
