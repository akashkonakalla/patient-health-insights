package com.akash.PatientHealthInsights;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import com.akash.patienthealthinsights.dto.CreateFollowUpRequest;
import com.akash.patienthealthinsights.model.FollowUp;

import jakarta.validation.Validation;

class FollowUpValidationTest {

	@Test
	void purposeHasSameLimitsOnRequestsAndEntities() {
		try (var factory = Validation.buildDefaultValidatorFactory()) {
			var validator = factory.getValidator();
			for (Class<?> type : new Class<?>[] { CreateFollowUpRequest.class, FollowUp.class }) {
				assertEquals(1, validator.validateValue(type, "purpose", " ").size());
				assertEquals(0, validator.validateValue(type, "purpose", "a".repeat(255)).size());
				assertEquals(1, validator.validateValue(type, "purpose", "a".repeat(256)).size());
			}
		}
	}

	@Test
	void schedulingRequiresTodayOrLater() {
		try (var factory = Validation.buildDefaultValidatorFactory()) {
			var validator = factory.getValidator();
			var type = CreateFollowUpRequest.class;
			var today = LocalDate.now(factory.getClockProvider().getClock());
			assertEquals(1, validator.validateValue(type, "scheduledDate", null).size());
			assertEquals(1, validator.validateValue(type, "scheduledDate", today.minusDays(1)).size());
			assertEquals(0, validator.validateValue(type, "scheduledDate", today).size());
			assertEquals(0, validator.validateValue(type, "scheduledDate", today.plusDays(1)).size());
		}
	}
}
