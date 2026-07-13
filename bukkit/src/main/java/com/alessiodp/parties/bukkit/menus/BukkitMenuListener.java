package com.alessiodp.parties.bukkit.menus;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;

public class BukkitMenuListener implements Listener {
	private final BukkitMenuManager menus;

	BukkitMenuListener(BukkitMenuManager menus) {
		this.menus = menus;
	}

	@EventHandler(priority = EventPriority.HIGHEST)
	public void onClick(InventoryClickEvent event) {
		if (!(event.getView().getTopInventory().getHolder() instanceof PartiesMenuHolder)) return;
		event.setCancelled(true);
		if (event.getRawSlot() >= 0 && event.getRawSlot() < event.getView().getTopInventory().getSize())
			menus.handleClick((PartiesMenuHolder) event.getView().getTopInventory().getHolder(), event.getWhoClicked(), event.getRawSlot(), event.isRightClick());
	}

	@EventHandler(priority = EventPriority.MONITOR)
	public void onClose(InventoryCloseEvent event) {
		if (event.getInventory().getHolder() instanceof PartiesMenuHolder) menus.clearClosedMenu(event.getPlayer());
	}
}
