package com.akash.PatientHealthInsights;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.akash.patienthealthinsights.PatientHealthInsightsApplication;
import com.akash.patienthealthinsights.dto.CreateFollowUpRequest;
import com.akash.patienthealthinsights.model.FollowUpStatus;
import com.akash.patienthealthinsights.model.Patient;
import com.akash.patienthealthinsights.service.FollowUpService;
import com.akash.patienthealthinsights.service.PatientNotFoundException;
import com.akash.patienthealthinsights.service.PatientService;

@SpringBootTest(classes = PatientHealthInsightsApplication.class)
@Transactional
class FollowUpServiceTest {

	@Autowired
	private FollowUpService followUps;

	@Autowired
	private PatientService patients;

	@Test
	void schedulesPendingFollowUpForAnExistingPatient() {
		var patient = new Patient();
		patient.setName("Example");
		patient.setAge(32);
		patient.setDisease("Example condition");
		var id = patients.addPatient(patient).getId();
		assertEquals(List.of(), followUps.listForPatient(id));

		var request = new CreateFollowUpRequest();
		request.setPatientId(id);
		request.setScheduledDate(LocalDate.now().plusDays(1));
		request.setPurpose("Review");
		request.setNotes("Bring records");
		var saved = followUps.schedule(request);

		assertEquals(id, saved.patientId());
		assertEquals(FollowUpStatus.PENDING, saved.status());
		assertEquals("Bring records", saved.notes());
		assertEquals(List.of(saved), followUps.listForPatient(id));
	}

	@Test
	void missingPatientIsDistinctFromAnEmptySchedule() {
		assertThrows(PatientNotFoundException.class, () -> followUps.listForPatient(Integer.MAX_VALUE));
	}
}
