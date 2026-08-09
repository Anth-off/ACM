package io.github.n0thytvoff.acm.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class ReachAnalyzerTest {
  private final ReachAnalyzer analyzer = new ReachAnalyzer(6.5, 6.0);

  @Test
  void acceptsReachAtThreshold() {
    assertThat(analyzer.analyze(6.5)).isEmpty();
  }

  @Test
  void reportsReachBeyondThreshold() {
    Detection detection = analyzer.analyze(6.51).orElseThrow();

    assertThat(detection.type()).isEqualTo(ViolationType.REACH);
    assertThat(detection.reason()).contains("6.51");
  }

  @Test
  void rejectsInvalidValues() {
    assertThatThrownBy(() -> new ReachAnalyzer(-1.0, 2.0))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> analyzer.analyze(Double.NaN))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
