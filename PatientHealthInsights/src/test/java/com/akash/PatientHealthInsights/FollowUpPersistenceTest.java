package com.akash.PatientHealthInsights;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.time.LocalDate;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.akash.patienthealthinsights.PatientHealthInsightsApplication;
import com.akash.patienthealthinsights.model.FollowUp;
import com.akash.patienthealthinsights.model.FollowUpStatus;
import com.akash.patienthealthinsights.model.Patient;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@SpringBootTest(classes = PatientHealthInsightsApplication.class)
@Transactional
class FollowUpPersistenceTest {

	@PersistenceContext
	private EntityManager entityManager;

	@ParameterizedTest
	@NullSource
	@EnumSource(FollowUpStatus.class)
	void persistenceDefaultsOnlyMissingStatuses(FollowUpStatus status) {
		Patient patient = new Patient();
		patient.setName("Example");
		patient.setAge(32);
		patient.setDisease("Example condition");
		entityManager.persist(patient);

		FollowUp followUp = new FollowUp();
		followUp.setPatient(patient);
		followUp.setScheduledDate(LocalDate.now().plusDays(1));
		followUp.setPurpose("Review");
		followUp.setStatus(status);
		entityManager.persist(followUp);
		entityManager.flush();
		entityManager.clear();

		FollowUp saved = entityManager.find(FollowUp.class, followUp.getId());
		assertEquals(status == null ? FollowUpStatus.PENDING : status, saved.getStatus());
		assertEquals(patient.getId(), saved.getPatient().getId());
		assertNotNull(saved.getPatient().getRegistrationDate());
	}
}
