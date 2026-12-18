package com.db.assemblyvoting.api.v1.votingagenda.dto;

import com.db.assemblyvoting.votingagenda.application.result.VotingAgendaResult;

import java.time.Instant;
import java.util.UUID;

public record VotingAgendaResponse(
        UUID id,
        String title,
        String description,
        Instant createdAt,
        Instant updatedAt
) {

    public static VotingAgendaResponse fromResult(VotingAgendaResult result) {
        return new VotingAgendaResponse(
                result.id(),
                result.title(),
                result.description(),
                result.createdAt(),
                result.updatedAt()
        );
    }
}