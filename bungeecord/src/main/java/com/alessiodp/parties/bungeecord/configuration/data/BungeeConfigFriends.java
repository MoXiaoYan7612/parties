package com.alessiodp.parties.bungeecord.configuration.data;

import com.alessiodp.parties.common.PartiesPlugin;
import com.alessiodp.parties.common.configuration.PartiesConstants;
import com.alessiodp.parties.common.configuration.data.ConfigFriends;
import lombok.Getter;

public class BungeeConfigFriends extends ConfigFriends {
	@Getter private final String fileName = "friends.yml";
	@Getter private final String resourceName = "bungee/friends.yml";
	@Getter private final int latestVersion = PartiesConstants.VERSION_CONFIG_FRIENDS;

	public BungeeConfigFriends(PartiesPlugin plugin) {
		super(plugin);
	}
}
