package dev.updraft.upcoins.cosmetics;

import dev.updraft.upcoins.Msg;
import dev.updraft.upcoins.UpCoinsPlugin;
import dev.updraft.upcoins.model.PlayerData;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class Cosmetics {

    private static final Map<String, String> NAMES = new LinkedHashMap<>();
    static {
        NAMES.put("fire-trail", "Fire Trail");
        NAMES.put("wings", "Starlight Wings");
        NAMES.put("flame-wings", "Phoenix Wings");
        NAMES.put("angel-wings", "Celestial Wings");
        NAMES.put("demon-wings", "Abyss Wings");
        NAMES.put("floating-fire", "Floating Flame");
        NAMES.put("soul-orbit", "Soul Orbit");
        NAMES.put("lightning-aura", "Storm Aura");
        NAMES.put("heart-aura", "Heart Aura");
        NAMES.put("fairy-dust", "Fairy Dust");
        NAMES.put("ender-aura", "Ender Aura");
        NAMES.put("frost-trail", "Frost Trail");
        NAMES.put("cherry-blossom", "Cherry Blossom");
        NAMES.put("dragon-aura", "Dragon Aura");
        NAMES.put("halo", "Divine Halo");
        NAMES.put("totem-aura", "Totem Spirit");
        NAMES.put("portal-trail", "Rift Trail");
        NAMES.put("music-notes", "Melody");
        NAMES.put("emerald-aura", "Emerald Aura");
        NAMES.put("cosmic-wings", "Cosmic Wings");
    }

    private static final Map<String, Long> DEFAULT_PRICES = Map.ofEntries(
            Map.entry("fire-trail", 100L),
            Map.entry("wings", 250L),
            Map.entry("frost-trail", 350L),
            Map.entry("heart-aura", 450L),
            Map.entry("fairy-dust", 550L),
            Map.entry("floating-fire", 700L),
            Map.entry("music-notes", 750L),
            Map.entry("cherry-blossom", 850L),
            Map.entry("emerald-aura", 1000L),
            Map.entry("portal-trail", 1200L),
            Map.entry("ender-aura", 1400L),
            Map.entry("soul-orbit", 1600L),
            Map.entry("halo", 1900L),
            Map.entry("totem-aura", 2200L),
            Map.entry("lightning-aura", 2600L),
            Map.entry("dragon-aura", 3200L),
            Map.entry("flame-wings", 3800L),
            Map.entry("angel-wings", 4500L),
            Map.entry("demon-wings", 5500L),
            Map.entry("cosmic-wings", 7500L)
    );

    public static final Set<String> IDS = Set.copyOf(NAMES.keySet());

    private final UpCoinsPlugin plugin;
    private final Map<UUID, Set<String>> active = new ConcurrentHashMap<>();
    private final Map<UUID, Location> lastPos = new ConcurrentHashMap<>();
    private long tick;

    public Cosmetics(UpCoinsPlugin plugin) {
        this.plugin = plugin;
        plugin.getServer().getScheduler().runTaskTimer(plugin, this::tick, 2L, 2L);
    }

    public Set<String> activeOf(UUID uuid) {
        return active.computeIfAbsent(uuid, id -> ConcurrentHashMap.newKeySet());
    }

    public void clear(UUID uuid) {
        active.remove(uuid);
        lastPos.remove(uuid);
    }

    public void toggle(Player player, String id) {
        if (!IDS.contains(id)) {
            Msg.send(player, "&cThat cosmetic does not exist.");
            return;
        }
        PlayerData data = plugin.coins().cached(player.getUniqueId());
        if (data == null) {
            Msg.send(player, "&7Your balance is still loading. Try again in a moment.");
            return;
        }

        if (data.owns(id)) {
            Set<String> enabled = activeOf(player.getUniqueId());
            if (enabled.remove(id)) {
                Msg.send(player, "&e" + title(id) + " &7turned off.");
            } else {
                enabled.add(id);
                Msg.send(player, "&e" + title(id) + " &7turned on.");
            }
            return;
        }

        long price = price(id);
        Msg.send(player, "&7Purchasing &e" + title(id) + "&7...");
        plugin.coins().purchaseCosmetic(player.getUniqueId(), player.getName(), id, price)
                .whenComplete((result, error) -> plugin.getServer().getScheduler().runTask(plugin, () -> {
                    if (!player.isOnline()) return;
                    if (error != null) {
                        plugin.getLogger().warning("Cosmetic purchase failed for " + player.getName()
                                + ": " + error.getMessage());
                        Msg.send(player, "&cThe purchase failed because storage could not be reached. You were not charged.");
                        return;
                    }
                    switch (result.status()) {
                        case PURCHASED -> {
                            activeOf(player.getUniqueId()).add(id);
                            plugin.perks().refresh(result.data());
                            Msg.send(player, "&aPurchased &e" + title(id) + " &afor &e" + price
                                    + " &aUpCoins. It is now enabled!");
                        }
                        case ALREADY_OWNED -> {
                            Msg.send(player, "&eYou already own " + title(id) + "&e. Toggle it for free!");
                            activeOf(player.getUniqueId()).add(id);
                        }
                        case INSUFFICIENT_FUNDS -> Msg.send(player, "&cYou need &e"
                                + Math.max(0L, price - result.data().coins) + " &cmore UpCoins for &e"
                                + title(id) + "&c.");
                    }
                }));
    }

    public String title(String id) {
        return NAMES.getOrDefault(id, id);
    }

    public long price(String id) {
        return Math.max(0L, plugin.getConfig().getLong(
                "cosmetics." + id + ".price", DEFAULT_PRICES.getOrDefault(id, 0L)));
    }

    private void tick() {
        tick += 2;
        for (Player player : plugin.getServer().getOnlinePlayers()) {
            Set<String> enabled = activeOf(player.getUniqueId());
            if (enabled.isEmpty()) continue;

            Location location = player.getLocation();
            Location previous = lastPos.put(player.getUniqueId(), location.clone());
            boolean moving = previous != null && previous.getWorld() == location.getWorld()
                    && previous.distanceSquared(location) > 0.025;

            for (String id : enabled) {
                switch (id) {
                    case "fire-trail" -> trail(player, moving, Particle.FLAME, Particle.SMOKE);
                    case "wings" -> wings(player, Particle.END_ROD, Particle.GLOW, 0.95);
                    case "flame-wings" -> wings(player, Particle.FLAME, Particle.SMOKE, 1.05);
                    case "angel-wings" -> wings(player, Particle.END_ROD, Particle.TOTEM_OF_UNDYING, 1.15);
                    case "demon-wings" -> wings(player, Particle.SOUL_FIRE_FLAME, Particle.SMOKE, 1.25);
                    case "floating-fire" -> floatingFire(player);
                    case "soul-orbit" -> orbit(player, Particle.SOUL_FIRE_FLAME, Particle.SOUL, 1.05, 3);
                    case "lightning-aura" -> lightning(player);
                    case "heart-aura" -> orbit(player, Particle.HEART, Particle.HAPPY_VILLAGER, 0.85, 5);
                    case "fairy-dust" -> orbit(player, Particle.WAX_ON, Particle.END_ROD, 1.15, 4);
                    case "ender-aura" -> orbit(player, Particle.PORTAL, Particle.REVERSE_PORTAL, 1.0, 5);
                    case "frost-trail" -> trail(player, moving, Particle.SNOWFLAKE, Particle.CLOUD);
                    case "cherry-blossom" -> cherry(player);
                    case "dragon-aura" -> dragon(player);
                    case "halo" -> halo(player, Particle.END_ROD);
                    case "totem-aura" -> orbit(player, Particle.TOTEM_OF_UNDYING, Particle.GLOW, 1.0, 4);
                    case "portal-trail" -> trail(player, moving, Particle.PORTAL, Particle.REVERSE_PORTAL);
                    case "music-notes" -> music(player);
                    case "emerald-aura" -> orbit(player, Particle.HAPPY_VILLAGER, Particle.WAX_ON, 0.9, 4);
                    case "cosmic-wings" -> wings(player, Particle.PORTAL, Particle.END_ROD, 1.35);
                }
            }
        }
    }

    private void trail(Player player, boolean moving, Particle main, Particle secondary) {
        if (!moving) return;
        Location at = player.getLocation().add(0, 0.12, 0);
        World world = at.getWorld();
        world.spawnParticle(main, at, 5, 0.24, 0.08, 0.24, 0.015);
        world.spawnParticle(secondary, at, 2, 0.18, 0.05, 0.18, 0.005);
    }

    private void wings(Player player, Particle feather, Particle sparkle, double scale) {
        Location base = player.getLocation().add(0, 1.28, 0);
        Vector forward = base.getDirection().setY(0);
        if (forward.lengthSquared() < 0.001) return;
        forward.normalize();
        Vector back = forward.clone().multiply(-0.42);
        Vector right = new Vector(forward.getZ(), 0, -forward.getX());
        base.add(back);

        for (int side : new int[]{-1, 1}) {
            for (int i = 0; i <= 10; i++) {
                double t = i / 10.0;
                double spread = (0.12 + t * 0.82) * scale;
                double lift = (Math.sin(t * Math.PI) * 0.52 + t * 0.08) * scale;
                Location point = base.clone().add(right.clone().multiply(side * spread)).add(0, lift, 0);
                player.getWorld().spawnParticle(feather, point, 1, 0.015, 0.015, 0.015, 0);
                if (i % 2 == 0) {
                    Location edge = point.clone().add(right.clone().multiply(side * 0.10)).add(0, -0.10, 0);
                    player.getWorld().spawnParticle(sparkle, edge, 1, 0, 0, 0, 0);
                }
            }
        }
    }

    private void floatingFire(Player player) {
        Location center = player.getLocation().add(0, 1.35, 0);
        double angle = tick * 0.075;
        double x = Math.cos(angle) * 0.52;
        double z = Math.sin(angle) * 0.52;
        Location flame = center.clone().add(x, Math.sin(angle * 1.7) * 0.12, z);
        player.getWorld().spawnParticle(Particle.FLAME, flame, 2, 0.025, 0.04, 0.025, 0.005);
        player.getWorld().spawnParticle(Particle.SMOKE, flame, 1, 0.02, 0.02, 0.02, 0.002);
        player.getWorld().spawnParticle(Particle.LAVA, flame, 1, 0, 0, 0, 0);
    }

    private void orbit(Player player, Particle primary, Particle accent, double radius, int points) {
        Location center = player.getLocation().add(0, 1.0, 0);
        for (int i = 0; i < points; i++) {
            double angle = tick * 0.055 + (Math.PI * 2 * i / points);
            double y = Math.sin(angle * 1.5) * 0.42;
            Location point = center.clone().add(Math.cos(angle) * radius, y, Math.sin(angle) * radius);
            player.getWorld().spawnParticle(primary, point, 1, 0, 0, 0, 0);
            if (i % 2 == 0) player.getWorld().spawnParticle(accent, point.clone().add(0, 0.12, 0), 1, 0, 0, 0, 0);
        }
    }

    private void lightning(Player player) {
        Location center = player.getLocation().add(0, 1.0, 0);
        for (int i = 0; i < 3; i++) {
            double angle = tick * 0.12 + i * (Math.PI * 2 / 3);
            Location point = center.clone().add(Math.cos(angle) * 0.7, Math.sin(angle * 2) * 0.45, Math.sin(angle) * 0.7);
            player.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, point, 3, 0.08, 0.08, 0.08, 0.03);
            player.getWorld().spawnParticle(Particle.CRIT, point, 1, 0, 0, 0, 0);
        }
    }

    private void cherry(Player player) {
        Location center = player.getLocation().add(0, 1.65, 0);
        double angle = tick * 0.035;
        Location point = center.clone().add(Math.cos(angle) * 0.65, Math.sin(angle * 1.8) * 0.35, Math.sin(angle) * 0.65);
        player.getWorld().spawnParticle(Particle.CHERRY_LEAVES, point, 2, 0.08, 0.08, 0.08, 0.01);
        player.getWorld().spawnParticle(Particle.HAPPY_VILLAGER, point, 1, 0, 0, 0, 0);
    }

    private void dragon(Player player) {
        Location center = player.getLocation().add(0, 1.0, 0);
        double angle = tick * 0.08;
        for (int i = 0; i < 2; i++) {
            double a = angle + i * Math.PI;
            Location point = center.clone().add(Math.cos(a) * 0.58, Math.sin(a * 1.5) * 0.35, Math.sin(a) * 0.58);
            player.getWorld().spawnParticle(Particle.DRAGON_BREATH, point, 2, 0.04, 0.04, 0.04, 0.005);
            player.getWorld().spawnParticle(Particle.SOUL_FIRE_FLAME, point, 1, 0, 0, 0, 0);
        }
    }

    private void halo(Player player, Particle particle) {
        Location center = player.getLocation().add(0, 2.18, 0);
        for (int i = 0; i < 12; i++) {
            double angle = tick * 0.045 + Math.PI * 2 * i / 12;
            Location point = center.clone().add(Math.cos(angle) * 0.38, Math.sin(angle) * 0.045, Math.sin(angle) * 0.38);
            player.getWorld().spawnParticle(particle, point, 1, 0, 0, 0, 0);
        }
    }

    private void music(Player player) {
        Location center = player.getLocation().add(0, 1.2, 0);
        for (int i = 0; i < 3; i++) {
            double angle = tick * 0.06 + i * (Math.PI * 2 / 3);
            Location point = center.clone().add(Math.cos(angle) * 0.65, 0.25 + Math.sin(angle * 1.5) * 0.45, Math.sin(angle) * 0.65);
            player.getWorld().spawnParticle(Particle.NOTE, point, 1, 0, 0, 0, (i + 1) / 24.0);
        }
    }
}
