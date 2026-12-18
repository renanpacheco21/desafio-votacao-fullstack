package com.db.assemblyvoting.votingagenda.application.result;

import com.db.assemblyvoting.votingagenda.model.VotingAgenda;

import java.time.Instant;
import java.util.UUID;

public record VotingAgendaResult(
        UUID id,
        String title,
        String description,
        Instant createdAt,
        Instant updatedAt
) {

    public static VotingAgendaResult fromEntity(VotingAgenda agenda) {
        return new VotingAgendaResult(
                agenda.getId(),
                agenda.getTitle(),
                agenda.getDescription(),
                agenda.getCreatedAt(),
                agenda.getUpdatedAt()
        );
    }
}