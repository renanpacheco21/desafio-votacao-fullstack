package com.db.assemblyvoting.api.v1.vote.dto;

import com.db.assemblyvoting.vote.enums.VoteChoice;
import com.db.assemblyvoting.vote.model.Vote;

import java.time.Instant;
import java.util.UUID;

public record VoteResponse(
        UUID id,
        UUID agendaId,
        UUID sessionId,
        UUID associateId,
        VoteChoice choice,
        Instant createdAt
) {

    public static VoteResponse fromEntity(Vote vote) {
        return new VoteResponse(
                vote.getId(),
                vote.getAgenda().getId(),
                vote.getSession().getId(),
                vote.getAssociate().getId(),
                vote.getChoice(),
                vote.getCreatedAt()
        );
    }
}
