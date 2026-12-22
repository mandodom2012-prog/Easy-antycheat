package pl.mandodom.anticheat;

import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.player.PlayerToggleFlightEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

public final class EasyAntiCheat extends JavaPlugin implements Listener {
    private double maxHorizontalStep;
    private double maxVerticalStep;
    private double maxHorizontalSpeed;
    private boolean consoleAlerts;
    private boolean rollback;
    private boolean blockNonOpFlight;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        maxHorizontalStep = getConfig().getDouble("max-horizontal-step", 8.0);
        maxVerticalStep = getConfig().getDouble("max-vertical-step", 8.0);
        maxHorizontalSpeed = getConfig().getDouble("max-horizontal-speed", 1.45);
        consoleAlerts = getConfig().getBoolean("console-alerts", true);
        rollback = getConfig().getBoolean("rollback", true);
        blockNonOpFlight = getConfig().getBoolean("block-non-op-flight", true);
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("EasyAntiCheat wlaczony.");
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        enforceFlight(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onToggleFlight(PlayerToggleFlightEvent event) {
        Player player = event.getPlayer();
        if (!blockNonOpFlight || player.isOp() || isCreativeOrSpectator(player)) return;
        event.setCancelled(true);
        player.setFlying(false);
        player.setAllowFlight(false);
        alert(player, "probowal wlaczyc latanie bez OP");
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        // Teleporty serwera/pluginow sa obslugiwane osobno i nie sa cheatem.
        if (event instanceof PlayerTeleportEvent) return;

        Player player = event.getPlayer();
        if (!player.isOp() && !isCreativeOrSpectator(player)
                && blockNonOpFlight && (player.isFlying() || player.getAllowFlight())) {
            player.setFlying(false);
            player.setAllowFlight(false);
            event.setTo(event.getFrom());
            alert(player, "wykryto latanie bez OP");
            return;
        }

        Location from = event.getFrom();
        Location to = event.getTo();
        if (to == null || from.getWorld() == null || !from.getWorld().equals(to.getWorld())) return;
        if (player.isOp() || isMovementExempt(player)) return;

        double dx = to.getX() - from.getX();
        double dy = to.getY() - from.getY();
        double dz = to.getZ() - from.getZ();
        double horizontal = Math.sqrt(dx * dx + dz * dz);

        boolean impossibleStep = horizontal > maxHorizontalStep || Math.abs(dy) > maxVerticalStep;
        boolean suspiciousSpeed = !hasExternalMovement(player) && horizontal > maxHorizontalSpeed;

        if (impossibleStep || suspiciousSpeed) {
            if (rollback) {
                event.setTo(from);
                player.setFallDistance(0.0f);
            }
            alert(player, impossibleStep
                    ? "podejrzany skok pozycji/teleport"
                    : "podejrzana predkosc ruchu");
        }
    }

    private void enforceFlight(Player player) {
        if (!blockNonOpFlight || player.isOp() || isCreativeOrSpectator(player)) return;
        if (player.getAllowFlight()) {
            player.setFlying(false);
            player.setAllowFlight(false);
        }
    }

    private boolean isCreativeOrSpectator(Player player) {
        return player.getGameMode() == GameMode.CREATIVE
                || player.getGameMode() == GameMode.SPECTATOR;
    }

    private boolean isMovementExempt(Player player) {
        return player.isInsideVehicle()
                || player.isGliding()
                || player.isSwimming()
                || player.isRiptiding()
                || player.isFlying()
                || player.isInWater()
                || player.isClimbing()
                || player.hasPotionEffect(PotionEffectType.LEVITATION)
                || player.hasPotionEffect(PotionEffectType.SLOW_FALLING);
    }

    private boolean hasExternalMovement(Player player) {
        Vector velocity = player.getVelocity();
        return velocity.lengthSquared() > 0.30
                || player.hasPotionEffect(PotionEffectType.SPEED)
                || player.hasPotionEffect(PotionEffectType.JUMP_BOOST);
    }

    private void alert(Player player, String reason) {
        if (consoleAlerts) getLogger().warning(player.getName() + " - " + reason);
    }
}
