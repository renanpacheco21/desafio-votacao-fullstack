package com.db.assemblyvoting.votingsession.application.result;

import com.db.assemblyvoting.votingsession.enums.VotingSessionStatus;
import com.db.assemblyvoting.votingsession.model.VotingSession;

import java.time.Instant;
import java.util.UUID;

public record VotingSessionResult(
        UUID id,
        UUID agendaId,
        Instant startsAt,
        Instant endsAt,
        VotingSessionStatus status,
        Instant createdAt
) {

    public static VotingSessionResult fromEntity(VotingSession session) {
        return new VotingSessionResult(
                session.getId(),
                session.getAgenda().getId(),
                session.getStartsAt(),
                session.getEndsAt(),
                session.getStatus(),
                session.getCreatedAt()
        );
    }
}