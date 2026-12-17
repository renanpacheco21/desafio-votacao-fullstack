package com.db.assemblyvoting.vote.service;

import com.db.assemblyvoting.associate.repository.AssociateRepository;
import com.db.assemblyvoting.common.constants.ErrorMessages;
import com.db.assemblyvoting.common.utils.TestDataFactory;
import com.db.assemblyvoting.exception.ResourceConflictException;
import com.db.assemblyvoting.vote.dto.CastVoteRequest;
import com.db.assemblyvoting.vote.enums.VoteChoice;
import com.db.assemblyvoting.vote.repository.VoteRepository;
import com.db.assemblyvoting.votingagenda.model.VotingAgenda;
import com.db.assemblyvoting.votingagenda.repository.VotingAgendaRepository;
import com.db.assemblyvoting.votingsession.enums.VotingSessionStatus;
import com.db.assemblyvoting.votingsession.model.VotingSession;
import com.db.assemblyvoting.votingsession.repository.VotingSessionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Testcontainers
class VotePersistenceIntegrationTest {

    @Container
    static final PostgreSQLContainer POSTGRES =
            new PostgreSQLContainer("postgres:19");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    @Autowired
    private VotePersistenceService votePersistenceService;

    @Autowired
    private VoteRepository voteRepository;

    @Autowired
    private AssociateRepository associateRepository;

    @Autowired
    private VotingAgendaRepository votingAgendaRepository;

    @Autowired
    private VotingSessionRepository votingSessionRepository;

    private UUID agendaId;
    private UUID sessionId;

    @BeforeEach
    void setUp() {
        var now = Instant.now();

        var agenda = new VotingAgenda();
        agenda.setId(UUID.randomUUID());
        agenda.setTitle("Teste de integracao de pauta");
        agenda.setDescription("Pauta criada para testes de integracao");
        agenda.setCreatedAt(now);

        var savedAgenda = votingAgendaRepository.saveAndFlush(agenda);

        var session = new VotingSession();
        session.setId(UUID.randomUUID());
        session.setAgenda(savedAgenda);
        session.setStartsAt(now);
        session.setEndsAt(now.plusSeconds(300));
        session.setStatus(VotingSessionStatus.OPEN);
        session.setCreatedAt(now);

        var savedSession = votingSessionRepository.saveAndFlush(session);

        agendaId = savedAgenda.getId();
        sessionId = savedSession.getId();
    }

    @Test
    void shouldPersistVoteSuccessfully() {
        var request = new CastVoteRequest(TestDataFactory.generateValidCpf(), VoteChoice.YES);

        var response = votePersistenceService.castVote(agendaId, sessionId, request);

        assertNotNull(response.id());
        assertEquals(agendaId, response.agendaId());
        assertEquals(sessionId, response.sessionId());
        assertEquals(VoteChoice.YES, response.choice());

        assertEquals(1, voteRepository.countByAgendaId(agendaId));
        assertTrue(associateRepository.findByCpf(request.cpf()).isPresent());
    }

    @Test
    void shouldRejectSecondVoteFromSameAssociateOnSameAgenda() {
        var cpf = TestDataFactory.generateValidCpf();
        var firstRequest = new CastVoteRequest(cpf, VoteChoice.YES);
        var secondRequest = new CastVoteRequest(cpf, VoteChoice.NO);

        votePersistenceService.castVote(agendaId, sessionId, firstRequest);

        var exception = assertThrows(
                ResourceConflictException.class,
                () -> votePersistenceService.castVote(agendaId, sessionId, secondRequest)
        );

        assertEquals(ErrorMessages.ASSOCIATE_ALREADY_VOTED, exception.getMessage());
        assertEquals(1, voteRepository.countByAgendaId(agendaId));
    }

    @Test
    void shouldAllowOnlyOneVoteWhenTwoRequestsAreExecutedConcurrently()
            throws Exception {

        var cpf = TestDataFactory.generateValidCpf();
        var request = new CastVoteRequest(cpf, VoteChoice.YES);
        var ready = new CountDownLatch(2);
        var start = new CountDownLatch(1);

        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            Future<Boolean> firstAttempt = executor.submit(
                    () -> attemptVote(request, ready, start)
            );

            Future<Boolean> secondAttempt = executor.submit(
                    () -> attemptVote(request, ready, start)
            );

            assertTrue(ready.await(10, TimeUnit.SECONDS));

            start.countDown();

            boolean firstSucceeded = firstAttempt.get(15, TimeUnit.SECONDS);
            boolean secondSucceeded = secondAttempt.get(15, TimeUnit.SECONDS);

            assertNotEquals(firstSucceeded, secondSucceeded);
            assertEquals(1, voteRepository.countByAgendaId(agendaId));
            assertTrue(associateRepository.findByCpf(cpf).isPresent());
        }
    }

    @Test
    void shouldRejectVoteFromSameAssociateInAnotherSessionOfSameAgenda() {
        var cpf = TestDataFactory.generateValidCpf();

        var firstRequest = new CastVoteRequest(cpf, VoteChoice.YES);
        var secondRequest = new CastVoteRequest(cpf, VoteChoice.NO);

        votePersistenceService.castVote(agendaId, sessionId, firstRequest);

        var firstSession = votingSessionRepository.findById(sessionId)
                .orElseThrow();

        firstSession.setStatus(VotingSessionStatus.CLOSED);

        votingSessionRepository.saveAndFlush(firstSession);

        var now = Instant.now();

        var anotherSession = new VotingSession();
        anotherSession.setId(UUID.randomUUID());
        anotherSession.setAgenda(votingAgendaRepository.findById(agendaId).orElseThrow());
        anotherSession.setStartsAt(now);
        anotherSession.setEndsAt(now.plusSeconds(300));
        anotherSession.setStatus(VotingSessionStatus.OPEN);
        anotherSession.setCreatedAt(now);

        var savedSession = votingSessionRepository.saveAndFlush(anotherSession);

        var exception = assertThrows(
                ResourceConflictException.class,
                () -> castVoteInAnotherSession(savedSession, secondRequest)
        );

        assertEquals(ErrorMessages.ASSOCIATE_ALREADY_VOTED, exception.getMessage());
        assertEquals(1, voteRepository.countByAgendaId(agendaId));
    }

    private boolean attemptVote(CastVoteRequest request, CountDownLatch ready, CountDownLatch start
    ) throws InterruptedException {

        ready.countDown();

        if (!start.await(10, TimeUnit.SECONDS)) {
            throw new IllegalStateException("Concurrent test did not start");
        }

        try {
            votePersistenceService.castVote(agendaId, sessionId, request);

            return true;
        } catch (ResourceConflictException _) {
            return false;
        }
    }

    private void castVoteInAnotherSession(VotingSession session, CastVoteRequest request) {
        votePersistenceService.castVote(agendaId, session.getId(), request);
    }
}