package com.db.assemblyvoting.api.v1.vote.dto;

import com.db.assemblyvoting.vote.enums.VotingResult;

import java.util.UUID;

public record VotingResultResponse(
        UUID agendaId,
        long yesVotes,
        long noVotes,
        long totalVotes,
        VotingResult result
) {}