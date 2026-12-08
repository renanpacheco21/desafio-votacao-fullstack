
package com.db.assemblyvoting.votingagenda.service;

import com.db.assemblyvoting.common.constants.ErrorMessages;
import com.db.assemblyvoting.exception.ResourceConflictException;
import com.db.assemblyvoting.exception.ResourceNotFoundException;
import com.db.assemblyvoting.votingagenda.dto.CreateVotingAgendaRequest;
import com.db.assemblyvoting.votingagenda.dto.UpdateVotingAgendaRequest;
import com.db.assemblyvoting.votingagenda.dto.VotingAgendaResponse;
import com.db.assemblyvoting.votingagenda.model.VotingAgenda;
import com.db.assemblyvoting.votingagenda.repository.VotingAgendaRepository;
import com.db.assemblyvoting.votingsession.repository.VotingSessionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Voting Agenda Service Tests")
class VotingAgendaServiceTest {

    @Mock
    private VotingAgendaRepository votingAgendaRepository;

    @Mock
    private VotingSessionRepository votingSessionRepository;

    private VotingAgendaService votingAgendaService;

    @BeforeEach
    void setUp() {
        votingAgendaService = new VotingAgendaService(
                votingAgendaRepository,
                votingSessionRepository
        );
    }

    @Test
    @DisplayName("Should create a voting agenda successfully")
    void shouldCreateVotingAgendaSuccessfully() {

        var request = new CreateVotingAgendaRequest(
                "  Reforma do Estatuto Social da Associação  ",
                "Deliberação sobre a proposta de atualização do Estatuto Social da Associação."
        );

        when(votingAgendaRepository.save(any(VotingAgenda.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var result = votingAgendaService.createAgenda(request);

        assertThat(result.id()).isNotNull();
        assertThat(result.title()).isEqualTo(request.title().trim());
        assertThat(result.description()).isEqualTo(request.description());
        assertThat(result.createdAt()).isNotNull();

        verify(votingAgendaRepository).save(any(VotingAgenda.class));
        verifyNoInteractions(votingSessionRepository);
    }

    @Test
    @DisplayName("Should return a voting agenda when ID exists")
    void shouldReturnVotingAgendaWhenIdExists() {

        var agendaId = UUID.randomUUID();

        var agenda = new VotingAgenda();
        agenda.setId(agendaId);
        agenda.setTitle("Reforma do Estatuto Social da Associação");
        agenda.setDescription("Deliberação sobre a atualização do Estatuto Social.");
        agenda.setCreatedAt(Instant.now());

        when(votingAgendaRepository.findById(agendaId))
                .thenReturn(Optional.of(agenda));

        var result = votingAgendaService.getAgendaById(agendaId);

        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(agendaId);
        assertThat(result.title()).isEqualTo(agenda.getTitle());
        assertThat(result.description()).isEqualTo(agenda.getDescription());
        assertThat(result.createdAt()).isEqualTo(agenda.getCreatedAt());

        verify(votingAgendaRepository).findById(agendaId);
        verifyNoInteractions(votingSessionRepository);
    }

    @Test
    @DisplayName("Should throw exception when voting agenda does not exist")
    void shouldThrowExceptionWhenVotingAgendaDoesNotExist() {

        var agendaId = UUID.randomUUID();

        when(votingAgendaRepository.findById(agendaId))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> votingAgendaService.getAgendaById(agendaId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage(ErrorMessages.VOTING_AGENDA_NOT_FOUND);

        verify(votingAgendaRepository).findById(agendaId);
        verifyNoInteractions(votingSessionRepository);
    }

    @Test
    @DisplayName("Should return voting agendas with pagination")
    void shouldReturnVotingAgendasWithPagination() {

        var agenda1 = new VotingAgenda();
        agenda1.setId(UUID.randomUUID());
        agenda1.setTitle("Reforma do Estatuto");
        agenda1.setDescription("Atualização do estatuto social.");
        agenda1.setCreatedAt(Instant.now());

        var agenda2 = new VotingAgenda();
        agenda2.setId(UUID.randomUUID());
        agenda2.setTitle("Prestação de Contas");
        agenda2.setDescription("Aprovação das contas anuais.");
        agenda2.setCreatedAt(Instant.now());

        var pageable = PageRequest.of(0, 10);

        var agendaPage = new PageImpl<>(
                List.of(agenda1, agenda2),
                pageable,
                2
        );

        when(votingAgendaRepository.findAll(pageable))
                .thenReturn(agendaPage);

        var result = votingAgendaService.getAllAgendas(pageable);

        assertThat(result.content()).hasSize(2);
        assertThat(result.content())
                .extracting(VotingAgendaResponse::title)
                .containsExactly(
                        agenda1.getTitle(),
                        agenda2.getTitle()
                );

        assertThat(result.page()).isZero();
        assertThat(result.size()).isEqualTo(10);
        assertThat(result.totalElements()).isEqualTo(2);
        assertThat(result.totalPages()).isEqualTo(1);
        assertThat(result.first()).isTrue();
        assertThat(result.last()).isTrue();

        verify(votingAgendaRepository).findAll(pageable);
        verifyNoInteractions(votingSessionRepository);
    }

    @Test
    @DisplayName("Should return an empty page when no voting agendas exist")
    void shouldReturnEmptyPageWhenNoVotingAgendasExist() {

        var pageable = PageRequest.of(0, 10);

        when(votingAgendaRepository.findAll(pageable))
                .thenReturn(Page.empty(pageable));

        var result = votingAgendaService.getAllAgendas(pageable);

        assertThat(result.content()).isEmpty();
        assertThat(result.totalElements()).isZero();
        assertThat(result.totalPages()).isZero();
        assertThat(result.first()).isTrue();
        assertThat(result.last()).isTrue();

        verify(votingAgendaRepository).findAll(pageable);
        verifyNoInteractions(votingSessionRepository);
    }

    @Test
    @DisplayName("Should update a voting agenda successfully when no sessions exist")
    void shouldUpdateVotingAgendaSuccessfullyWhenNoSessionsExist() {

        var agendaId = UUID.randomUUID();
        var createdAt = Instant.parse("2026-01-01T10:00:00Z");

        var agenda = new VotingAgenda();
        agenda.setId(agendaId);
        agenda.setTitle("Old title");
        agenda.setDescription("Old description");
        agenda.setCreatedAt(createdAt);

        var request = new UpdateVotingAgendaRequest(
                "Reforma do Estatuto Social da Associação",
                "Atualização das regras do Estatuto Social."
        );

        when(votingAgendaRepository.findById(agendaId))
                .thenReturn(Optional.of(agenda));

        when(votingSessionRepository.existsByAgendaId(agendaId))
                .thenReturn(false);

        when(votingAgendaRepository.save(any(VotingAgenda.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var result = votingAgendaService.updateAgenda(agendaId, request);

        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(agendaId);
        assertThat(result.title()).isEqualTo(request.title());
        assertThat(result.description()).isEqualTo(request.description());
        assertThat(result.createdAt()).isEqualTo(createdAt);
        assertThat(result.updatedAt()).isNotNull();
        assertThat(result.updatedAt()).isAfter(createdAt);

        verify(votingAgendaRepository).findById(agendaId);
        verify(votingSessionRepository).existsByAgendaId(agendaId);
        verify(votingAgendaRepository).save(any(VotingAgenda.class));
    }

    @Test
    @DisplayName("Should throw exception when updating a non-existing voting agenda")
    void shouldThrowExceptionWhenUpdatingNonExistingVotingAgenda() {

        var agendaId = UUID.randomUUID();

        var request = new UpdateVotingAgendaRequest(
                "Reforma do Estatuto",
                "Atualização do Estatuto Social."
        );

        when(votingAgendaRepository.findById(agendaId))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                votingAgendaService.updateAgenda(agendaId, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage(ErrorMessages.VOTING_AGENDA_NOT_FOUND);

        verify(votingAgendaRepository).findById(agendaId);
        verify(votingAgendaRepository, never()).save(any());
        verifyNoInteractions(votingSessionRepository);
    }

    @Test
    @DisplayName("Should reject update when voting agenda has associated sessions")
    void shouldRejectUpdateWhenVotingAgendaHasAssociatedSessions() {

        var agendaId = UUID.randomUUID();

        var agenda = new VotingAgenda();
        agenda.setId(agendaId);
        agenda.setTitle("Old title");
        agenda.setDescription("Old description");
        agenda.setCreatedAt(Instant.now());

        var request = new UpdateVotingAgendaRequest(
                "Reforma do Estatuto",
                "Atualização do Estatuto Social."
        );

        when(votingAgendaRepository.findById(agendaId))
                .thenReturn(Optional.of(agenda));

        when(votingSessionRepository.existsByAgendaId(agendaId))
                .thenReturn(true);

        assertThatThrownBy(() ->
                votingAgendaService.updateAgenda(agendaId, request))
                .isInstanceOf(ResourceConflictException.class)
                .hasMessage(ErrorMessages.VOTING_AGENDA_HAS_SESSIONS);

        verify(votingAgendaRepository).findById(agendaId);
        verify(votingSessionRepository).existsByAgendaId(agendaId);
        verify(votingAgendaRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should delete a voting agenda successfully when no sessions exist")
    void shouldDeleteVotingAgendaSuccessfullyWhenNoSessionsExist() {

        var agendaId = UUID.randomUUID();

        var agenda = new VotingAgenda();
        agenda.setId(agendaId);
        agenda.setTitle("Reforma do Estatuto");
        agenda.setDescription("Atualização do Estatuto Social.");
        agenda.setCreatedAt(Instant.now());

        when(votingAgendaRepository.findById(agendaId))
                .thenReturn(Optional.of(agenda));

        when(votingSessionRepository.existsByAgendaId(agendaId))
                .thenReturn(false);

        votingAgendaService.deleteAgenda(agendaId);

        verify(votingAgendaRepository).findById(agendaId);
        verify(votingSessionRepository).existsByAgendaId(agendaId);
        verify(votingAgendaRepository).delete(agenda);

        verify(votingAgendaRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw exception when deleting a non-existing voting agenda")
    void shouldThrowExceptionWhenDeletingNonExistingVotingAgenda() {

        var agendaId = UUID.randomUUID();

        when(votingAgendaRepository.findById(agendaId))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> votingAgendaService.deleteAgenda(agendaId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage(ErrorMessages.VOTING_AGENDA_NOT_FOUND);

        verify(votingAgendaRepository).findById(agendaId);
        verify(votingAgendaRepository, never()).delete(any());
        verifyNoInteractions(votingSessionRepository);
    }

    @Test
    @DisplayName("Should reject deletion when voting agenda has associated sessions")
    void shouldRejectDeletionWhenVotingAgendaHasAssociatedSessions() {

        var agendaId = UUID.randomUUID();

        var agenda = new VotingAgenda();
        agenda.setId(agendaId);
        agenda.setTitle("Reforma do Estatuto");
        agenda.setDescription("Atualização do Estatuto Social.");
        agenda.setCreatedAt(Instant.now());

        when(votingAgendaRepository.findById(agendaId))
                .thenReturn(Optional.of(agenda));

        when(votingSessionRepository.existsByAgendaId(agendaId))
                .thenReturn(true);

        assertThatThrownBy(() -> votingAgendaService.deleteAgenda(agendaId))
                .isInstanceOf(ResourceConflictException.class);

        verify(votingAgendaRepository).findById(agendaId);
        verify(votingSessionRepository).existsByAgendaId(agendaId);
        verify(votingAgendaRepository, never()).delete(any());
    }

}