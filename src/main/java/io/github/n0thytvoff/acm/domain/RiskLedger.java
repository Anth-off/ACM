package io.github.n0thytvoff.acm.domain;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * Agrège les signaux avec une décroissance temporelle pour éviter les sanctions sur un pic isolé.
 */
public final class RiskLedger {
  private final Map<UUID, Entry> entries = new HashMap<>();
  private final double threshold;
  private final double decayPerSecond;

  public RiskLedger(double threshold, double decayPerSecond) {
    if (threshold <= 0.0 || decayPerSecond < 0.0) {
      throw new IllegalArgumentException("Configuration de risque invalide");
    }
    this.threshold = threshold;
    this.decayPerSecond = decayPerSecond;
  }

  public RiskDecision record(UUID playerId, Detection detection, Instant now) {
    Objects.requireNonNull(playerId, "playerId");
    Objects.requireNonNull(detection, "detection");
    Objects.requireNonNull(now, "now");
    Entry previous = entries.get(playerId);
    double current = previous == null ? 0.0 : decayed(previous, now);
    double updated = current + detection.points();
    entries.put(playerId, new Entry(updated, now));
    return new RiskDecision(updated, updated >= threshold);
  }

  public double score(UUID playerId, Instant now) {
    Objects.requireNonNull(playerId, "playerId");
    Objects.requireNonNull(now, "now");
    Entry previous = entries.get(playerId);
    return previous == null ? 0.0 : decayed(previous, now);
  }

  public void clear(UUID playerId) {
    entries.remove(Objects.requireNonNull(playerId, "playerId"));
  }

  private double decayed(Entry entry, Instant now) {
    long elapsedMillis = Math.max(0L, Duration.between(entry.updatedAt(), now).toMillis());
    return Math.max(0.0, entry.score() - (elapsedMillis / 1000.0 * decayPerSecond));
  }

  private record Entry(double score, Instant updatedAt) {}
}
