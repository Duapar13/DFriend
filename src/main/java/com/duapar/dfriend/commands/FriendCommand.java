package com.duapar.dfriend.commands;

import com.duapar.dfriend.manager.FriendException;
import com.duapar.dfriend.manager.FriendManager;
import com.duapar.dfriend.model.FriendRequest;
import com.duapar.dfriend.util.Msg;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.stream.Collectors;

public class FriendCommand implements CommandExecutor, TabCompleter {

    private static final List<String> SUBCOMMANDS = Arrays.asList("add", "accept", "deny", "remove", "list", "help");

    private final FriendManager friendManager;

    public FriendCommand(FriendManager friendManager) {
        this.friendManager = friendManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            Msg.error(sender, "Seul un joueur peut utiliser cette commande.");
            return true;
        }
        Player player = (Player) sender;
        try {
            if (args.length == 0) {
                sendHelp(player);
                return true;
            }
            switch (args[0].toLowerCase(Locale.ROOT)) {
                case "add":
                    handleAdd(player, args);
                    break;
                case "accept":
                    handleAccept(player);
                    break;
                case "deny":
                    handleDeny(player);
                    break;
                case "remove":
                    handleRemove(player, args);
                    break;
                case "list":
                    handleList(player);
                    break;
                default:
                    sendHelp(player);
                    break;
            }
        } catch (FriendException e) {
            Msg.error(player, e.getMessage());
        }
        return true;
    }

    private void handleAdd(Player player, String[] args) {
        if (args.length < 2) {
            throw new FriendException("Utilisation: /friend add <joueur>");
        }
        Player target = Bukkit.getPlayer(args[1]);
        if (target == null) {
            throw new FriendException("Joueur introuvable ou hors-ligne: " + args[1]);
        }
        FriendRequest request = friendManager.request(player, target);
        Msg.success(player, "Demande d'ami envoyée à " + target.getName() + ".");
        Msg.send(target, ChatColor.GOLD + request.getFromName() + ChatColor.GRAY + " veut t'ajouter en ami. "
                + ChatColor.GREEN + "/friend accept" + ChatColor.GRAY + " ou " + ChatColor.RED + "/friend deny");
    }

    private void handleAccept(Player player) {
        FriendRequest request = friendManager.accept(player);
        Msg.success(player, "Tu es maintenant ami avec " + request.getFromName() + ".");
        Player requester = Bukkit.getPlayer(request.getFromId());
        if (requester != null) {
            Msg.success(requester, player.getName() + " a accepté ta demande d'ami.");
        }
    }

    private void handleDeny(Player player) {
        FriendRequest request = friendManager.deny(player.getUniqueId());
        Msg.success(player, "Demande d'ami de " + request.getFromName() + " refusée.");
    }

    private void handleRemove(Player player, String[] args) {
        if (args.length < 2) {
            throw new FriendException("Utilisation: /friend remove <joueur>");
        }
        OfflinePlayer target = Bukkit.getOfflinePlayer(args[1]);
        friendManager.remove(player.getUniqueId(), target.getUniqueId());
        Msg.success(player, args[1] + " a été retiré de ta liste d'amis.");
    }

    private void handleList(Player player) {
        List<UUID> friendIds = friendManager.listFriends(player.getUniqueId());
        if (friendIds.isEmpty()) {
            Msg.send(player, "Ta liste d'amis est vide.");
            return;
        }
        player.sendMessage(ChatColor.DARK_GRAY + "==== " + ChatColor.YELLOW + "Tes amis" + ChatColor.DARK_GRAY + " ====");
        for (UUID friendId : friendIds) {
            OfflinePlayer friend = Bukkit.getOfflinePlayer(friendId);
            String name = friend.getName() != null ? friend.getName() : friendId.toString();
            boolean online = friend.isOnline();
            player.sendMessage((online ? ChatColor.GREEN + "● " : ChatColor.DARK_GRAY + "● ") + ChatColor.WHITE + name
                    + (online ? ChatColor.GREEN + " (en ligne)" : ChatColor.DARK_GRAY + " (hors-ligne)"));
        }
    }

    private void sendHelp(Player player) {
        player.sendMessage(ChatColor.DARK_GRAY + "==== " + ChatColor.YELLOW + "DFriend" + ChatColor.DARK_GRAY + " ====");
        player.sendMessage(ChatColor.GOLD + "/friend add <joueur>" + ChatColor.GRAY + " - Envoie une demande d'ami.");
        player.sendMessage(ChatColor.GOLD + "/friend accept" + ChatColor.GRAY + " - Accepte la demande en attente.");
        player.sendMessage(ChatColor.GOLD + "/friend deny" + ChatColor.GRAY + " - Refuse la demande en attente.");
        player.sendMessage(ChatColor.GOLD + "/friend remove <joueur>" + ChatColor.GRAY + " - Retire un ami.");
        player.sendMessage(ChatColor.GOLD + "/friend list" + ChatColor.GRAY + " - Ta liste d'amis.");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            String partial = args[0].toLowerCase(Locale.ROOT);
            return SUBCOMMANDS.stream().filter(s -> s.startsWith(partial)).collect(Collectors.toList());
        }
        if (args.length == 2 && "add".equalsIgnoreCase(args[0])) {
            String partial = args[1].toLowerCase(Locale.ROOT);
            return Bukkit.getOnlinePlayers().stream().map(Player::getName)
                    .filter(n -> n.toLowerCase(Locale.ROOT).startsWith(partial)).collect(Collectors.toList());
        }
        return new ArrayList<>();
    }
}
