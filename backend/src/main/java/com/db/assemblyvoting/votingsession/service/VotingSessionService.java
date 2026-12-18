package com.db.assemblyvoting.votingsession.service;

import com.db.assemblyvoting.common.constants.ErrorMessages;
import com.db.assemblyvoting.exception.ResourceConflictException;
import com.db.assemblyvoting.exception.ResourceNotFoundException;
import com.db.assemblyvoting.votingagenda.repository.VotingAgendaRepository;
import com.db.assemblyvoting.votingsession.application.command.OpenVotingSessionCommand;
import com.db.assemblyvoting.votingsession.application.result.VotingSessionResult;
import com.db.assemblyvoting.votingsession.enums.VotingSessionStatus;
import com.db.assemblyvoting.votingsession.model.VotingSession;
import com.db.assemblyvoting.votingsession.repository.VotingSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

import static com.db.assemblyvoting.common.utils.DatabaseConstraintUtils.hasConstraint;

@Service
@RequiredArgsConstructor
public class VotingSessionService {

    private final VotingSessionRepository votingSessionRepository;
    private final VotingAgendaRepository votingAgendaRepository;

    @Transactional
    public VotingSessionResult openVotingSession(UUID agendaId, OpenVotingSessionCommand command) {
        var agenda = votingAgendaRepository.findById(agendaId)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.VOTING_AGENDA_NOT_FOUND));

        if (votingSessionRepository.existsByAgendaIdAndStatus(agendaId, VotingSessionStatus.OPEN)) {
            throw new ResourceConflictException(ErrorMessages.VOTING_SESSION_ALREADY_OPEN);
        }

        var durationInMinutes = command.durationInMinutes() != null ? command.durationInMinutes() : 1;

        var now = Instant.now();

        var session = new VotingSession();
        session.setId(UUID.randomUUID());
        session.setAgenda(agenda);
        session.setStartsAt(now);
        session.setEndsAt(now.plus(durationInMinutes, ChronoUnit.MINUTES));
        session.setStatus(VotingSessionStatus.OPEN);
        session.setCreatedAt(now);

        try {
            var savedSession = votingSessionRepository.saveAndFlush(session);
            return VotingSessionResult.fromEntity(savedSession);
        } catch (DataIntegrityViolationException exception) {
            if (hasConstraint(exception, "uq_voting_sessions_one_open_per_agenda")) {
                throw new ResourceConflictException(ErrorMessages.VOTING_SESSION_ALREADY_OPEN);
            }

            throw exception;
        }
    }

    @Transactional(readOnly = true)
    public VotingSessionResult getVotingSession(UUID agendaId, UUID sessionId) {
        return VotingSessionResult.fromEntity(
                votingSessionRepository.findByIdAndAgendaId(sessionId, agendaId)
                        .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.VOTING_SESSION_NOT_FOUND))
        );
    }

    @Transactional(readOnly = true)
    public List<VotingSessionResult> getVotingSessionHistory(UUID agendaId) {
        votingAgendaRepository.findById(agendaId)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.VOTING_AGENDA_NOT_FOUND));

        return votingSessionRepository
                .findAllByAgendaIdOrderByCreatedAtDesc(agendaId)
                .stream()
                .map(VotingSessionResult::fromEntity)
                .toList();
    }
}