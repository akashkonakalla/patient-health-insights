package com.akash.patienthealthinsights.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.akash.patienthealthinsights.dto.CreateFollowUpRequest;
import com.akash.patienthealthinsights.dto.FollowUpResponse;
import com.akash.patienthealthinsights.model.FollowUp;
import com.akash.patienthealthinsights.repository.FollowUpRepository;

@Service
public class FollowUpService {

	private final FollowUpRepository repository;
	private final PatientService patients;

	public FollowUpService(FollowUpRepository repository, PatientService patients) {
		this.repository = repository;
		this.patients = patients;
	}

	@Transactional
	public FollowUpResponse schedule(CreateFollowUpRequest request) {
		var followUp = new FollowUp();
		followUp.setPatient(patients.getPatientById(request.getPatientId()));
		followUp.setScheduledDate(request.getScheduledDate());
		followUp.setPurpose(request.getPurpose());
		followUp.setNotes(request.getNotes());
		return FollowUpResponse.from(repository.save(followUp));
	}

	@Transactional(readOnly = true)
	public List<FollowUpResponse> listForPatient(Integer patientId) {
		patients.getPatientById(patientId);
		return repository.findByPatientIdOrderByScheduledDateAscIdAsc(patientId).stream()
				.map(FollowUpResponse::from).toList();
	}
}
