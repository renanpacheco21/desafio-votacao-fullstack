package com.db.assemblyvoting.vote.repository;

import com.db.assemblyvoting.vote.model.Vote;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface VoteRepository extends JpaRepository<Vote, UUID> {

}