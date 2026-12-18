package com.db.assemblyvoting.votingsession.service;

import com.db.assemblyvoting.common.constants.ErrorMessages;
import com.db.assemblyvoting.exception.ResourceConflictException;
import com.db.assemblyvoting.exception.ResourceNotFoundException;
import com.db.assemblyvoting.votingagenda.model.VotingAgenda;
import com.db.assemblyvoting.votingagenda.repository.VotingAgendaRepository;
import com.db.assemblyvoting.votingsession.application.command.OpenVotingSessionCommand;
import com.db.assemblyvoting.votingsession.application.result.VotingSessionResult;
import com.db.assemblyvoting.votingsession.enums.VotingSessionStatus;
import com.db.assemblyvoting.votingsession.model.VotingSession;
import com.db.assemblyvoting.votingsession.repository.VotingSessionRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VotingSessionServiceTest {

    @Mock
    private VotingSessionRepository votingSessionRepository;

    @Mock
    private VotingAgendaRepository votingAgendaRepository;

    @InjectMocks
    private VotingSessionService votingSessionService;

    @Test
    @DisplayName("Should open a session with a standard duration of one minute")
    void shouldOpenSessionWithDefaultDuration() {
        var agendaId = UUID.randomUUID();

        var agenda = new VotingAgenda();
        agenda.setId(agendaId);

        when(votingAgendaRepository.findById(agendaId))
                .thenReturn(Optional.of(agenda));

        when(votingSessionRepository.existsByAgendaIdAndStatus(agendaId, VotingSessionStatus.OPEN))
                .thenReturn(false);

        when(votingSessionRepository.saveAndFlush(any(VotingSession.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var result = votingSessionService.openVotingSession(agendaId, new OpenVotingSessionCommand(null));

        var captor = ArgumentCaptor.forClass(VotingSession.class);

        verify(votingSessionRepository).saveAndFlush(captor.capture());

        var savedSession = captor.getValue();

        assertThat(result.id()).isNotNull();
        assertThat(result.agendaId()).isEqualTo(agendaId);
        assertThat(result.status()).isEqualTo(VotingSessionStatus.OPEN);

        assertThat(savedSession.getStartsAt()).isNotNull();
        assertThat(savedSession.getEndsAt()).isNotNull();

        assertThat(Duration.between(savedSession.getStartsAt(), savedSession.getEndsAt()).toMinutes()).isEqualTo(1);

        verify(votingAgendaRepository).findById(agendaId);
    }

    @Test
    @DisplayName("Should open a session with a custom duration")
    void shouldOpenSessionWithCustomDuration() {
        var agendaId = UUID.randomUUID();
        var durationInMinutes = 5;

        var agenda = new VotingAgenda();
        agenda.setId(agendaId);

        when(votingAgendaRepository.findById(agendaId))
                .thenReturn(Optional.of(agenda));

        when(votingSessionRepository.existsByAgendaIdAndStatus(agendaId, VotingSessionStatus.OPEN))
                .thenReturn(false);

        when(votingSessionRepository.saveAndFlush(any(VotingSession.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var result = votingSessionService.openVotingSession(agendaId, new OpenVotingSessionCommand(durationInMinutes));

        var captor = ArgumentCaptor.forClass(VotingSession.class);

        verify(votingSessionRepository).saveAndFlush(captor.capture());

        var savedSession = captor.getValue();

        assertThat(result.status()).isEqualTo(VotingSessionStatus.OPEN);
        assertThat(Duration.between(savedSession.getStartsAt(), savedSession.getEndsAt()).toMinutes()).isEqualTo(durationInMinutes);
        assertThat(result.agendaId()).isEqualTo(agendaId);
    }

    @Test
    @DisplayName("Should throw a conflict exception when an open session already exists")
    void shouldThrowConflictWhenSessionIsAlreadyOpen() {
        var agendaId = UUID.randomUUID();

        var agenda = new VotingAgenda();
        agenda.setId(agendaId);

        when(votingAgendaRepository.findById(agendaId))
                .thenReturn(Optional.of(agenda));

        when(votingSessionRepository.existsByAgendaIdAndStatus(agendaId, VotingSessionStatus.OPEN))
                .thenReturn(true);

        Executable action = () -> votingSessionService.openVotingSession(agendaId, new OpenVotingSessionCommand(5));

        assertThatThrownBy(action::execute)
                .isInstanceOf(ResourceConflictException.class)
                .hasMessage(ErrorMessages.VOTING_SESSION_ALREADY_OPEN);

        verify(votingSessionRepository, never()).saveAndFlush(any(VotingSession.class));
    }

    @Test
    @DisplayName("Should throw a not found exception when the agenda does not exist")
    void shouldThrowNotFoundWhenAgendaDoesNotExist() {
        var agendaId = UUID.randomUUID();

        when(votingAgendaRepository.findById(agendaId))
                .thenReturn(Optional.empty());

        Executable action = () -> votingSessionService.openVotingSession(agendaId, new OpenVotingSessionCommand(5));

        assertThatThrownBy(action::execute)
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage(ErrorMessages.VOTING_AGENDA_NOT_FOUND);

        verify(votingSessionRepository, never())
                .existsByAgendaIdAndStatus(any(), any());

        verify(votingSessionRepository, never())
                .saveAndFlush(any(VotingSession.class));
    }

    @Test
    @DisplayName("Should throw a not found exception when the session does not exist")
    void shouldThrowNotFoundWhenSessionDoesNotExist() {
        var agendaId = UUID.randomUUID();
        var sessionId = UUID.randomUUID();

        when(votingSessionRepository.findByIdAndAgendaId(sessionId, agendaId))
                .thenReturn(Optional.empty());

        Executable action = () -> votingSessionService.getVotingSession(agendaId, sessionId);

        assertThatThrownBy(action::execute)
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage(ErrorMessages.VOTING_SESSION_NOT_FOUND);

        verify(votingSessionRepository).findByIdAndAgendaId(sessionId, agendaId);
    }

    @Test
    @DisplayName("Should return the voting session history for an agenda")
    void shouldReturnVotingSessionHistory() {
        var agendaId = UUID.randomUUID();

        var agenda = new VotingAgenda();
        agenda.setId(agendaId);

        var session = new VotingSession();
        session.setId(UUID.randomUUID());
        session.setAgenda(agenda);
        session.setStartsAt(Instant.now());
        session.setEndsAt(Instant.now().plusSeconds(60));
        session.setStatus(VotingSessionStatus.CLOSED);
        session.setCreatedAt(Instant.now());

        when(votingAgendaRepository.findById(agendaId))
                .thenReturn(Optional.of(agenda));

        when(votingSessionRepository.findAllByAgendaIdOrderByCreatedAtDesc(agendaId))
                .thenReturn(List.of(session));

        List<VotingSessionResult> results = votingSessionService.getVotingSessionHistory(agendaId);

        assertThat(results).hasSize(1);
        assertThat(results.getFirst().id()).isEqualTo(session.getId());
        assertThat(results.getFirst().agendaId()).isEqualTo(agendaId);
        assertThat(results.getFirst().status()).isEqualTo(VotingSessionStatus.CLOSED);

        verify(votingAgendaRepository).findById(agendaId);
        verify(votingSessionRepository).findAllByAgendaIdOrderByCreatedAtDesc(agendaId);
    }
}