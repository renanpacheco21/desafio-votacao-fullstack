package com.db.assemblyvoting.associate.service;

import com.db.assemblyvoting.common.constants.ErrorMessages;
import com.db.assemblyvoting.common.utils.TestDataFactory;
import com.db.assemblyvoting.exception.ResourceNotFoundException;
import com.db.assemblyvoting.integration.cpf.client.CpfValidationClient;
import com.db.assemblyvoting.integration.cpf.dto.CpfValidationResponse;
import com.db.assemblyvoting.integration.cpf.enums.CpfValidationStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AssociateServiceTest {

    @Mock
    private CpfValidationClient cpfValidationClient;

    @InjectMocks
    private AssociateService associateService;

    private String cpf;

    @BeforeEach
    void setUp() {
        cpf = TestDataFactory.generateValidCpf();
    }

    @Test
    @DisplayName("Should allow voting when CPF is eligible")
    void shouldAllowVotingWhenCpfIsEligible() {
        when(cpfValidationClient.validate(cpf))
                .thenReturn(Optional.of(
                        new CpfValidationResponse(CpfValidationStatus.ABLE_TO_VOTE)
                ));

        assertThatCode(() -> associateService.validateCpfEligibility(cpf))
                .doesNotThrowAnyException();

        verify(cpfValidationClient).validate(cpf);
    }

    @Test
    @DisplayName("Should reject voting when CPF is not eligible")
    void shouldRejectVotingWhenCpfIsNotEligible() {
        when(cpfValidationClient.validate(cpf))
                .thenReturn(Optional.of(
                        new CpfValidationResponse(CpfValidationStatus.UNABLE_TO_VOTE)
                ));

        assertThatThrownBy(() -> associateService.validateCpfEligibility(cpf))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage(ErrorMessages.ASSOCIATE_NOT_ELIGIBLE);

        verify(cpfValidationClient).validate(cpf);
    }

    @Test
    @DisplayName("Should reject voting when CPF is not recognized")
    void shouldRejectVotingWhenCpfIsNotRecognized() {
        when(cpfValidationClient.validate(cpf))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> associateService.validateCpfEligibility(cpf))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage(ErrorMessages.ASSOCIATE_NOT_ELIGIBLE);

        verify(cpfValidationClient).validate(cpf);
    }
}