package io.github.n0thytvoff.acm.application;

import io.github.n0thytvoff.acm.domain.Detection;
import io.github.n0thytvoff.acm.domain.RiskDecision;
import io.github.n0thytvoff.acm.domain.RiskLedger;
import io.github.n0thytvoff.acm.infrastructure.PluginSettings;
import java.time.Clock;
import java.util.Locale;
import java.util.logging.Logger;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

/** Orchestre l'agrégation, les alertes et l'éventuelle sanction configurée. */
public final class ViolationService {
  private final RiskLedger ledger;
  private final PluginSettings settings;
  private final Logger logger;
  private final Clock clock;

  public ViolationService(PluginSettings settings, Logger logger) {
    this(settings, logger, Clock.systemUTC());
  }

  ViolationService(PluginSettings settings, Logger logger, Clock clock) {
    this.settings = settings;
    this.logger = logger;
    this.clock = clock;
    this.ledger = new RiskLedger(settings.risk().threshold(), settings.risk().decayPerSecond());
  }

  public RiskDecision report(Player player, Detection detection) {
    if (player.hasPermission("acm.bypass")) {
      return new RiskDecision(0.0, false);
    }
    RiskDecision decision = ledger.record(player.getUniqueId(), detection, clock.instant());
    String alert =
        "[ACM] %s: %s (score %.1f)"
            .formatted(player.getName(), detection.reason(), decision.score());
    if (settings.logging().console()) {
      logger.warning(alert);
    }
    if (settings.logging().permittedPlayers()) {
      Component message = Component.text(alert, NamedTextColor.YELLOW);
      Bukkit.getOnlinePlayers().stream()
          .filter(viewer -> viewer.hasPermission("acm.alerts"))
          .forEach(viewer -> viewer.sendMessage(message));
    }
    if (decision.actionRequired() && settings.enforcement().kickEnabled()) {
      player.kick(Component.text(settings.enforcement().kickMessage(), NamedTextColor.RED));
      ledger.clear(player.getUniqueId());
    }
    return decision;
  }

  public double score(Player player) {
    return ledger.score(player.getUniqueId(), clock.instant());
  }

  public String formattedScore(Player player) {
    return String.format(Locale.ROOT, "%.1f", score(player));
  }

  public void clear(Player player) {
    ledger.clear(player.getUniqueId());
  }
}
