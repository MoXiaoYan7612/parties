package com.alessiodp.parties.common.storage;

import com.alessiodp.core.common.ADPPlugin;
import com.alessiodp.core.common.configuration.Constants;
import com.alessiodp.core.common.storage.DatabaseManager;
import com.alessiodp.core.common.storage.StorageType;
import com.alessiodp.core.common.storage.interfaces.IDatabaseDispatcher;
import com.alessiodp.core.common.utils.CommonUtils;
import com.alessiodp.parties.common.PartiesPlugin;
import com.alessiodp.parties.common.configuration.PartiesConstants;
import com.alessiodp.parties.common.configuration.data.ConfigMain;
import com.alessiodp.parties.common.configuration.data.Messages;
import com.alessiodp.parties.common.parties.objects.PartyImpl;
import com.alessiodp.parties.common.players.objects.PartyPlayerImpl;
import com.alessiodp.parties.common.friends.objects.FriendGroupImpl;
import com.alessiodp.parties.common.friends.objects.FriendImpl;
import com.alessiodp.parties.common.friends.objects.FriendRequestImpl;
import com.alessiodp.parties.common.storage.dispatchers.PartiesYAMLDispatcher;
import com.alessiodp.parties.common.storage.dispatchers.PartiesSQLDispatcher;
import com.alessiodp.parties.common.storage.interfaces.IPartiesDatabase;

import java.util.AbstractCollection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class PartiesDatabaseManager extends DatabaseManager {
	public PartiesDatabaseManager(ADPPlugin plugin) {
		super(plugin);
	}
	
	public IDatabaseDispatcher initializeDispatcher(StorageType storageType) {
		IDatabaseDispatcher ret = null;
		switch (storageType) {
			case YAML:
				ret = new PartiesYAMLDispatcher(plugin);
				break;
			case MARIADB:
			case MYSQL:
			case POSTGRESQL:
			case SQLITE:
			case H2:
				ret = new PartiesSQLDispatcher(plugin, storageType);
				break;
			default:
				// Unsupported storage type
				plugin.getLoggerManager().logError(String.format(Constants.DEBUG_DB_INIT_FAILED_UNSUPPORTED, ConfigMain.STORAGE_TYPE_DATABASE));
				break;
		}
		return ret;
	}
	
	public CompletableFuture<Void> updatePlayer(PartyPlayerImpl player) {
		return executeSafelyAsync(() -> {
			plugin.getLoggerManager().logDebug(String.format(PartiesConstants.DEBUG_DB_UPDATEPLAYER, player.getName(), player.getPlayerUUID()), true);
			
			((IPartiesDatabase) database).updatePlayer(player);
		});
	}
	
	public PartyPlayerImpl getPlayer(UUID uuid) {
		return executeSafelySupplyAsync(() -> {
			plugin.getLoggerManager().logDebug(String.format(PartiesConstants.DEBUG_DB_GETPLAYER, uuid.toString()), true);
			
			return ((IPartiesDatabase) database).getPlayer(uuid);
		}).join();
	}
	
	public CompletableFuture<Void> updateParty(PartyImpl party) {
		return executeSafelyAsync(() -> {
			plugin.getLoggerManager().logDebug(String.format(PartiesConstants.DEBUG_DB_UPDATEPARTY, CommonUtils.getNoEmptyOr(party.getName(), "_"), party.getId()), true);
			
			((IPartiesDatabase) database).updateParty(party);
		});
	}
	
	public PartyImpl getParty(UUID id) {
		return executeSafelySupplyAsync(() -> {
			plugin.getLoggerManager().logDebug(String.format(PartiesConstants.DEBUG_DB_GETPARTY, id.toString()), true);
			
			return ((IPartiesDatabase) database).getParty(id);
		}).join();
	}
	
	public PartyImpl getPartyByName(String name) {
		return executeSafelySupplyAsync(() -> {
			plugin.getLoggerManager().logDebug(String.format(PartiesConstants.DEBUG_DB_GETPARTY, name), true);
			
			return ((IPartiesDatabase) database).getPartyByName(name);
		}).join();
	}
	
	public CompletableFuture<Void> removeParty(PartyImpl party) {
		return executeSafelyAsync(() -> {
			plugin.getLoggerManager().logDebug(String.format(PartiesConstants.DEBUG_DB_REMOVEPARTY, CommonUtils.getNoEmptyOr(party.getName(), "_"), party.getId()), true);
			
			((IPartiesDatabase) database).removeParty(party);
		});
	}
	
	public boolean existsParty(String name) {
		return executeSafelySupplyAsync(() -> {
			plugin.getLoggerManager().logDebug(String.format(PartiesConstants.DEBUG_DB_EXISTSPARTY, name), true);
			
			return ((IPartiesDatabase) database).existsParty(name);
		}).join();
	}
	
	public boolean existsTag(String tag) {
		return executeSafelySupplyAsync(() -> {
			plugin.getLoggerManager().logDebug(String.format(PartiesConstants.DEBUG_DB_EXISTSTAG, tag), true);
			
			return ((IPartiesDatabase) database).existsTag(tag);
		}).join();
	}

	public Set<UUID> getFriends(UUID owner) {
		return executeSafelySupplyAsync(() -> ((IPartiesDatabase) database).getFriends(owner)).join();
	}

	public List<FriendImpl> getFriendEntries(UUID owner) {
		return executeSafelySupplyAsync(() -> ((IPartiesDatabase) database).getFriendEntries(owner)).join();
	}

	public boolean areFriends(UUID first, UUID second) {
		return executeSafelySupplyAsync(() -> ((IPartiesDatabase) database).areFriends(first, second)).join();
	}

	public void addFriendship(UUID first, UUID second, long createdAt) {
		executeSafelyAsync(() -> ((IPartiesDatabase) database).addFriendship(first, second, createdAt)).join();
	}

	public void removeFriendship(UUID first, UUID second) {
		executeSafelyAsync(() -> ((IPartiesDatabase) database).removeFriendship(first, second)).join();
	}

	public FriendRequestImpl getFriendRequest(UUID sender, UUID receiver) {
		return executeSafelySupplyAsync(() -> ((IPartiesDatabase) database).getFriendRequest(sender, receiver)).join();
	}

	public List<FriendRequestImpl> getIncomingFriendRequests(UUID receiver) {
		return executeSafelySupplyAsync(() -> ((IPartiesDatabase) database).getIncomingFriendRequests(receiver)).join();
	}

	public void saveFriendRequest(FriendRequestImpl request) {
		executeSafelyAsync(() -> ((IPartiesDatabase) database).saveFriendRequest(request)).join();
	}

	public void removeFriendRequest(UUID sender, UUID receiver) {
		executeSafelyAsync(() -> ((IPartiesDatabase) database).removeFriendRequest(sender, receiver)).join();
	}

	public boolean isFriendBlocked(UUID owner, UUID target) {
		return executeSafelySupplyAsync(() -> ((IPartiesDatabase) database).isFriendBlocked(owner, target)).join();
	}

	public void setFriendBlocked(UUID owner, UUID target, boolean blocked) {
		executeSafelyAsync(() -> ((IPartiesDatabase) database).setFriendBlocked(owner, target, blocked)).join();
	}

	public boolean isFriendDoNotDisturb(UUID owner) {
		return executeSafelySupplyAsync(() -> ((IPartiesDatabase) database).isFriendDoNotDisturb(owner)).join();
	}

	public void setFriendDoNotDisturb(UUID owner, boolean enabled) {
		executeSafelyAsync(() -> ((IPartiesDatabase) database).setFriendDoNotDisturb(owner, enabled)).join();
	}

	public String getFriendNote(UUID owner, UUID friend) {
		return executeSafelySupplyAsync(() -> ((IPartiesDatabase) database).getFriendNote(owner, friend)).join();
	}

	public void setFriendNote(UUID owner, UUID friend, String note) {
		executeSafelyAsync(() -> ((IPartiesDatabase) database).setFriendNote(owner, friend, note)).join();
	}

	public List<FriendGroupImpl> getFriendGroups(UUID owner) {
		return executeSafelySupplyAsync(() -> ((IPartiesDatabase) database).getFriendGroups(owner)).join();
	}

	public FriendGroupImpl getFriendGroup(UUID owner, UUID groupId) {
		return executeSafelySupplyAsync(() -> ((IPartiesDatabase) database).getFriendGroup(owner, groupId)).join();
	}

	public void saveFriendGroup(FriendGroupImpl group) {
		executeSafelyAsync(() -> ((IPartiesDatabase) database).saveFriendGroup(group)).join();
	}

	public void removeFriendGroup(UUID owner, UUID groupId) {
		executeSafelyAsync(() -> ((IPartiesDatabase) database).removeFriendGroup(owner, groupId)).join();
	}

	public void moveFriendToGroup(UUID owner, UUID friend, UUID groupId) {
		executeSafelyAsync(() -> ((IPartiesDatabase) database).moveFriendToGroup(owner, friend, groupId)).join();
	}
	
	public LinkedHashSet<PartyImpl> getListParties(ListOrder order, int limit, int offset) {
		return executeSafelySupplyAsync(() -> {
			plugin.getLoggerManager().logDebug(PartiesConstants.DEBUG_DB_GETALLPARTIES, true);
			
			if (order == ListOrder.ONLINE_MEMBERS) {
				return ((PartiesPlugin) plugin).getPartyManager().getCacheParties().values().stream().sorted(Comparator
								.comparing(p -> ((PartyImpl) p).getOnlineMembers(false).size())
								.reversed()
								.thenComparing(p -> ((PartyImpl) p).getName())
								.thenComparing(p -> ((PartyImpl) p).getId()))
						.collect(LinkedHashSet<PartyImpl>::new, HashSet::add, AbstractCollection::addAll);
			}
			return ((IPartiesDatabase) database).getListParties(order, limit, offset);
		}).join();
	}
	
	public int getListPartiesNumber() {
		return executeSafelySupplyAsync(() -> {
			plugin.getLoggerManager().logDebug(PartiesConstants.DEBUG_DB_GETALLPARTIES_NUMBER, true);
			
			return ((IPartiesDatabase) database).getListPartiesNumber();
		}).join();
	}
	
	public Set<PartyImpl> getListFixed() {
		return executeSafelySupplyAsync(() -> {
			plugin.getLoggerManager().logDebug(PartiesConstants.DEBUG_DB_GETALLFIXEDPARTIES, true);
			
			return ((IPartiesDatabase) database).getListFixed();
		}).join();
	}
	
	public enum ListOrder {
		NAME, ONLINE_MEMBERS, MEMBERS, KILLS, EXPERIENCE;
		
		public static ListOrder getType(String type) {
			try {
				return valueOf(CommonUtils.toUpperCase(type));
			} catch (IllegalArgumentException ignored) {}
			return null;
		}
		
		public static ListOrder parse(String type) {
			if (type.equalsIgnoreCase(Messages.PARTIES_SYNTAX_NAME))
				return NAME;
			else if (type.equalsIgnoreCase(Messages.PARTIES_SYNTAX_ONLINE_MEMBERS))
				return ONLINE_MEMBERS;
			else if (type.equalsIgnoreCase(Messages.PARTIES_SYNTAX_MEMBERS))
				return MEMBERS;
			else if (type.equalsIgnoreCase(Messages.PARTIES_SYNTAX_KILLS))
				return KILLS;
			else if (type.equalsIgnoreCase(Messages.PARTIES_SYNTAX_EXPERIENCE))
				return EXPERIENCE;
			return null;
		}
	}
}
