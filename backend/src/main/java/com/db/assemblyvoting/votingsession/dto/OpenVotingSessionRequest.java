package com.db.assemblyvoting.votingsession.dto;

import jakarta.validation.constraints.Min;

public record OpenVotingSessionRequest (

        @Min(value = 1, message = "The session duration must be at least 1 minute")
        Integer durationInMinutes

) {
}