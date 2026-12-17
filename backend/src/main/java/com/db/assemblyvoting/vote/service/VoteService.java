package com.db.assemblyvoting.vote.service;

import com.db.assemblyvoting.associate.service.AssociateService;
import com.db.assemblyvoting.common.constants.ErrorMessages;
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
        votingAgendaRepository.findById(agendaId)
                .orElseThrow(() -> new com.db.assemblyvoting.exception.ResourceNotFoundException(ErrorMessages.VOTING_AGENDA_NOT_FOUND));

        var yesVotes = voteRepository.countByAgendaIdAndChoice(agendaId, VoteChoice.YES);
        var noVotes = voteRepository.countByAgendaIdAndChoice(agendaId, VoteChoice.NO);
        var totalVotes = yesVotes + noVotes;

        VotingResult result;

        if (yesVotes > noVotes) {
            result = VotingResult.APPROVED;
        } else if (noVotes > yesVotes) {
            result = VotingResult.REJECTED;
        } else {
            result = VotingResult.TIE;
        }

        return new VotingResultResponse(
                agendaId,
                yesVotes,
                noVotes,
                totalVotes,
                result
        );
    }
}