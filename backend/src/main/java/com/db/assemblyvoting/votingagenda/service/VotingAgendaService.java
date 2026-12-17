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
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VotingAgendaService {

    private final VotingAgendaRepository votingAgendaRepository;
    private final VotingSessionRepository votingSessionRepository;

    @Transactional
    public VotingAgendaResponse createAgenda(CreateVotingAgendaRequest request) {
        VotingAgenda agenda = new VotingAgenda();

        agenda.setId(UUID.randomUUID());
        agenda.setTitle(request.title().trim());
        agenda.setDescription(request.description());
        agenda.setCreatedAt(Instant.now());

        return VotingAgendaResponse.fromEntity(votingAgendaRepository.save(agenda));
    }

    @Transactional(readOnly = true)
    public VotingAgendaResponse getAgendaById(UUID id) {
        return VotingAgendaResponse.fromEntity(findAgendaById(id));
    }

    @Transactional(readOnly = true)
    public PageResponse<VotingAgendaResponse> getAllAgendas(Pageable pageable) {
        return PageResponse.from(
                votingAgendaRepository.findAll(pageable)
                        .map(VotingAgendaResponse::fromEntity)
        );
    }

    @Transactional
    public VotingAgendaResponse updateAgenda(UUID id, UpdateVotingAgendaRequest request) {
        VotingAgenda agenda = findAgendaById(id);

        validateNoVotingSessions(id);

        agenda.setTitle(request.title().trim());
        agenda.setDescription(request.description());
        agenda.setUpdatedAt(Instant.now());

        return VotingAgendaResponse.fromEntity(votingAgendaRepository.save(agenda));
    }

    @Transactional
    public void deleteAgenda(UUID id) {
        VotingAgenda agenda = findAgendaById(id);

        validateNoVotingSessions(id);

        votingAgendaRepository.delete(agenda);
    }

    private VotingAgenda findAgendaById(UUID id) {
        return votingAgendaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.VOTING_AGENDA_NOT_FOUND));
    }

    private void validateNoVotingSessions(UUID id) {
        if (votingSessionRepository.existsByAgendaId(id)) {
            throw new ResourceConflictException(ErrorMessages.VOTING_AGENDA_HAS_SESSIONS);
        }
    }
}