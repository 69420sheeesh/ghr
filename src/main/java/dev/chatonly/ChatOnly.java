package dev.chatonly;

import org.bukkit.GameMode;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerCommandSendEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class ChatOnly extends JavaPlugin implements Listener {
    private static final Set<String> ALLOWED = Set.of("msg", "tell", "w", "r", "me", "teammsg", "tm", "kill", "help");
    private static final Set<String> OWNER_ONLY = Set.of("c", "s");
    private static final String OWNER = "Chickenboi102";
    private final Map<UUID, UUID> lastContact = new HashMap<>();

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
    }

    private static boolean isOwner(Player p) {
        return p.getName().equalsIgnoreCase(OWNER);
    }

    private static String name(String message) {
        String name = message.substring(1).split(" ")[0].toLowerCase(Locale.ROOT);
        return name.startsWith("minecraft:") ? name.substring(10) : name;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onTyped(PlayerCommandPreprocessEvent e) {
        Player p = e.getPlayer();
        String command = name(e.getMessage());
        if (command.equals("help")) {
            e.setCancelled(true);
            p.sendMessage("Commands:");
            p.sendMessage("/msg <player> <message> - send a private message (also /tell, /w)");
            p.sendMessage("/r <message> - reply to your last private message");
            p.sendMessage("/me <action> - show an action in chat");
            p.sendMessage("/teammsg <message> - message your team (also /tm)");
            p.sendMessage("/kill - kill yourself and respawn");
            p.sendMessage("/help - show this list");
            return;
        }
        boolean allowed = OWNER_ONLY.contains(command) ? isOwner(p) : p.isOp() || ALLOWED.contains(command);
        if (!allowed) {
            e.setCancelled(true);
            p.sendMessage("Unknown command.");
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMessage(PlayerCommandPreprocessEvent e) {
        String command = name(e.getMessage());
        if (!command.equals("msg") && !command.equals("tell") && !command.equals("w")) return;
        String[] parts = e.getMessage().split(" ", 3);
        if (parts.length < 3) return;
        Player target = getServer().getPlayerExact(parts[1]);
        if (target != null) remember(e.getPlayer(), target);
    }

    private void remember(Player from, Player to) {
        lastContact.put(from.getUniqueId(), to.getUniqueId());
        lastContact.put(to.getUniqueId(), from.getUniqueId());
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equals("kill")) {
            if (args.length > 0 && sender.isOp()) {
                getServer().dispatchCommand(sender, "minecraft:kill " + String.join(" ", args));
            } else if (sender instanceof Player p) {
                p.setHealth(0);
            }
            return true;
        }
        if (!(sender instanceof Player p)) return true;
        if (OWNER_ONLY.contains(command.getName())) {
            if (isOwner(p)) {
                p.setGameMode(command.getName().equals("c") ? GameMode.CREATIVE : GameMode.SURVIVAL);
            }
            return true;
        }
        if (args.length == 0) return false;
        UUID id = lastContact.get(p.getUniqueId());
        Player target = id == null ? null : getServer().getPlayer(id);
        if (target == null) {
            p.sendMessage("Nobody to reply to.");
            return true;
        }
        remember(p, target);
        p.performCommand("minecraft:msg " + target.getName() + " " + String.join(" ", args));
        return true;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onCommandList(PlayerCommandSendEvent e) {
        Player p = e.getPlayer();
        e.getCommands().removeIf(c -> OWNER_ONLY.contains(c)
                ? !isOwner(p)
                : !p.isOp() && !ALLOWED.contains(c));
    }
}
