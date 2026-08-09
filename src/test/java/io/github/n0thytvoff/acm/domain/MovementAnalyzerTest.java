package io.github.n0thytvoff.acm.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class MovementAnalyzerTest {
  private final MovementAnalyzer analyzer = new MovementAnalyzer(1.1, 1.5, 4.0);

  @Test
  void acceptsMovementInsideThresholds() {
    assertThat(analyzer.analyze(new MovementSample(2.0, 1.0, 2))).isEmpty();
  }

  @Test
  void reportsExcessiveHorizontalMovement() {
    Detection detection = analyzer.analyze(new MovementSample(2.4, 0.0, 2)).orElseThrow();

    assertThat(detection.type()).isEqualTo(ViolationType.MOVEMENT);
    assertThat(detection.points()).isEqualTo(4.0);
    assertThat(detection.reason()).contains("horizontale");
  }

  @Test
  void reportsExcessiveUpwardMovement() {
    Detection detection = analyzer.analyze(new MovementSample(0.0, 1.6, 1)).orElseThrow();

    assertThat(detection.reason()).contains("élévation");
  }

  @Test
  void rejectsInvalidConfigurationAndSamples() {
    assertThatThrownBy(() -> new MovementAnalyzer(0.0, 1.0, 1.0))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> new MovementSample(-1.0, 0.0, 1))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
