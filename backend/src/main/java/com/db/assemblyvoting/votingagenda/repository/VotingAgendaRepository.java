package com.db.assemblyvoting.votingagenda.repository;

import com.db.assemblyvoting.votingagenda.model.VotingAgenda;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface VotingAgendaRepository extends JpaRepository<VotingAgenda, UUID> {

}