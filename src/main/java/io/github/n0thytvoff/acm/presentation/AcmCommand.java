package io.github.n0thytvoff.acm.presentation;

import io.github.n0thytvoff.acm.AcmPlugin;
import io.github.n0thytvoff.acm.application.ViolationService;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

/** Commande d'administration minimale et sûre. */
public final class AcmCommand implements CommandExecutor, TabCompleter {
  private static final List<String> SUBCOMMANDS = List.of("status", "reload", "inspect");

  private final AcmPlugin plugin;

  public AcmCommand(AcmPlugin plugin) {
    this.plugin = plugin;
  }

  @Override
  public boolean onCommand(
      @NotNull CommandSender sender,
      @NotNull Command command,
      @NotNull String label,
      @NotNull String[] args) {
    if (!sender.hasPermission("acm.admin")) {
      sender.sendMessage(Component.text("Permission insuffisante.", NamedTextColor.RED));
      return true;
    }
    if (args.length == 0 || args[0].equalsIgnoreCase("status")) {
      sender.sendMessage(
          Component.text(
              "ACM " + plugin.getPluginMeta().getVersion() + " est actif.", NamedTextColor.GREEN));
      return true;
    }
    if (args[0].equalsIgnoreCase("reload")) {
      try {
        plugin.reloadAcm();
        sender.sendMessage(Component.text("Configuration ACM rechargée.", NamedTextColor.GREEN));
      } catch (IllegalArgumentException exception) {
        sender.sendMessage(
            Component.text(
                "Configuration refusée : " + exception.getMessage(), NamedTextColor.RED));
      }
      return true;
    }
    if (args[0].equalsIgnoreCase("inspect") && args.length == 2) {
      Player player = Bukkit.getPlayerExact(args[1]);
      if (player == null) {
        sender.sendMessage(Component.text("Joueur introuvable.", NamedTextColor.RED));
        return true;
      }
      ViolationService violations = plugin.getViolationService();
      sender.sendMessage(
          Component.text(
              "Score ACM de " + player.getName() + " : " + violations.formattedScore(player),
              NamedTextColor.YELLOW));
      return true;
    }
    sender.sendMessage(
        Component.text("Usage : /acm <status|reload|inspect joueur>", NamedTextColor.RED));
    return true;
  }

  @Override
  public List<String> onTabComplete(
      @NotNull CommandSender sender,
      @NotNull Command command,
      @NotNull String alias,
      @NotNull String[] args) {
    if (args.length == 1) {
      String prefix = args[0].toLowerCase(java.util.Locale.ROOT);
      return SUBCOMMANDS.stream().filter(value -> value.startsWith(prefix)).toList();
    }
    if (args.length == 2 && args[0].equalsIgnoreCase("inspect")) {
      return Bukkit.getOnlinePlayers().stream().map(Player::getName).sorted().toList();
    }
    return List.of();
  }
}
