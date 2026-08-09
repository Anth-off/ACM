package io.github.n0thytvoff.acm.infrastructure;

/** Configuration validée utilisée par l'application. */
public record PluginSettings(
    Movement movement,
    Reach reach,
    Risk risk,
    Enforcement enforcement,
    ResourcePack resourcePack,
    Logging logging) {
  public record Movement(boolean enabled, double maxHorizontal, double maxUpward, double points) {}

  public record Reach(
      boolean enabled, double maxDistance, boolean cancelInteraction, double points) {}

  public record Risk(double threshold, double decayPerSecond) {}

  public record Enforcement(boolean kickEnabled, String kickMessage) {}

  public record ResourcePack(
      String url, byte[] sha1, boolean required, String prompt, boolean kickOnDecline) {
    public ResourcePack {
      sha1 = sha1.clone();
    }

    @Override
    public byte[] sha1() {
      return sha1.clone();
    }

    public boolean configured() {
      return !url.isBlank();
    }
  }

  public record Logging(boolean console, boolean permittedPlayers) {}
}
