package com.db.assemblyvoting.vote.service;

import com.db.assemblyvoting.associate.service.AssociateService;
import com.db.assemblyvoting.common.constants.ErrorMessages;
import com.db.assemblyvoting.common.utils.TestDataFactory;
import com.db.assemblyvoting.exception.ResourceNotFoundException;
import com.db.assemblyvoting.vote.application.command.CastVoteCommand;
import com.db.assemblyvoting.vote.application.result.VoteResult;
import com.db.assemblyvoting.vote.application.result.VotingResultSummary;
import com.db.assemblyvoting.vote.enums.VoteChoice;
import com.db.assemblyvoting.vote.enums.VotingResult;
import com.db.assemblyvoting.vote.repository.VoteRepository;
import com.db.assemblyvoting.votingagenda.repository.VotingAgendaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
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

    @BeforeEach
    void setUp() {
        agendaId = UUID.randomUUID();
        sessionId = UUID.randomUUID();
        associateId = UUID.randomUUID();
        voteId = UUID.randomUUID();
        cpf = TestDataFactory.generateValidCpf();
    }

    @Test
    @DisplayName("Should cast a vote successfully")
    void shouldCastVoteSuccessfully() {
        var command = new CastVoteCommand(cpf, VoteChoice.YES);
        var createdAt = Instant.now();

        var expectedResult = new VoteResult(
                voteId,
                agendaId,
                sessionId,
                associateId,
                VoteChoice.YES,
                createdAt
        );

        when(votePersistenceService.castVote(agendaId, sessionId, command))
                .thenReturn(expectedResult);

        var result = voteService.castVote(agendaId, sessionId, command);

        assertThat(result).isEqualTo(expectedResult);

        verify(associateService).validateCpfEligibility(cpf);
        verify(votePersistenceService).castVote(agendaId, sessionId, command);
        verifyNoInteractions(voteRepository, votingAgendaRepository);
    }

    @Test
    @DisplayName("Should not persist a vote when associate is not eligible")
    void shouldNotPersistVoteWhenAssociateIsNotEligible() {
        var command = new CastVoteCommand(cpf, VoteChoice.YES);

        doThrow(new ResourceNotFoundException(ErrorMessages.ASSOCIATE_NOT_ELIGIBLE))
                .when(associateService)
                .validateCpfEligibility(cpf);

        assertThatThrownBy(() -> voteService.castVote(agendaId, sessionId, command))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage(ErrorMessages.ASSOCIATE_NOT_ELIGIBLE);

        verify(associateService).validateCpfEligibility(cpf);
        verifyNoInteractions(votePersistenceService);
        verifyNoInteractions(voteRepository, votingAgendaRepository);
    }

    @Test
    @DisplayName("Should return approved result when yes votes are greater")
    void shouldReturnApprovedResultWhenYesVotesAreGreater() {
        when(votingAgendaRepository.existsById(agendaId)).thenReturn(true);
        when(voteRepository.countByAgendaIdAndChoice(agendaId, VoteChoice.YES))
                .thenReturn(8L);
        when(voteRepository.countByAgendaIdAndChoice(agendaId, VoteChoice.NO))
                .thenReturn(3L);

        VotingResultSummary expectedResult = new VotingResultSummary(agendaId, 8L, 3L, 11L, VotingResult.APPROVED);

        var result = voteService.getVotingResult(agendaId);

        assertThat(result).isEqualTo(expectedResult);
    }

    @Test
    @DisplayName("Should return rejected result when no votes are greater")
    void shouldReturnRejectedResultWhenNoVotesAreGreater() {
        when(votingAgendaRepository.existsById(agendaId)).thenReturn(true);
        when(voteRepository.countByAgendaIdAndChoice(agendaId, VoteChoice.YES))
                .thenReturn(2L);
        when(voteRepository.countByAgendaIdAndChoice(agendaId, VoteChoice.NO))
                .thenReturn(7L);

        VotingResultSummary expectedResult = new VotingResultSummary(agendaId, 2L, 7L, 9L, VotingResult.REJECTED);

        var result = voteService.getVotingResult(agendaId);

        assertThat(result).isEqualTo(expectedResult);
    }

    @Test
    @DisplayName("Should return tie when yes and no votes are equal")
    void shouldReturnTieWhenVotesAreEqual() {
        when(votingAgendaRepository.existsById(agendaId)).thenReturn(true);
        when(voteRepository.countByAgendaIdAndChoice(agendaId, VoteChoice.YES))
                .thenReturn(5L);
        when(voteRepository.countByAgendaIdAndChoice(agendaId, VoteChoice.NO))
                .thenReturn(5L);

        VotingResultSummary expectedResult = new VotingResultSummary(agendaId, 5L, 5L, 10L, VotingResult.TIE);

        var result = voteService.getVotingResult(agendaId);

        assertThat(result).isEqualTo(expectedResult);
    }

    @Test
    @DisplayName("Should return tie when there are no votes")
    void shouldReturnTieWhenThereAreNoVotes() {
        when(votingAgendaRepository.existsById(agendaId)).thenReturn(true);
        when(voteRepository.countByAgendaIdAndChoice(agendaId, VoteChoice.YES))
                .thenReturn(0L);
        when(voteRepository.countByAgendaIdAndChoice(agendaId, VoteChoice.NO))
                .thenReturn(0L);

        VotingResultSummary expectedResult = new VotingResultSummary(agendaId, 0L, 0L, 0L, VotingResult.TIE);

        var result = voteService.getVotingResult(agendaId);

        assertThat(result).isEqualTo(expectedResult);
    }

    @Test
    @DisplayName("Should throw an exception when calculating result for a nonexistent agenda")
    void shouldThrowExceptionWhenAgendaDoesNotExistForResult() {
        when(votingAgendaRepository.existsById(agendaId)).thenReturn(false);

        assertThatThrownBy(() -> voteService.getVotingResult(agendaId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage(ErrorMessages.VOTING_AGENDA_NOT_FOUND);

        verifyNoInteractions(voteRepository);
    }
}