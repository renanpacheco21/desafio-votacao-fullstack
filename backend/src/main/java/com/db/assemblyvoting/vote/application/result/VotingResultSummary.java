package com.db.assemblyvoting.vote.application.result;

import com.db.assemblyvoting.vote.enums.VotingResult;

import java.util.UUID;

public record VotingResultSummary(
        UUID agendaId,
        long yesVotes,
        long noVotes,
        long totalVotes,
        VotingResult result
) {}