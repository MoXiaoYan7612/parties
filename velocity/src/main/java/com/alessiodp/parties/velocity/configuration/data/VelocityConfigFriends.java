package com.alessiodp.parties.velocity.configuration.data;

import com.alessiodp.parties.common.PartiesPlugin;
import com.alessiodp.parties.common.configuration.PartiesConstants;
import com.alessiodp.parties.common.configuration.data.ConfigFriends;
import lombok.Getter;

public class VelocityConfigFriends extends ConfigFriends {
	@Getter private final String fileName = "friends.yml";
	@Getter private final String resourceName = "velocity/friends.yml";
	@Getter private final int latestVersion = PartiesConstants.VERSION_CONFIG_FRIENDS;

	public VelocityConfigFriends(PartiesPlugin plugin) {
		super(plugin);
	}
}
