package com.db.assemblyvoting.vote.service;

import com.db.assemblyvoting.associate.service.AssociateService;
import com.db.assemblyvoting.common.constants.ErrorMessages;
import com.db.assemblyvoting.exception.ResourceConflictException;
import com.db.assemblyvoting.exception.ResourceNotFoundException;
import com.db.assemblyvoting.vote.dto.CastVoteRequest;
import com.db.assemblyvoting.vote.dto.VoteResponse;
import com.db.assemblyvoting.vote.dto.VotingResultResponse;
import com.db.assemblyvoting.vote.enums.VoteChoice;
import com.db.assemblyvoting.vote.enums.VotingResult;
import com.db.assemblyvoting.vote.model.Vote;
import com.db.assemblyvoting.vote.repository.VoteRepository;
import com.db.assemblyvoting.votingagenda.repository.VotingAgendaRepository;
import com.db.assemblyvoting.votingsession.enums.VotingSessionStatus;
import com.db.assemblyvoting.votingsession.repository.VotingSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.Instant;
import java.util.UUID;

import static com.db.assemblyvoting.common.utils.DatabaseConstraintUtils.hasConstraint;

@Service
@RequiredArgsConstructor
public class VoteService {

    private final VoteRepository voteRepository;
    private final VotingAgendaRepository votingAgendaRepository;
    private final VotingSessionRepository votingSessionRepository;
    private final AssociateService associateService;

    @Transactional
    public VoteResponse castVote(
            UUID agendaId,
            UUID sessionId,
            CastVoteRequest request
    ) {
        var agenda = votingAgendaRepository.findById(agendaId)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.VOTING_AGENDA_NOT_FOUND));

        var session = votingSessionRepository.findByIdAndAgendaId(sessionId, agendaId)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.VOTING_SESSION_NOT_FOUND));

        var now = Instant.now();

        if (session.getStatus() != VotingSessionStatus.OPEN) {
            throw new ResourceConflictException(ErrorMessages.VOTING_SESSION_NOT_OPEN);
        }

        if (!session.getEndsAt().isAfter(now)) {
            throw new ResourceConflictException(ErrorMessages.VOTING_SESSION_EXPIRED);
        }

        var associate = associateService.getOrCreateAuthorizedAssociate(request.cpf());

        if (voteRepository.existsByAgendaIdAndAssociateId(agendaId, associate.getId())) {
            throw new ResourceConflictException(ErrorMessages.ASSOCIATE_ALREADY_VOTED);
        }

        var vote = new Vote();
        vote.setId(UUID.randomUUID());
        vote.setAgenda(agenda);
        vote.setSession(session);
        vote.setAssociateId(associate.getId());
        vote.setChoice(request.choice());
        vote.setCreatedAt(now);

        Vote savedVote;

        try {
            savedVote = voteRepository.saveAndFlush(vote);
        } catch (DataIntegrityViolationException exception) {
            if (hasConstraint(exception, "uq_votes_agenda_associate")) {
                throw new ResourceConflictException(ErrorMessages.ASSOCIATE_ALREADY_VOTED);
            }

            throw exception;
        }

        return new VoteResponse(
                savedVote.getId(),
                savedVote.getAgenda().getId(),
                savedVote.getSession().getId(),
                savedVote.getAssociateId(),
                savedVote.getChoice(),
                savedVote.getCreatedAt()
        );
    }

    @Transactional(readOnly = true)
    public VotingResultResponse getVotingResult(UUID agendaId) {
        votingAgendaRepository.findById(agendaId)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.VOTING_AGENDA_NOT_FOUND));

        var yesVotes = voteRepository.countByAgendaIdAndChoice(agendaId, VoteChoice.YES);
        var noVotes = voteRepository.countByAgendaIdAndChoice(agendaId, VoteChoice.NO);
        var totalVotes = yesVotes + noVotes;

        VotingResult result;

        if (yesVotes > noVotes) {
            result = VotingResult.APPROVED;
        } else if (noVotes > yesVotes) {
            result = VotingResult.REJECTED;
        } else {
            result = VotingResult.TIE;
        }

        return new VotingResultResponse(
                agendaId,
                yesVotes,
                noVotes,
                totalVotes,
                result
        );
    }
}