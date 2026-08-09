package io.github.n0thytvoff.acm.domain;

/** État de risque après prise en compte d'un nouveau signal. */
public record RiskDecision(double score, boolean actionRequired) {}
