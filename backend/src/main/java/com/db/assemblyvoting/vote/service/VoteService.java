package com.db.assemblyvoting.vote.service;

import com.db.assemblyvoting.associate.service.AssociateService;
import com.db.assemblyvoting.common.constants.ErrorMessages;
import com.db.assemblyvoting.exception.ResourceNotFoundException;
import com.db.assemblyvoting.vote.dto.CastVoteRequest;
import com.db.assemblyvoting.vote.dto.VoteResponse;
import com.db.assemblyvoting.vote.dto.VotingResultResponse;
import com.db.assemblyvoting.vote.enums.VoteChoice;
import com.db.assemblyvoting.vote.enums.VotingResult;
import com.db.assemblyvoting.vote.repository.VoteRepository;
import com.db.assemblyvoting.votingagenda.repository.VotingAgendaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VoteService {

    private final VoteRepository voteRepository;
    private final VotingAgendaRepository votingAgendaRepository;
    private final AssociateService associateService;
    private final VotePersistenceService votePersistenceService;

    public VoteResponse castVote(UUID agendaId, UUID sessionId, CastVoteRequest request) {
        associateService.validateCpfEligibility(request.cpf());

        return votePersistenceService.castVote(agendaId, sessionId, request);
    }

    @Transactional(readOnly = true)
    public VotingResultResponse getVotingResult(UUID agendaId) {
        validateAgendaExists(agendaId);

        var yesVotes = voteRepository.countByAgendaIdAndChoice(agendaId, VoteChoice.YES);
        var noVotes = voteRepository.countByAgendaIdAndChoice(agendaId, VoteChoice.NO);
        var totalVotes = yesVotes + noVotes;

        var result = calculateResult(yesVotes, noVotes);

        return new VotingResultResponse(
                agendaId,
                yesVotes,
                noVotes,
                totalVotes,
                result
        );
    }

    private void validateAgendaExists(UUID agendaId) {
        if (!votingAgendaRepository.existsById(agendaId)) {
            throw new ResourceNotFoundException(ErrorMessages.VOTING_AGENDA_NOT_FOUND);
        }
    }

    private VotingResult calculateResult(long yesVotes, long noVotes) {
        if (yesVotes > noVotes) {
            return VotingResult.APPROVED;
        }

        if (noVotes > yesVotes) {
            return VotingResult.REJECTED;
        }

        return VotingResult.TIE;
    }
}
