package com.db.assemblyvoting.votingagenda.dto;

import com.db.assemblyvoting.votingagenda.model.VotingAgenda;
import java.time.Instant;
import java.util.UUID;

public record VotingAgendaResponse(
        UUID id,
        String title,
        String description,
        Instant createdAt,
        Instant updatedAt
) {

    public static VotingAgendaResponse fromEntity(VotingAgenda agenda) {
        return new VotingAgendaResponse(
                agenda.getId(),
                agenda.getTitle(),
                agenda.getDescription(),
                agenda.getCreatedAt(),
                agenda.getUpdatedAt()
        );
    }
}