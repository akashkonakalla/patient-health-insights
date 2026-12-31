package com.akash.PatientHealthInsights;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.akash.patienthealthinsights.controller.PatientController;
import com.akash.patienthealthinsights.controller.PatientErrorHandler;
import com.akash.patienthealthinsights.model.Patient;
import com.akash.patienthealthinsights.repository.PatientRepository;
import com.akash.patienthealthinsights.service.PatientServiceImpl;

class PatientControllerTest {

	private final PatientRepository repository = mock(PatientRepository.class);
	private final MockMvc mvc = MockMvcBuilders
			.standaloneSetup(new PatientController(new PatientServiceImpl(repository)))
			.setControllerAdvice(new PatientErrorHandler()).build();

	@Test
	void creationLinksToTheSavedPatientWithoutQueryParameters() throws Exception {
		when(repository.save(any(Patient.class))).thenAnswer(call -> {
			Patient saved = call.getArgument(0);
			saved.setId(17);
			return saved;
		});
		mvc.perform(post("/api/patients?source=test")
				.header("Origin", "http://localhost:5173")
				.contentType(MediaType.APPLICATION_JSON).content("""
				{"name":"Example","age":32,"disease":"Example condition"}
				"""))
				.andExpect(status().isCreated())
				.andExpect(header().string("Access-Control-Expose-Headers", "Location"))
				.andExpect(header().string("Location", "http://localhost/api/patients/17"))
				.andExpect(jsonPath("$.id").value(17));
	}

	@Test
	void unsupportedContentTypeExplainsHowToSendPatientData() throws Exception {
		mvc.perform(post("/api/patients").contentType(MediaType.TEXT_PLAIN).content("example"))
				.andExpect(status().isUnsupportedMediaType())
				.andExpect(jsonPath("$.status").value(415))
				.andExpect(jsonPath("$.detail").value("Send the patient request body as application/json."));
		verifyNoInteractions(repository);
	}

	@Test
	void unreadablePatientBodyReturnsAGenericMessage() throws Exception {
		mvc.perform(post("/api/patients").contentType(MediaType.APPLICATION_JSON)
				.content("{\"age\":\"invalid-value\"}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.detail").value("Could not read the patient request body."))
				.andExpect(jsonPath("$.status").value(400));
		verifyNoInteractions(repository);
	}

	@Test
	void invalidRequestsAreRejectedBeforeRepositoryAccess() throws Exception {
		String invalid = """
				{"name":" ","age":0,"disease":""}
				""";
		mvc.perform(post("/api/patients").contentType(MediaType.APPLICATION_JSON).content(invalid))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.name").value("Patient name is required"))
				.andExpect(jsonPath("$.errors.age").value("Age must be at least 1"))
				.andExpect(jsonPath("$.errors.disease").value("Disease or condition is required"))
				.andExpect(jsonPath("$.errors.length()").value(3));
		mvc.perform(put("/api/patients/42").contentType(MediaType.APPLICATION_JSON).content(invalid))
				.andExpect(status().isBadRequest());
		verifyNoInteractions(repository);
	}

	@Test
	void nonNumericPatientIdReturnsBadRequestBeforeLookup() throws Exception {
		mvc.perform(get("/api/patients/abc"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400))
				.andExpect(jsonPath("$.detail").value("Patient ID must be an integer."));
		verifyNoInteractions(repository);
	}

	@Test
	void deletingPatientWithLinkedRecordsReturnsConflict() throws Exception {
		var patient = new Patient();
		when(repository.findById(42)).thenReturn(Optional.of(patient));
		doThrow(new DataIntegrityViolationException("foreign key")).when(repository).delete(patient);
		mvc.perform(delete("/api/patients/42"))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.status").value(409));
	}

	@Test
	void missingPatientReturnsNotFoundForReadUpdateAndDelete() throws Exception {
		String path = "/api/patients/42";
		mvc.perform(get(path))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404))
				.andExpect(jsonPath("$.detail").value("Patient not found."));
		mvc.perform(put(path).contentType(MediaType.APPLICATION_JSON).content("""
				{"name":"Example","age":32,"disease":"Example condition"}
				""")).andExpect(status().isNotFound());
		mvc.perform(delete(path)).andExpect(status().isNotFound());
	}
}
