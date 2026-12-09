
package com.db.assemblyvoting.votingsession.controller;

import com.db.assemblyvoting.votingsession.dto.OpenVotingSessionRequest;
import com.db.assemblyvoting.votingsession.dto.VotingSessionResponse;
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
    public ResponseEntity<VotingSessionResponse> openVotingSession(
            @PathVariable UUID agendaId,
            @Valid @RequestBody OpenVotingSessionRequest request
    ) {
        var response = votingSessionService.openVotingSession(agendaId, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{sessionId}")
    public ResponseEntity<VotingSessionResponse> getVotingSession(
            @PathVariable UUID agendaId,
            @PathVariable UUID sessionId
    ) {
        var response = votingSessionService.getVotingSession(agendaId, sessionId);

        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<VotingSessionResponse>> getVotingSessionHistory(
            @PathVariable UUID agendaId
    ) {
        var response = votingSessionService.getVotingSessionHistory(agendaId);

        return ResponseEntity.ok(response);
    }

}