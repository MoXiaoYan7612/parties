package com.alessiodp.parties.common.storage.dispatchers;

import com.alessiodp.core.common.ADPPlugin;
import com.alessiodp.core.common.addons.external.simpleyaml.configuration.ConfigurationSection;
import com.alessiodp.core.common.configuration.Constants;
import com.alessiodp.core.common.storage.dispatchers.YAMLDispatcher;
import com.alessiodp.core.common.storage.file.YAMLDao;
import com.alessiodp.core.common.storage.file.YAMLUpgradeManager;
import com.alessiodp.core.common.utils.CommonUtils;
import com.alessiodp.core.common.utils.Pair;
import com.alessiodp.parties.common.PartiesPlugin;
import com.alessiodp.parties.common.configuration.PartiesConstants;
import com.alessiodp.parties.common.configuration.data.ConfigMain;
import com.alessiodp.parties.common.configuration.data.ConfigParties;
import com.alessiodp.parties.common.parties.objects.PartyHomeImpl;
import com.alessiodp.parties.common.parties.objects.PartyImpl;
import com.alessiodp.parties.common.players.objects.PartyPlayerImpl;
import com.alessiodp.parties.common.storage.PartiesDatabaseManager;
import com.alessiodp.parties.common.storage.file.PartiesYAMLUpgradeManager;
import com.alessiodp.parties.common.storage.interfaces.IPartiesDatabase;
import com.alessiodp.parties.common.friends.objects.FriendGroupImpl;
import com.alessiodp.parties.common.friends.objects.FriendImpl;
import com.alessiodp.parties.common.friends.objects.FriendRequestImpl;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;

public class PartiesYAMLDispatcher extends YAMLDispatcher implements IPartiesDatabase {
	
	public PartiesYAMLDispatcher(ADPPlugin plugin) {
		super(plugin);
	}
	
	@Override
	protected YAMLDao initDao() {
		return new YAMLDao(
				plugin,
				ConfigMain.STORAGE_SETTINGS_YAML_DBFILE,
				PartiesConstants.VERSION_DATABASE_YAML
		);
	}
	
	@Override
	protected YAMLUpgradeManager initUpgradeManager() {
		return new PartiesYAMLUpgradeManager(plugin, database);
	}
	
	@Override
	public void updatePlayer(PartyPlayerImpl player) {
		if (player.isPersistent()) {
			ConfigurationSection node = database.getYaml().getConfigurationSection("players." + player.getPlayerUUID());
			if (node == null)
				node = database.getYaml().createSection("players." + player.getPlayerUUID());
			if (player.getPartyId() != null) {
				node.set("party", player.getPartyId().toString());
				node.set("rank", player.getRank());
				node.set("nickname", player.getNickname());
			} else {
				node.set("party", null);
				node.set("rank", null);
				node.set("nickname", null);
			}
			
			if (player.isChatParty() || player.isSpy() || player.isMuted()) {
				node.set("options.chat", player.isChatParty() ? true : null);
				node.set("options.spy", player.isSpy() ? true : null);
				node.set("options.mute", player.isMuted() ? true : null);
			} else {
				node.set("options", null);
			}
		} else {
			database.getYaml().set("players." + player.getPlayerUUID(), null);
		}
		
		save();
	}
	
	@Override
	public PartyPlayerImpl getPlayer(UUID uuid) {
		ConfigurationSection node = database.getYaml().getConfigurationSection("players." + uuid.toString());
		return getPlayerFromNode(node);
	}
	
	public int getListPlayersInPartyNumber() {
		int ret = 0;
		ConfigurationSection players = database.getYaml().getConfigurationSection("players");
		if (players != null) {
			Set<String> keys = players.getKeys(false);
			for (String key : keys) {
				if (players.get(key + ".party") != null)
					ret++;
			}
		}
		return ret;
		//return (int) database.getRootNode().node("players").childrenList().stream().filter(p -> !p.node("party").empty()).count();
	}
	
	@Override
	public void updateParty(PartyImpl party) {
		ConfigurationSection node = database.getYaml().getConfigurationSection("parties." + party.getId());
		if (node == null)
			node = database.getYaml().createSection("parties." + party.getId());
		
		// Save in map name -> id
		if (party.getName() != null) {
			ConfigurationSection mapNameToId = database.getYaml().getConfigurationSection("map-parties-by-name");
			if (mapNameToId == null)
				mapNameToId = database.getYaml().createSection("map-parties-by-name");
			if (node.get("name") != null && !node.getString("name", "").equals(CommonUtils.toLowerCase(party.getName())))
				mapNameToId.set(CommonUtils.toLowerCase(node.getString("name", "")), null); // Remove old name
			mapNameToId.set(CommonUtils.toLowerCase(party.getName()), party.getId().toString());
		}
		
		// Save party
		node.set("name", party.getName());
		node.set("tag", CommonUtils.getNoEmptyOr(party.getTag(), null));
		node.set("description", CommonUtils.getNoEmptyOr(party.getDescription(), null));
		node.set("motd", CommonUtils.getNoEmptyOr(party.getMotd(), null));
		node.set("color", party.getColor() != null ? party.getColor().getName() : null);
		node.set("kills", party.getKills() > 0 ? party.getKills() : null);
		node.set("password", CommonUtils.getNoEmptyOr(party.getTag(), null));
		node.set("protection", party.getProtection() ? true : null);
		node.set("experience", party.getExperience() > 0 ? party.getExperience() : null);
		node.set("follow", party.isFollowEnabled() ? null : false); // By default is true, so insert it only if false
		if (party.isOpenNullable() != null)
			node.set("isopen", party.isOpenNullable());
		node.set("home", party.getHomes().size() > 0 ? PartyHomeImpl.serializeMultiple(party.getHomes()) : null);
		node.set("leader", party.getLeader() != null ? party.getLeader().toString() : null);
		
		List<String> lt = new ArrayList<>();
		for (UUID uuid : party.getMembers())
			lt.add(uuid.toString());
		node.set("members", lt);
		
		save();
	}
	
	@Override
	public PartyImpl getParty(UUID id) {
		ConfigurationSection node = database.getYaml().getConfigurationSection("parties." + id.toString());
		return getPartyFromNode(node);
	}
	
	@Override
	public PartyImpl getPartyByName(String name) {
		String partyId = database.getYaml().getString("map-parties-by-name." + CommonUtils.toLowerCase(name), null);
		return partyId != null ? getParty(UUID.fromString(partyId)) : null;
	}
	
	@Override
	public void removeParty(PartyImpl party) {
		// Only remove the party, players are handled by Party.removeParty()
		database.getYaml().set("parties." + party.getId(), null);
		if (party.getName() != null)
			database.getYaml().set("map-parties-by-name." + CommonUtils.toLowerCase(party.getName()), null);
		
		save();
	}
	
	@Override
	public boolean existsParty(String name) {
		return database.getYaml().get("map-parties-by-name." + CommonUtils.toLowerCase(name)) != null;
	}
	
	@Override
	public boolean existsTag(String tag) {
		ConfigurationSection node = database.getYaml().getConfigurationSection("parties");
		for (String key : node.getKeys(false)) {
			if (node.getString(key + ".tag", null) != null && tag.equalsIgnoreCase(node.getString(key + ".tag"))) {
				return true;
			}
		}
		return false;
	}
	
	@Override
	public LinkedHashSet<PartyImpl> getListParties(PartiesDatabaseManager.ListOrder order, int limit, int offset) {
		ConfigurationSection node = database.getYaml().getConfigurationSection("parties");
		LinkedHashSet<PartyImpl> ret = new LinkedHashSet<>();
		
		List<String> lowerCaseBlacklist = new ArrayList<>();
		for (String b : ConfigParties.ADDITIONAL_LIST_HIDDENPARTIES)
			lowerCaseBlacklist.add(CommonUtils.toLowerCase(b));
		
		TreeSet<? extends Pair<String, ?>> entries;
		if (order == PartiesDatabaseManager.ListOrder.NAME)
			entries = listByName(node, lowerCaseBlacklist);
		else if (order == PartiesDatabaseManager.ListOrder.MEMBERS)
			entries = listByMembers(node, lowerCaseBlacklist);
		else if (order == PartiesDatabaseManager.ListOrder.KILLS)
			entries = listByKills(node, lowerCaseBlacklist);
		else if (order == PartiesDatabaseManager.ListOrder.EXPERIENCE)
			entries = listByExperience(node, lowerCaseBlacklist);
		else
			throw new IllegalStateException("Cannot get the list of parties with the order" + order.name());
		
		// Limit and offset
		Iterator<? extends Pair<String, ?>> iterator = entries.iterator();
		int n = 0;
		for (int c = 0; iterator.hasNext() && n < limit; c++) {
			String uuid = iterator.next().getKey();
			if (c >= offset) {
				ret.add(getParty(UUID.fromString(uuid)));
				n++;
			}
		}
		return ret;
	}
	
	private TreeSet<Pair<String, String>> listByName(ConfigurationSection node, List<String> lowerCaseBlacklist) {
		TreeSet<Pair<String, String>> ret = new TreeSet<>((p1, p2) -> p1.getValue().compareTo(p2.getValue()));
		for (String key : node.getKeys(false)) {
			if (!lowerCaseBlacklist.contains(CommonUtils.toLowerCase(node.getString(key + ".name", ""))))
				ret.add(new Pair<>(key, node.getString(key + ".name")));
		}
		return ret;
	}
	
	private TreeSet<Pair<String, Integer>> listByMembers(ConfigurationSection node, List<String> lowerCaseBlacklist) {
		TreeSet<Pair<String, Integer>> ret = new TreeSet<>((p1, p2) -> p2.getValue().compareTo(p1.getValue()));
		for (String key : node.getKeys(false)) {
			if (!lowerCaseBlacklist.contains(CommonUtils.toLowerCase(node.getString(key + ".name", "")))) {
				List<String> members = node.getStringList(key + ".members");
				if (members != null)
					ret.add(new Pair<>(key, members.size()));
			}
		}
		return ret;
	}
	
	private TreeSet<Pair<String, Integer>> listByKills(ConfigurationSection node, List<String> lowerCaseBlacklist) {
		TreeSet<Pair<String, Integer>> ret = new TreeSet<>((p1, p2) -> p2.getValue().compareTo(p1.getValue()));
		for (String key : node.getKeys(false)) {
			if (!lowerCaseBlacklist.contains(CommonUtils.toLowerCase(node.getString(key + ".name", ""))))
				ret.add(new Pair<>(key, node.getInt(key + ".kills")));
		}
		return ret;
	}
	
	private TreeSet<Pair<String, Double>> listByExperience(ConfigurationSection node, List<String> lowerCaseBlacklist) {
		TreeSet<Pair<String, Double>> ret = new TreeSet<>((p1, p2) -> p2.getValue().compareTo(p1.getValue()));
		for (String key : node.getKeys(false)) {
			if (!lowerCaseBlacklist.contains(CommonUtils.toLowerCase(node.getString(key + ".name", ""))))
				ret.add(new Pair<>(key, node.getDouble(key + ".experience")));
		}
		return ret;
	}
	
	@Override
	public int getListPartiesNumber() {
		int ret = 0;
		ConfigurationSection node = database.getYaml().getConfigurationSection("parties");
		if (node != null) {
			List<String> lowerCaseBlacklist = new ArrayList<>();
			for (String b : ConfigParties.ADDITIONAL_LIST_HIDDENPARTIES)
				lowerCaseBlacklist.add(CommonUtils.toLowerCase(b));
			
			for (String key : node.getKeys(false)) {
				if (!lowerCaseBlacklist.contains(CommonUtils.toLowerCase(node.getString(key + ".name"))))
					ret++;
			}
		}
		return ret;
	}
	
	@Override
	public Set<PartyImpl> getListFixed() {
		Set<PartyImpl> ret = new HashSet<>();
		ConfigurationSection node = database.getYaml().getConfigurationSection("parties");
		for (String key : node.getKeys(false)) {
			if (node.get(key + ".leader") == null) {
				ret.add(getPartyFromNode(node.getConfigurationSection(key)));
			}
		}
		return ret;
	}

	// Friends storage -------------------------------------------------------
	@Override
	public Set<UUID> getFriends(UUID owner) {
		Set<UUID> ret = new HashSet<>();
		for (FriendImpl friend : getFriendEntries(owner)) ret.add(friend.getPlayerUUID());
		return ret;
	}

	@Override
	public List<FriendImpl> getFriendEntries(UUID owner) {
		List<FriendImpl> ret = new ArrayList<>();
		ConfigurationSection node = database.getYaml().getConfigurationSection("friends");
		if (node == null) return ret;
		for (String key : node.getKeys(false)) {
			String first = node.getString(key + ".first");
			String second = node.getString(key + ".second");
			try {
				UUID a = UUID.fromString(first);
				UUID b = UUID.fromString(second);
				UUID friend = owner.equals(a) ? b : (owner.equals(b) ? a : null);
				if (friend != null) ret.add(new FriendImpl(friend, node.getLong(key + ".created-at", 0L), getFriendNote(owner, friend)));
			} catch (Exception ignored) {}
		}
		return ret;
	}

	@Override
	public boolean areFriends(UUID first, UUID second) {
		return database.getYaml().get("friends." + friendshipKey(first, second)) != null;
	}

	@Override
	public void addFriendship(UUID first, UUID second, long createdAt) {
		ConfigurationSection node = database.getYaml().getConfigurationSection("friends." + friendshipKey(first, second));
		if (node == null) node = database.getYaml().createSection("friends." + friendshipKey(first, second));
		node.set("first", first.toString());
		node.set("second", second.toString());
		node.set("created-at", createdAt);
		save();
	}

	@Override
	public void removeFriendship(UUID first, UUID second) {
		database.getYaml().set("friends." + friendshipKey(first, second), null);
		database.getYaml().set("friend-notes." + first + "." + second, null);
		database.getYaml().set("friend-notes." + second + "." + first, null);
		for (FriendGroupImpl group : getFriendGroups(first)) removeMember(group.getId(), first, second);
		for (FriendGroupImpl group : getFriendGroups(second)) removeMember(group.getId(), second, first);
		save();
	}

	@Override
	public FriendRequestImpl getFriendRequest(UUID sender, UUID receiver) {
		String path = "friend-requests." + sender + "." + receiver;
		if (database.getYaml().get(path) == null) return null;
		return new FriendRequestImpl(sender, receiver, database.getYaml().getLong(path + ".expires-at", 0L));
	}

	@Override
	public List<FriendRequestImpl> getIncomingFriendRequests(UUID receiver) {
		List<FriendRequestImpl> ret = new ArrayList<>();
		ConfigurationSection node = database.getYaml().getConfigurationSection("friend-requests");
		if (node == null) return ret;
		for (String senderString : node.getKeys(false)) {
			try {
				UUID sender = UUID.fromString(senderString);
				FriendRequestImpl request = getFriendRequest(sender, receiver);
				if (request != null) ret.add(request);
			} catch (IllegalArgumentException ignored) {}
		}
		return ret;
	}

	@Override
	public void saveFriendRequest(FriendRequestImpl request) {
		String path = "friend-requests." + request.getSenderUUID() + "." + request.getReceiverUUID();
		database.getYaml().set(path + ".expires-at", request.getExpiresAt());
		save();
	}

	@Override
	public void removeFriendRequest(UUID sender, UUID receiver) {
		database.getYaml().set("friend-requests." + sender + "." + receiver, null);
		save();
	}

	@Override
	public void removeFriendRequestsInvolving(UUID player) {
		ConfigurationSection node = database.getYaml().getConfigurationSection("friend-requests");
		if (node == null) return;
		for (String sender : new HashSet<>(node.getKeys(false))) {
			if (sender.equals(player.toString())) {
				database.getYaml().set("friend-requests." + sender, null);
			} else {
				database.getYaml().set("friend-requests." + sender + "." + player, null);
			}
		}
		save();
	}

	@Override
	public boolean isFriendBlocked(UUID owner, UUID target) {
		return database.getYaml().getBoolean("friend-blocks." + owner + "." + target, false);
	}

	@Override
	public void setFriendBlocked(UUID owner, UUID target, boolean blocked) {
		database.getYaml().set("friend-blocks." + owner + "." + target, blocked ? true : null);
		save();
	}

	@Override
	public boolean isFriendDoNotDisturb(UUID owner) {
		return database.getYaml().getBoolean("friend-settings." + owner + ".dnd", false);
	}

	@Override
	public void setFriendDoNotDisturb(UUID owner, boolean enabled) {
		database.getYaml().set("friend-settings." + owner + ".dnd", enabled ? true : null);
		save();
	}

	@Override
	public String getFriendNote(UUID owner, UUID friend) {
		return database.getYaml().getString("friend-notes." + owner + "." + friend, null);
	}

	@Override
	public void setFriendNote(UUID owner, UUID friend, String note) {
		database.getYaml().set("friend-notes." + owner + "." + friend, note);
		save();
	}

	@Override
	public List<FriendGroupImpl> getFriendGroups(UUID owner) {
		List<FriendGroupImpl> ret = new ArrayList<>();
		ConfigurationSection node = database.getYaml().getConfigurationSection("friend-groups." + owner);
		if (node == null) return ret;
		for (String idString : node.getKeys(false)) {
			try {
				UUID id = UUID.fromString(idString);
				ConfigurationSection group = node.getConfigurationSection(idString);
				if (group == null) continue;
				Set<UUID> members = new LinkedHashSet<>();
				for (String member : group.getStringList("members")) {
					try { members.add(UUID.fromString(member)); } catch (IllegalArgumentException ignored) {}
				}
				ret.add(new FriendGroupImpl(id, owner, group.getString("name", ""), members));
			} catch (IllegalArgumentException ignored) {}
		}
		return ret;
	}

	@Override
	public FriendGroupImpl getFriendGroup(UUID owner, UUID groupId) {
		for (FriendGroupImpl group : getFriendGroups(owner)) {
			if (group.getId().equals(groupId)) return group;
		}
		return null;
	}

	@Override
	public void saveFriendGroup(FriendGroupImpl group) {
		String path = "friend-groups." + group.getOwnerUUID() + "." + group.getId();
		database.getYaml().set(path + ".name", group.getName());
		List<String> members = new ArrayList<>();
		for (UUID member : group.getMembers()) members.add(member.toString());
		database.getYaml().set(path + ".members", members);
		save();
	}

	@Override
	public void removeFriendGroup(UUID owner, UUID groupId) {
		database.getYaml().set("friend-groups." + owner + "." + groupId, null);
		save();
	}

	@Override
	public void moveFriendToGroup(UUID owner, UUID friend, UUID groupId) {
		for (FriendGroupImpl group : getFriendGroups(owner)) removeMember(group.getId(), owner, friend);
		String path = "friend-groups." + owner + "." + groupId + ".members";
		List<String> members = database.getYaml().getStringList(path);
		if (!members.contains(friend.toString())) members.add(friend.toString());
		database.getYaml().set(path, members);
		save();
	}

	private void removeMember(UUID groupId, UUID owner, UUID friend) {
		String path = "friend-groups." + owner + "." + groupId + ".members";
		List<String> members = database.getYaml().getStringList(path);
		members.remove(friend.toString());
		database.getYaml().set(path, members.isEmpty() ? null : members);
	}

	private String friendshipKey(UUID first, UUID second) {
		String a = first.toString();
		String b = second.toString();
		return a.compareTo(b) < 0 ? a + "_" + b : b + "_" + a;
	}
	
	private PartyPlayerImpl getPlayerFromNode(ConfigurationSection node) {
		PartyPlayerImpl ret = null;
		if (node != null) {
			ret = ((PartiesPlugin) plugin).getPlayerManager().initializePlayer(UUID.fromString(node.getName()));
			ret.setAccessible(true);
			if (node.getString("party") != null) {
				ret.setPartyId(UUID.fromString(node.getString("party", "")));
				ret.setRank(node.getInt("rank"));
			}
			ret.setSpy(node.getBoolean("options.spy", false));
			ret.setMuted(node.getBoolean("options.mute", false));
			ret.setAccessible(false);
		}
		return ret;
	}
	
	private PartyImpl getPartyFromNode(ConfigurationSection node) {
		PartyImpl ret = null;
		if (node != null) {
			ret = ((PartiesPlugin) plugin).getPartyManager().initializeParty(UUID.fromString(node.getName()));
			
			ret.setAccessible(true);
			ret.setup(node.getString("name"), node.getString("leader"));
			ret.setDescription(node.getString("tag"));
			ret.setDescription(node.getString("description"));
			ret.setMotd(node.getString("motd"));
			ret.setColor(((PartiesPlugin) plugin).getColorManager().searchColorByName(node.getString("color")));
			ret.setKills(node.getInt("kills"));
			ret.setPassword(node.getString("password"));
			ret.getHomes().addAll(PartyHomeImpl.deserializeMultiple(node.getString("home")));
			ret.setProtection(node.getBoolean("protection", false));
			ret.setExperience(node.getDouble("experience"));
			ret.setFollowEnabled(node.getBoolean("follow", true));
			if (node.isSet("isopen"))
				ret.setOpenNullable(node.getBoolean("isopen"));
			ret.setAccessible(false);
			
			// Members check
			if (node.getStringList("members") != null) {
				for (String id : node.getStringList("members")) {
					try {
						ret.getMembers().add(UUID.fromString(id));
					} catch (Exception ex) {
						plugin.getLoggerManager().logError(Constants.DEBUG_DB_FILE_ERROR, ex);
					}
				}
			}
		}
		return ret;
	}
}
