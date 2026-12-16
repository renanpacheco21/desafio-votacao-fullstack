package com.db.assemblyvoting.vote.controller;

import com.db.assemblyvoting.vote.dto.CastVoteRequest;
import com.db.assemblyvoting.vote.dto.VoteResponse;
import com.db.assemblyvoting.vote.dto.VotingResultResponse;
import com.db.assemblyvoting.vote.service.VoteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/agendas/{agendaId}")
@RequiredArgsConstructor
public class VoteController {

    private final VoteService voteService;

    @PostMapping("/sessions/{sessionId}/votes")
    @ResponseStatus(HttpStatus.CREATED)
    public VoteResponse castVote(
            @PathVariable UUID agendaId,
            @PathVariable UUID sessionId,
            @Valid @RequestBody CastVoteRequest request
    ) {
        return voteService.castVote(agendaId, sessionId, request);
    }

    @GetMapping("/result")
    public VotingResultResponse getVotingResult(
            @PathVariable UUID agendaId
    ) {
        return voteService.getVotingResult(agendaId);
    }
}