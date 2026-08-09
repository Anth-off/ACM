package io.github.n0thytvoff.acm.domain;

import java.util.Objects;

/** Résultat immuable produit par un contrôle côté serveur. */
public record Detection(ViolationType type, double points, String reason) {
  public Detection {
    Objects.requireNonNull(type, "type");
    Objects.requireNonNull(reason, "reason");
    if (!Double.isFinite(points) || points <= 0.0) {
      throw new IllegalArgumentException("Les points doivent être finis et strictement positifs");
    }
    if (reason.isBlank()) {
      throw new IllegalArgumentException("La raison ne peut pas être vide");
    }
  }
}
