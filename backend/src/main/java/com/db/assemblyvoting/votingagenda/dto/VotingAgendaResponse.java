
package com.db.assemblyvoting.votingagenda.dto;

import java.time.Instant;
import java.util.UUID;

public record VotingAgendaResponse(
        UUID id,
        String title,
        String description,
        Instant createdAt,
        Instant updatedAt
) {
}