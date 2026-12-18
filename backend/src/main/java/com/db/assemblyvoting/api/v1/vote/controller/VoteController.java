package com.db.assemblyvoting.api.v1.vote.controller;

import com.db.assemblyvoting.api.v1.vote.dto.CastVoteRequest;
import com.db.assemblyvoting.api.v1.vote.dto.VoteResponse;
import com.db.assemblyvoting.api.v1.vote.dto.VotingResultResponse;
import com.db.assemblyvoting.vote.application.command.CastVoteCommand;
import com.db.assemblyvoting.vote.application.result.VoteResult;
import com.db.assemblyvoting.vote.application.result.VotingResultSummary;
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
        var command = new CastVoteCommand(request.cpf(), request.choice());

        VoteResult result = voteService.castVote(agendaId, sessionId, command);

        return new VoteResponse(
                result.id(),
                result.agendaId(),
                result.sessionId(),
                result.associateId(),
                result.choice(),
                result.createdAt()
        );
    }

    @GetMapping("/result")
    public VotingResultResponse getVotingResult(@PathVariable UUID agendaId) {
        VotingResultSummary summary = voteService.getVotingResult(agendaId);

        return new VotingResultResponse(
                summary.agendaId(),
                summary.yesVotes(),
                summary.noVotes(),
                summary.totalVotes(),
                summary.result()
        );
    }
}
