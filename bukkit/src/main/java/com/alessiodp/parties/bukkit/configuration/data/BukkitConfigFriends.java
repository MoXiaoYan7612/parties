package com.alessiodp.parties.bukkit.configuration.data;

import com.alessiodp.parties.common.PartiesPlugin;
import com.alessiodp.parties.common.configuration.PartiesConstants;
import com.alessiodp.parties.common.configuration.data.ConfigFriends;
import lombok.Getter;

public class BukkitConfigFriends extends ConfigFriends {
	@Getter private final String fileName = "friends.yml";
	@Getter private final String resourceName = "bukkit/friends.yml";
	@Getter private final int latestVersion = PartiesConstants.VERSION_CONFIG_FRIENDS;

	public BukkitConfigFriends(PartiesPlugin plugin) {
		super(plugin);
	}
}
