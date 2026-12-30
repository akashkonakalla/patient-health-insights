package com.akash.PatientHealthInsights;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.akash.patienthealthinsights.model.Patient;

import tools.jackson.databind.json.JsonMapper;

class PatientJsonTest {

	@Test
	void patientInputTrimsOnlySurroundingWhitespace() {
		var mapper = JsonMapper.builder().build();
		var patient = mapper.readValue("""
				{"name":"  Alex  Lee  ","disease":"  Example condition "}
				""", Patient.class);
		assertEquals("Alex  Lee", patient.getName());
		assertEquals("Example condition", patient.getDisease());

		var missing = mapper.readValue("{\"name\":null,\"disease\":null}", Patient.class);
		assertNull(missing.getName());
		assertNull(missing.getDisease());
	}

	@Test
	void serverManagedFieldsAreOutputOnly() {
		var mapper = JsonMapper.builder().build();
		var patient = mapper.readValue("""
				{"id":42,"name":"Example","registrationDate":"2020-01-01T00:00:00"}
				""", Patient.class);
		assertNull(patient.getId());
		assertNull(patient.getRegistrationDate());
		assertEquals("Example", patient.getName());

		patient.setId(7);
		patient.setRegistrationDate();
		var json = mapper.readTree(mapper.writeValueAsString(patient));
		assertEquals(7, json.get("id").asInt());
		assertTrue(json.get("registrationDate").isString());
	}
}
