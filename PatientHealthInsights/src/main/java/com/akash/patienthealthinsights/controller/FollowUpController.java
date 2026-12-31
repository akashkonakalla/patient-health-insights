package com.akash.patienthealthinsights.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.akash.patienthealthinsights.dto.CreateFollowUpRequest;
import com.akash.patienthealthinsights.dto.FollowUpResponse;
import com.akash.patienthealthinsights.service.FollowUpService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:5173")
public class FollowUpController {

	private final FollowUpService followUps;

	public FollowUpController(FollowUpService followUps) {
		this.followUps = followUps;
	}

	@PostMapping("/follow-ups")
	@ResponseStatus(HttpStatus.CREATED)
	public FollowUpResponse schedule(@Valid @RequestBody CreateFollowUpRequest request) {
		return followUps.schedule(request);
	}

	@GetMapping("/patients/{id}/follow-ups")
	public List<FollowUpResponse> listForPatient(@PathVariable Integer id) {
		return followUps.listForPatient(id);
	}
}
