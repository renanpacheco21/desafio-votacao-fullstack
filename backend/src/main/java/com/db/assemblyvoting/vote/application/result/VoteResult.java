package com.db.assemblyvoting.vote.application.result;

import com.db.assemblyvoting.vote.enums.VoteChoice;
import com.db.assemblyvoting.vote.model.Vote;

import java.time.Instant;
import java.util.UUID;

public record VoteResult(
        UUID id,
        UUID agendaId,
        UUID sessionId,
        UUID associateId,
        VoteChoice choice,
        Instant createdAt
) {

    public static VoteResult fromEntity(Vote vote) {
        return new VoteResult(
                vote.getId(),
                vote.getAgenda().getId(),
                vote.getSession().getId(),
                vote.getAssociate().getId(),
                vote.getChoice(),
                vote.getCreatedAt()
        );
    }
}