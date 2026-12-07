package com.db.assemblyvoting.votingagenda.service;

import com.db.assemblyvoting.common.constants.ErrorMessages;
import com.db.assemblyvoting.common.dto.PageResponse;
import com.db.assemblyvoting.exception.ResourceConflictException;
import com.db.assemblyvoting.exception.ResourceNotFoundException;
import com.db.assemblyvoting.votingagenda.dto.CreateVotingAgendaRequest;
import com.db.assemblyvoting.votingagenda.dto.UpdateVotingAgendaRequest;
import com.db.assemblyvoting.votingagenda.dto.VotingAgendaResponse;
import com.db.assemblyvoting.votingagenda.model.VotingAgenda;
import com.db.assemblyvoting.votingagenda.repository.VotingAgendaRepository;
import com.db.assemblyvoting.votingsession.repository.VotingSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VotingAgendaService {

    private final VotingAgendaRepository votingAgendaRepository;
    private final VotingSessionRepository votingSessionRepository;

    public VotingAgendaResponse createAgenda(CreateVotingAgendaRequest request) {

        VotingAgenda agenda = new VotingAgenda();

        agenda.setId(UUID.randomUUID());
        agenda.setTitle(request.title().trim());
        agenda.setDescription(request.description());
        agenda.setCreatedAt(Instant.now());

        VotingAgenda savedAgenda = votingAgendaRepository.save(agenda);

        return new VotingAgendaResponse(
                savedAgenda.getId(),
                savedAgenda.getTitle(),
                savedAgenda.getDescription(),
                savedAgenda.getCreatedAt(),
                savedAgenda.getUpdatedAt()
        );
    }

    public VotingAgendaResponse getAgendaById(UUID id) {

        VotingAgenda agenda = votingAgendaRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(ErrorMessages.VOTING_AGENDA_NOT_FOUND));

        return new VotingAgendaResponse(
                agenda.getId(),
                agenda.getTitle(),
                agenda.getDescription(),
                agenda.getCreatedAt(),
                agenda.getUpdatedAt()
        );
    }

    public PageResponse<VotingAgendaResponse> getAllAgendas(Pageable pageable) {

        Page<VotingAgenda> agendaPage = votingAgendaRepository.findAll(pageable);

        List<VotingAgendaResponse> agendas = agendaPage.getContent()
                .stream()
                .map(agenda -> new VotingAgendaResponse(
                        agenda.getId(),
                        agenda.getTitle(),
                        agenda.getDescription(),
                        agenda.getCreatedAt(),
                        agenda.getUpdatedAt()
                ))
                .toList();

        return new PageResponse<>(
                agendas,
                agendaPage.getNumber(),
                agendaPage.getSize(),
                agendaPage.getTotalElements(),
                agendaPage.getTotalPages(),
                agendaPage.isFirst(),
                agendaPage.isLast()
        );
    }

    public VotingAgendaResponse updateAgenda(UUID id, UpdateVotingAgendaRequest request) {

        VotingAgenda agenda = votingAgendaRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(ErrorMessages.VOTING_AGENDA_NOT_FOUND));

        if (votingSessionRepository.existsByAgendaId(id)) {
            throw new ResourceConflictException(
                    "Voting agenda cannot be modified because it has associated voting sessions"
            );
        }

        agenda.setTitle(request.title().trim());
        agenda.setDescription(request.description());
        agenda.setUpdatedAt(Instant.now());

        VotingAgenda updatedAgenda = votingAgendaRepository.save(agenda);

        return new VotingAgendaResponse(
                updatedAgenda.getId(),
                updatedAgenda.getTitle(),
                updatedAgenda.getDescription(),
                updatedAgenda.getCreatedAt(),
                updatedAgenda.getUpdatedAt()
        );
    }

    public void deleteAgenda(UUID id) {

        VotingAgenda agenda = votingAgendaRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(ErrorMessages.VOTING_AGENDA_NOT_FOUND));

        if (votingSessionRepository.existsByAgendaId(id)) {
            throw new ResourceConflictException(
                    "Voting agenda cannot be deleted because it has associated voting sessions"
            );
        }

        votingAgendaRepository.delete(agenda);
    }
}