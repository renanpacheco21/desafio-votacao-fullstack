package com.db.assemblyvoting.api.v1.votingagenda.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateVotingAgendaRequest(

        @NotBlank(message = "The agenda title is required")
        @Size(max = 200, message = "The title must not exceed 200 characters")
        String title,

        @Size(max = 5000, message = "The description must not exceed 5000 characters")
        String description

) {
}