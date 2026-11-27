package com.akash.PatientHealthInsights;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.akash.patienthealthinsights.model.Patient;
import com.akash.patienthealthinsights.repository.PatientRepository;
import com.akash.patienthealthinsights.service.PatientServiceImpl;

class PatientServiceTest {

	private final PatientRepository repository = mock(PatientRepository.class);
	private final PatientServiceImpl service = new PatientServiceImpl(repository);

	@Test
	void createDiscardsClientSuppliedId() {
		Patient patient = new Patient();
		patient.setId(99);
		service.addPatient(patient);

		verify(repository).save(patient);
		assertNull(patient.getId());
	}

	@Test
	void updateKeepsStoredIdentityAndRegistrationDate() {
		Patient stored = new Patient();
		stored.setId(7);
		stored.setRegistrationDate();
		var registered = stored.getRegistrationDate();
		when(repository.findById(7)).thenReturn(Optional.of(stored));

		Patient changes = new Patient();
		changes.setId(99);
		changes.setName("Example");
		changes.setAge(32);
		changes.setDisease("Example condition");
		service.updatePatient(7, changes);

		verify(repository).save(stored);
		assertEquals(7, stored.getId());
		assertEquals(registered, stored.getRegistrationDate());
		assertEquals("Example", stored.getName());
		assertEquals(32, stored.getAge());
		assertEquals("Example condition", stored.getDisease());
	}
}
