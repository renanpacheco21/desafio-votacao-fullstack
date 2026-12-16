package com.db.assemblyvoting.vote.dto;

import com.db.assemblyvoting.vote.enums.VoteChoice;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CastVoteRequest(

        @NotNull(message = "Associate ID is required")
        UUID associateId,

        @NotNull(message = "Vote choice is required")
        VoteChoice choice

) {
}