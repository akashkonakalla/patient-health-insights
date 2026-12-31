package com.akash.PatientHealthInsights;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.akash.patienthealthinsights.PatientHealthInsightsApplication;
import com.akash.patienthealthinsights.model.FollowUp;
import com.akash.patienthealthinsights.model.FollowUpStatus;
import com.akash.patienthealthinsights.model.Patient;
import com.akash.patienthealthinsights.repository.FollowUpRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@SpringBootTest(classes = PatientHealthInsightsApplication.class)
@Transactional
class FollowUpPersistenceTest {

	@PersistenceContext
	private EntityManager entityManager;

	@Autowired
	private FollowUpRepository repository;

	@Test
	void listsOnlyTheRequestedPatientsFollowUpsInDateAndIdOrder() {
		Patient patient = createPatient();
		LocalDate today = LocalDate.now();
		var later = schedule(patient, today.plusDays(2));
		var first = schedule(patient, today);
		var second = schedule(patient, today);
		schedule(createPatient(), today);

		assertEquals(List.of(first, second, later),
				repository.findByPatientIdOrderByScheduledDateAscIdAsc(patient.getId()));
	}

	private FollowUp schedule(Patient patient, LocalDate date) {
		var followUp = new FollowUp();
		followUp.setPatient(patient);
		followUp.setScheduledDate(date);
		followUp.setPurpose("Review");
		return repository.save(followUp);
	}

	private Patient createPatient() {
		Patient patient = new Patient();
		patient.setName("Example");
		patient.setAge(32);
		patient.setDisease("Example condition");
		entityManager.persist(patient);
		return patient;
	}

	@ParameterizedTest
	@NullSource
	@EnumSource(FollowUpStatus.class)
	void persistenceDefaultsOnlyMissingStatuses(FollowUpStatus status) {
		Patient patient = createPatient();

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
