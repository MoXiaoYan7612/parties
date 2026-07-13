package com.alessiodp.parties.common.friends;

import com.alessiodp.parties.api.enums.FriendResult;
import com.alessiodp.parties.api.interfaces.Friend;
import com.alessiodp.parties.api.interfaces.FriendGroup;
import com.alessiodp.parties.api.interfaces.FriendRequest;
import com.alessiodp.parties.api.interfaces.FriendsAPI;
import com.alessiodp.parties.common.PartiesPlugin;
import com.alessiodp.parties.common.configuration.data.ConfigFriends;
import com.alessiodp.parties.common.friends.objects.FriendGroupImpl;
import com.alessiodp.parties.common.friends.objects.FriendImpl;
import com.alessiodp.parties.common.friends.objects.FriendRequestImpl;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

/**
 * Platform-neutral social state machine. UI, commands and proxy packets must all
 * call this class so permissions are the only platform-specific concern.
 */
public class FriendManager implements FriendsAPI {
	private final PartiesPlugin plugin;
	private final Map<UUID, Long> lastRequest = new ConcurrentHashMap<>();
	private final Map<UUID, Long> lastPrivateMessage = new ConcurrentHashMap<>();

	public FriendManager(@NotNull PartiesPlugin plugin) {
		this.plugin = plugin;
	}

	@Override
	public boolean isEnabled() {
		return ConfigFriends.ENABLE;
	}

	@Override
	public boolean areFriends(@NotNull UUID first, @NotNull UUID second) {
		return !first.equals(second) && plugin.getDatabaseManager().areFriends(first, second);
	}

	@Override
	public @NotNull List<Friend> getFriends(@NotNull UUID owner) {
		List<Friend> ret = new ArrayList<Friend>(plugin.getDatabaseManager().getFriendEntries(owner));
		Collections.sort(ret, (first, second) -> first.getPlayerUUID().compareTo(second.getPlayerUUID()));
		return ret;
	}

	@Override
	public @NotNull List<FriendRequest> getIncomingRequests(@NotNull UUID receiver) {
		long now = System.currentTimeMillis();
		List<FriendRequest> ret = new ArrayList<>();
		for (FriendRequestImpl request : plugin.getDatabaseManager().getIncomingFriendRequests(receiver)) {
			if (request.getExpiresAt() <= now) {
				plugin.getDatabaseManager().removeFriendRequest(request.getSenderUUID(), receiver);
			} else {
				ret.add(request);
			}
		}
		Collections.sort(ret, (first, second) -> first.getSenderUUID().compareTo(second.getSenderUUID()));
		return ret;
	}

	@Override
	public @NotNull List<FriendGroup> getGroups(@NotNull UUID owner) {
		List<FriendGroup> ret = new ArrayList<FriendGroup>(plugin.getDatabaseManager().getFriendGroups(owner));
		Collections.sort(ret, (first, second) -> first.getName().compareToIgnoreCase(second.getName()));
		return ret;
	}

	@Override
	public boolean isBlocked(@NotNull UUID owner, @NotNull UUID target) {
		return plugin.getDatabaseManager().isFriendBlocked(owner, target);
	}

	@Override
	public boolean isDoNotDisturb(@NotNull UUID owner) {
		return plugin.getDatabaseManager().isFriendDoNotDisturb(owner);
	}

	@Override
	public synchronized @NotNull FriendResult request(@NotNull UUID sender, @NotNull UUID receiver) {
		if (!isEnabled()) return FriendResult.DISABLED;
		if (sender.equals(receiver)) return FriendResult.SELF;
		if (isBlocked(sender, receiver) || isBlocked(receiver, sender)) return FriendResult.BLOCKED;
		if (isDoNotDisturb(receiver)) return FriendResult.DO_NOT_DISTURB;
		if (areFriends(sender, receiver)) return FriendResult.ALREADY_FRIENDS;

		long now = System.currentTimeMillis();
		if (getPendingRequest(sender, receiver, now) != null
				|| getPendingRequest(receiver, sender, now) != null) return FriendResult.ALREADY_PENDING;
		long cooldown = Math.max(0, ConfigFriends.REQUEST_COOLDOWN) * 1000L;
		pruneRequestCooldowns(now, cooldown);
		Long last = lastRequest.get(sender);
		if (cooldown > 0 && last != null && now - last < cooldown) return FriendResult.COOLDOWN;
		if (limitReached(sender) || limitReached(receiver)) return FriendResult.LIMIT_REACHED;

		long timeout = Math.max(1, ConfigFriends.REQUEST_TIMEOUT) * 1000L;
		plugin.getDatabaseManager().saveFriendRequest(new FriendRequestImpl(sender, receiver, now + timeout));
		if (cooldown > 0) lastRequest.put(sender, now);
		return FriendResult.SUCCESS;
	}

	@Override
	public synchronized @NotNull FriendResult accept(@NotNull UUID receiver, @NotNull UUID sender) {
		if (!isEnabled()) return FriendResult.DISABLED;
		FriendRequestImpl request = getPendingRequest(sender, receiver, System.currentTimeMillis());
		if (request == null) return FriendResult.NO_REQUEST;
		if (isBlocked(sender, receiver) || isBlocked(receiver, sender)) {
			plugin.getDatabaseManager().removeFriendRequest(sender, receiver);
			plugin.getDatabaseManager().removeFriendRequest(receiver, sender);
			return FriendResult.BLOCKED;
		}
		if (limitReached(sender) || limitReached(receiver)) return FriendResult.LIMIT_REACHED;
		plugin.getDatabaseManager().addFriendship(sender, receiver, System.currentTimeMillis());
		plugin.getDatabaseManager().removeFriendRequest(sender, receiver);
		plugin.getDatabaseManager().removeFriendRequest(receiver, sender);
		return FriendResult.SUCCESS;
	}

	@Override
	public synchronized @NotNull FriendResult deny(@NotNull UUID receiver, @NotNull UUID sender) {
		if (!isEnabled()) return FriendResult.DISABLED;
		if (getPendingRequest(sender, receiver, System.currentTimeMillis()) == null) return FriendResult.NO_REQUEST;
		plugin.getDatabaseManager().removeFriendRequest(sender, receiver);
		return FriendResult.SUCCESS;
	}

	@Override
	public synchronized @NotNull FriendResult remove(@NotNull UUID owner, @NotNull UUID friend) {
		if (!isEnabled()) return FriendResult.DISABLED;
		if (!plugin.getDatabaseManager().areFriends(owner, friend)) return FriendResult.NOT_FRIENDS;
		plugin.getDatabaseManager().removeFriendship(owner, friend);
		return FriendResult.SUCCESS;
	}

	@Override
	public synchronized @NotNull FriendResult block(@NotNull UUID owner, @NotNull UUID target) {
		if (!isEnabled()) return FriendResult.DISABLED;
		if (owner.equals(target)) return FriendResult.SELF;
		plugin.getDatabaseManager().removeFriendship(owner, target);
		plugin.getDatabaseManager().removeFriendRequest(owner, target);
		plugin.getDatabaseManager().removeFriendRequest(target, owner);
		plugin.getDatabaseManager().setFriendBlocked(owner, target, true);
		return FriendResult.SUCCESS;
	}

	@Override
	public synchronized @NotNull FriendResult unblock(@NotNull UUID owner, @NotNull UUID target) {
		if (!isEnabled()) return FriendResult.DISABLED;
		if (!isBlocked(owner, target)) return FriendResult.NOT_FOUND;
		plugin.getDatabaseManager().setFriendBlocked(owner, target, false);
		return FriendResult.SUCCESS;
	}

	@Override
	public synchronized @NotNull FriendResult setNote(@NotNull UUID owner, @NotNull UUID friend, @Nullable String note) {
		if (!isEnabled()) return FriendResult.DISABLED;
		if (owner.equals(friend)) return FriendResult.SELF;
		if (!areFriends(owner, friend)) return FriendResult.NOT_FRIENDS;
		String clean = note == null ? null : note.replace('\r', ' ').replace('\n', ' ').trim();
		int maximumLength = Math.min(255, Math.max(0, ConfigFriends.NOTE_MAX_LENGTH));
		if (clean != null && clean.length() > maximumLength) return FriendResult.INVALID_NAME;
		plugin.getDatabaseManager().setFriendNote(owner, friend, clean == null || clean.isEmpty() ? null : clean);
		return FriendResult.SUCCESS;
	}

	@Override
	public synchronized @NotNull FriendResult setDoNotDisturb(@NotNull UUID owner, boolean enabled) {
		if (!isEnabled()) return FriendResult.DISABLED;
		plugin.getDatabaseManager().setFriendDoNotDisturb(owner, enabled);
		return FriendResult.SUCCESS;
	}

	public synchronized @NotNull FriendResult checkPrivateMessage(@NotNull UUID sender, @NotNull UUID receiver, @Nullable String message) {
		if (!isEnabled()) return FriendResult.DISABLED;
		if (sender.equals(receiver)) return FriendResult.SELF;
		if (!areFriends(sender, receiver)) return FriendResult.NOT_FRIENDS;
		if (isBlocked(sender, receiver) || isBlocked(receiver, sender)) return FriendResult.BLOCKED;
		if (isDoNotDisturb(receiver)) return FriendResult.DO_NOT_DISTURB;
		if (message == null || message.indexOf('\r') >= 0 || message.indexOf('\n') >= 0 || message.trim().isEmpty()
				|| message.length() > Math.min(256, Math.max(1, ConfigFriends.MESSAGE_MAX_LENGTH)))
			return FriendResult.INVALID_MESSAGE;

		long cooldown = Math.max(0, ConfigFriends.MESSAGE_COOLDOWN) * 1000L;
		long now = System.currentTimeMillis();
		pruneCooldowns(lastPrivateMessage, now, cooldown);
		Long last = lastPrivateMessage.get(sender);
		if (cooldown > 0 && last != null && now - last < cooldown) return FriendResult.COOLDOWN;
		if (cooldown > 0) lastPrivateMessage.put(sender, now);
		return FriendResult.SUCCESS;
	}

	@Override
	public synchronized @NotNull FriendResult createGroup(@NotNull UUID owner, @NotNull String name) {
		if (!isEnabled()) return FriendResult.DISABLED;
		String clean = name.trim();
		if (!isValidGroupName(clean)) return FriendResult.INVALID_NAME;
		if (ConfigFriends.GROUP_LIMIT >= 0 && plugin.getDatabaseManager().getFriendGroups(owner).size() >= ConfigFriends.GROUP_LIMIT)
			return FriendResult.GROUP_LIMIT_REACHED;
		plugin.getDatabaseManager().saveFriendGroup(new FriendGroupImpl(UUID.randomUUID(), owner, clean, Collections.<UUID>emptySet()));
		return FriendResult.SUCCESS;
	}

	@Override
	public synchronized @NotNull FriendResult deleteGroup(@NotNull UUID owner, @NotNull UUID groupId) {
		if (!isEnabled()) return FriendResult.DISABLED;
		if (plugin.getDatabaseManager().getFriendGroup(owner, groupId) == null) return FriendResult.GROUP_NOT_FOUND;
		plugin.getDatabaseManager().removeFriendGroup(owner, groupId);
		return FriendResult.SUCCESS;
	}

	@Override
	public synchronized @NotNull FriendResult moveToGroup(@NotNull UUID owner, @NotNull UUID friend, @NotNull UUID groupId) {
		if (!isEnabled()) return FriendResult.DISABLED;
		if (owner.equals(friend)) return FriendResult.SELF;
		if (!areFriends(owner, friend)) return FriendResult.NOT_FRIENDS;
		if (plugin.getDatabaseManager().getFriendGroup(owner, groupId) == null) return FriendResult.GROUP_NOT_FOUND;
		plugin.getDatabaseManager().moveFriendToGroup(owner, friend, groupId);
		return FriendResult.SUCCESS;
	}

	private boolean limitReached(UUID player) {
		return ConfigFriends.LIMIT >= 0 && plugin.getDatabaseManager().getFriends(player).size() >= ConfigFriends.LIMIT;
	}

	private boolean isValidGroupName(String name) {
		if (name.length() < Math.max(1, ConfigFriends.GROUP_MIN_LENGTH)
				|| name.length() > Math.min(255, Math.max(1, ConfigFriends.GROUP_MAX_LENGTH))) return false;
		String regex = ConfigFriends.GROUP_ALLOWED_CHARACTERS;
		if (regex == null || regex.trim().isEmpty()) return true;
		try {
			return Pattern.matches(regex, name);
		} catch (PatternSyntaxException ignored) {
			return false;
		}
	}

	@Nullable
	private FriendRequestImpl getPendingRequest(UUID sender, UUID receiver, long now) {
		FriendRequestImpl request = plugin.getDatabaseManager().getFriendRequest(sender, receiver);
		if (request != null && request.getExpiresAt() <= now) {
			plugin.getDatabaseManager().removeFriendRequest(sender, receiver);
			return null;
		}
		return request;
	}

	private void pruneRequestCooldowns(long now, long cooldown) {
		pruneCooldowns(lastRequest, now, cooldown);
	}

	private void pruneCooldowns(Map<UUID, Long> cooldowns, long now, long cooldown) {
		if (cooldown <= 0) {
			cooldowns.clear();
			return;
		}
		for (Map.Entry<UUID, Long> entry : cooldowns.entrySet()) {
			if (now - entry.getValue() >= cooldown)
				cooldowns.remove(entry.getKey(), entry.getValue());
		}
	}
}
