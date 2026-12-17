package com.db.assemblyvoting.integration.cpf.dto;

import com.db.assemblyvoting.integration.cpf.enums.CpfValidationStatus;

public record CpfValidationResponse(
        CpfValidationStatus status
) {}