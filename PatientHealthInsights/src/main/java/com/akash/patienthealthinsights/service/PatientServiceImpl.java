package com.akash.patienthealthinsights.service;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.akash.patienthealthinsights.model.Patient;
import com.akash.patienthealthinsights.repository.PatientRepository;

@Service
public class PatientServiceImpl implements PatientService {

	private final PatientRepository patientRepository;

	public PatientServiceImpl(PatientRepository patientRepository) {
		this.patientRepository = patientRepository;
	}

	@Override
	public Patient addPatient(Patient patient) {
		patient.setId(null);
		return patientRepository.save(patient);
	}

	@Override
	public List<Patient> getAllPatients() {
		return patientRepository.findAll(Sort.by("name", "id"));
	}

	@Override
	public Patient getPatientById(Integer id) {
		return patientRepository.findById(id).orElseThrow(() -> new PatientNotFoundException(id));
	}

	@Override
	@Transactional
	public Patient updatePatient(Integer id, Patient patient) {

		Patient existing = getPatientById(id);

		existing.setName(patient.getName());
		existing.setAge(patient.getAge());
		existing.setDisease(patient.getDisease());

		return patientRepository.save(existing);
	}

	@Override
	@Transactional
	public void deletePatient(Integer id) {

		Patient existing = getPatientById(id);

		patientRepository.delete(existing);
	}
}
