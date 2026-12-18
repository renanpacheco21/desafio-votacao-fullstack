package com.db.assemblyvoting.vote.service;

import com.db.assemblyvoting.associate.service.AssociatePersistenceService;
import com.db.assemblyvoting.common.constants.ErrorMessages;
import com.db.assemblyvoting.exception.ResourceConflictException;
import com.db.assemblyvoting.exception.ResourceNotFoundException;
import com.db.assemblyvoting.vote.application.command.CastVoteCommand;
import com.db.assemblyvoting.vote.application.result.VoteResult;
import com.db.assemblyvoting.vote.model.Vote;
import com.db.assemblyvoting.vote.repository.VoteRepository;
import com.db.assemblyvoting.votingagenda.repository.VotingAgendaRepository;
import com.db.assemblyvoting.votingsession.enums.VotingSessionStatus;
import com.db.assemblyvoting.votingsession.repository.VotingSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

import static com.db.assemblyvoting.common.utils.DatabaseConstraintUtils.hasConstraint;

@Service
@RequiredArgsConstructor
public class VotePersistenceService {

    private final VoteRepository voteRepository;
    private final VotingAgendaRepository votingAgendaRepository;
    private final VotingSessionRepository votingSessionRepository;
    private final AssociatePersistenceService associatePersistenceService;

    @Transactional
    public VoteResult castVote(UUID agendaId, UUID sessionId, CastVoteCommand command) {
        var agenda = votingAgendaRepository.findById(agendaId)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.VOTING_AGENDA_NOT_FOUND));

        var session = votingSessionRepository.findByIdAndAgendaId(sessionId, agendaId)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.VOTING_SESSION_NOT_FOUND));

        if (session.getStatus() != VotingSessionStatus.OPEN) {
            throw new ResourceConflictException(ErrorMessages.VOTING_SESSION_NOT_OPEN);
        }

        var voteTime = Instant.now();

        if (!session.getEndsAt().isAfter(voteTime)) {
            throw new ResourceConflictException(ErrorMessages.VOTING_SESSION_EXPIRED);
        }

        var associate = associatePersistenceService.getOrCreate(command.cpf());

        if (voteRepository.existsByAgendaIdAndAssociate_Id(agendaId, associate.getId())) {
            throw new ResourceConflictException(ErrorMessages.ASSOCIATE_ALREADY_VOTED);
        }

        var vote = new Vote();
        vote.setId(UUID.randomUUID());
        vote.setAgenda(agenda);
        vote.setSession(session);
        vote.setAssociate(associate);
        vote.setChoice(command.choice());
        vote.setCreatedAt(voteTime);

        try {
            var savedVote = voteRepository.saveAndFlush(vote);
            return VoteResult.fromEntity(savedVote);
        } catch (DataIntegrityViolationException exception) {
            if (hasConstraint(exception, "uq_votes_agenda_associate")) {
                throw new ResourceConflictException(ErrorMessages.ASSOCIATE_ALREADY_VOTED);
            }

            throw exception;
        }
    }
}