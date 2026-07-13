package com.alessiodp.parties.common.configuration.data;

import com.alessiodp.core.common.configuration.ConfigOption;
import com.alessiodp.core.common.configuration.ConfigurationFile;
import com.alessiodp.parties.common.PartiesPlugin;

/** Shared social feature settings. Platform modules only supply the file location. */
public abstract class ConfigFriends extends ConfigurationFile {
	@ConfigOption(path = "friends.enable") public static boolean ENABLE;
	@ConfigOption(path = "friends.limit") public static int LIMIT;
	@ConfigOption(path = "friends.request.timeout") public static int REQUEST_TIMEOUT;
	@ConfigOption(path = "friends.request.cooldown") public static int REQUEST_COOLDOWN;
	@ConfigOption(path = "friends.note.maximum-length") public static int NOTE_MAX_LENGTH;
	@ConfigOption(path = "friends.groups.limit") public static int GROUP_LIMIT;
	@ConfigOption(path = "friends.groups.minimum-length") public static int GROUP_MIN_LENGTH;
	@ConfigOption(path = "friends.groups.maximum-length") public static int GROUP_MAX_LENGTH;
	@ConfigOption(path = "friends.groups.allowed-characters") public static String GROUP_ALLOWED_CHARACTERS;
	@ConfigOption(path = "friends.private-message.cooldown") public static int MESSAGE_COOLDOWN;
	@ConfigOption(path = "friends.private-message.maximum-length") public static int MESSAGE_MAX_LENGTH;
	@ConfigOption(path = "friends.teleport.cooldown") public static int TELEPORT_COOLDOWN;
	@ConfigOption(path = "friends.input.timeout") public static int INPUT_TIMEOUT;

	protected ConfigFriends(PartiesPlugin plugin) {
		super(plugin);
	}
}
