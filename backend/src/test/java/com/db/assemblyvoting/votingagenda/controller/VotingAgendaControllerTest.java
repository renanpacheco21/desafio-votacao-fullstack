package com.db.assemblyvoting.votingagenda.controller;

import com.db.assemblyvoting.api.v1.votingagenda.controller.VotingAgendaController;
import com.db.assemblyvoting.api.v1.votingagenda.dto.CreateVotingAgendaRequest;
import com.db.assemblyvoting.api.v1.votingagenda.dto.UpdateVotingAgendaRequest;
import com.db.assemblyvoting.common.constants.ErrorMessages;
import com.db.assemblyvoting.exception.GlobalExceptionHandler;
import com.db.assemblyvoting.exception.ResourceConflictException;
import com.db.assemblyvoting.exception.ResourceNotFoundException;
import com.db.assemblyvoting.votingagenda.application.command.CreateVotingAgendaCommand;
import com.db.assemblyvoting.votingagenda.application.command.UpdateVotingAgendaCommand;
import com.db.assemblyvoting.votingagenda.application.result.VotingAgendaResult;
import com.db.assemblyvoting.votingagenda.service.VotingAgendaService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(VotingAgendaController.class)
@Import(GlobalExceptionHandler.class)
@DisplayName("Voting Agenda Controller Tests")
class VotingAgendaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private VotingAgendaService votingAgendaService;

    @Test
    @DisplayName("Should return 201 when creating a voting agenda successfully")
    void shouldReturnCreatedWhenCreatingVotingAgendaSuccessfully() throws Exception {

        var agendaId = UUID.randomUUID();
        var createdAt = Instant.parse("2026-12-07T12:00:00Z");

        var request = new CreateVotingAgendaRequest(
                "Pauta geral título",
                "Descrição da pauta e votação"
        );

        var result = new VotingAgendaResult(
                agendaId,
                request.title(),
                request.description(),
                createdAt,
                null
        );

        when(votingAgendaService.createAgenda(any(CreateVotingAgendaCommand.class)))
                .thenReturn(result);

        mockMvc.perform(post("/api/v1/agendas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(agendaId.toString()))
                .andExpect(jsonPath("$.title").value(request.title()))
                .andExpect(jsonPath("$.description").value(request.description()));

        var captor = ArgumentCaptor.forClass(CreateVotingAgendaCommand.class);
        verify(votingAgendaService).createAgenda(captor.capture());

        var capturedCommand = captor.getValue();
        assertThat(capturedCommand.title()).isEqualTo(request.title());
        assertThat(capturedCommand.description()).isEqualTo(request.description());
    }

    @Test
    @DisplayName("Should return 400 when the agenda title is empty")
    void shouldReturnBadRequestWhenTitleIsBlank() throws Exception {

        var request = new CreateVotingAgendaRequest(
                "",
                "Descrição da pauta"
        );

        mockMvc.perform(post("/api/v1/agendas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verifyNoInteractions(votingAgendaService);
    }

    @Test
    @DisplayName("Should return 400 when title exceeds 200 characters")
    void shouldReturnBadRequestWhenTitleExceedsMaximumLength() throws Exception {

        var request = new CreateVotingAgendaRequest(
                "A".repeat(201),
                "Descrição da pauta"
        );

        mockMvc.perform(post("/api/v1/agendas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verifyNoInteractions(votingAgendaService);
    }

    @Test
    @DisplayName("Should return 400 when title has space character only")
    void shouldReturnBadRequestWhenTitleHasSpaceOnly() throws Exception {

        var request = new CreateVotingAgendaRequest(
                " ",
                "Descrição da pauta"
        );

        mockMvc.perform(post("/api/v1/agendas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verifyNoInteractions(votingAgendaService);
    }

    @Test
    @DisplayName("Should return 400 when description exceeds 5000 characters")
    void shouldReturnBadRequestWhenDescriptionExceedsMaximumLength() throws Exception {

        var request = new CreateVotingAgendaRequest(
                "Titulo da pauta",
                "D".repeat(5001)
        );

        mockMvc.perform(post("/api/v1/agendas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verifyNoInteractions(votingAgendaService);
    }

    @Test
    @DisplayName("Should return 201 when title has 200 and description has 5000 characters")
    void shouldReturnCreatedWhenTitleAndDescriptionAreAtMaximumLength() throws Exception {

        var agendaId = UUID.randomUUID();
        var createdAt = Instant.parse("2026-12-07T12:00:00Z");

        var request = new CreateVotingAgendaRequest(
                "T".repeat(200),
                "D".repeat(5000)
        );

        var result = new VotingAgendaResult(
                agendaId,
                request.title(),
                request.description(),
                createdAt,
                null
        );

        when(votingAgendaService.createAgenda(any(CreateVotingAgendaCommand.class)))
                .thenReturn(result);

        mockMvc.perform(post("/api/v1/agendas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(agendaId.toString()))
                .andExpect(jsonPath("$.title").value(request.title()))
                .andExpect(jsonPath("$.description").value(request.description()));
    }

    @Test
    @DisplayName("Should return 201 when description is null")
    void shouldReturnCreatedWhenDescriptionIsNull() throws Exception {

        var agendaId = UUID.randomUUID();
        var createdAt = Instant.parse("2026-12-07T12:00:00Z");

        var request = new CreateVotingAgendaRequest(
                "T".repeat(200),
                null
        );

        var result = new VotingAgendaResult(
                agendaId,
                request.title(),
                request.description(),
                createdAt,
                null
        );

        when(votingAgendaService.createAgenda(any(CreateVotingAgendaCommand.class)))
                .thenReturn(result);

        mockMvc.perform(post("/api/v1/agendas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(agendaId.toString()))
                .andExpect(jsonPath("$.title").value(request.title()))
                .andExpect(jsonPath("$.description").value(request.description()));
    }

    @Test
    @DisplayName("Should capture the original title and description sent to the service")
    void shouldSendOriginalTitleAndDescriptionToServiceWhenCreatingVotingAgenda() throws Exception {

        var agendaId = UUID.randomUUID();
        var createdAt = Instant.parse("2026-12-07T12:00:00Z");

        var request = new CreateVotingAgendaRequest(
                " Pauta geral título com espaço ",
                "Descrição da pauta e votação"
        );

        var result = new VotingAgendaResult(
                agendaId,
                request.title(),
                request.description(),
                createdAt,
                null
        );

        when(votingAgendaService.createAgenda(any(CreateVotingAgendaCommand.class)))
                .thenReturn(result);

        mockMvc.perform(post("/api/v1/agendas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(agendaId.toString()))
                .andExpect(jsonPath("$.title").value(request.title()))
                .andExpect(jsonPath("$.description").value(request.description()));

        var captor = ArgumentCaptor.forClass(CreateVotingAgendaCommand.class);
        verify(votingAgendaService, times(1)).createAgenda(captor.capture());

        var capturedCommand = captor.getValue();
        assertThat(capturedCommand.title()).isEqualTo(request.title());
        assertThat(capturedCommand.description()).isEqualTo(request.description());
    }

    @Test
    @DisplayName("Should return 200 when voting agenda exists")
    void shouldReturnOkWhenVotingAgendaExists() throws Exception {

        var agendaId = UUID.randomUUID();
        var createdAt = Instant.parse("2026-12-07T12:00:00Z");

        var result = new VotingAgendaResult(
                agendaId,
                "Pauta geral",
                "Descrição da pauta",
                createdAt,
                null
        );

        when(votingAgendaService.getAgendaById(agendaId))
                .thenReturn(result);

        mockMvc.perform(get("/api/v1/agendas/{id}", agendaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(agendaId.toString()))
                .andExpect(jsonPath("$.title").value(result.title()))
                .andExpect(jsonPath("$.description").value(result.description()))
                .andExpect(jsonPath("$.createdAt").value(createdAt.toString()));
    }

    @Test
    @DisplayName("Should return 404 when voting agenda does not exist")
    void shouldReturnNotFoundWhenVotingAgendaDoesNotExist() throws Exception {

        var agendaId = UUID.randomUUID();

        when(votingAgendaService.getAgendaById(agendaId))
                .thenThrow(new ResourceNotFoundException(ErrorMessages.VOTING_AGENDA_NOT_FOUND));

        mockMvc.perform(get("/api/v1/agendas/{id}", agendaId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        verify(votingAgendaService, times(1)).getAgendaById(agendaId);
    }

    @Test
    @DisplayName("Should pass the correct UUID to the service")
    void shouldPassCorrectUUIDToServiceWhenGettingVotingAgenda() throws Exception {

        var agendaId = UUID.randomUUID();
        var createdAt = Instant.parse("2026-12-07T12:00:00Z");

        var result = new VotingAgendaResult(
                agendaId,
                "Pauta geral",
                "Descrição da pauta",
                createdAt,
                null
        );

        when(votingAgendaService.getAgendaById(any(UUID.class)))
                .thenReturn(result);

        mockMvc.perform(get("/api/v1/agendas/{id}", agendaId))
                .andExpect(status().isOk());

        var captor = ArgumentCaptor.forClass(UUID.class);

        verify(votingAgendaService).getAgendaById(captor.capture());

        assertThat(captor.getValue()).isEqualTo(agendaId);
    }

    @Test
    @DisplayName("Should return 400 when UUID is malformed")
    void shouldReturnBadRequestWhenUUIDIsMalformed() throws Exception {

        mockMvc.perform(get("/api/v1/agendas/{id}", "invalid-uuid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verifyNoInteractions(votingAgendaService);
    }

    @Test
    @DisplayName("Should return 200 when listing voting agendas successfully")
    void shouldReturnOkWhenListingVotingAgendasSuccessfully() throws Exception {

        var agenda1 = new VotingAgendaResult(
                UUID.randomUUID(),
                "Reforma do Estatuto",
                "Votação sobre o estatuto",
                Instant.parse("2026-12-07T12:00:00Z"),
                null
        );

        var agenda2 = new VotingAgendaResult(
                UUID.randomUUID(),
                "Nova Diretoria",
                "Eleição da nova diretoria",
                Instant.parse("2026-12-06T12:00:00Z"),
                null
        );

        Page<VotingAgendaResult> page = new PageImpl<>(
                List.of(agenda1, agenda2),
                PageRequest.of(0, 10),
                2
        );

        when(votingAgendaService.getAllAgendas(any(Pageable.class)))
                .thenReturn(page);

        mockMvc.perform(get("/api/v1/agendas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].id").value(agenda1.id().toString()))
                .andExpect(jsonPath("$.content[0].title").value(agenda1.title()))
                .andExpect(jsonPath("$.content[1].id").value(agenda2.id().toString()))
                .andExpect(jsonPath("$.content[1].title").value(agenda2.title()))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(true));
    }

    @Test
    @DisplayName("Should return 400 when page size is zero")
    void shouldReturnBadRequestWhenPageSizeIsZero() throws Exception {

        mockMvc.perform(get("/api/v1/agendas")
                        .param("size", "0"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(votingAgendaService);
    }

    @Test
    @DisplayName("Deve atualizar uma pauta com sucesso")
    void shouldUpdateVotingAgendaSuccessfully() throws Exception {

        var agendaId = UUID.randomUUID();

        var request = new UpdateVotingAgendaRequest(
                "Pauta atualizada",
                "Descrição atualizada"
        );

        var result = new VotingAgendaResult(
                agendaId,
                request.title(),
                request.description(),
                Instant.parse("2026-12-07T12:00:00Z"),
                Instant.parse("2026-12-08T12:00:00Z")
        );

        when(votingAgendaService.updateAgenda(
                eq(agendaId),
                any(UpdateVotingAgendaCommand.class)
        )).thenReturn(result);

        mockMvc.perform(put("/api/v1/agendas/{id}", agendaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(agendaId.toString()))
                .andExpect(jsonPath("$.title").value("Pauta atualizada"))
                .andExpect(jsonPath("$.description").value("Descrição atualizada"));
    }

    @Test
    @DisplayName("Deve retornar 409 quando a pauta possuir sessões associadas")
    void shouldReturnConflictWhenVotingAgendaHasAssociatedSessions() throws Exception {

        var agendaId = UUID.randomUUID();

        var request = new UpdateVotingAgendaRequest(
                "Pauta atualizada",
                "Descrição atualizada"
        );

        when(votingAgendaService.updateAgenda(
                eq(agendaId),
                any(UpdateVotingAgendaCommand.class)
        )).thenThrow(
                new ResourceConflictException(ErrorMessages.VOTING_AGENDA_HAS_SESSIONS)
        );

        mockMvc.perform(put("/api/v1/agendas/{id}", agendaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("Deve retornar 400 quando o título atualizado estiver em branco")
    void shouldReturnBadRequestWhenTitleUpdatedIsBlank() throws Exception {

        var agendaId = UUID.randomUUID();

        var request = new UpdateVotingAgendaRequest(
                "",
                "Descrição atualizada"
        );

        mockMvc.perform(put("/api/v1/agendas/{id}", agendaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verifyNoInteractions(votingAgendaService);
    }

    @Test
    @DisplayName("Deve excluir uma pauta com sucesso")
    void shouldDeleteVotingAgendaSuccessfully() throws Exception {

        var agendaId = UUID.randomUUID();

        doNothing().when(votingAgendaService).deleteAgenda(agendaId);

        mockMvc.perform(delete("/api/v1/agendas/{id}", agendaId))
                .andExpect(status().isNoContent());

        verify(votingAgendaService, times(1)).deleteAgenda(agendaId);
    }

    @Test
    @DisplayName("Deve retornar 404 quando a pauta a ser deletada não existir")
    void shouldReturnNotFoundWhenDeleteVotingAgendaDoesNotExist() throws Exception {

        var agendaId = UUID.randomUUID();

        doThrow(new ResourceNotFoundException(ErrorMessages.VOTING_AGENDA_NOT_FOUND))
                .when(votingAgendaService).deleteAgenda(agendaId);

        mockMvc.perform(delete("/api/v1/agendas/{id}", agendaId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        verify(votingAgendaService, times(1)).deleteAgenda(agendaId);
    }

    @Test
    @DisplayName("Deve retornar 409 quando a pauta a ser deletada possuir sessões associadas")
    void shouldReturnConflictWhenDeleteVotingAgendaHasAssociatedSessions() throws Exception {

        var agendaId = UUID.randomUUID();

        doThrow(new ResourceConflictException(ErrorMessages.VOTING_AGENDA_HAS_SESSIONS))
                .when(votingAgendaService).deleteAgenda(agendaId);

        mockMvc.perform(delete("/api/v1/agendas/{id}", agendaId))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));

        verify(votingAgendaService, times(1)).deleteAgenda(agendaId);
    }
}