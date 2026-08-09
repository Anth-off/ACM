package io.github.n0thytvoff.acm.domain;

import java.util.Locale;
import java.util.Optional;

/** Analyse pure, indépendante de Bukkit, des déplacements visibles par le serveur. */
public final class MovementAnalyzer {
  private final double maxHorizontalPerTick;
  private final double maxUpwardPerTick;
  private final double points;

  public MovementAnalyzer(double maxHorizontalPerTick, double maxUpwardPerTick, double points) {
    if (maxHorizontalPerTick <= 0.0 || maxUpwardPerTick <= 0.0 || points <= 0.0) {
      throw new IllegalArgumentException("Les seuils doivent être strictement positifs");
    }
    this.maxHorizontalPerTick = maxHorizontalPerTick;
    this.maxUpwardPerTick = maxUpwardPerTick;
    this.points = points;
  }

  public Optional<Detection> analyze(MovementSample sample) {
    double horizontalRate = sample.horizontalDistance() / sample.elapsedTicks();
    double upwardRate = Math.max(0.0, sample.upwardDistance()) / sample.elapsedTicks();
    if (horizontalRate > maxHorizontalPerTick) {
      return Optional.of(
          new Detection(
              ViolationType.MOVEMENT,
              points,
              String.format(
                  Locale.ROOT,
                  "vitesse horizontale %.2f blocs/tick > %.2f",
                  horizontalRate,
                  maxHorizontalPerTick)));
    }
    if (upwardRate > maxUpwardPerTick) {
      return Optional.of(
          new Detection(
              ViolationType.MOVEMENT,
              points,
              String.format(
                  Locale.ROOT, "élévation %.2f blocs/tick > %.2f", upwardRate, maxUpwardPerTick)));
    }
    return Optional.empty();
  }
}
