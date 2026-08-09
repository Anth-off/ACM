package io.github.n0thytvoff.acm.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class RiskLedgerTest {
  private static final UUID PLAYER_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
  private static final Detection DETECTION =
      new Detection(ViolationType.MOVEMENT, 6.0, "test contrôlé");

  @Test
  void accumulatesSignalsUntilThreshold() {
    RiskLedger ledger = new RiskLedger(10.0, 0.0);
    Instant now = Instant.parse("2026-08-09T12:00:00Z");

    assertThat(ledger.record(PLAYER_ID, DETECTION, now).actionRequired()).isFalse();
    RiskDecision decision = ledger.record(PLAYER_ID, DETECTION, now);

    assertThat(decision.score()).isEqualTo(12.0);
    assertThat(decision.actionRequired()).isTrue();
  }

  @Test
  void decaysScoreOverTimeAndNeverBelowZero() {
    RiskLedger ledger = new RiskLedger(20.0, 2.0);
    Instant start = Instant.parse("2026-08-09T12:00:00Z");
    ledger.record(PLAYER_ID, DETECTION, start);

    assertThat(ledger.score(PLAYER_ID, start.plusSeconds(2))).isEqualTo(2.0);
    assertThat(ledger.score(PLAYER_ID, start.plusSeconds(10))).isZero();
  }

  @Test
  void clearsPlayerState() {
    RiskLedger ledger = new RiskLedger(20.0, 0.0);
    Instant now = Instant.parse("2026-08-09T12:00:00Z");
    ledger.record(PLAYER_ID, DETECTION, now);

    ledger.clear(PLAYER_ID);

    assertThat(ledger.score(PLAYER_ID, now)).isZero();
  }

  @Test
  void rejectsInvalidConfigurationAndDetection() {
    assertThatThrownBy(() -> new RiskLedger(0.0, 1.0)).isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> new Detection(ViolationType.REACH, 0.0, "non"))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
