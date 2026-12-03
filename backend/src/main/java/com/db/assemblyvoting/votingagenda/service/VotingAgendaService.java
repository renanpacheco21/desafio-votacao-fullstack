package com.db.assemblyvoting.votingagenda.service;

import com.db.assemblyvoting.common.dto.PageResponse;
import com.db.assemblyvoting.exception.ResourceNotFoundException;
import com.db.assemblyvoting.votingagenda.dto.CreateVotingAgendaRequest;
import com.db.assemblyvoting.votingagenda.dto.VotingAgendaResponse;
import com.db.assemblyvoting.votingagenda.model.VotingAgenda;
import com.db.assemblyvoting.votingagenda.repository.VotingAgendaRepository;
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
                savedAgenda.getCreatedAt()
        );
    }

    public VotingAgendaResponse getAgendaById(UUID id) {

        VotingAgenda agenda = votingAgendaRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Voting agenda not found"));

        return new VotingAgendaResponse(
                agenda.getId(),
                agenda.getTitle(),
                agenda.getDescription(),
                agenda.getCreatedAt()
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
                        agenda.getCreatedAt()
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

}