package local.mmm.creepercontrol;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Animals;
import org.bukkit.entity.Creeper;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Enderman;
import org.bukkit.entity.Golem;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.bukkit.entity.WanderingTrader;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.ExplosionPrimeEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class MMMWorldCreeperControlPlugin extends JavaPlugin implements Listener, TabCompleter {

    private static final String RELOAD_PERMISSION = "mmmcreepercontrol.reload";

    private final Map<String, WorldRule> worldRules = new HashMap<>();
    private boolean debugLogging;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        reloadRules();
        getServer().getPluginManager().registerEvents(this, this);
        if (getCommand("mmmcreepercontrol") != null) {
            getCommand("mmmcreepercontrol").setTabCompleter(this);
        }
        getLogger().info("Enabled v" + getPluginMeta().getVersion() + " with " + worldRules.size() + " world rule(s).");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!command.getName().equalsIgnoreCase("mmmcreepercontrol")) {
            return false;
        }

        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission(RELOAD_PERMISSION)) {
                sender.sendMessage(Component.text("你没有权限执行这个命令。", NamedTextColor.RED));
                return true;
            }

            reloadRules();
            sender.sendMessage(Component.text(
                    "MMMWorldCreeperControl 配置已重载，当前已加载 " + worldRules.size() + " 个世界规则。",
                    NamedTextColor.GREEN
            ));
            return true;
        }

        sender.sendMessage(Component.text("用法: /" + label + " reload", NamedTextColor.YELLOW));
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!command.getName().equalsIgnoreCase("mmmcreepercontrol")) {
            return List.of();
        }
        if (args.length == 1) {
            String input = args[0].toLowerCase(Locale.ROOT);
            if ("reload".startsWith(input) && sender.hasPermission(RELOAD_PERMISSION)) {
                return List.of("reload");
            }
        }
        return List.of();
    }

    private void reloadRules() {
        reloadConfig();
        worldRules.clear();

        FileConfiguration config = getConfig();
        debugLogging = config.getBoolean("debug_logging", false);

        ConfigurationSection worldsSection = config.getConfigurationSection("worlds");
        if (worldsSection == null) {
            return;
        }

        for (String worldName : worldsSection.getKeys(false)) {
            ConfigurationSection section = worldsSection.getConfigurationSection(worldName);
            if (section == null) {
                continue;
            }

            worldRules.put(worldName, new WorldRule(
                    section.getBoolean("protect_blocks", true),
                    section.getBoolean("cancel_explosion", false),
                    section.getBoolean("prevent_fire", true),
                    section.getBoolean("prevent_player_damage", true),
                    section.getBoolean("prevent_monster_damage", false),
                    section.getBoolean("prevent_passive_mob_damage", true),
                    section.getBoolean("prevent_valuable_npc_damage", true),
                    section.getBoolean("prevent_enderman_block_change", true)
            ));
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onExplosionPrime(ExplosionPrimeEvent event) {
        if (!(event.getEntity() instanceof Creeper creeper)) {
            return;
        }

        WorldRule rule = getRule(creeper.getWorld());
        if (rule == null) {
            return;
        }

        if (rule.cancelExplosion()) {
            event.setCancelled(true);
            debug("Cancelled creeper explosion in world=" + creeper.getWorld().getName());
            return;
        }

        if (rule.preventFire()) {
            event.setFire(false);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityExplode(EntityExplodeEvent event) {
        Entity entity = event.getEntity();
        if (!(entity instanceof Creeper creeper)) {
            return;
        }

        WorldRule rule = getRule(creeper.getWorld());
        if (rule == null) {
            return;
        }

        if (rule.protectBlocks()) {
            int removedBlocks = event.blockList().size();
            event.blockList().clear();
            event.setYield(0.0F);
            debug("Protected " + removedBlocks + " block(s) from creeper explosion in world=" + creeper.getWorld().getName());
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEndermanChangeBlock(EntityChangeBlockEvent event) {
        if (!(event.getEntity() instanceof Enderman enderman)) {
            return;
        }

        WorldRule rule = getRule(enderman.getWorld());
        if (rule == null || !rule.preventEndermanBlockChange()) {
            return;
        }

        event.setCancelled(true);
        debug("Prevented enderman block change block=" + event.getBlock().getType()
                + " in world=" + enderman.getWorld().getName());
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Creeper creeper)) {
            return;
        }

        WorldRule rule = getRule(creeper.getWorld());
        if (rule == null) {
            return;
        }

        Entity entity = event.getEntity();
        if (rule.preventPlayerDamage() && entity instanceof Player) {
            event.setCancelled(true);
            debug("Prevented creeper damage to player in world=" + creeper.getWorld().getName());
            return;
        }

        if (rule.preventValuableNpcDamage() && isValuableNpc(entity)) {
            event.setCancelled(true);
            debug("Prevented creeper damage to valuable npc=" + entity.getType() + " in world=" + creeper.getWorld().getName());
            return;
        }

        if (rule.preventMonsterDamage() && entity instanceof Monster) {
            event.setCancelled(true);
            debug("Prevented creeper damage to monster=" + entity.getType() + " in world=" + creeper.getWorld().getName());
            return;
        }

        if (rule.preventPassiveMobDamage() && isPassiveMob(entity)) {
            event.setCancelled(true);
            debug("Prevented creeper damage to passive mob=" + entity.getType() + " in world=" + creeper.getWorld().getName());
        }
    }

    private WorldRule getRule(World world) {
        return worldRules.get(world.getName());
    }

    private void debug(String message) {
        if (debugLogging) {
            getLogger().info("[debug] " + message);
        }
    }

    private boolean isValuableNpc(Entity entity) {
        return entity instanceof Villager || entity instanceof WanderingTrader;
    }

    private boolean isPassiveMob(Entity entity) {
        return entity instanceof Animals || entity instanceof Golem;
    }
}
