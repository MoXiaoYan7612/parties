package com.alessiodp.parties.bukkit.menus;

import com.alessiodp.parties.api.enums.FriendResult;
import com.alessiodp.parties.api.enums.FriendAction;
import com.alessiodp.parties.api.interfaces.Friend;
import com.alessiodp.parties.api.interfaces.FriendGroup;
import com.alessiodp.parties.api.interfaces.FriendRequest;
import com.alessiodp.parties.bukkit.BukkitPartiesPlugin;
import com.alessiodp.parties.bukkit.configuration.data.BukkitMenus;
import com.alessiodp.parties.bukkit.messaging.BukkitPartiesMessageDispatcher;
import com.alessiodp.parties.common.configuration.data.ConfigFriends;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.plugin.Plugin;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/** Bukkit-only GUI facade. It intentionally delegates all state changes to FriendManager. */
public class BukkitMenuManager {
	private final BukkitPartiesPlugin plugin;
	private final Plugin bootstrap;
	// Chat input is consumed by AsyncPlayerChatEvent while menus run on Bukkit's main thread.
	private final Map<UUID, InputSession> inputs = new ConcurrentHashMap<>();
	private YamlConfiguration layout;

	public BukkitMenuManager(BukkitPartiesPlugin plugin) {
		this.plugin = plugin;
		this.bootstrap = (Plugin) plugin.getBootstrap();
		reload();
	}

	public void reload() {
		layout = YamlConfiguration.loadConfiguration(new File(plugin.getFolder().toFile(), "menus.yml"));
	}

	public void registerListeners() {
		Bukkit.getPluginManager().registerEvents(new BukkitMenuListener(this), bootstrap);
		Bukkit.getPluginManager().registerEvents(new BukkitMenuInputListener(this), bootstrap);
	}

	public boolean isEnabled() {
		return BukkitMenus.ENABLE;
	}

	public void openMain(Player player) {
		if (!isEnabled()) return;
		PartiesMenuHolder holder = new PartiesMenuHolder(MenuScreen.MAIN, null, 0);
		Inventory inventory = create(holder, rows(BukkitMenus.MAIN_ROWS, 3), color(BukkitMenus.MAIN_TITLE, "&8Parties"));
		fill(inventory);
		inventory.setItem(slot(BukkitMenus.MAIN_SLOT_PARTY, 11, inventory), item("party", "NETHER_STAR", "&bParty"));
		if (plugin.getFriendManager().isEnabled() && player.hasPermission("parties.user.friends"))
			inventory.setItem(slot(BukkitMenus.MAIN_SLOT_FRIENDS, 13, inventory), item("friends", "SKULL_ITEM", "&aFriends"));
		if (plugin.getFriendManager().isEnabled() && player.hasPermission("parties.user.friends"))
			inventory.setItem(slot(BukkitMenus.MAIN_SLOT_SETTINGS, 15, inventory), item("settings", "REDSTONE_COMPARATOR", "&eSettings"));
		if (player.hasPermission("parties.admin.menu")) inventory.setItem(slot(BukkitMenus.MAIN_SLOT_ADMIN, inventory.getSize() - 1, inventory), item("admin", "COMMAND", "&cAdmin"));
		player.openInventory(inventory);
	}

	private void openParty(Player player) {
		openParty(player, 0);
	}

	private void openParty(Player player, int page) {
		PartiesMenuHolder holder = new PartiesMenuHolder(MenuScreen.PARTY, null, Math.max(0, page));
		Inventory inventory = create(holder, 6, "&8Party actions");
		fill(inventory);
		List<Integer> slots = friendSlots(inventory);
		int start = holder.getPage() * slots.size();
		for (int i = 0; i < slots.size() && start + i < PARTY_ACTIONS.length; i++) {
			PartyAction action = PARTY_ACTIONS[start + i];
			inventory.setItem(slots.get(i), simple("PAPER", "&b" + action.name, action.input ? "&7Click and enter parameters in chat" : "&7Click to run this Party action"));
		}
		inventory.setItem(inventory.getSize() - 4, item("previous", "ARROW", "&aPrevious page"));
		inventory.setItem(inventory.getSize() - 3, item("next", "ARROW", "&aNext page"));
		back(inventory);
		player.openInventory(inventory);
	}

	public void openFriends(Player player, int page) {
		if (!requirePermission(player, "parties.user.friends")) return;
		if (!plugin.getFriendManager().isEnabled()) {
			send(player, "&cFriends are disabled on this server.");
			return;
		}
		PartiesMenuHolder holder = new PartiesMenuHolder(MenuScreen.FRIENDS, null, Math.max(0, page));
		Inventory inventory = create(holder, Math.max(2, rows(BukkitMenus.FRIENDS_ROWS, 6)), color(BukkitMenus.FRIENDS_TITLE, "&8Friends"));
		fill(inventory);
		List<Friend> friends = plugin.getFriendManager().getFriends(player.getUniqueId());
		List<Integer> slots = friendSlots(inventory);
		int start = holder.getPage() * slots.size();
		for (int i = 0; i < slots.size() && start + i < friends.size(); i++) {
			Friend friend = friends.get(start + i);
			inventory.setItem(slots.get(i), friendItem(friend));
		}
		if (player.hasPermission("parties.user.friends.request")) {
			inventory.setItem(inventory.getSize() - 9, simple("EMERALD", "&aAdd friend", "&7Click then type an online player name"));
			inventory.setItem(inventory.getSize() - 8, simple("BOOK", "&eRequests", "&7Incoming friend requests: " + plugin.getFriendManager().getIncomingRequests(player.getUniqueId()).size()));
		}
		inventory.setItem(inventory.getSize() - 7, simple("CHEST", "&bGroups", "&7Manage personal friend groups"));
		inventory.setItem(inventory.getSize() - 6, simple("REDSTONE_COMPARATOR", "&eSocial settings", "&7Do not disturb and privacy"));
		inventory.setItem(inventory.getSize() - 4, item("previous", "ARROW", "&aPrevious page"));
		inventory.setItem(inventory.getSize() - 3, item("next", "ARROW", "&aNext page"));
		back(inventory);
		player.openInventory(inventory);
	}

	private void openFriendProfile(Player player, UUID friend) {
		PartiesMenuHolder holder = new PartiesMenuHolder(MenuScreen.FRIEND_PROFILE, friend, 0);
		Inventory inventory = create(holder, 3, "&8Friend");
		fill(inventory);
		String name = playerName(friend);
		String note = plugin.getDatabaseManager().getFriendNote(player.getUniqueId(), friend);
		inventory.setItem(13, playerHead(friend, name, "&7" + (Bukkit.getPlayer(friend) != null ? "Online" : "Offline"), note == null ? "&8No note" : "&e" + note));
		if (player.hasPermission("parties.user.friends.message"))
			inventory.setItem(10, simple("PAPER", "&aPrivate message", "&7Type a message in chat"));
		inventory.setItem(11, simple("NAME_TAG", "&eEdit note", "&7Set a private note"));
		inventory.setItem(12, simple("CHEST", "&bMove to group", "&7Choose a personal group"));
		inventory.setItem(15, simple("BARRIER", "&cRemove friend", "&7Right click to confirm"));
		inventory.setItem(16, simple("LAVA_BUCKET", "&4Block player", "&7Right click to remove and block"));
		back(inventory);
		player.openInventory(inventory);
	}

	private void openRequests(Player player) {
		PartiesMenuHolder holder = new PartiesMenuHolder(MenuScreen.REQUESTS, null, 0);
		Inventory inventory = create(holder, 6, "&8Friend requests");
		fill(inventory);
		List<FriendRequest> requests = plugin.getFriendManager().getIncomingRequests(player.getUniqueId());
		List<Integer> slots = friendSlots(inventory);
		for (int i = 0; i < slots.size() && i < requests.size(); i++) {
			FriendRequest request = requests.get(i);
			inventory.setItem(slots.get(i), playerHead(request.getSenderUUID(), playerName(request.getSenderUUID()), "&aClick to review", "&7Expires soon"));
		}
		back(inventory);
		player.openInventory(inventory);
	}

	private void openRequestDetail(Player player, UUID sender) {
		PartiesMenuHolder holder = new PartiesMenuHolder(MenuScreen.REQUEST_DETAIL, sender, 0);
		Inventory inventory = create(holder, 3, "&8Friend request");
		fill(inventory);
		inventory.setItem(13, playerHead(sender, playerName(sender), "&7Wants to be your friend"));
		if (player.hasPermission("parties.user.friends.request")) {
			inventory.setItem(11, simple("EMERALD_BLOCK", "&aAccept", "&7Add this player"));
			inventory.setItem(15, simple("REDSTONE_BLOCK", "&cDeny", "&7Discard this request"));
		}
		back(inventory);
		player.openInventory(inventory);
	}

	private void openGroups(Player player) {
		PartiesMenuHolder holder = new PartiesMenuHolder(MenuScreen.GROUPS, null, 0);
		Inventory inventory = create(holder, 6, "&8Friend groups");
		fill(inventory);
		List<FriendGroup> groups = plugin.getFriendManager().getGroups(player.getUniqueId());
		List<Integer> slots = friendSlots(inventory);
		for (int i = 0; i < groups.size() && i < slots.size(); i++) {
			FriendGroup group = groups.get(i);
			inventory.setItem(slots.get(i), simple("CHEST", "&b" + group.getName(), "&7Members: " + group.getMembers().size(), "&eRight click to delete"));
		}
		inventory.setItem(49, simple("EMERALD", "&aCreate group", "&7Type the group name in chat"));
		back(inventory);
		player.openInventory(inventory);
	}

	private void openGroupPicker(Player player, UUID friend) {
		PartiesMenuHolder holder = new PartiesMenuHolder(MenuScreen.GROUP_PICKER, friend, 0);
		Inventory inventory = create(holder, 6, "&8Choose a group");
		fill(inventory);
		List<FriendGroup> groups = plugin.getFriendManager().getGroups(player.getUniqueId());
		List<Integer> slots = friendSlots(inventory);
		for (int i = 0; i < groups.size() && i < slots.size(); i++) {
			FriendGroup group = groups.get(i);
			inventory.setItem(slots.get(i), simple("CHEST", "&b" + group.getName(), "&7Move " + playerName(friend) + " here"));
		}
		back(inventory);
		player.openInventory(inventory);
	}

	private void openSettings(Player player) {
		PartiesMenuHolder holder = new PartiesMenuHolder(MenuScreen.SETTINGS, null, 0);
		Inventory inventory = create(holder, 3, "&8Social settings");
		fill(inventory);
		boolean dnd = plugin.getFriendManager().isDoNotDisturb(player.getUniqueId());
		inventory.setItem(13, simple(dnd ? "REDSTONE" : "GLOWSTONE_DUST", dnd ? "&cDo not disturb: ON" : "&aDo not disturb: OFF", "&7Click to toggle"));
		back(inventory);
		player.openInventory(inventory);
	}

	private void openAdmin(Player player) {
		PartiesMenuHolder holder = new PartiesMenuHolder(MenuScreen.ADMIN, null, 0);
		Inventory inventory = create(holder, 3, "&8Parties admin");
		fill(inventory);
		if (player.hasPermission("parties.admin.reload"))
			inventory.setItem(11, simple("REDSTONE_COMPARATOR", "&eReload configuration", "&7Reload Party, friends and menu configuration"));
		inventory.setItem(13, simple("BOOK", "&bDiagnostics", "&7Friends enabled: " + plugin.getFriendManager().isEnabled()));
		back(inventory);
		player.openInventory(inventory);
	}

	void handleClick(PartiesMenuHolder holder, org.bukkit.entity.HumanEntity entity, int clicked, boolean rightClick) {
		if (!(entity instanceof Player)) return;
		Player player = (Player) entity;
		switch (holder.getScreen()) {
			case MAIN: clickMain(player, clicked); break;
			case PARTY: clickParty(player, clicked); break;
			case FRIENDS: clickFriends(player, holder.getPage(), clicked); break;
			case FRIEND_PROFILE: clickFriendProfile(player, holder.getTarget(), clicked, rightClick); break;
			case REQUESTS: clickRequests(player, clicked); break;
			case REQUEST_DETAIL: clickRequestDetail(player, holder.getTarget(), clicked); break;
			case GROUPS: clickGroups(player, clicked, rightClick); break;
			case GROUP_PICKER: clickGroupPicker(player, holder.getTarget(), clicked); break;
			case SETTINGS: if (clicked == 13) socialAction(player, FriendAction.SET_DND, null, null, !plugin.getFriendManager().isDoNotDisturb(player.getUniqueId()), () -> plugin.getFriendManager().setDoNotDisturb(player.getUniqueId(), !plugin.getFriendManager().isDoNotDisturb(player.getUniqueId())), () -> openSettings(player)); else backToMain(player, clicked); break;
			case ADMIN: if (clicked == 11 && player.hasPermission("parties.admin.reload")) { plugin.reloadConfiguration(); plugin.getMenuManager().reload(); send(player, "&aConfiguration reloaded."); openAdmin(player); } else backToMain(player, clicked); break;
			default: backToMain(player, clicked); break;
		}
	}

	private void clickMain(Player player, int clicked) {
		Inventory inventory = player.getOpenInventory().getTopInventory();
		if (clicked == slot(BukkitMenus.MAIN_SLOT_PARTY, 11, inventory)) openParty(player);
		else if (clicked == slot(BukkitMenus.MAIN_SLOT_FRIENDS, 13, inventory)) openFriends(player, 0);
		else if (clicked == slot(BukkitMenus.MAIN_SLOT_SETTINGS, 15, inventory) && plugin.getFriendManager().isEnabled() && player.hasPermission("parties.user.friends")) openSettings(player);
		else if (clicked == slot(BukkitMenus.MAIN_SLOT_ADMIN, inventory.getSize() - 1, inventory) && player.hasPermission("parties.admin.menu")) openAdmin(player);
	}

	private void clickParty(final Player player, int clicked) {
		Inventory inventory = player.getOpenInventory().getTopInventory();
		PartiesMenuHolder holder = (PartiesMenuHolder) inventory.getHolder();
		List<Integer> slots = friendSlots(inventory);
		if (slots.contains(clicked)) {
			int index = holder.getPage() * slots.size() + slots.indexOf(clicked);
			if (index < PARTY_ACTIONS.length) runPartyAction(player, PARTY_ACTIONS[index]);
		} else if (clicked == inventory.getSize() - 4 && holder.getPage() > 0) openParty(player, holder.getPage() - 1);
		else if (clicked == inventory.getSize() - 3 && (holder.getPage() + 1) * slots.size() < PARTY_ACTIONS.length) openParty(player, holder.getPage() + 1);
		else backToMain(player, clicked);
	}

	private void runPartyAction(Player player, PartyAction action) {
		if (action.input) {
			prompt(player, "&e" + action.prompt + " &7(Type &ccancel&7 to abort)", value -> runPartyCommand(player, action, value));
		} else runPartyCommand(player, action, null);
	}

	private void runPartyCommand(Player player, PartyAction action, String arguments) {
		player.closeInventory();
		String command = action.command.equals("p") ? "p" : "party " + action.command;
		player.performCommand(command + (arguments == null || arguments.trim().isEmpty() ? "" : " " + arguments));
	}

	private void clickFriends(final Player player, int page, int clicked) {
		Inventory top = player.getOpenInventory().getTopInventory();
		List<Integer> slots = friendSlots(top);
		if (slots.contains(clicked)) {
			int index = page * slots.size() + slots.indexOf(clicked);
			List<Friend> friends = plugin.getFriendManager().getFriends(player.getUniqueId());
			if (index < friends.size()) openFriendProfile(player, friends.get(index).getPlayerUUID());
			return;
		}
		int size = top.getSize();
		if (clicked == size - 9) {
			if (requirePermission(player, "parties.user.friends.request")) prompt(player, "&eType an online player name, or &ccancel&e.", value -> requestFriend(player, value));
		}
		else if (clicked == size - 8 && requirePermission(player, "parties.user.friends.request")) openRequests(player);
		else if (clicked == size - 7) openGroups(player);
		else if (clicked == size - 6) openSettings(player);
		else if (clicked == size - 4 && page > 0) openFriends(player, page - 1);
		else if (clicked == size - 3 && (page + 1) * slots.size() < plugin.getFriendManager().getFriends(player.getUniqueId()).size()) openFriends(player, page + 1);
		else backToMain(player, clicked);
	}

	private void clickFriendProfile(final Player player, UUID friend, int clicked, boolean rightClick) {
		if (friend == null) { openFriends(player, 0); return; }
		if (clicked == 10) {
			if (requirePermission(player, "parties.user.friends.message")) prompt(player, "&eType a private message, or &ccancel&e.", value -> sendPrivateMessage(player, friend, value));
		}
		else if (clicked == 11) prompt(player, "&eType a note, or &ccancel&e.", value -> socialAction(player, FriendAction.SET_NOTE, friend, value, false, () -> plugin.getFriendManager().setNote(player.getUniqueId(), friend, value), () -> openFriendProfile(player, friend)));
		else if (clicked == 12) openGroupPicker(player, friend);
		else if (clicked == 15) {
			if (rightClick) socialAction(player, FriendAction.REMOVE, friend, null, false, () -> plugin.getFriendManager().remove(player.getUniqueId(), friend), () -> openFriends(player, 0));
			else send(player, "&eRight click to remove this friend.");
		}
		else if (clicked == 16) {
			if (rightClick) socialAction(player, FriendAction.BLOCK, friend, null, false, () -> plugin.getFriendManager().block(player.getUniqueId(), friend), () -> openFriends(player, 0));
			else send(player, "&eRight click to block this player.");
		}
		else backToFriends(player, clicked);
	}

	private void clickRequests(Player player, int clicked) {
		List<Integer> slots = friendSlots(player.getOpenInventory().getTopInventory());
		if (slots.contains(clicked)) {
			int index = slots.indexOf(clicked);
			List<FriendRequest> requests = plugin.getFriendManager().getIncomingRequests(player.getUniqueId());
			if (index < requests.size()) openRequestDetail(player, requests.get(index).getSenderUUID());
		} else backToFriends(player, clicked);
	}

	private void clickRequestDetail(Player player, UUID sender, int clicked) {
		if (clicked == 11 && requirePermission(player, "parties.user.friends.request")) socialAction(player, FriendAction.ACCEPT, sender, null, false, () -> plugin.getFriendManager().accept(player.getUniqueId(), sender), () -> {
			Player requester = Bukkit.getPlayer(sender);
			if (requester != null) send(requester, "&aYour friend request was accepted. Open &b/party&a to view your friends.");
			openFriends(player, 0);
		});
		else if (clicked == 15 && requirePermission(player, "parties.user.friends.request")) socialAction(player, FriendAction.DENY, sender, null, false, () -> plugin.getFriendManager().deny(player.getUniqueId(), sender), () -> openRequests(player));
		else backToFriends(player, clicked);
	}

	private void clickGroups(final Player player, int clicked, boolean rightClick) {
		List<Integer> slots = friendSlots(player.getOpenInventory().getTopInventory());
		if (clicked == 49) prompt(player, "&eType a group name, or &ccancel&e.", value -> socialAction(player, FriendAction.CREATE_GROUP, null, value, false, () -> plugin.getFriendManager().createGroup(player.getUniqueId(), value), () -> openGroups(player)));
		else if (slots.contains(clicked)) {
			int index = slots.indexOf(clicked);
			List<FriendGroup> groups = plugin.getFriendManager().getGroups(player.getUniqueId());
			if (rightClick && index < groups.size()) socialAction(player, FriendAction.DELETE_GROUP, null, groups.get(index).getId().toString(), false, () -> plugin.getFriendManager().deleteGroup(player.getUniqueId(), groups.get(index).getId()), () -> openGroups(player));
		} else backToFriends(player, clicked);
	}

	private void clickGroupPicker(Player player, UUID friend, int clicked) {
		List<Integer> slots = friendSlots(player.getOpenInventory().getTopInventory());
		if (slots.contains(clicked)) {
			int index = slots.indexOf(clicked);
			List<FriendGroup> groups = plugin.getFriendManager().getGroups(player.getUniqueId());
			if (index < groups.size()) socialAction(player, FriendAction.MOVE_TO_GROUP, friend, groups.get(index).getId().toString(), false, () -> plugin.getFriendManager().moveToGroup(player.getUniqueId(), friend, groups.get(index).getId()), () -> openFriendProfile(player, friend));
		} else backToFriends(player, clicked);
	}

	private void requestFriend(Player player, String name) {
		if (plugin.isBungeeCordEnabled()) {
			socialAction(player, FriendAction.REQUEST, null, name, false, () -> FriendResult.SUCCESS, () -> openFriends(player, 0));
			return;
		}
		Player target = Bukkit.getPlayerExact(name);
		if (target == null) { send(player, "&cThat player must be online."); openFriends(player, 0); return; }
		FriendResult result = plugin.getFriendManager().request(player.getUniqueId(), target.getUniqueId());
		if (result == FriendResult.SUCCESS) send(target, "&e" + player.getName() + " sent you a friend request. Open &b/party&e to respond.");
		result(player, result, () -> openFriends(player, 0));
	}

	private void sendPrivateMessage(Player sender, UUID friend, String message) {
		if (plugin.isBungeeCordEnabled()) {
			socialAction(sender, FriendAction.PRIVATE_MESSAGE, friend, message, false, () -> FriendResult.SUCCESS, () -> openFriendProfile(sender, friend));
			return;
		}
		if (!plugin.getFriendManager().areFriends(sender.getUniqueId(), friend)) { send(sender, "&cYou are no longer friends with that player."); return; }
		Player target = Bukkit.getPlayer(friend);
		if (target == null || plugin.getFriendManager().isDoNotDisturb(friend)) { send(sender, "&cThat friend is unavailable."); return; }
		FriendResult result = plugin.getFriendManager().checkPrivateMessage(sender.getUniqueId(), friend, message);
		if (result != FriendResult.SUCCESS) { result(sender, result, () -> {}); return; }
		String cleanMessage = message.replace(String.valueOf(ChatColor.COLOR_CHAR), "");
		sender.sendMessage(color("&d[To " + target.getName() + "] &f", "") + cleanMessage);
		target.sendMessage(color("&d[From " + sender.getName() + "] &f", "") + cleanMessage);
		openFriendProfile(sender, friend);
	}

	public void prompt(Player player, String prompt, Consumer<String> complete) {
		player.closeInventory();
		InputSession session = new InputSession(complete);
		inputs.put(player.getUniqueId(), session);
		send(player, prompt);
		int seconds = BukkitMenus.INPUT_TIMEOUT > 0 ? BukkitMenus.INPUT_TIMEOUT : Math.max(10, ConfigFriends.INPUT_TIMEOUT);
		Bukkit.getScheduler().runTaskLater(bootstrap, () -> {
			if (inputs.remove(player.getUniqueId(), session)) send(player, "&cInput timed out.");
		}, seconds * 20L);
	}

	boolean consumeInput(Player player, String message) {
		final InputSession session = inputs.remove(player.getUniqueId());
		if (session == null) return false;
		if (message.equalsIgnoreCase("cancel")) {
			Bukkit.getScheduler().runTask(bootstrap, () -> { send(player, "&7Input cancelled."); openMain(player); });
			return true;
		}
		Bukkit.getScheduler().runTask(bootstrap, () -> session.complete.accept(message));
		return true;
	}

	void clearClosedMenu(org.bukkit.entity.HumanEntity player) { /* menu state is held by the InventoryHolder */ }

	private void result(Player player, FriendResult result, Runnable success) {
		if (result == FriendResult.SUCCESS) {
			send(player, "&aDone.");
			success.run();
		} else send(player, "&c" + result.name().toLowerCase().replace('_', ' ') + ".");
	}

	private void socialAction(Player player, FriendAction action, UUID target, String text, boolean bool, ResultAction local, Runnable success) {
		if (plugin.isBungeeCordEnabled()) {
			((BukkitPartiesMessageDispatcher) plugin.getMessenger().getMessageDispatcher()).sendFriendAction(action, player.getUniqueId(), target, text, bool);
			send(player, "&aRequest sent to the proxy.");
			success.run();
			return;
		}
		result(player, local.run(), success);
	}

	private void backToMain(Player player, int clicked) { if (clicked == player.getOpenInventory().getTopInventory().getSize() - 1) openMain(player); }
	private void backToFriends(Player player, int clicked) { if (clicked == player.getOpenInventory().getTopInventory().getSize() - 1) openFriends(player, 0); }

	private Inventory create(PartiesMenuHolder holder, int rows, String title) {
		Inventory inventory = Bukkit.createInventory(holder, rows * 9, title);
		holder.setInventory(inventory);
		return inventory;
	}

	private int rows(int configured, int fallback) { return Math.max(1, Math.min(6, configured > 0 ? configured : fallback)); }
	private int slot(int configured, int fallback, Inventory inventory) { int slot = configured >= 0 ? configured : fallback; return slot >= 0 && slot < inventory.getSize() ? slot : fallback; }

	private List<Integer> friendSlots(Inventory inventory) {
		List<Integer> configured = BukkitMenus.FRIENDS_PAGE_SLOTS;
		int contentSize = Math.max(0, inventory.getSize() - 9);
		Set<Integer> ret = new LinkedHashSet<>();
		if (configured != null) for (Integer slot : configured) if (slot != null && slot >= 0 && slot < contentSize) ret.add(slot);
		if (ret.isEmpty()) for (Integer slot : Arrays.asList(10,11,12,13,14,15,16,19,20,21,22,23,24,25,28,29,30,31,32,33,34)) if (slot < contentSize) ret.add(slot);
		if (ret.isEmpty()) for (int slot = 0; slot < contentSize; slot++) ret.add(slot);
		return new ArrayList<>(ret);
	}

	private void fill(Inventory inventory) {
		ItemStack filler = simple("STAINED_GLASS_PANE", " ");
		for (int slot = 0; slot < inventory.getSize(); slot++) inventory.setItem(slot, filler);
	}

	private void back(Inventory inventory) { inventory.setItem(inventory.getSize() - 1, item("back", "ARROW", "&eBack")); }

	private ItemStack friendItem(Friend friend) {
		UUID uuid = friend.getPlayerUUID();
		String name = playerName(uuid);
		return playerHead(uuid, name, Bukkit.getPlayer(uuid) == null ? "&7Offline" : "&aOnline", friend.getNote() == null ? "&8No note" : "&e" + friend.getNote());
	}

	private ItemStack playerHead(UUID uuid, String name, String... lore) {
		ItemStack item = simple("SKULL_ITEM", "&b" + name, lore);
		if (item.getItemMeta() instanceof SkullMeta) {
			SkullMeta meta = (SkullMeta) item.getItemMeta();
			meta.setOwner(name);
			item.setItemMeta(meta);
		}
		return item;
	}

	private ItemStack item(String key, String fallbackMaterial, String fallbackName) {
		ConfigurationSection section = layout.getConfigurationSection("menus.items." + key);
		String material = section == null ? fallbackMaterial : section.getString("material", fallbackMaterial);
		int data = section == null ? 0 : section.getInt("data", 0);
		String name = section == null ? fallbackName : section.getString("name", fallbackName);
		List<String> lore = section == null ? Collections.<String>emptyList() : section.getStringList("lore");
		return simple(material, data, name, lore.toArray(new String[lore.size()]));
	}

	private ItemStack simple(String material, String name, String... lore) { return simple(material, material.equalsIgnoreCase("SKULL_ITEM") ? 3 : 0, name, lore); }
	private ItemStack simple(String materialName, int data, String name, String... lore) {
		Material material = resolveMaterial(materialName);
		ItemStack item = new ItemStack(material, 1, (short) data);
		ItemMeta meta = item.getItemMeta();
		if (meta != null) {
			meta.setDisplayName(color(name, ""));
			List<String> lines = new ArrayList<>();
			for (String line : lore) lines.add(color(line, ""));
			if (!lines.isEmpty()) meta.setLore(lines);
			item.setItemMeta(meta);
		}
		return item;
	}

	private Material resolveMaterial(String name) {
		Material material = Material.getMaterial(name == null ? "" : name.toUpperCase());
		if (material == null) material = Material.getMaterial("LEGACY_" + (name == null ? "" : name.toUpperCase()));
		return material != null ? material : Material.getMaterial("PAPER");
	}

	private String playerName(UUID uuid) {
		Player online = Bukkit.getPlayer(uuid);
		if (online != null) return online.getName();
		OfflinePlayer offline = Bukkit.getOfflinePlayer(uuid);
		return offline.getName() == null ? uuid.toString().substring(0, 8) : offline.getName();
	}

	private void send(Player player, String message) { player.sendMessage(color(message, "")); }
	private boolean requirePermission(Player player, String permission) {
		if (player.hasPermission(permission)) return true;
		send(player, "&cYou do not have permission to do that.");
		return false;
	}
	private String color(String value, String fallback) { return ChatColor.translateAlternateColorCodes('&', value == null ? fallback : value); }

	private static class InputSession {
		private final Consumer<String> complete;
		private InputSession(Consumer<String> complete) { this.complete = complete; }
	}

	private interface ResultAction {
		FriendResult run();
	}

	private static class PartyAction {
		private final String name;
		private final String command;
		private final boolean input;
		private final String prompt;
		private PartyAction(String name, String command, boolean input, String prompt) { this.name = name; this.command = command; this.input = input; this.prompt = prompt; }
	}

	private static PartyAction action(String name, String command) { return new PartyAction(name, command, false, ""); }
	private static PartyAction input(String name, String command, String prompt) { return new PartyAction(name, command, true, prompt); }
	private static final PartyAction[] PARTY_ACTIONS = new PartyAction[] {
		action("Help", "help"), input("Accept request", "accept", "Enter a party or player"), input("Deny request", "deny", "Enter a party or player"),
		input("Ask to join", "ask", "Enter a party"), action("Toggle party chat", "chat"), input("Claim", "claim", "Enter a claim permission"),
		action("Close party", "close"), input("Set color", "color", "Enter a color"), action("Confirm payment", "confirm"),
		input("Create party", "create", "Enter a party name"), input("Create fixed party", "createfixed", "Enter a party name"), input("Debug", "debug", "Enter debug arguments"),
		input("Delete party", "delete", "Enter a party name"), input("Set description", "desc", "Enter a description"), action("Follow toggle", "follow"),
		input("Party home", "home", "Enter a home name, or leave blank"), input("Ignore party", "ignore", "Enter a party name"), input("Party info", "info", "Enter a party name, or leave blank"),
		input("Invite player", "invite", "Enter a player name"), input("Join party", "join", "Enter a party name or password"), input("Kick player", "kick", "Enter a player name"),
		action("Leave party", "leave"), input("Party list", "list", "Enter optional list arguments"), input("Set MOTD", "motd", "Enter the MOTD"),
		action("Mute notifications", "mute"), input("Set nickname", "nickname", "Enter player and nickname"), action("Open party", "open"),
		input("Set password", "password", "Enter a password"), action("Friendly-fire protection", "protection"), input("Change rank", "rank", "Enter player and rank"),
		input("Rename party", "rename", "Enter a new name"), input("Set home", "sethome", "Enter a home name"), action("Toggle spy", "spy"),
		input("Set tag", "tag", "Enter a tag"), action("Teleport party", "teleport"), action("Version", "version"), input("Party message", "p", "Enter a message"), action("Reload configuration", "reload")
	};
}
