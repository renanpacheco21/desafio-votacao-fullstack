package com.db.assemblyvoting.associate.service;

import com.db.assemblyvoting.associate.model.Associate;
import com.db.assemblyvoting.associate.repository.AssociateRepository;
import com.db.assemblyvoting.common.constants.ErrorMessages;
import com.db.assemblyvoting.common.utils.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AssociatePersistenceServiceTest {

    @Mock
    private AssociateRepository associateRepository;

    @InjectMocks
    private AssociatePersistenceService associatePersistenceService;

    private String cpf;
    private Associate associate;

    @BeforeEach
    void setUp() {
        cpf = TestDataFactory.generateValidCpf();

        associate = new Associate();
        associate.setId(UUID.randomUUID());
        associate.setCpf(cpf);
        associate.setCreatedAt(Instant.now());
    }

    @Test
    @DisplayName("Should return existing associate without inserting")
    void shouldReturnExistingAssociate() {
        when(associateRepository.findByCpf(cpf))
                .thenReturn(Optional.of(associate));

        var response = associatePersistenceService.getOrCreate(cpf);

        assertThat(response).isEqualTo(associate);

        verify(associateRepository).findByCpf(cpf);
        verify(associateRepository, never())
                .insertIfAbsent(any(UUID.class), anyString(), any(Instant.class));
    }

    @Test
    @DisplayName("Should create and return associate when CPF does not exist")
    void shouldCreateAndReturnAssociateWhenCpfDoesNotExist() {
        when(associateRepository.findByCpf(cpf))
                .thenReturn(Optional.empty())
                .thenReturn(Optional.of(associate));

        when(associateRepository.insertIfAbsent(
                any(UUID.class),
                eq(cpf),
                any(Instant.class)
        )).thenReturn(1);

        var response = associatePersistenceService.getOrCreate(cpf);

        assertThat(response).isEqualTo(associate);

        verify(associateRepository, times(2)).findByCpf(cpf);
        verify(associateRepository).insertIfAbsent(
                any(UUID.class),
                eq(cpf),
                any(Instant.class)
        );
    }

    @Test
    @DisplayName("Should return existing associate when CPF is inserted concurrently")
    void shouldReturnExistingAssociateWhenCpfIsInsertedConcurrently() {
        when(associateRepository.findByCpf(cpf))
                .thenReturn(Optional.empty())
                .thenReturn(Optional.of(associate));

        when(associateRepository.insertIfAbsent(
                any(UUID.class),
                eq(cpf),
                any(Instant.class)
        )).thenReturn(0);

        var response = associatePersistenceService.getOrCreate(cpf);

        assertThat(response).isEqualTo(associate);

        verify(associateRepository, times(2)).findByCpf(cpf);
        verify(associateRepository).insertIfAbsent(
                any(UUID.class),
                eq(cpf),
                any(Instant.class)
        );
    }

    @Test
    @DisplayName("Should throw exception when associate cannot be retrieved after insertion")
    void shouldThrowExceptionWhenAssociateCannotBeRetrieved() {
        when(associateRepository.findByCpf(cpf))
                .thenReturn(Optional.empty());

        when(associateRepository.insertIfAbsent(
                any(UUID.class),
                eq(cpf),
                any(Instant.class)
        )).thenReturn(1);

        assertThatThrownBy(() -> associatePersistenceService.getOrCreate(cpf))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage(ErrorMessages.ASSOCIATE_NOT_BE_CREATED);

        verify(associateRepository, times(2)).findByCpf(cpf);
    }
}