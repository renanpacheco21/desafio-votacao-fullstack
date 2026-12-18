package com.db.assemblyvoting.votingagenda.application.command;

public record CreateVotingAgendaCommand(
        String title,
        String description
) {
}