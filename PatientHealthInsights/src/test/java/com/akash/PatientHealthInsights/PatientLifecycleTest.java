package com.akash.PatientHealthInsights;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.akash.patienthealthinsights.PatientHealthInsightsApplication;
import com.akash.patienthealthinsights.model.Patient;
import com.akash.patienthealthinsights.service.PatientNotFoundException;
import com.akash.patienthealthinsights.service.PatientService;

@SpringBootTest(classes = PatientHealthInsightsApplication.class)
class PatientLifecycleTest {

	@Autowired
	private PatientService service;

	@Test
	@Transactional
	void patientListOrdersByNameThenId() {
		Integer last = register("Zoe");
		Integer first = register("Alex");
		Integer second = register("Alex");

		var ids = service.getAllPatients().stream().map(Patient::getId).toList();
		assertEquals(List.of(first, second, last), ids);
	}

	private Integer register(String name) {
		Patient patient = new Patient();
		patient.setName(name);
		patient.setAge(25);
		patient.setDisease("Example condition");
		return service.addPatient(patient).getId();
	}

	@Test
	void updatesAndDeletesAreVisibleAcrossServiceCalls() {
		Patient patient = new Patient();
		patient.setName("Example");
		patient.setAge(25);
		patient.setDisease("Example condition");
		Integer id = service.addPatient(patient).getId();

		try {
			var original = service.getPatientById(id);
			patient.setAge(26);
			service.updatePatient(id, patient);
			var updated = service.getPatientById(id);
			assertEquals(26, updated.getAge());
			assertEquals(original.getRegistrationDate(), updated.getRegistrationDate());
		} finally {
			service.deletePatient(id);
		}
		assertThrows(PatientNotFoundException.class, () -> service.getPatientById(id));
	}
}
