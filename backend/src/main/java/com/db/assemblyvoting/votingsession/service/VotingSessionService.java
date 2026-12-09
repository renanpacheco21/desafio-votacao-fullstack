package com.db.assemblyvoting.votingsession.service;

import com.db.assemblyvoting.common.constants.ErrorMessages;
import com.db.assemblyvoting.exception.ResourceConflictException;
import com.db.assemblyvoting.exception.ResourceNotFoundException;
import com.db.assemblyvoting.votingagenda.repository.VotingAgendaRepository;
import com.db.assemblyvoting.votingsession.dto.OpenVotingSessionRequest;
import com.db.assemblyvoting.votingsession.dto.VotingSessionResponse;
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

@Service
@RequiredArgsConstructor
public class VotingSessionService {

    private final VotingSessionRepository votingSessionRepository;
    private final VotingAgendaRepository votingAgendaRepository;

    @Transactional
    public VotingSessionResponse openVotingSession(UUID agendaId, OpenVotingSessionRequest request) {
        var agenda = votingAgendaRepository.findById(agendaId)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.VOTING_AGENDA_NOT_FOUND));

        var sessionAlreadyOpen = votingSessionRepository.existsByAgendaIdAndStatus(agendaId, VotingSessionStatus.OPEN);

        if (sessionAlreadyOpen) {
            throw new ResourceConflictException(ErrorMessages.VOTING_SESSION_ALREADY_OPEN);
        }

        var durationInMinutes = request.durationInMinutes() != null
                ? request.durationInMinutes()
                : 1;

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

            return new VotingSessionResponse(
                    savedSession.getId(),
                    savedSession.getAgenda().getId(),
                    savedSession.getStartsAt(),
                    savedSession.getEndsAt(),
                    savedSession.getStatus(),
                    savedSession.getCreatedAt()
            );
        } catch (DataIntegrityViolationException exception) {
            if (hasConstraint(exception, "uq_voting_sessions_one_open_per_agenda")) {
                throw new ResourceConflictException(
                        ErrorMessages.VOTING_SESSION_ALREADY_OPEN
                );
            }

            throw exception;
        }
    }

    @Transactional(readOnly = true)
    public VotingSessionResponse getVotingSession(UUID agendaId, UUID sessionId) {
        var session = votingSessionRepository.findByIdAndAgendaId(sessionId, agendaId)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.VOTING_SESSION_NOT_FOUND));

        return new VotingSessionResponse(
                session.getId(),
                session.getAgenda().getId(),
                session.getStartsAt(),
                session.getEndsAt(),
                session.getStatus(),
                session.getCreatedAt()
        );
    }

    @Transactional(readOnly = true)
    public List<VotingSessionResponse> getVotingSessionHistory(UUID agendaId) {
        votingAgendaRepository.findById(agendaId)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.VOTING_AGENDA_NOT_FOUND));

        return votingSessionRepository
                .findAllByAgendaIdOrderByCreatedAtDesc(agendaId)
                .stream()
                .map(session -> new VotingSessionResponse(
                        session.getId(),
                        session.getAgenda().getId(),
                        session.getStartsAt(),
                        session.getEndsAt(),
                        session.getStatus(),
                        session.getCreatedAt()
                ))
                .toList();
    }

    private boolean hasConstraint(Throwable exception, String constraintName) {
        var current = exception;

        while (current != null) {
            if (current.getMessage() != null
                    && current.getMessage().contains(constraintName)) {
                return true;
            }

            current = current.getCause();
        }

        return false;
    }
}