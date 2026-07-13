package com.alessiodp.parties.bukkit.menus;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

public class BukkitMenuInputListener implements Listener {
	private final BukkitMenuManager menus;

	BukkitMenuInputListener(BukkitMenuManager menus) {
		this.menus = menus;
	}

	@EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
	public void onChat(AsyncPlayerChatEvent event) {
		if (menus.consumeInput(event.getPlayer(), event.getMessage())) event.setCancelled(true);
	}
}
