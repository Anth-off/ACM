package io.github.n0thytvoff.acm.domain;

import java.util.Locale;
import java.util.Optional;

/** Contrôle pur de la distance d'interaction avec un bloc. */
public final class ReachAnalyzer {
  private final double maxDistance;
  private final double points;

  public ReachAnalyzer(double maxDistance, double points) {
    if (maxDistance <= 0.0 || points <= 0.0) {
      throw new IllegalArgumentException("Les seuils doivent être strictement positifs");
    }
    this.maxDistance = maxDistance;
    this.points = points;
  }

  public Optional<Detection> analyze(double distance) {
    if (!Double.isFinite(distance) || distance < 0.0) {
      throw new IllegalArgumentException("Distance invalide");
    }
    if (distance <= maxDistance) {
      return Optional.empty();
    }
    return Optional.of(
        new Detection(
            ViolationType.REACH,
            points,
            String.format(Locale.ROOT, "portée %.2f blocs > %.2f", distance, maxDistance)));
  }
}
