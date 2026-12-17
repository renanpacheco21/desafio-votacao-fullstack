package com.db.assemblyvoting.associate.service;

import com.db.assemblyvoting.common.constants.ErrorMessages;
import com.db.assemblyvoting.exception.ResourceNotFoundException;
import com.db.assemblyvoting.integration.cpf.client.CpfValidationClient;
import com.db.assemblyvoting.integration.cpf.enums.CpfValidationStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AssociateService {

    private final CpfValidationClient cpfValidationClient;

    public void validateCpfEligibility(String cpf) {
        var validationResponse = cpfValidationClient.validate(cpf)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.ASSOCIATE_NOT_ELIGIBLE));

        if (validationResponse.status() != CpfValidationStatus.ABLE_TO_VOTE) {
            throw new ResourceNotFoundException(ErrorMessages.ASSOCIATE_NOT_ELIGIBLE);
        }
    }
}