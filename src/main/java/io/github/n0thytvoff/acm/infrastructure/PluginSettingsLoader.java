package io.github.n0thytvoff.acm.infrastructure;

import java.net.URI;
import java.util.HexFormat;
import java.util.Objects;
import org.bukkit.configuration.file.FileConfiguration;

/** Transforme config.yml en valeurs sûres et échoue clairement en cas d'erreur. */
public final class PluginSettingsLoader {
  private PluginSettingsLoader() {}

  public static PluginSettings load(FileConfiguration config) {
    PluginSettings.Movement movement =
        new PluginSettings.Movement(
            config.getBoolean("detection.movement.enabled", true),
            positive(config, "detection.movement.max-horizontal-blocks-per-tick"),
            positive(config, "detection.movement.max-upward-blocks-per-tick"),
            positive(config, "detection.movement.points"));
    PluginSettings.Reach reach =
        new PluginSettings.Reach(
            config.getBoolean("detection.reach.enabled", true),
            positive(config, "detection.reach.max-block-distance"),
            config.getBoolean("detection.reach.cancel-suspicious-interaction", true),
            positive(config, "detection.reach.points"));
    PluginSettings.Risk risk =
        new PluginSettings.Risk(
            positive(config, "risk.action-threshold"),
            nonNegative(config, "risk.decay-points-per-second"));
    PluginSettings.Enforcement enforcement =
        new PluginSettings.Enforcement(
            config.getBoolean("enforcement.kick-enabled", false),
            requiredText(config, "enforcement.kick-message"));
    PluginSettings.ResourcePack resourcePack = resourcePack(config);
    PluginSettings.Logging logging =
        new PluginSettings.Logging(
            config.getBoolean("logging.alerts-to-console", true),
            config.getBoolean("logging.alerts-to-permitted-players", true));
    return new PluginSettings(movement, reach, risk, enforcement, resourcePack, logging);
  }

  private static PluginSettings.ResourcePack resourcePack(FileConfiguration config) {
    String url = Objects.requireNonNullElse(config.getString("resource-pack.url"), "").trim();
    String sha1Text = Objects.requireNonNullElse(config.getString("resource-pack.sha1"), "").trim();
    boolean required = config.getBoolean("resource-pack.required", false);
    if (!url.isBlank()) {
      URI uri;
      try {
        uri = URI.create(url);
      } catch (IllegalArgumentException exception) {
        throw new IllegalArgumentException("resource-pack.url est invalide", exception);
      }
      if (!"https".equalsIgnoreCase(uri.getScheme())) {
        throw new IllegalArgumentException("resource-pack.url doit utiliser HTTPS");
      }
      if (!sha1Text.matches("[0-9a-fA-F]{40}")) {
        throw new IllegalArgumentException(
            "resource-pack.sha1 doit contenir 40 caractères hexadécimaux");
      }
    } else if (required) {
      throw new IllegalArgumentException("Un pack obligatoire nécessite resource-pack.url");
    }
    byte[] sha1 = sha1Text.isBlank() ? new byte[0] : HexFormat.of().parseHex(sha1Text);
    return new PluginSettings.ResourcePack(
        url,
        sha1,
        required,
        requiredText(config, "resource-pack.prompt"),
        config.getBoolean("resource-pack.kick-on-decline", true));
  }

  private static double positive(FileConfiguration config, String path) {
    double value = config.getDouble(path, Double.NaN);
    if (!Double.isFinite(value) || value <= 0.0) {
      throw new IllegalArgumentException(path + " doit être strictement positif");
    }
    return value;
  }

  private static double nonNegative(FileConfiguration config, String path) {
    double value = config.getDouble(path, Double.NaN);
    if (!Double.isFinite(value) || value < 0.0) {
      throw new IllegalArgumentException(path + " doit être positif ou nul");
    }
    return value;
  }

  private static String requiredText(FileConfiguration config, String path) {
    String value = Objects.requireNonNullElse(config.getString(path), "").trim();
    if (value.isBlank()) {
      throw new IllegalArgumentException(path + " ne peut pas être vide");
    }
    return value;
  }
}
