package com.db.assemblyvoting.vote.service;

import com.db.assemblyvoting.associate.model.Associate;
import com.db.assemblyvoting.associate.service.AssociatePersistenceService;
import com.db.assemblyvoting.common.constants.ErrorMessages;
import com.db.assemblyvoting.common.utils.TestDataFactory;
import com.db.assemblyvoting.exception.ResourceConflictException;
import com.db.assemblyvoting.exception.ResourceNotFoundException;
import com.db.assemblyvoting.vote.application.command.CastVoteCommand;
import com.db.assemblyvoting.vote.enums.VoteChoice;
import com.db.assemblyvoting.vote.model.Vote;
import com.db.assemblyvoting.vote.repository.VoteRepository;
import com.db.assemblyvoting.votingagenda.model.VotingAgenda;
import com.db.assemblyvoting.votingagenda.repository.VotingAgendaRepository;
import com.db.assemblyvoting.votingsession.enums.VotingSessionStatus;
import com.db.assemblyvoting.votingsession.model.VotingSession;
import com.db.assemblyvoting.votingsession.repository.VotingSessionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VotePersistenceServiceTest {

    @Mock
    private VoteRepository voteRepository;

    @Mock
    private VotingAgendaRepository votingAgendaRepository;

    @Mock
    private VotingSessionRepository votingSessionRepository;

    @Mock
    private AssociatePersistenceService associatePersistenceService;

    @InjectMocks
    private VotePersistenceService votePersistenceService;

    private UUID agendaId;
    private UUID sessionId;
    private UUID associateId;
    private String cpf;
    private VotingAgenda agenda;
    private VotingSession session;
    private Associate associate;

    @BeforeEach
    void setUp() {
        agendaId = UUID.randomUUID();
        sessionId = UUID.randomUUID();
        associateId = UUID.randomUUID();
        cpf = TestDataFactory.generateValidCpf();

        agenda = new VotingAgenda();
        agenda.setId(agendaId);

        session = new VotingSession();
        session.setId(sessionId);
        session.setAgenda(agenda);
        session.setStatus(VotingSessionStatus.OPEN);
        session.setEndsAt(Instant.now().plusSeconds(120));

        associate = new Associate();
        associate.setId(associateId);
        associate.setCpf(cpf);
    }

    @Test
    @DisplayName("Should cast a vote successfully")
    void shouldCastVoteSuccessfully() {
        var command = new CastVoteCommand(cpf, VoteChoice.YES);

        when(votingAgendaRepository.findById(agendaId))
                .thenReturn(Optional.of(agenda));
        when(votingSessionRepository.findByIdAndAgendaId(sessionId, agendaId))
                .thenReturn(Optional.of(session));
        when(associatePersistenceService.getOrCreate(cpf))
                .thenReturn(associate);
        when(voteRepository.existsByAgendaIdAndAssociate_Id(agendaId, associateId))
                .thenReturn(false);
        when(voteRepository.saveAndFlush(any(Vote.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var result = votePersistenceService.castVote(agendaId, sessionId, command);

        assertThat(result).isNotNull();
        assertThat(result.agendaId()).isEqualTo(agendaId);
        assertThat(result.sessionId()).isEqualTo(sessionId);
        assertThat(result.associateId()).isEqualTo(associateId);
        assertThat(result.choice()).isEqualTo(VoteChoice.YES);
        assertThat(result.id()).isNotNull();
        assertThat(result.createdAt()).isNotNull();

        var voteCaptor = ArgumentCaptor.forClass(Vote.class);

        verify(voteRepository).saveAndFlush(voteCaptor.capture());

        var savedVote = voteCaptor.getValue();

        assertThat(savedVote.getAgenda()).isEqualTo(agenda);
        assertThat(savedVote.getSession()).isEqualTo(session);
        assertThat(savedVote.getAssociate()).isEqualTo(associate);
        assertThat(savedVote.getChoice()).isEqualTo(VoteChoice.YES);
        assertThat(savedVote.getCreatedAt()).isNotNull();

        verify(associatePersistenceService).getOrCreate(cpf);
    }

    @Test
    @DisplayName("Should throw an exception when the agenda does not exist")
    void shouldThrowExceptionWhenAgendaDoesNotExist() {
        var command = new CastVoteCommand(cpf, VoteChoice.YES);

        when(votingAgendaRepository.findById(agendaId))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                votePersistenceService.castVote(agendaId, sessionId, command)
        )
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage(ErrorMessages.VOTING_AGENDA_NOT_FOUND);

        verifyNoInteractions(votingSessionRepository);
        verifyNoInteractions(associatePersistenceService, voteRepository);
    }

    @Test
    @DisplayName("Should throw an exception when the session does not belong to the agenda")
    void shouldThrowExceptionWhenSessionDoesNotBelongToAgenda() {
        var command = new CastVoteCommand(cpf, VoteChoice.YES);

        when(votingAgendaRepository.findById(agendaId))
                .thenReturn(Optional.of(agenda));
        when(votingSessionRepository.findByIdAndAgendaId(sessionId, agendaId))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                votePersistenceService.castVote(agendaId, sessionId, command)
        )
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage(ErrorMessages.VOTING_SESSION_NOT_FOUND);

        verifyNoInteractions(associatePersistenceService, voteRepository);
    }

    @Test
    @DisplayName("Should reject a vote when the session is not open")
    void shouldRejectVoteWhenSessionIsNotOpen() {
        session.setStatus(VotingSessionStatus.CLOSED);

        var command = new CastVoteCommand(cpf, VoteChoice.YES);

        when(votingAgendaRepository.findById(agendaId))
                .thenReturn(Optional.of(agenda));
        when(votingSessionRepository.findByIdAndAgendaId(sessionId, agendaId))
                .thenReturn(Optional.of(session));

        assertThatThrownBy(() ->
                votePersistenceService.castVote(agendaId, sessionId, command)
        )
                .isInstanceOf(ResourceConflictException.class)
                .hasMessage(ErrorMessages.VOTING_SESSION_NOT_OPEN);

        verifyNoInteractions(associatePersistenceService, voteRepository);
    }

    @Test
    @DisplayName("Should reject a vote when the session has expired")
    void shouldRejectVoteWhenSessionHasExpired() {
        session.setEndsAt(Instant.now().minusSeconds(10));

        var command = new CastVoteCommand(cpf, VoteChoice.YES);

        when(votingAgendaRepository.findById(agendaId))
                .thenReturn(Optional.of(agenda));
        when(votingSessionRepository.findByIdAndAgendaId(sessionId, agendaId))
                .thenReturn(Optional.of(session));

        assertThatThrownBy(() ->
                votePersistenceService.castVote(agendaId, sessionId, command)
        )
                .isInstanceOf(ResourceConflictException.class)
                .hasMessage(ErrorMessages.VOTING_SESSION_EXPIRED);

        verifyNoInteractions(associatePersistenceService, voteRepository);
    }

    @Test
    @DisplayName("Should reject a second vote from the same associate on the agenda")
    void shouldRejectDuplicateVoteFromAssociate() {
        var command = new CastVoteCommand(cpf, VoteChoice.NO);

        when(votingAgendaRepository.findById(agendaId))
                .thenReturn(Optional.of(agenda));
        when(votingSessionRepository.findByIdAndAgendaId(sessionId, agendaId))
                .thenReturn(Optional.of(session));
        when(associatePersistenceService.getOrCreate(cpf))
                .thenReturn(associate);
        when(voteRepository.existsByAgendaIdAndAssociate_Id(agendaId, associateId))
                .thenReturn(true);

        assertThatThrownBy(() ->
                votePersistenceService.castVote(agendaId, sessionId, command)
        )
                .isInstanceOf(ResourceConflictException.class)
                .hasMessage(ErrorMessages.ASSOCIATE_ALREADY_VOTED);

        verify(voteRepository, never()).saveAndFlush(any(Vote.class));
    }

    @Test
    @DisplayName("Should reject a duplicate vote when database constraint is violated")
    void shouldRejectDuplicateVoteWhenDatabaseConstraintIsViolated() {
        var command = new CastVoteCommand(cpf, VoteChoice.YES);

        when(votingAgendaRepository.findById(agendaId))
                .thenReturn(Optional.of(agenda));
        when(votingSessionRepository.findByIdAndAgendaId(sessionId, agendaId))
                .thenReturn(Optional.of(session));
        when(associatePersistenceService.getOrCreate(cpf))
                .thenReturn(associate);
        when(voteRepository.existsByAgendaIdAndAssociate_Id(agendaId, associateId))
                .thenReturn(false);
        when(voteRepository.saveAndFlush(any(Vote.class)))
                .thenThrow(new DataIntegrityViolationException("duplicate key violates constraint uq_votes_agenda_associate"));

        assertThatThrownBy(() ->
                votePersistenceService.castVote(agendaId, sessionId, command)
        )
                .isInstanceOf(ResourceConflictException.class)
                .hasMessage(ErrorMessages.ASSOCIATE_ALREADY_VOTED);

        verify(voteRepository).saveAndFlush(any(Vote.class));
    }

    @Test
    @DisplayName("Should propagate unrelated data integrity violations")
    void shouldPropagateUnrelatedDataIntegrityViolation() {
        var command = new CastVoteCommand(cpf, VoteChoice.YES);

        var exception = new DataIntegrityViolationException("violates constraint fk_votes_associate");

        when(votingAgendaRepository.findById(agendaId))
                .thenReturn(Optional.of(agenda));
        when(votingSessionRepository.findByIdAndAgendaId(sessionId, agendaId))
                .thenReturn(Optional.of(session));
        when(associatePersistenceService.getOrCreate(cpf))
                .thenReturn(associate);
        when(voteRepository.existsByAgendaIdAndAssociate_Id(agendaId, associateId))
                .thenReturn(false);
        when(voteRepository.saveAndFlush(any(Vote.class)))
                .thenThrow(exception);

        assertThatThrownBy(() ->
                votePersistenceService.castVote(agendaId, sessionId, command)
        )
                .isSameAs(exception);
    }
}