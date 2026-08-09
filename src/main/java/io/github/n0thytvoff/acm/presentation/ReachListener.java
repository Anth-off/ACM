package io.github.n0thytvoff.acm.presentation;

import io.github.n0thytvoff.acm.application.ViolationService;
import io.github.n0thytvoff.acm.domain.ReachAnalyzer;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;

/** Vérifie la portée des interactions avec des blocs, observable sans composant client. */
public final class ReachListener implements Listener {
  private final ReachAnalyzer analyzer;
  private final ViolationService violations;
  private final boolean cancelSuspicious;

  public ReachListener(
      ReachAnalyzer analyzer, ViolationService violations, boolean cancelSuspicious) {
    this.analyzer = analyzer;
    this.violations = violations;
    this.cancelSuspicious = cancelSuspicious;
  }

  @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
  public void onInteract(PlayerInteractEvent event) {
    Block block = event.getClickedBlock();
    Player player = event.getPlayer();
    if (block == null
        || player.getGameMode() == GameMode.CREATIVE
        || player.getGameMode() == GameMode.SPECTATOR) {
      return;
    }
    Location center = block.getLocation().add(0.5, 0.5, 0.5);
    double distance = player.getEyeLocation().distance(center);
    analyzer
        .analyze(distance)
        .ifPresent(
            detection -> {
              violations.report(player, detection);
              if (cancelSuspicious) {
                event.setCancelled(true);
              }
            });
  }
}
