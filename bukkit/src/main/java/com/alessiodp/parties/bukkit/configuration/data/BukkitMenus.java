package com.alessiodp.parties.bukkit.configuration.data;

import com.alessiodp.core.common.configuration.ConfigOption;
import com.alessiodp.core.common.configuration.ConfigurationFile;
import com.alessiodp.parties.common.PartiesPlugin;
import com.alessiodp.parties.common.configuration.PartiesConstants;
import lombok.Getter;

/** Core menu layout settings. Decorative item data remains directly editable in menus.yml. */
public class BukkitMenus extends ConfigurationFile {
	@Getter private final String fileName = "menus.yml";
	@Getter private final String resourceName = "bukkit/menus.yml";
	@Getter private final int latestVersion = PartiesConstants.VERSION_BUKKIT_MENUS;

	@ConfigOption(path = "menus.enable") public static boolean ENABLE;
	@ConfigOption(path = "menus.main.title") public static String MAIN_TITLE;
	@ConfigOption(path = "menus.main.rows") public static int MAIN_ROWS;
	@ConfigOption(path = "menus.main.slots.party") public static int MAIN_SLOT_PARTY;
	@ConfigOption(path = "menus.main.slots.friends") public static int MAIN_SLOT_FRIENDS;
	@ConfigOption(path = "menus.main.slots.settings") public static int MAIN_SLOT_SETTINGS;
	@ConfigOption(path = "menus.main.slots.admin") public static int MAIN_SLOT_ADMIN;
	@ConfigOption(path = "menus.friends.title") public static String FRIENDS_TITLE;
	@ConfigOption(path = "menus.friends.rows") public static int FRIENDS_ROWS;
	@ConfigOption(path = "menus.friends.page-slots") public static java.util.List<Integer> FRIENDS_PAGE_SLOTS;
	@ConfigOption(path = "menus.input.timeout") public static int INPUT_TIMEOUT;

	public BukkitMenus(PartiesPlugin plugin) {
		super(plugin);
	}
}
