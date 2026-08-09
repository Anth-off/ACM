package io.github.n0thytvoff.acm;

import io.github.n0thytvoff.acm.application.ViolationService;
import io.github.n0thytvoff.acm.domain.MovementAnalyzer;
import io.github.n0thytvoff.acm.domain.ReachAnalyzer;
import io.github.n0thytvoff.acm.infrastructure.PluginSettings;
import io.github.n0thytvoff.acm.infrastructure.PluginSettingsLoader;
import io.github.n0thytvoff.acm.presentation.AcmCommand;
import io.github.n0thytvoff.acm.presentation.MovementListener;
import io.github.n0thytvoff.acm.presentation.ReachListener;
import io.github.n0thytvoff.acm.presentation.ResourcePackListener;
import java.util.Objects;
import org.bukkit.command.PluginCommand;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

/** Point d'entrée Paper du plugin ACM. */
public final class AcmPlugin extends JavaPlugin {
  private ViolationService violationService;

  @Override
  public void onEnable() {
    saveDefaultConfig();
    reloadAcm();
    PluginCommand command = Objects.requireNonNull(getCommand("acm"), "Commande acm absente");
    AcmCommand executor = new AcmCommand(this);
    command.setExecutor(executor);
    command.setTabCompleter(executor);
    getLogger()
        .info(
            "ACM %s actif. Les contrôles sont côté serveur et ne lisent pas les mods du client."
                .formatted(getPluginMeta().getVersion()));
  }

  @Override
  public void onDisable() {
    HandlerList.unregisterAll(this);
  }

  public void reloadAcm() {
    reloadConfig();
    PluginSettings settings = PluginSettingsLoader.load(getConfig());
    ViolationService newService = new ViolationService(settings, getLogger());

    HandlerList.unregisterAll(this);
    PluginManager manager = getServer().getPluginManager();
    if (settings.movement().enabled()) {
      manager.registerEvents(
          new MovementListener(
              new MovementAnalyzer(
                  settings.movement().maxHorizontal(),
                  settings.movement().maxUpward(),
                  settings.movement().points()),
              newService),
          this);
    }
    if (settings.reach().enabled()) {
      manager.registerEvents(
          new ReachListener(
              new ReachAnalyzer(settings.reach().maxDistance(), settings.reach().points()),
              newService,
              settings.reach().cancelInteraction()),
          this);
    }
    manager.registerEvents(new ResourcePackListener(settings.resourcePack(), newService), this);
    violationService = newService;
  }

  public ViolationService getViolationService() {
    return Objects.requireNonNull(violationService, "ACM n'est pas initialisé");
  }
}
