package com.db.assemblyvoting.votingagenda.service;

import com.db.assemblyvoting.exception.ResourceConflictException;
import com.db.assemblyvoting.exception.ResourceNotFoundException;
import com.db.assemblyvoting.votingagenda.application.command.CreateVotingAgendaCommand;
import com.db.assemblyvoting.votingagenda.application.command.UpdateVotingAgendaCommand;
import com.db.assemblyvoting.votingagenda.application.result.VotingAgendaResult;
import com.db.assemblyvoting.votingagenda.model.VotingAgenda;
import com.db.assemblyvoting.votingagenda.repository.VotingAgendaRepository;
import com.db.assemblyvoting.votingsession.repository.VotingSessionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VotingAgendaServiceTest {

    @Mock
    private VotingAgendaRepository votingAgendaRepository;

    @Mock
    private VotingSessionRepository votingSessionRepository;

    @InjectMocks
    private VotingAgendaService votingAgendaService;

    private UUID agendaId;
    private VotingAgenda agenda;

    @BeforeEach
    void setUp() {
        agendaId = UUID.randomUUID();

        agenda = new VotingAgenda();
        agenda.setId(agendaId);
        agenda.setTitle("Budget Approval");
        agenda.setDescription("Annual budget approval");
        agenda.setCreatedAt(Instant.now());
    }

    @Test
    @DisplayName("Should create voting agenda successfully")
    void shouldCreateVotingAgendaSuccessfully() {
        CreateVotingAgendaCommand command = new CreateVotingAgendaCommand(
                "Budget Approval",
                "Annual budget approval"
        );

        when(votingAgendaRepository.save(any(VotingAgenda.class)))
                .thenAnswer(invocation -> {
                    VotingAgenda savedAgenda = invocation.getArgument(0);
                    savedAgenda.setId(agendaId);
                    return savedAgenda;
                });

        VotingAgendaResult result = votingAgendaService.createAgenda(command);

        assertNotNull(result);
        assertEquals(agendaId, result.id());
        assertEquals("Budget Approval", result.title());
        assertEquals("Annual budget approval", result.description());
        assertNotNull(result.createdAt());
        assertNull(result.updatedAt());

        verify(votingAgendaRepository).save(any(VotingAgenda.class));
    }

    @Test
    @DisplayName("Should return voting agenda when ID exists")
    void shouldReturnVotingAgendaWhenIdExists() {
        when(votingAgendaRepository.findById(agendaId))
                .thenReturn(Optional.of(agenda));

        VotingAgendaResult result = votingAgendaService.getAgendaById(agendaId);

        assertNotNull(result);
        assertEquals(agendaId, result.id());
        assertEquals("Budget Approval", result.title());
        assertEquals("Annual budget approval", result.description());

        verify(votingAgendaRepository).findById(agendaId);
    }

    @Test
    @DisplayName("Should throw exception when voting agenda does not exist")
    void shouldThrowExceptionWhenVotingAgendaDoesNotExist() {
        when(votingAgendaRepository.findById(agendaId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> votingAgendaService.getAgendaById(agendaId)
        );

        verify(votingAgendaRepository).findById(agendaId);
    }

    @Test
    @DisplayName("Should return voting agendas with pagination")
    void shouldReturnVotingAgendasWithPagination() {
        Pageable pageable = PageRequest.of(
                0,
                10,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        VotingAgenda secondAgenda = new VotingAgenda();
        secondAgenda.setId(UUID.randomUUID());
        secondAgenda.setTitle("Policy Review");
        secondAgenda.setDescription("Review of company policies");
        secondAgenda.setCreatedAt(Instant.now());

        Page<VotingAgenda> agendaPage = new PageImpl<>(
                List.of(agenda, secondAgenda),
                pageable,
                2
        );

        when(votingAgendaRepository.findAll(pageable))
                .thenReturn(agendaPage);

        Page<VotingAgendaResult> result =
                votingAgendaService.getAllAgendas(pageable);

        assertNotNull(result);
        assertEquals(2, result.getContent().size());
        assertEquals("Budget Approval", result.getContent().get(0).title());
        assertEquals("Policy Review", result.getContent().get(1).title());
        assertEquals(0, result.getNumber());
        assertEquals(10, result.getSize());
        assertEquals(2, result.getTotalElements());
        assertEquals(1, result.getTotalPages());
        assertTrue(result.isFirst());
        assertTrue(result.isLast());

        verify(votingAgendaRepository).findAll(pageable);
    }

    @Test
    @DisplayName("Should return empty page when no voting agendas exist")
    void shouldReturnEmptyPageWhenNoVotingAgendasExist() {
        Pageable pageable = PageRequest.of(0, 10);

        Page<VotingAgenda> emptyPage = new PageImpl<>(
                List.of(),
                pageable,
                0
        );

        when(votingAgendaRepository.findAll(pageable))
                .thenReturn(emptyPage);

        Page<VotingAgendaResult> result =
                votingAgendaService.getAllAgendas(pageable);

        assertNotNull(result);
        assertTrue(result.getContent().isEmpty());
        assertEquals(0, result.getTotalElements());
        assertEquals(0, result.getTotalPages());
        assertTrue(result.isFirst());
        assertTrue(result.isLast());

        verify(votingAgendaRepository).findAll(pageable);
    }

    @Test
    @DisplayName("Should update voting agenda successfully when no sessions exist")
    void shouldUpdateVotingAgendaSuccessfullyWhenNoSessionsExist() {
        UpdateVotingAgendaCommand command = new UpdateVotingAgendaCommand(
                "Updated Budget Approval",
                "Updated annual budget approval"
        );

        when(votingAgendaRepository.findById(agendaId))
                .thenReturn(Optional.of(agenda));

        when(votingSessionRepository.existsByAgendaId(agendaId))
                .thenReturn(false);

        when(votingAgendaRepository.save(any(VotingAgenda.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        VotingAgendaResult result =
                votingAgendaService.updateAgenda(agendaId, command);

        assertNotNull(result);
        assertEquals(agendaId, result.id());
        assertEquals("Updated Budget Approval", result.title());
        assertEquals("Updated annual budget approval", result.description());
        assertNotNull(result.updatedAt());

        verify(votingAgendaRepository).findById(agendaId);
        verify(votingSessionRepository).existsByAgendaId(agendaId);
        verify(votingAgendaRepository).save(agenda);
    }

    @Test
    @DisplayName("Should throw exception when updating non-existing voting agenda")
    void shouldThrowExceptionWhenUpdatingNonExistingVotingAgenda() {
        UpdateVotingAgendaCommand command = new UpdateVotingAgendaCommand(
                "Updated Budget Approval",
                "Updated annual budget approval"
        );

        when(votingAgendaRepository.findById(agendaId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> votingAgendaService.updateAgenda(agendaId, command)
        );

        verify(votingAgendaRepository).findById(agendaId);
        verify(votingSessionRepository, never())
                .existsByAgendaId(any(UUID.class));
        verify(votingAgendaRepository, never()).save(any(VotingAgenda.class));
    }

    @Test
    @DisplayName("Should reject update when voting agenda has associated sessions")
    void shouldRejectUpdateWhenVotingAgendaHasAssociatedSessions() {
        UpdateVotingAgendaCommand command = new UpdateVotingAgendaCommand(
                "Updated Budget Approval",
                "Updated annual budget approval"
        );

        when(votingAgendaRepository.findById(agendaId))
                .thenReturn(Optional.of(agenda));

        when(votingSessionRepository.existsByAgendaId(agendaId))
                .thenReturn(true);

        assertThrows(
                ResourceConflictException.class,
                () -> votingAgendaService.updateAgenda(agendaId, command)
        );

        verify(votingAgendaRepository).findById(agendaId);
        verify(votingSessionRepository).existsByAgendaId(agendaId);
        verify(votingAgendaRepository, never()).save(any(VotingAgenda.class));
    }

    @Test
    @DisplayName("Should delete voting agenda successfully when no sessions exist")
    void shouldDeleteVotingAgendaSuccessfullyWhenNoSessionsExist() {
        when(votingAgendaRepository.findById(agendaId))
                .thenReturn(Optional.of(agenda));

        when(votingSessionRepository.existsByAgendaId(agendaId))
                .thenReturn(false);

        votingAgendaService.deleteAgenda(agendaId);

        verify(votingAgendaRepository).findById(agendaId);
        verify(votingSessionRepository).existsByAgendaId(agendaId);
        verify(votingAgendaRepository).delete(agenda);
    }

    @Test
    @DisplayName("Should throw exception when deleting non-existing voting agenda")
    void shouldThrowExceptionWhenDeletingNonExistingVotingAgenda() {
        when(votingAgendaRepository.findById(agendaId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> votingAgendaService.deleteAgenda(agendaId)
        );

        verify(votingAgendaRepository).findById(agendaId);
        verify(votingSessionRepository, never())
                .existsByAgendaId(any(UUID.class));
        verify(votingAgendaRepository, never()).delete(any(VotingAgenda.class));
    }

    @Test
    @DisplayName("Should reject deletion when voting agenda has associated sessions")
    void shouldRejectDeletionWhenVotingAgendaHasAssociatedSessions() {
        when(votingAgendaRepository.findById(agendaId))
                .thenReturn(Optional.of(agenda));

        when(votingSessionRepository.existsByAgendaId(agendaId))
                .thenReturn(true);

        assertThrows(
                ResourceConflictException.class,
                () -> votingAgendaService.deleteAgenda(agendaId)
        );

        verify(votingAgendaRepository).findById(agendaId);
        verify(votingSessionRepository).existsByAgendaId(agendaId);
        verify(votingAgendaRepository, never()).delete(any(VotingAgenda.class));
    }
}