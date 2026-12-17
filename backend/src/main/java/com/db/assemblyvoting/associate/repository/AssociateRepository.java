package com.db.assemblyvoting.associate.repository;

import com.db.assemblyvoting.associate.model.Associate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface AssociateRepository extends JpaRepository<Associate, UUID> {

    Optional<Associate> findByCpf(String cpf);

    @Modifying
    @Query(value = """
            INSERT INTO associates (id, cpf, created_at)
            VALUES (:id, :cpf, :createdAt)
            ON CONFLICT (cpf) DO NOTHING
            """, nativeQuery = true)
    int insertIfAbsent(
            @Param("id") UUID id,
            @Param("cpf") String cpf,
            @Param("createdAt") Instant createdAt
    );
}