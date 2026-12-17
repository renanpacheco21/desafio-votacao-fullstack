package com.db.assemblyvoting.vote.service;

import com.db.assemblyvoting.associate.service.AssociateService;
import com.db.assemblyvoting.common.constants.ErrorMessages;
import com.db.assemblyvoting.common.utils.TestDataFactory;
import com.db.assemblyvoting.exception.ResourceNotFoundException;
import com.db.assemblyvoting.vote.dto.CastVoteRequest;
import com.db.assemblyvoting.vote.dto.VoteResponse;
import com.db.assemblyvoting.vote.enums.VoteChoice;
import com.db.assemblyvoting.vote.enums.VotingResult;
import com.db.assemblyvoting.vote.repository.VoteRepository;
import com.db.assemblyvoting.votingagenda.model.VotingAgenda;
import com.db.assemblyvoting.votingagenda.repository.VotingAgendaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VoteServiceTest {

    @Mock
    private VoteRepository voteRepository;

    @Mock
    private VotingAgendaRepository votingAgendaRepository;

    @Mock
    private AssociateService associateService;

    @Mock
    private VotePersistenceService votePersistenceService;

    @InjectMocks
    private VoteService voteService;

    private UUID agendaId;
    private UUID sessionId;
    private UUID associateId;
    private UUID voteId;
    private String cpf;
    private VotingAgenda agenda;

    @BeforeEach
    void setUp() {
        agendaId = UUID.randomUUID();
        sessionId = UUID.randomUUID();
        associateId = UUID.randomUUID();
        voteId = UUID.randomUUID();
        cpf = TestDataFactory.generateValidCpf();

        agenda = new VotingAgenda();
        agenda.setId(agendaId);
    }

    @Test
    @DisplayName("Should cast a vote successfully")
    void shouldCastVoteSuccessfully() {
        var request = new CastVoteRequest(cpf, VoteChoice.YES);
        var createdAt = Instant.now();

        var expectedResponse = new VoteResponse(
                voteId,
                agendaId,
                sessionId,
                associateId,
                VoteChoice.YES,
                createdAt
        );

        when(votePersistenceService.castVote(agendaId, sessionId, request))
                .thenReturn(expectedResponse);

        var response = voteService.castVote(agendaId, sessionId, request);

        assertThat(response).isEqualTo(expectedResponse);

        verify(associateService).validateCpfEligibility(cpf);
        verify(votePersistenceService).castVote(agendaId, sessionId, request);
        verifyNoInteractions(voteRepository, votingAgendaRepository);
    }

    @Test
    @DisplayName("Should not persist a vote when associate is not eligible")
    void shouldNotPersistVoteWhenAssociateIsNotEligible() {
        var request = new CastVoteRequest(cpf, VoteChoice.YES);

        doThrow(new ResourceNotFoundException(ErrorMessages.ASSOCIATE_NOT_ELIGIBLE))
                .when(associateService)
                .validateCpfEligibility(cpf);

        assertThatThrownBy(() -> voteService.castVote(agendaId, sessionId, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage(ErrorMessages.ASSOCIATE_NOT_ELIGIBLE);

        verify(associateService).validateCpfEligibility(cpf);
        verifyNoInteractions(votePersistenceService);
        verifyNoInteractions(voteRepository, votingAgendaRepository);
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
}