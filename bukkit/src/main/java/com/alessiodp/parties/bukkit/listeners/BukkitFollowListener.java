package com.alessiodp.parties.bukkit.listeners;

import com.alessiodp.parties.api.interfaces.PartyPlayer;
import com.alessiodp.parties.bukkit.configuration.data.BukkitConfigMain;
import com.alessiodp.parties.bukkit.configuration.data.BukkitMessages;
import com.alessiodp.parties.bukkit.players.objects.BukkitPartyPlayerImpl;
import com.alessiodp.parties.common.PartiesPlugin;
import com.alessiodp.parties.common.configuration.PartiesConstants;
import com.alessiodp.parties.common.configuration.data.ConfigMain;
import com.alessiodp.parties.common.parties.objects.PartyImpl;
import com.alessiodp.parties.common.players.objects.PartyPlayerImpl;
import com.alessiodp.parties.bukkit.utils.BukkitCompatibility;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerPortalEvent;

import java.util.concurrent.TimeUnit;

@RequiredArgsConstructor
public class BukkitFollowListener implements Listener {
	private final PartiesPlugin plugin;
	
	@EventHandler (ignoreCancelled = true)
	public void onEntityPortalEvent(PlayerPortalEvent event) {
		if (!event.isCancelled()) {
			BukkitPartyPlayerImpl pp = (BukkitPartyPlayerImpl) plugin.getPlayerManager().getPlayer(event.getPlayer().getUniqueId());
			if (pp != null && pp.isPortalPause()) {
				event.setCancelled(true);
			}
		}
	}
	
	@EventHandler (ignoreCancelled = true)
	public void onChangeWorld(PlayerChangedWorldEvent event) {
		if (BukkitConfigMain.ADDITIONAL_FOLLOW_ENABLE) {
			final java.util.UUID leaderId = event.getPlayer().getUniqueId();
			final World previousWorld = event.getFrom();
			plugin.getScheduler().scheduleAsyncLater(() -> {
				plugin.getScheduler().getSyncExecutor().execute(() -> {
					Player bukkitPlayer = Bukkit.getPlayer(leaderId);
					if (bukkitPlayer != null && allowedWorld(bukkitPlayer.getWorld().getName())) {
						PartyPlayerImpl player = plugin.getPlayerManager().getPlayer(leaderId);
						PartyImpl party = player == null ? null : plugin.getPartyManager().getParty(player.getPartyId());
						if (player != null && party != null
									&& party.isFollowEnabled()
									&& (party.getLeader() != null && party.getLeader().equals(player.getPlayerUUID()))) {
							sendMembers(party, player, bukkitPlayer, previousWorld);
						}
					}
				});
			}, ConfigMain.ADDITIONAL_FOLLOW_DELAY, TimeUnit.MILLISECONDS);
		}
	}
	
	private void sendMembers(PartyImpl party, PartyPlayerImpl player, Player bukkitPlayer, World oldWorld) {
		for (PartyPlayer member : party.getOnlineMembers(true)) {
			Player bukkitMember = Bukkit.getPlayer(member.getPlayerUUID());
			if (bukkitMember == null
					|| bukkitMember.getUniqueId().equals(bukkitPlayer.getUniqueId())
					|| !bukkitMember.getWorld().equals(oldWorld)) continue;
			plugin.getScheduler().getSyncExecutor().execute(() -> {
				((BukkitPartyPlayerImpl) member).setPortalPause(true);
				plugin.getScheduler().scheduleAsyncLater(() -> plugin.getScheduler().getSyncExecutor().execute(() -> ((BukkitPartyPlayerImpl) member).setPortalPause(false)),
						BukkitConfigMain.ADDITIONAL_FOLLOW_TIMEOUT * 50L, TimeUnit.MILLISECONDS);
				((BukkitPartyPlayerImpl) member).sendMessage(plugin.getMessageUtils().convertPlaceholders(BukkitMessages.OTHER_FOLLOW_WORLD
						.replace("%world%", bukkitPlayer.getWorld().getName()), player, party));
				Location destination = BukkitConfigMain.ADDITIONAL_FOLLOW_TELEPORT_TO_SAME_LOCATION ? bukkitPlayer.getLocation() : bukkitPlayer.getWorld().getSpawnLocation();
				if (BukkitCompatibility.teleport(bukkitMember, destination) && BukkitConfigMain.ADDITIONAL_FOLLOW_PERFORMCMD_ENABLE) {
					plugin.getScheduler().scheduleAsyncLater(() -> plugin.getScheduler().getSyncExecutor().execute(() -> {
						for (String command : BukkitConfigMain.ADDITIONAL_FOLLOW_PERFORMCMD_COMMANDS) {
							bukkitMember.performCommand(plugin.getMessageUtils().convertPlaceholders(command, (PartyPlayerImpl) member, party));
						}
					}), BukkitConfigMain.ADDITIONAL_FOLLOW_PERFORMCMD_DELAY, TimeUnit.MILLISECONDS);
				}
			});
		}
	}
	
	private boolean allowedWorld(String serverName) {
		boolean ret = true;
		if (BukkitConfigMain.ADDITIONAL_FOLLOW_BLOCKEDWORLDS.contains(serverName))
			ret = false;
		else {
			for (String regex : BukkitConfigMain.ADDITIONAL_FOLLOW_BLOCKEDWORLDS) {
				if (!ret)
					break;
				try {
					if (serverName.matches(regex))
						ret = false;
				} catch (Exception ex) {
					plugin.getLoggerManager().logError(PartiesConstants.DEBUG_FOLLOW_WORLD_REGEXERROR, ex);
				}
			}
		}
		return ret;
	}
}
