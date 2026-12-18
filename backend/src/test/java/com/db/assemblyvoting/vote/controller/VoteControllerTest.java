package com.db.assemblyvoting.vote.controller;

import com.db.assemblyvoting.api.v1.vote.controller.VoteController;
import com.db.assemblyvoting.api.v1.vote.dto.CastVoteRequest;
import com.db.assemblyvoting.common.constants.ErrorMessages;
import com.db.assemblyvoting.common.utils.TestDataFactory;
import com.db.assemblyvoting.exception.ResourceConflictException;
import com.db.assemblyvoting.exception.ResourceNotFoundException;
import com.db.assemblyvoting.vote.application.command.CastVoteCommand;
import com.db.assemblyvoting.vote.application.result.VoteResult;
import com.db.assemblyvoting.vote.application.result.VotingResultSummary;
import com.db.assemblyvoting.vote.enums.VoteChoice;
import com.db.assemblyvoting.vote.enums.VotingResult;
import com.db.assemblyvoting.vote.service.VoteService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(VoteController.class)
class VoteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private VoteService voteService;

    @Test
    @DisplayName("Should cast a vote successfully")
    void shouldCastVoteSuccessfully() throws Exception {
        var agendaId = UUID.randomUUID();
        var sessionId = UUID.randomUUID();
        var associateId = UUID.randomUUID();
        var cpf = TestDataFactory.generateValidCpf();
        var createdAt = Instant.now();

        var request = new CastVoteRequest(cpf, VoteChoice.YES);

        var result = new VoteResult(
                UUID.randomUUID(),
                agendaId,
                sessionId,
                associateId,
                VoteChoice.YES,
                createdAt
        );

        when(voteService.castVote(eq(agendaId), eq(sessionId), any(CastVoteCommand.class)))
                .thenReturn(result);

        mockMvc.perform(post(
                        "/api/v1/agendas/{agendaId}/sessions/{sessionId}/votes",
                        agendaId,
                        sessionId
                )
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.agendaId").value(agendaId.toString()))
                .andExpect(jsonPath("$.sessionId").value(sessionId.toString()))
                .andExpect(jsonPath("$.associateId").value(associateId.toString()))
                .andExpect(jsonPath("$.choice").value("YES"));

        var commandCaptor = org.mockito.ArgumentCaptor.forClass(CastVoteCommand.class);

        verify(voteService).castVote(eq(agendaId), eq(sessionId), commandCaptor.capture());

        var command = commandCaptor.getValue();

        assertThat(command.cpf()).isEqualTo(cpf);
        assertThat(command.choice()).isEqualTo(VoteChoice.YES);
    }

    @Test
    @DisplayName("Should reject a vote request without CPF")
    void shouldRejectVoteWithoutCpf() throws Exception {
        var sessionId = UUID.randomUUID();
        var agendaId = UUID.randomUUID();

        var request = """
                {
                    "choice": "YES"
                }
                """;

        mockMvc.perform(post(
                        "/api/v1/agendas/{agendaId}/sessions/{sessionId}/votes",
                        agendaId,
                        sessionId
                )
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(voteService);
    }

    @Test
    @DisplayName("Should reject a vote request without choice")
    void shouldRejectVoteWithoutChoice() throws Exception {
        var sessionId = UUID.randomUUID();
        var agendaId = UUID.randomUUID();

        var request = """
                {
                    "cpf": "12345678901"
                }
                """;

        mockMvc.perform(post(
                        "/api/v1/agendas/{agendaId}/sessions/{sessionId}/votes",
                        agendaId,
                        sessionId
                )
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(voteService);
    }

    @Test
    @DisplayName("Should return voting result successfully")
    void shouldReturnVotingResultSuccessfully() throws Exception {
        var agendaId = UUID.randomUUID();

        var summary = new VotingResultSummary(
                agendaId,
                8L,
                3L,
                11L,
                VotingResult.APPROVED
        );

        when(voteService.getVotingResult(agendaId))
                .thenReturn(summary);

        mockMvc.perform(get("/api/v1/agendas/{agendaId}/result", agendaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.agendaId").value(agendaId.toString()))
                .andExpect(jsonPath("$.yesVotes").value(8))
                .andExpect(jsonPath("$.noVotes").value(3))
                .andExpect(jsonPath("$.totalVotes").value(11))
                .andExpect(jsonPath("$.result").value("APPROVED"));

        verify(voteService).getVotingResult(agendaId);
    }

    @Test
    @DisplayName("Should return rejected result when no votes are greater")
    void shouldReturnRejectedResultSuccessfully() throws Exception {
        var agendaId = UUID.randomUUID();

        var summary = new VotingResultSummary(
                agendaId,
                2L,
                7L,
                9L,
                VotingResult.REJECTED
        );

        when(voteService.getVotingResult(agendaId))
                .thenReturn(summary);

        mockMvc.perform(get("/api/v1/agendas/{agendaId}/result", agendaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value("REJECTED"))
                .andExpect(jsonPath("$.totalVotes").value(9));
    }

    @Test
    @DisplayName("Should return tie when voting result is tied")
    void shouldReturnTieResultSuccessfully() throws Exception {
        var agendaId = UUID.randomUUID();

        var summary = new VotingResultSummary(
                agendaId,
                5L,
                5L,
                10L,
                VotingResult.TIE
        );

        when(voteService.getVotingResult(agendaId))
                .thenReturn(summary);

        mockMvc.perform(get("/api/v1/agendas/{agendaId}/result", agendaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value("TIE"))
                .andExpect(jsonPath("$.totalVotes").value(10));
    }

    @Test
    @DisplayName("Should return not found when agenda does not exist")
    void shouldReturnNotFoundWhenAgendaDoesNotExist() throws Exception {
        var agendaId = UUID.randomUUID();

        when(voteService.getVotingResult(agendaId))
                .thenThrow(new ResourceNotFoundException(ErrorMessages.VOTING_AGENDA_NOT_FOUND));

        mockMvc.perform(get("/api/v1/agendas/{agendaId}/result", agendaId))
                .andExpect(status().isNotFound());

        verify(voteService).getVotingResult(agendaId);
    }

    @Test
    @DisplayName("Should return conflict when associate has already voted")
    void shouldReturnConflictWhenAssociateHasAlreadyVoted() throws Exception {
        var agendaId = UUID.randomUUID();
        var sessionId = UUID.randomUUID();
        var cpf = TestDataFactory.generateValidCpf();

        var request = new CastVoteRequest(cpf, VoteChoice.YES);

        when(voteService.castVote(eq(agendaId), eq(sessionId), any(CastVoteCommand.class)))
                .thenThrow(new ResourceConflictException(ErrorMessages.ASSOCIATE_ALREADY_VOTED));

        mockMvc.perform(post(
                        "/api/v1/agendas/{agendaId}/sessions/{sessionId}/votes",
                        agendaId,
                        sessionId
                )
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());

        verify(voteService).castVote(eq(agendaId), eq(sessionId), any(CastVoteCommand.class));
    }
}