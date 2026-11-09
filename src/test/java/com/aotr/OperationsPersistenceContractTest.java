package com.aotr;
import com.aotr.entity.EncounterState;
import com.aotr.entity.OutboxState;
import com.aotr.repository.PortfolioSyncOutboxRepository;
import com.aotr.repository.RandomEncounterRepository;
import org.junit.jupiter.api.Test;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.assertj.core.api.Assertions.assertThat;
class OperationsPersistenceContractTest {
    @Test
    void definesDueAndRetryStates() {
        assertThat(EncounterState.values()).contains(EncounterState.DUE, EncounterState.BLOCKED, EncounterState.SNOOZED);
        assertThat(OutboxState.values()).contains(OutboxState.PENDING, OutboxState.FAILED);
    }
    @Test
    void exposesDueAndPendingQueries() throws Exception {
        assertThat(RandomEncounterRepository.class.getMethod(
                "findAllByStateAndDueAtBefore", EncounterState.class, java.time.Instant.class)).isNotNull();
        assertThat(PortfolioSyncOutboxRepository.class.getMethod(
                "findAllByStateAndNextAttemptAtBefore", OutboxState.class, java.time.Instant.class)).isNotNull();
        String migration = Files.readString(Path.of(
                "src", "main", "resources", "db", "migration",
                "V5__operations_and_audit_tables.sql"));
        assertThat(migration).contains("uq_outbox_idempotency_key", "ix_encounter_due", "ix_outbox_retry");
    }
}
