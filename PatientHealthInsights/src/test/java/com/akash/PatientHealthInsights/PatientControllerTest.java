package com.akash.PatientHealthInsights;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.akash.patienthealthinsights.controller.PatientController;
import com.akash.patienthealthinsights.repository.PatientRepository;
import com.akash.patienthealthinsights.service.PatientServiceImpl;

class PatientControllerTest {

	private final PatientRepository repository = mock(PatientRepository.class);
	private final MockMvc mvc = MockMvcBuilders
			.standaloneSetup(new PatientController(new PatientServiceImpl(repository))).build();

	@Test
	void invalidRequestsAreRejectedBeforeRepositoryAccess() throws Exception {
		String invalid = """
				{"name":" ","age":0,"disease":""}
				""";
		mvc.perform(post("/api/patients").contentType(MediaType.APPLICATION_JSON).content(invalid))
				.andExpect(status().isBadRequest());
		mvc.perform(put("/api/patients/42").contentType(MediaType.APPLICATION_JSON).content(invalid))
				.andExpect(status().isBadRequest());
		verifyNoInteractions(repository);
	}

	@Test
	void missingPatientReturnsNotFoundForReadUpdateAndDelete() throws Exception {
		String path = "/api/patients/42";
		mvc.perform(get(path)).andExpect(status().isNotFound());
		mvc.perform(put(path).contentType(MediaType.APPLICATION_JSON).content("""
				{"name":"Example","age":32,"disease":"Example condition"}
				""")).andExpect(status().isNotFound());
		mvc.perform(delete(path)).andExpect(status().isNotFound());
	}
}
