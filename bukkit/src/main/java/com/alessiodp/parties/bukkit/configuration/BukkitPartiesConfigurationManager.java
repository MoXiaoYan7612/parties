package com.alessiodp.parties.bukkit.configuration;

import com.alessiodp.parties.bukkit.configuration.data.BukkitConfigMain;
import com.alessiodp.parties.bukkit.configuration.data.BukkitConfigParties;
import com.alessiodp.parties.bukkit.configuration.data.BukkitMessages;
import com.alessiodp.parties.bukkit.configuration.data.BukkitConfigFriends;
import com.alessiodp.parties.bukkit.configuration.data.BukkitMenus;
import com.alessiodp.parties.bukkit.messaging.BukkitPartiesMessageDispatcher;
import com.alessiodp.parties.common.PartiesPlugin;
import com.alessiodp.parties.common.configuration.PartiesConfigurationManager;

public class BukkitPartiesConfigurationManager extends PartiesConfigurationManager {
	
	public BukkitPartiesConfigurationManager(PartiesPlugin plugin) {
		super(plugin);
		
		getConfigs().add(new BukkitMessages(plugin));
		getConfigs().add(new BukkitConfigMain(plugin));
		getConfigs().add(new BukkitConfigParties(plugin));
		getConfigs().add(new BukkitConfigFriends(plugin));
		getConfigs().add(new BukkitMenus(plugin));
	}
	
	public void makeConfigsRequest() {
		((BukkitPartiesMessageDispatcher) plugin.getMessenger().getMessageDispatcher()).sendConfigsRequest();
	}
}
