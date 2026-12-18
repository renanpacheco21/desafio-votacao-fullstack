package com.db.assemblyvoting.integration.cpf.client;

import com.db.assemblyvoting.integration.cpf.dto.CpfValidationResponse;
import com.db.assemblyvoting.integration.cpf.enums.CpfValidationStatus;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

@Component
@Profile("!performance")
public class FakeCpfValidationClient implements CpfValidationClient {

    @Override
    public Optional<CpfValidationResponse> validate(String cpf) {
        var random = ThreadLocalRandom.current();

        if (!random.nextBoolean()) {
            return Optional.empty();
        }

        var status = random.nextBoolean() ? CpfValidationStatus.ABLE_TO_VOTE : CpfValidationStatus.UNABLE_TO_VOTE;

        return Optional.of(new CpfValidationResponse(status));
    }
}