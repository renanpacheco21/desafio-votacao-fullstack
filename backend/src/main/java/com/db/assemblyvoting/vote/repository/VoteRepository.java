package com.db.assemblyvoting.vote.repository;

import com.db.assemblyvoting.vote.enums.VoteChoice;
import com.db.assemblyvoting.vote.model.Vote;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface VoteRepository extends JpaRepository<Vote, UUID> {

    boolean existsByAgendaIdAndAssociate_Id(UUID agendaId, UUID associateId);

    long countByAgendaIdAndChoice(UUID agendaId, VoteChoice choice);

    long countByAgendaId(UUID agendaId);

}