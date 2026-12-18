package com.db.assemblyvoting.votingagenda.service;

import com.db.assemblyvoting.common.constants.ErrorMessages;
import com.db.assemblyvoting.exception.ResourceConflictException;
import com.db.assemblyvoting.exception.ResourceNotFoundException;
import com.db.assemblyvoting.votingagenda.application.command.CreateVotingAgendaCommand;
import com.db.assemblyvoting.votingagenda.application.command.UpdateVotingAgendaCommand;
import com.db.assemblyvoting.votingagenda.application.result.VotingAgendaResult;
import com.db.assemblyvoting.votingagenda.model.VotingAgenda;
import com.db.assemblyvoting.votingagenda.repository.VotingAgendaRepository;
import com.db.assemblyvoting.votingsession.repository.VotingSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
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
    public VotingAgendaResult createAgenda(CreateVotingAgendaCommand command) {
        VotingAgenda agenda = new VotingAgenda();

        agenda.setId(UUID.randomUUID());
        agenda.setTitle(command.title().trim());
        agenda.setDescription(command.description());
        agenda.setCreatedAt(Instant.now());

        return VotingAgendaResult.fromEntity(votingAgendaRepository.save(agenda));
    }

    @Transactional(readOnly = true)
    public VotingAgendaResult getAgendaById(UUID id) {
        return VotingAgendaResult.fromEntity(findAgendaById(id));
    }

    @Transactional(readOnly = true)
    public Page<VotingAgendaResult> getAllAgendas(Pageable pageable) {
        return votingAgendaRepository.findAll(pageable)
                .map(VotingAgendaResult::fromEntity);
    }

    @Transactional
    public VotingAgendaResult updateAgenda(UUID id, UpdateVotingAgendaCommand command) {
        VotingAgenda agenda = findAgendaById(id);

        validateNoVotingSessions(id);

        agenda.setTitle(command.title().trim());
        agenda.setDescription(command.description());
        agenda.setUpdatedAt(Instant.now());

        return VotingAgendaResult.fromEntity(votingAgendaRepository.save(agenda));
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