package com.db.assemblyvoting.api.v1.votingsession.dto;

import com.db.assemblyvoting.votingsession.application.result.VotingSessionResult;
import com.db.assemblyvoting.votingsession.enums.VotingSessionStatus;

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

    public static VotingSessionResponse fromResult(VotingSessionResult result) {
        return new VotingSessionResponse(
                result.id(),
                result.agendaId(),
                result.startsAt(),
                result.endsAt(),
                result.status(),
                result.createdAt()
        );
    }
}