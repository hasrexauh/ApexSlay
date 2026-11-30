package tr.chatlock;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class ChatLock extends JavaPlugin implements Listener {

    private boolean locked = false;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("ChatLock aktif.");
    }

    private String msg(String key) {
        FileConfiguration c = getConfig();
        return ChatColor.translateAlternateColorCodes('&', c.getString("messages." + key, key));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("chatlock.toggle")) {
            sender.sendMessage(msg("no-permission"));
            return true;
        }

        locked = !locked;

        if (locked) {
            getServer().broadcastMessage(msg("locked-broadcast").replace("%player%", sender.getName()));
        } else {
            getServer().broadcastMessage(msg("unlocked-broadcast").replace("%player%", sender.getName()));
        }
        return true;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onChat(AsyncPlayerChatEvent event) {
        if (!locked) return;
        if (event.getPlayer().hasPermission("chatlock.bypass")) return;

        event.setCancelled(true);
        event.getPlayer().sendMessage(msg("cannot-chat"));
    }
}
