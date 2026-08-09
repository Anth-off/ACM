package io.github.n0thytvoff.acm.domain;

/** Déplacement observé entre deux ticks serveur. */
public record MovementSample(double horizontalDistance, double upwardDistance, long elapsedTicks) {
  public MovementSample {
    if (!Double.isFinite(horizontalDistance)
        || !Double.isFinite(upwardDistance)
        || horizontalDistance < 0.0
        || elapsedTicks <= 0L) {
      throw new IllegalArgumentException("Échantillon de mouvement invalide");
    }
  }
}
