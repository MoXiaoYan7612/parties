package com.alessiodp.parties.bukkit.commands.main;

import com.alessiodp.parties.bukkit.commands.sub.BukkitCommandClaim;
import com.alessiodp.parties.bukkit.commands.sub.BukkitCommandConfirm;
import com.alessiodp.parties.bukkit.commands.sub.BukkitCommandDebug;
import com.alessiodp.parties.bukkit.commands.sub.BukkitCommandHome;
import com.alessiodp.parties.bukkit.commands.sub.BukkitCommandSetHome;
import com.alessiodp.parties.bukkit.commands.sub.BukkitCommandTeleport;
import com.alessiodp.parties.bukkit.configuration.data.BukkitConfigMain;
import com.alessiodp.parties.bukkit.configuration.data.BukkitConfigParties;
import com.alessiodp.parties.bukkit.configuration.data.BukkitMenus;
import com.alessiodp.parties.bukkit.BukkitPartiesPlugin;
import com.alessiodp.parties.common.PartiesPlugin;
import com.alessiodp.parties.common.commands.main.CommandParty;
import com.alessiodp.parties.common.configuration.data.ConfigMain;
import com.alessiodp.core.common.user.User;
import org.bukkit.Bukkit;

public class BukkitCommandParty extends CommandParty {
	
	public BukkitCommandParty(PartiesPlugin instance) {
		super(instance);
		
		description = BukkitConfigMain.COMMANDS_MAIN_PARTY_DESCRIPTION;
		
		// Debug
		if (ConfigMain.PARTIES_DEBUG_COMMAND)
			super.register(new BukkitCommandDebug(plugin, this));
		
		if (!((PartiesPlugin) plugin).isBungeeCordEnabled()) {
			// Claim
			if (BukkitConfigMain.ADDONS_CLAIM_ENABLE)
				super.register(new BukkitCommandClaim(plugin, this));

			// Confirm
			if (BukkitConfigMain.ADDONS_VAULT_ENABLE && BukkitConfigMain.ADDONS_VAULT_CONFIRM_ENABLE)
				super.register(new BukkitCommandConfirm(plugin, this));
			
			// Home
			if (BukkitConfigParties.ADDITIONAL_HOME_ENABLE) {
				super.register(new BukkitCommandHome(plugin, this));
				super.register(new BukkitCommandSetHome(plugin, this));
			}
			
			// Teleport
			if (BukkitConfigParties.ADDITIONAL_TELEPORT_ENABLE)
				super.register(new BukkitCommandTeleport(plugin, this));
		}
	}

	@Override
	public boolean onCommand(User sender, String command, String[] args) {
		if (sender.isPlayer() && args.length == 0 && BukkitMenus.ENABLE && sender.hasPermission("parties.user.menu")) {
			org.bukkit.entity.Player player = Bukkit.getPlayer(sender.getUUID());
			if (player != null) {
				((BukkitPartiesPlugin) plugin).getMenuManager().openMain(player);
				return true;
			}
		}
		return super.onCommand(sender, command, args);
	}
}
