package com.akash.patienthealthinsights.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.akash.patienthealthinsights.model.FollowUp;
import com.akash.patienthealthinsights.model.FollowUpStatus;

public record FollowUpResponse(Integer id, Integer patientId, LocalDate scheduledDate, String purpose,
		String notes, FollowUpStatus status, LocalDateTime completedAt) {

	public static FollowUpResponse from(FollowUp followUp) {
		return new FollowUpResponse(followUp.getId(), followUp.getPatient().getId(), followUp.getScheduledDate(),
				followUp.getPurpose(), followUp.getNotes(), followUp.getStatus(), followUp.getCompletedAt());
	}
}
