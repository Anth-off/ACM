package io.github.n0thytvoff.acm.presentation;

import io.github.n0thytvoff.acm.application.ViolationService;
import io.github.n0thytvoff.acm.domain.Detection;
import io.github.n0thytvoff.acm.domain.ViolationType;
import io.github.n0thytvoff.acm.infrastructure.PluginSettings;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerResourcePackStatusEvent;

/** Propose ou impose le pack serveur configuré et traite le statut déclaré par Minecraft. */
public final class ResourcePackListener implements Listener {
  private static final double PACK_REFUSAL_POINTS = 20.0;

  private final PluginSettings.ResourcePack settings;
  private final ViolationService violations;

  public ResourcePackListener(PluginSettings.ResourcePack settings, ViolationService violations) {
    this.settings = settings;
    this.violations = violations;
  }

  @EventHandler
  public void onJoin(PlayerJoinEvent event) {
    if (!settings.configured()) {
      return;
    }
    event
        .getPlayer()
        .setResourcePack(
            settings.url(),
            settings.sha1(),
            Component.text(settings.prompt()),
            settings.required());
  }

  @EventHandler
  public void onStatus(PlayerResourcePackStatusEvent event) {
    if (!settings.configured() || !settings.required()) {
      return;
    }
    String status = event.getStatus().name();
    if (!status.equals("DECLINED") && !status.equals("FAILED_DOWNLOAD")) {
      return;
    }
    Player player = event.getPlayer();
    violations.report(
        player,
        new Detection(
            ViolationType.RESOURCE_PACK,
            PACK_REFUSAL_POINTS,
            "pack serveur obligatoire refusé ou indisponible"));
    if (settings.kickOnDecline() && player.isOnline()) {
      player.kick(
          Component.text(
              "Le pack de ressources approuvé est obligatoire sur ce serveur.",
              NamedTextColor.RED));
    }
  }
}
