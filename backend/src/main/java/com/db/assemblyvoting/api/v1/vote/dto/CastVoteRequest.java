package com.db.assemblyvoting.api.v1.vote.dto;

import com.db.assemblyvoting.vote.enums.VoteChoice;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record CastVoteRequest(

        @NotBlank(message = "CPF is required")
        @Pattern(
                regexp = "\\d{11}",
                message = "CPF must contain exactly 11 digits"
        )
        String cpf,

        @NotNull(message = "Vote choice is required")
        VoteChoice choice
) {}