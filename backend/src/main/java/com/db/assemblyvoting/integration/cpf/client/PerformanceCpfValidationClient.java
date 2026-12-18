package com.db.assemblyvoting.integration.cpf.client;

import com.db.assemblyvoting.integration.cpf.dto.CpfValidationResponse;
import com.db.assemblyvoting.integration.cpf.enums.CpfValidationStatus;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@Profile("performance")
public class PerformanceCpfValidationClient implements CpfValidationClient {

    @Override
    public Optional<CpfValidationResponse> validate(String cpf) {
        return Optional.of(
                new CpfValidationResponse(CpfValidationStatus.ABLE_TO_VOTE)
        );
    }
}