package com.db.assemblyvoting.api.v1.votingsession.controller;

import com.db.assemblyvoting.api.v1.votingsession.dto.OpenVotingSessionRequest;
import com.db.assemblyvoting.api.v1.votingsession.dto.VotingSessionResponse;
import com.db.assemblyvoting.votingsession.application.command.OpenVotingSessionCommand;
import com.db.assemblyvoting.votingsession.service.VotingSessionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/agendas/{agendaId}/sessions")
@RequiredArgsConstructor
public class VotingSessionController {

    private final VotingSessionService votingSessionService;

    @PostMapping
    public ResponseEntity<VotingSessionResponse> openVotingSession(@PathVariable UUID agendaId, @Valid @RequestBody OpenVotingSessionRequest request) {
        var command = new OpenVotingSessionCommand(request.durationInMinutes());

        var result = votingSessionService.openVotingSession(agendaId, command);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(VotingSessionResponse.fromResult(result));
    }

    @GetMapping("/{sessionId}")
    public ResponseEntity<VotingSessionResponse> getVotingSession(@PathVariable UUID agendaId, @PathVariable UUID sessionId) {
        var result = votingSessionService.getVotingSession(agendaId, sessionId);

        return ResponseEntity.ok(VotingSessionResponse.fromResult(result));
    }

    @GetMapping
    public ResponseEntity<List<VotingSessionResponse>> getVotingSessionHistory(@PathVariable UUID agendaId) {
        var results = votingSessionService.getVotingSessionHistory(agendaId);

        var responses = results.stream()
                .map(VotingSessionResponse::fromResult)
                .toList();

        return ResponseEntity.ok(responses);
    }
}