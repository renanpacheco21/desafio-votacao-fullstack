package com.db.assemblyvoting.votingagenda.application.command;

public record UpdateVotingAgendaCommand(
        String title,
        String description
) {
}