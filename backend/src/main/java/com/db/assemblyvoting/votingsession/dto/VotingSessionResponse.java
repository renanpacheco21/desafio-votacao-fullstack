package com.db.assemblyvoting.votingsession.dto;

import com.db.assemblyvoting.votingsession.enums.VotingSessionStatus;

import java.time.Instant;
import java.util.UUID;

public record VotingSessionResponse (

        UUID id,
        UUID agendaId,
        Instant startsAt,
        Instant endsAt,
        VotingSessionStatus status,
        Instant createdAt

) {
}