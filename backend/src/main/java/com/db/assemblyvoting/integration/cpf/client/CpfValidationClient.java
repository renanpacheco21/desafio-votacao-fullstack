package com.db.assemblyvoting.integration.cpf.client;

import com.db.assemblyvoting.integration.cpf.dto.CpfValidationResponse;

import java.util.Optional;

public interface CpfValidationClient {

    Optional<CpfValidationResponse> validate(String cpf);
}