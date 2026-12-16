package com.db.assemblyvoting.vote.dto;

import com.db.assemblyvoting.vote.enums.VoteChoice;

import java.time.Instant;
import java.util.UUID;

public record VoteResponse(
        UUID id,
        UUID agendaId,
        UUID sessionId,
        UUID associateId,
        VoteChoice choice,
        Instant createdAt
) {}