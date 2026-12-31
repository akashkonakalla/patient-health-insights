package com.akash.patienthealthinsights.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.akash.patienthealthinsights.model.FollowUp;

public interface FollowUpRepository extends JpaRepository<FollowUp, Integer> {

	List<FollowUp> findByPatientIdOrderByScheduledDateAscIdAsc(Integer patientId);
}
