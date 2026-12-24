package dev.chatonly;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerCommandSendEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Locale;
import java.util.Set;

public class ChatOnly extends JavaPlugin implements Listener {
    private static final Set<String> ALLOWED = Set.of("msg", "tell", "w", "me", "teammsg", "tm" "kill");

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onCommand(PlayerCommandPreprocessEvent e) {
        if (e.getPlayer().isOp()) return;
        String name = e.getMessage().substring(1).split(" ")[0].toLowerCase(Locale.ROOT);
        if (name.startsWith("minecraft:")) name = name.substring(10);
        if (!ALLOWED.contains(name)) {
            e.setCancelled(true);
            e.getPlayer().sendMessage("Unknown command.");
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onCommandList(PlayerCommandSendEvent e) {
        if (!e.getPlayer().isOp()) e.getCommands().removeIf(c -> !ALLOWED.contains(c));
    }
}
