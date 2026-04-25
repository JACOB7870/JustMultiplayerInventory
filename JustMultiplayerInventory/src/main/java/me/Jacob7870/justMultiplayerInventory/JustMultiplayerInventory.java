package me.Jacob7870.justMultiplayerInventory;

import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.List;

public class JustMultiplayerInventory extends JavaPlugin implements CommandExecutor, Listener {

    private Inventory sharedInventory;
    private File dataFile;
    private FileConfiguration dataConfig;

    @Override
    public void onEnable() {
        saveDefaultConfig();


        sharedInventory = Bukkit.createInventory(null, 54, "§8Multiplayer Inventory");


        createDataConfig();
        loadItems();

        getCommand("multiplayerinventory").setExecutor(this);
        Bukkit.getPluginManager().registerEvents(this, this);
    }

    @Override
    public void onDisable() {
        saveItems();
    }

    private void createDataConfig() {
        dataFile = new File(getDataFolder(), "inventory_data.yml");
        if (!dataFile.exists()) {
            dataFile.getParentFile().mkdirs();
            try { dataFile.createNewFile(); } catch (IOException e) { e.printStackTrace(); }
        }
        dataConfig = YamlConfiguration.loadConfiguration(dataFile);
    }

    private void saveItems() {
        dataConfig.set("items", null); // Alten Inhalt löschen
        for (int i = 0; i < sharedInventory.getSize(); i++) {
            ItemStack item = sharedInventory.getItem(i);
            if (item != null) {
                dataConfig.set("items." + i, item);
            }
        }
        try {
            dataConfig.save(dataFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadItems() {
        if (dataConfig.getConfigurationSection("items") == null) return;
        for (String key : dataConfig.getConfigurationSection("items").getKeys(false)) {
            int slot = Integer.parseInt(key);
            ItemStack item = dataConfig.getItemStack("items." + key);
            if (slot < sharedInventory.getSize()) {
                sharedInventory.setItem(slot, item);
            }
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player)) return true;
        Player p = (Player) sender;

        if (!getConfig().getBoolean("enabled", true)) {
            p.sendMessage("§cThe multiplayer inventory is currently disabled.");
            return true;
        }

        p.openInventory(sharedInventory);

        // Warning in Actionbar
        p.spigot().sendMessage(ChatMessageType.ACTION_BAR, new TextComponent("§e⚠ Warning: This is a shared inventory! Anyone can take items."));

        // Sound effect
        p.playSound(p.getLocation(), Sound.BLOCK_NOTE_BLOCK_CHIME, 1.0f, 1.0f);

        return true;
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent e) {
        if (e.getInventory().equals(sharedInventory)) {
            saveItems(); // Speichert bei jedem Schließen, um Datenverlust zu vermeiden
        }
    }
}