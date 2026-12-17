package com.db.assemblyvoting.votingsession.dto;

import com.db.assemblyvoting.votingsession.enums.VotingSessionStatus;
import com.db.assemblyvoting.votingsession.model.VotingSession;

import java.time.Instant;
import java.util.UUID;

public record VotingSessionResponse(
        UUID id,
        UUID agendaId,
        Instant startsAt,
        Instant endsAt,
        VotingSessionStatus status,
        Instant createdAt
) {

    public static VotingSessionResponse fromEntity(VotingSession session) {
        return new VotingSessionResponse(
                session.getId(),
                session.getAgenda().getId(),
                session.getStartsAt(),
                session.getEndsAt(),
                session.getStatus(),
                session.getCreatedAt()
        );
    }
}