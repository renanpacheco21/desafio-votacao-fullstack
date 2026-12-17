package com.db.assemblyvoting.associate.repository;

import com.db.assemblyvoting.associate.model.Associate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface AssociateRepository extends JpaRepository<Associate, UUID> {

    Optional<Associate> findByCpf(String cpf);

}