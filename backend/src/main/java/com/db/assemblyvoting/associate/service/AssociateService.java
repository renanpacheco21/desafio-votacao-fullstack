package com.db.assemblyvoting.associate.service;

import com.db.assemblyvoting.associate.model.Associate;
import com.db.assemblyvoting.associate.repository.AssociateRepository;
import com.db.assemblyvoting.common.constants.ErrorMessages;
import com.db.assemblyvoting.exception.ResourceNotFoundException;
import com.db.assemblyvoting.integration.cpf.client.CpfValidationClient;
import com.db.assemblyvoting.integration.cpf.enums.CpfValidationStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class AssociateService {

    private final AssociateRepository associateRepository;
    private final CpfValidationClient cpfValidationClient;

    @Transactional
    public Associate getOrCreateAuthorizedAssociate(String cpf) {
        var validationResponse = cpfValidationClient.validate(cpf)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.ASSOCIATE_NOT_ELIGIBLE));

        if (validationResponse.status() != CpfValidationStatus.ABLE_TO_VOTE) {
            throw new ResourceNotFoundException(ErrorMessages.ASSOCIATE_NOT_ELIGIBLE);
        }

        return associateRepository.findByCpf(cpf)
                .orElseGet(() -> createAssociate(cpf));
    }

    private Associate createAssociate(String cpf) {
        var associate = new Associate();
        associate.setId(java.util.UUID.randomUUID());
        associate.setCpf(cpf);
        associate.setCreatedAt(Instant.now());

        return associateRepository.save(associate);
    }
}