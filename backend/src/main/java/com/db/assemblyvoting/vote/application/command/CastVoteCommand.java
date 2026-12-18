package com.db.assemblyvoting.vote.application.command;

import com.db.assemblyvoting.vote.enums.VoteChoice;

public record CastVoteCommand(
        String cpf,
        VoteChoice choice
) {}