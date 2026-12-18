package com.db.assemblyvoting.votingsession.controller;

import com.db.assemblyvoting.api.v1.votingsession.controller.VotingSessionController;
import com.db.assemblyvoting.api.v1.votingsession.dto.OpenVotingSessionRequest;
import com.db.assemblyvoting.common.constants.ErrorMessages;
import com.db.assemblyvoting.exception.ResourceNotFoundException;
import com.db.assemblyvoting.votingsession.application.command.OpenVotingSessionCommand;
import com.db.assemblyvoting.votingsession.application.result.VotingSessionResult;
import com.db.assemblyvoting.votingsession.enums.VotingSessionStatus;
import com.db.assemblyvoting.votingsession.service.VotingSessionService;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(VotingSessionController.class)
class VotingSessionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private VotingSessionService votingSessionService;

    @Test
    @DisplayName("Should open a voting session successfully")
    void shouldOpenVotingSessionSuccessfully() throws Exception {
        var agendaId = UUID.randomUUID();
        var sessionId = UUID.randomUUID();
        var now = Instant.now();

        var request = new OpenVotingSessionRequest(5);

        var result = new VotingSessionResult(
                sessionId,
                agendaId,
                now,
                now.plusSeconds(300),
                VotingSessionStatus.OPEN,
                now
        );

        when(votingSessionService.openVotingSession(
                eq(agendaId),
                any(OpenVotingSessionCommand.class)
        )).thenReturn(result);

        mockMvc.perform(post("/api/v1/agendas/{agendaId}/sessions", agendaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(sessionId.toString()))
                .andExpect(jsonPath("$.agendaId").value(agendaId.toString()))
                .andExpect(jsonPath("$.status").value("OPEN"));

        verify(votingSessionService).openVotingSession(
                eq(agendaId),
                any(OpenVotingSessionCommand.class)
        );
    }

    @Test
    @DisplayName("Should reject a session with an invalid duration")
    void shouldRejectInvalidSessionDuration() throws Exception {
        var agendaId = UUID.randomUUID();
        var request = new OpenVotingSessionRequest(0);

        mockMvc.perform(post("/api/v1/agendas/{agendaId}/sessions", agendaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(votingSessionService);
    }

    @Test
    @DisplayName("Should retrieve a voting session successfully")
    void shouldGetVotingSessionSuccessfully() throws Exception {
        var agendaId = UUID.randomUUID();
        var sessionId = UUID.randomUUID();
        var now = Instant.now();

        var result = new VotingSessionResult(
                sessionId,
                agendaId,
                now,
                now.plusSeconds(300),
                VotingSessionStatus.OPEN,
                now
        );

        when(votingSessionService.getVotingSession(agendaId, sessionId))
                .thenReturn(result);

        mockMvc.perform(get(
                        "/api/v1/agendas/{agendaId}/sessions/{sessionId}",
                        agendaId,
                        sessionId
                ))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(sessionId.toString()))
                .andExpect(jsonPath("$.agendaId").value(agendaId.toString()))
                .andExpect(jsonPath("$.status").value("OPEN"));

        verify(votingSessionService).getVotingSession(agendaId, sessionId);
    }

    @Test
    @DisplayName("Should return not found when the voting session does not exist")
    void shouldReturnNotFoundWhenSessionDoesNotExist() throws Exception {
        var agendaId = UUID.randomUUID();
        var sessionId = UUID.randomUUID();

        when(votingSessionService.getVotingSession(agendaId, sessionId))
                .thenThrow(new ResourceNotFoundException(ErrorMessages.VOTING_SESSION_NOT_FOUND));

        mockMvc.perform(get(
                        "/api/v1/agendas/{agendaId}/sessions/{sessionId}",
                        agendaId,
                        sessionId
                ))
                .andExpect(status().isNotFound());

        verify(votingSessionService).getVotingSession(agendaId, sessionId);
    }

    @Test
    @DisplayName("Should retrieve the voting session history successfully")
    void shouldGetVotingSessionHistorySuccessfully() throws Exception {
        var agendaId = UUID.randomUUID();
        var sessionId = UUID.randomUUID();
        var now = Instant.now();

        var result = new VotingSessionResult(
                sessionId,
                agendaId,
                now,
                now.plusSeconds(300),
                VotingSessionStatus.CLOSED,
                now
        );

        when(votingSessionService.getVotingSessionHistory(agendaId))
                .thenReturn(List.of(result));

        mockMvc.perform(get("/api/v1/agendas/{agendaId}/sessions", agendaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(sessionId.toString()))
                .andExpect(jsonPath("$[0].agendaId").value(agendaId.toString()))
                .andExpect(jsonPath("$[0].status").value("CLOSED"));

        verify(votingSessionService).getVotingSessionHistory(agendaId);
    }

    @Test
    @DisplayName("Should return not found when retrieving history for a non-existing agenda")
    void shouldReturnNotFoundWhenAgendaDoesNotExistForHistory() throws Exception {
        var agendaId = UUID.randomUUID();

        when(votingSessionService.getVotingSessionHistory(agendaId))
                .thenThrow(new ResourceNotFoundException(ErrorMessages.VOTING_AGENDA_NOT_FOUND));

        mockMvc.perform(get("/api/v1/agendas/{agendaId}/sessions", agendaId))
                .andExpect(status().isNotFound());

        verify(votingSessionService).getVotingSessionHistory(agendaId);
    }
}