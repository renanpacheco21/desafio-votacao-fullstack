package com.db.assemblyvoting.associate.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "associates")
public class Associate {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true, length = 11)
    private String cpf;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
}