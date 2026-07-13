package com.alessiodp.parties.bukkit.menus;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

import java.util.UUID;

final class PartiesMenuHolder implements InventoryHolder {
	private final MenuScreen screen;
	private final UUID target;
	private final int page;
	private Inventory inventory;

	PartiesMenuHolder(MenuScreen screen, UUID target, int page) {
		this.screen = screen;
		this.target = target;
		this.page = page;
	}

	MenuScreen getScreen() { return screen; }
	UUID getTarget() { return target; }
	int getPage() { return page; }
	void setInventory(Inventory inventory) { this.inventory = inventory; }

	@Override
	public Inventory getInventory() { return inventory; }
}
