
package com.db.assemblyvoting.votingsession.service;

import com.db.assemblyvoting.votingsession.enums.VotingSessionStatus;
import com.db.assemblyvoting.votingsession.repository.VotingSessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Slf4j
@Component
@RequiredArgsConstructor
public class VotingSessionScheduler {

    private final VotingSessionRepository votingSessionRepository;

    @Scheduled(fixedRate = 5000)
    @Transactional
    public void closeExpiredSessions() {
        var expiredSessions = votingSessionRepository
                .findAllByStatusAndEndsAtLessThanEqual(VotingSessionStatus.OPEN, Instant.now());

        expiredSessions.forEach(session -> {
            session.setStatus(VotingSessionStatus.CLOSED);
            log.info("Voting session {} automatically closed.", session.getId());
        });
    }
}