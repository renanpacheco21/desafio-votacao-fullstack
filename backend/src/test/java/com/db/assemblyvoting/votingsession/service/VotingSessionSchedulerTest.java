package com.db.assemblyvoting.votingsession.service;

import com.db.assemblyvoting.votingsession.enums.VotingSessionStatus;
import com.db.assemblyvoting.votingsession.model.VotingSession;
import com.db.assemblyvoting.votingsession.repository.VotingSessionRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VotingSessionSchedulerTest {

    @Mock
    private VotingSessionRepository votingSessionRepository;

    @InjectMocks
    private VotingSessionScheduler votingSessionScheduler;

    @Test
    @DisplayName("Should close expired voting sessions")
    void shouldCloseExpiredSessions() {
        var session = new VotingSession();
        session.setId(java.util.UUID.randomUUID());
        session.setStatus(VotingSessionStatus.OPEN);
        session.setEndsAt(Instant.now().minusSeconds(60));

        when(votingSessionRepository.findAllByStatusAndEndsAtLessThanEqual(
                eq(VotingSessionStatus.OPEN),
                any(Instant.class)
        )).thenReturn(List.of(session));

        votingSessionScheduler.closeExpiredSessions();

        assertThat(session.getStatus()).isEqualTo(VotingSessionStatus.CLOSED);
    }

    @Test
    @DisplayName("Should keep unexpired voting sessions open")
    void shouldKeepUnexpiredSessionsOpen() {
        when(votingSessionRepository.findAllByStatusAndEndsAtLessThanEqual(
                eq(VotingSessionStatus.OPEN),
                any(Instant.class)
        )).thenReturn(List.of());

        votingSessionScheduler.closeExpiredSessions();

        verify(votingSessionRepository).findAllByStatusAndEndsAtLessThanEqual(
                eq(VotingSessionStatus.OPEN),
                any(Instant.class)
        );
    }
}