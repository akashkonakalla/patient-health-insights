package com.akash.PatientHealthInsights;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import com.akash.patienthealthinsights.PatientHealthInsightsApplication;
import com.akash.patienthealthinsights.model.Patient;
import com.akash.patienthealthinsights.service.PatientService;

@SpringBootTest(classes = PatientHealthInsightsApplication.class)
@Transactional
class FollowUpControllerTest {

	private MockMvc mvc;

	@BeforeEach
	void setUp(@Autowired WebApplicationContext context) {
		mvc = MockMvcBuilders.webAppContextSetup(context).build();
	}

	@Test
	void schedulesAndListsFollowUpsWithoutEmbeddingPatientRecords(@Autowired PatientService patients) throws Exception {
		var patient = new Patient();
		patient.setName("Example");
		patient.setAge(32);
		patient.setDisease("Example condition");
		var id = patients.addPatient(patient).getId();
		String body = """
				{"patientId":%d,"scheduledDate":"%s","purpose":" Review "}
				""".formatted(id, LocalDate.now().plusDays(1));
		mvc.perform(post("/api/follow-ups").contentType(MediaType.APPLICATION_JSON).content(body))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.patientId").value(id))
				.andExpect(jsonPath("$.status").value("PENDING"))
				.andExpect(jsonPath("$.patient").doesNotExist());
		mvc.perform(get("/api/patients/{id}/follow-ups", id))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].purpose").value("Review"));
	}

	@Test
	void invalidFollowUpReturnsFieldErrors() throws Exception {
		mvc.perform(post("/api/follow-ups").contentType(MediaType.APPLICATION_JSON).content("{}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.patientId").exists())
				.andExpect(jsonPath("$.errors.scheduledDate").exists())
				.andExpect(jsonPath("$.errors.purpose").exists());
	}

	@Test
	void missingPatientCannotReceiveAFollowUp() throws Exception {
		String body = """
				{"patientId":2147483647,"scheduledDate":"%s","purpose":"Review"}
				""".formatted(LocalDate.now().plusDays(1));
		mvc.perform(post("/api/follow-ups").contentType(MediaType.APPLICATION_JSON).content(body))
				.andExpect(status().isNotFound());
	}
}
