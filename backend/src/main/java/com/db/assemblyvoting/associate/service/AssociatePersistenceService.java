package com.db.assemblyvoting.associate.service;

import com.db.assemblyvoting.associate.model.Associate;
import com.db.assemblyvoting.associate.repository.AssociateRepository;
import com.db.assemblyvoting.common.constants.ErrorMessages;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AssociatePersistenceService {

    private final AssociateRepository associateRepository;

    @Transactional
    public Associate getOrCreate(String cpf) {
        var existingAssociate = associateRepository.findByCpf(cpf);

        if (existingAssociate.isPresent()) {
            return existingAssociate.get();
        }

        associateRepository.insertIfAbsent(UUID.randomUUID(), cpf, Instant.now());

        return associateRepository.findByCpf(cpf)
                .orElseThrow(() -> new IllegalStateException(ErrorMessages.ASSOCIATE_NOT_BE_CREATED));
    }
}