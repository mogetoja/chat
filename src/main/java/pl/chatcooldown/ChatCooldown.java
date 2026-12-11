package pl.chatcooldown;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class ChatCooldown extends JavaPlugin implements Listener {

    private final Map<UUID, Long> lastMessage = new ConcurrentHashMap<>();
    private long cooldownMs;
    private String message;
    private String bypassPermission;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        loadSettings();
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("ChatCooldown wlaczony (cooldown: " + (cooldownMs / 1000.0) + "s)");
    }

    private void loadSettings() {
        reloadConfig();
        cooldownMs = (long) (getConfig().getDouble("cooldown-seconds", 3.0) * 1000);
        message = getConfig().getString("message",
                "&cPoczekaj jeszcze &e{time}&c sek. przed wyslaniem wiadomosci!");
        bypassPermission = getConfig().getString("bypass-permission", "chatcooldown.bypass");
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        if (player.hasPermission(bypassPermission)) {
            return;
        }

        long now = System.currentTimeMillis();
        Long last = lastMessage.get(player.getUniqueId());

        if (last != null) {
            long remaining = cooldownMs - (now - last);
            if (remaining > 0) {
                event.setCancelled(true);
                double seconds = Math.ceil(remaining / 100.0) / 10.0; // zaokraglenie do 0.1 s w gore
                String text = message.replace("{time}", String.format(java.util.Locale.US, "%.1f", seconds));
                player.sendMessage(ChatColor.translateAlternateColorCodes('&', text));
                return;
            }
        }

        lastMessage.put(player.getUniqueId(), now);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        lastMessage.remove(event.getPlayer().getUniqueId());
    }

    @Override
    public boolean onCommand(org.bukkit.command.CommandSender sender, org.bukkit.command.Command command,
                             String label, String[] args) {
        if (command.getName().equalsIgnoreCase("chatcooldown")) {
            if (!sender.hasPermission("chatcooldown.reload")) {
                sender.sendMessage(ChatColor.RED + "Brak uprawnien.");
                return true;
            }
            loadSettings();
            sender.sendMessage(ChatColor.GREEN + "ChatCooldown: przeladowano konfiguracje.");
            return true;
        }
        return false;
    }
}
