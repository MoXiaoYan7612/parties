package com.alessiodp.parties.bukkit.utils;

import org.bukkit.Location;
import org.bukkit.entity.Player;

/** APIs used by menus and teleport flows that are available on Bukkit 1.8.9+. */
public final class BukkitCompatibility {
	private BukkitCompatibility() {}

	public static boolean teleport(Player player, Location destination) {
		return player != null && destination != null && player.teleport(destination);
	}
}
