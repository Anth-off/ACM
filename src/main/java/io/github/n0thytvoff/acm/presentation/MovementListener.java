package io.github.n0thytvoff.acm.presentation;

import io.github.n0thytvoff.acm.application.ViolationService;
import io.github.n0thytvoff.acm.domain.MovementAnalyzer;
import io.github.n0thytvoff.acm.domain.MovementSample;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;

/** Observe uniquement les mouvements que le serveur reçoit, avec exemptions explicites. */
public final class MovementListener implements Listener {
  private final Map<UUID, PreviousPosition> previousPositions = new HashMap<>();
  private final MovementAnalyzer analyzer;
  private final ViolationService violations;

  public MovementListener(MovementAnalyzer analyzer, ViolationService violations) {
    this.analyzer = analyzer;
    this.violations = violations;
  }

  @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
  public void onMove(PlayerMoveEvent event) {
    Location to = event.getTo();
    Player player = event.getPlayer();
    if (to == null || exempt(player)) {
      previousPositions.remove(player.getUniqueId());
      return;
    }
    PreviousPosition previous =
        previousPositions.put(
            player.getUniqueId(), new PreviousPosition(to.clone(), player.getTicksLived()));
    if (previous == null || !previous.location().getWorld().equals(to.getWorld())) {
      return;
    }
    long elapsedTicks = Math.max(1L, player.getTicksLived() - previous.tick());
    double dx = to.getX() - previous.location().getX();
    double dz = to.getZ() - previous.location().getZ();
    double horizontal = Math.hypot(dx, dz);
    double upward = to.getY() - previous.location().getY();
    analyzer
        .analyze(new MovementSample(horizontal, upward, elapsedTicks))
        .ifPresent(detection -> violations.report(player, detection));
  }

  @EventHandler
  public void onTeleport(PlayerTeleportEvent event) {
    previousPositions.remove(event.getPlayer().getUniqueId());
  }

  @EventHandler
  public void onQuit(PlayerQuitEvent event) {
    previousPositions.remove(event.getPlayer().getUniqueId());
    violations.clear(event.getPlayer());
  }

  private boolean exempt(Player player) {
    GameMode mode = player.getGameMode();
    return mode == GameMode.CREATIVE
        || mode == GameMode.SPECTATOR
        || player.getAllowFlight()
        || player.isFlying()
        || player.isGliding()
        || player.isInsideVehicle()
        || player.isRiptiding()
        || player.isSwimming()
        || player.hasPotionEffect(org.bukkit.potion.PotionEffectType.SPEED)
        || player.hasPotionEffect(org.bukkit.potion.PotionEffectType.JUMP_BOOST);
  }

  private record PreviousPosition(Location location, long tick) {}
}
