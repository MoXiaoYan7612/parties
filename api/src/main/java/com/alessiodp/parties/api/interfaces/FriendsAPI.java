package com.alessiodp.parties.api.interfaces;

import com.alessiodp.parties.api.enums.FriendResult;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

/** Public, platform-neutral access to the Parties social graph. */
public interface FriendsAPI {
	boolean isEnabled();
	boolean areFriends(@NotNull UUID first, @NotNull UUID second);
	@NotNull List<Friend> getFriends(@NotNull UUID owner);
	@NotNull List<FriendRequest> getIncomingRequests(@NotNull UUID receiver);
	@NotNull List<FriendGroup> getGroups(@NotNull UUID owner);
	boolean isBlocked(@NotNull UUID owner, @NotNull UUID target);
	boolean isDoNotDisturb(@NotNull UUID owner);
	@NotNull FriendResult request(@NotNull UUID sender, @NotNull UUID receiver);
	@NotNull FriendResult accept(@NotNull UUID receiver, @NotNull UUID sender);
	@NotNull FriendResult deny(@NotNull UUID receiver, @NotNull UUID sender);
	@NotNull FriendResult remove(@NotNull UUID owner, @NotNull UUID friend);
	@NotNull FriendResult block(@NotNull UUID owner, @NotNull UUID target);
	@NotNull FriendResult unblock(@NotNull UUID owner, @NotNull UUID target);
	@NotNull FriendResult setNote(@NotNull UUID owner, @NotNull UUID friend, @Nullable String note);
	@NotNull FriendResult setDoNotDisturb(@NotNull UUID owner, boolean enabled);
	@NotNull FriendResult createGroup(@NotNull UUID owner, @NotNull String name);
	@NotNull FriendResult deleteGroup(@NotNull UUID owner, @NotNull UUID groupId);
	@NotNull FriendResult moveToGroup(@NotNull UUID owner, @NotNull UUID friend, @NotNull UUID groupId);
}
