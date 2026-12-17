
package com.db.assemblyvoting.vote.service;

import com.db.assemblyvoting.associate.model.Associate;
import com.db.assemblyvoting.associate.service.AssociateService;
import com.db.assemblyvoting.common.constants.ErrorMessages;
import com.db.assemblyvoting.common.utils.TestDataFactory;
import com.db.assemblyvoting.exception.ResourceConflictException;
import com.db.assemblyvoting.exception.ResourceNotFoundException;
import com.db.assemblyvoting.vote.dto.CastVoteRequest;
import com.db.assemblyvoting.vote.enums.VoteChoice;
import com.db.assemblyvoting.vote.enums.VotingResult;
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
class VoteServiceTest {

    @Mock
    private VoteRepository voteRepository;

    @Mock
    private VotingAgendaRepository votingAgendaRepository;

    @Mock
    private VotingSessionRepository votingSessionRepository;

    @Mock
    private AssociateService associateService;

    @InjectMocks
    private VoteService voteService;

    private UUID agendaId;
    private UUID sessionId;
    private UUID associateId;
    private String cpf;
    private Associate associate;
    private VotingAgenda agenda;
    private VotingSession session;

    @BeforeEach
    void setUp() {
        agendaId = UUID.randomUUID();
        sessionId = UUID.randomUUID();
        associateId = UUID.randomUUID();
        cpf = TestDataFactory.generateValidCpf();

        agenda = new VotingAgenda();
        agenda.setId(agendaId);

        associate = new Associate();
        associate.setId(associateId);
        associate.setCpf(cpf);

        session = new VotingSession();
        session.setId(sessionId);
        session.setAgenda(agenda);
        session.setStatus(VotingSessionStatus.OPEN);
        session.setEndsAt(Instant.now().plusSeconds(60));
    }

    @Test
    @DisplayName("Should cast a vote successfully")
    void shouldCastVoteSuccessfully() {
        var request = new CastVoteRequest(cpf, VoteChoice.YES);

        when(votingAgendaRepository.findById(agendaId))
                .thenReturn(Optional.of(agenda));
        when(votingSessionRepository.findByIdAndAgendaId(sessionId, agendaId))
                .thenReturn(Optional.of(session));

        mockAuthorizedAssociate();

        when(voteRepository.existsByAgendaIdAndAssociateId(agendaId, associateId))
                .thenReturn(false);
        when(voteRepository.saveAndFlush(any(Vote.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = voteService.castVote(agendaId, sessionId, request);

        assertThat(response).isNotNull();
        assertThat(response.agendaId()).isEqualTo(agendaId);
        assertThat(response.sessionId()).isEqualTo(sessionId);
        assertThat(response.associateId()).isEqualTo(associateId);
        assertThat(response.choice()).isEqualTo(VoteChoice.YES);
        assertThat(response.id()).isNotNull();
        assertThat(response.createdAt()).isNotNull();

        verify(associateService).getOrCreateAuthorizedAssociate(cpf);
        verify(voteRepository).saveAndFlush(any(Vote.class));
    }

    @Test
    @DisplayName("Should reject a vote when the session is not open")
    void shouldRejectVoteWhenSessionIsNotOpen() {
        session.setStatus(VotingSessionStatus.CLOSED);

        var request = new CastVoteRequest(cpf, VoteChoice.YES);

        when(votingAgendaRepository.findById(agendaId))
                .thenReturn(Optional.of(agenda));
        when(votingSessionRepository.findByIdAndAgendaId(sessionId, agendaId))
                .thenReturn(Optional.of(session));

        assertThatThrownBy(() -> voteService.castVote(agendaId, sessionId, request))
                .isInstanceOf(ResourceConflictException.class)
                .hasMessage(ErrorMessages.VOTING_SESSION_NOT_OPEN);

        verifyNoInteractions(associateService);
        verify(voteRepository, never()).saveAndFlush(any(Vote.class));
    }

    @Test
    @DisplayName("Should reject a second vote from the same associate on the agenda")
    void shouldRejectDuplicateVoteFromAssociate() {
        var request = new CastVoteRequest(cpf, VoteChoice.NO);

        when(votingAgendaRepository.findById(agendaId))
                .thenReturn(Optional.of(agenda));
        when(votingSessionRepository.findByIdAndAgendaId(sessionId, agendaId))
                .thenReturn(Optional.of(session));

        mockAuthorizedAssociate();

        when(voteRepository.existsByAgendaIdAndAssociateId(agendaId, associateId))
                .thenReturn(true);

        assertThatThrownBy(() -> voteService.castVote(agendaId, sessionId, request))
                .isInstanceOf(ResourceConflictException.class)
                .hasMessage(ErrorMessages.ASSOCIATE_ALREADY_VOTED);

        verify(associateService).getOrCreateAuthorizedAssociate(cpf);
        verify(voteRepository, never()).saveAndFlush(any(Vote.class));
    }

    @Test
    @DisplayName("Should throw an exception when the agenda does not exist")
    void shouldThrowExceptionWhenAgendaDoesNotExist() {
        var request = new CastVoteRequest(cpf, VoteChoice.YES);

        when(votingAgendaRepository.findById(agendaId))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> voteService.castVote(agendaId, sessionId, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage(ErrorMessages.VOTING_AGENDA_NOT_FOUND);

        verifyNoInteractions(votingSessionRepository, voteRepository, associateService);
    }

    @Test
    @DisplayName("Should throw an exception when the session does not belong to the agenda")
    void shouldThrowExceptionWhenSessionDoesNotBelongToAgenda() {
        var request = new CastVoteRequest(cpf, VoteChoice.YES);

        when(votingAgendaRepository.findById(agendaId))
                .thenReturn(Optional.of(agenda));
        when(votingSessionRepository.findByIdAndAgendaId(sessionId, agendaId))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> voteService.castVote(agendaId, sessionId, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage(ErrorMessages.VOTING_SESSION_NOT_FOUND);

        verifyNoInteractions(voteRepository, associateService);
    }

    @Test
    @DisplayName("Should reject a vote when the session has expired")
    void shouldRejectVoteWhenSessionHasExpired() {
        session.setEndsAt(Instant.now().minusSeconds(10));

        var request = new CastVoteRequest(cpf, VoteChoice.YES);

        when(votingAgendaRepository.findById(agendaId))
                .thenReturn(Optional.of(agenda));
        when(votingSessionRepository.findByIdAndAgendaId(sessionId, agendaId))
                .thenReturn(Optional.of(session));

        assertThatThrownBy(() -> voteService.castVote(agendaId, sessionId, request))
                .isInstanceOf(ResourceConflictException.class)
                .hasMessage(ErrorMessages.VOTING_SESSION_EXPIRED);

        verifyNoInteractions(voteRepository, associateService);
    }

    @Test
    @DisplayName("Should reject a duplicate vote when database constraint is violated")
    void shouldRejectDuplicateVoteWhenDatabaseConstraintIsViolated() {
        var request = new CastVoteRequest(cpf, VoteChoice.YES);

        when(votingAgendaRepository.findById(agendaId))
                .thenReturn(Optional.of(agenda));
        when(votingSessionRepository.findByIdAndAgendaId(sessionId, agendaId))
                .thenReturn(Optional.of(session));

        mockAuthorizedAssociate();

        when(voteRepository.existsByAgendaIdAndAssociateId(agendaId, associateId))
                .thenReturn(false);
        when(voteRepository.saveAndFlush(any(Vote.class)))
                .thenThrow(new DataIntegrityViolationException(
                        "duplicate key violates constraint uq_votes_agenda_associate"
                ));

        assertThatThrownBy(() -> voteService.castVote(agendaId, sessionId, request))
                .isInstanceOf(ResourceConflictException.class)
                .hasMessage(ErrorMessages.ASSOCIATE_ALREADY_VOTED);

        verify(voteRepository).saveAndFlush(any(Vote.class));
    }

    @Test
    @DisplayName("Should return approved result when yes votes are greater")
    void shouldReturnApprovedResultWhenYesVotesAreGreater() {
        when(votingAgendaRepository.findById(agendaId))
                .thenReturn(Optional.of(agenda));
        when(voteRepository.countByAgendaIdAndChoice(agendaId, VoteChoice.YES))
                .thenReturn(8L);
        when(voteRepository.countByAgendaIdAndChoice(agendaId, VoteChoice.NO))
                .thenReturn(3L);

        var response = voteService.getVotingResult(agendaId);

        assertThat(response.agendaId()).isEqualTo(agendaId);
        assertThat(response.yesVotes()).isEqualTo(8);
        assertThat(response.noVotes()).isEqualTo(3);
        assertThat(response.totalVotes()).isEqualTo(11);
        assertThat(response.result()).isEqualTo(VotingResult.APPROVED);
    }

    @Test
    @DisplayName("Should return rejected result when no votes are greater")
    void shouldReturnRejectedResultWhenNoVotesAreGreater() {
        when(votingAgendaRepository.findById(agendaId))
                .thenReturn(Optional.of(agenda));
        when(voteRepository.countByAgendaIdAndChoice(agendaId, VoteChoice.YES))
                .thenReturn(2L);
        when(voteRepository.countByAgendaIdAndChoice(agendaId, VoteChoice.NO))
                .thenReturn(7L);

        var response = voteService.getVotingResult(agendaId);

        assertThat(response.yesVotes()).isEqualTo(2);
        assertThat(response.noVotes()).isEqualTo(7);
        assertThat(response.totalVotes()).isEqualTo(9);
        assertThat(response.result()).isEqualTo(VotingResult.REJECTED);
    }

    @Test
    @DisplayName("Should return tie when yes and no votes are equal")
    void shouldReturnTieWhenVotesAreEqual() {
        when(votingAgendaRepository.findById(agendaId))
                .thenReturn(Optional.of(agenda));
        when(voteRepository.countByAgendaIdAndChoice(agendaId, VoteChoice.YES))
                .thenReturn(5L);
        when(voteRepository.countByAgendaIdAndChoice(agendaId, VoteChoice.NO))
                .thenReturn(5L);

        var response = voteService.getVotingResult(agendaId);

        assertThat(response.yesVotes()).isEqualTo(5);
        assertThat(response.noVotes()).isEqualTo(5);
        assertThat(response.totalVotes()).isEqualTo(10);
        assertThat(response.result()).isEqualTo(VotingResult.TIE);
    }

    @Test
    @DisplayName("Should return tie when there are no votes")
    void shouldReturnTieWhenThereAreNoVotes() {
        when(votingAgendaRepository.findById(agendaId))
                .thenReturn(Optional.of(agenda));
        when(voteRepository.countByAgendaIdAndChoice(agendaId, VoteChoice.YES))
                .thenReturn(0L);
        when(voteRepository.countByAgendaIdAndChoice(agendaId, VoteChoice.NO))
                .thenReturn(0L);

        var response = voteService.getVotingResult(agendaId);

        assertThat(response.agendaId()).isEqualTo(agendaId);
        assertThat(response.yesVotes()).isZero();
        assertThat(response.noVotes()).isZero();
        assertThat(response.totalVotes()).isZero();
        assertThat(response.result()).isEqualTo(VotingResult.TIE);
    }

    @Test
    @DisplayName("Should throw an exception when calculating result for a nonexistent agenda")
    void shouldThrowExceptionWhenAgendaDoesNotExistForResult() {
        when(votingAgendaRepository.findById(agendaId))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> voteService.getVotingResult(agendaId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage(ErrorMessages.VOTING_AGENDA_NOT_FOUND);

        verifyNoInteractions(voteRepository);
    }

    private void mockAuthorizedAssociate() {
        when(associateService.getOrCreateAuthorizedAssociate(cpf))
                .thenReturn(associate);
    }
}