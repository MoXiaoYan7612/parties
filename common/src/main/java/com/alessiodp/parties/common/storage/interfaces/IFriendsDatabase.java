package com.alessiodp.parties.common.storage.interfaces;

import com.alessiodp.parties.common.friends.objects.FriendGroupImpl;
import com.alessiodp.parties.common.friends.objects.FriendImpl;
import com.alessiodp.parties.common.friends.objects.FriendRequestImpl;

import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Storage contract shared by YAML and all supported SQL engines. */
public interface IFriendsDatabase {
	Set<UUID> getFriends(UUID owner);
	List<FriendImpl> getFriendEntries(UUID owner);
	boolean areFriends(UUID first, UUID second);
	void addFriendship(UUID first, UUID second, long createdAt);
	void removeFriendship(UUID first, UUID second);

	FriendRequestImpl getFriendRequest(UUID sender, UUID receiver);
	List<FriendRequestImpl> getIncomingFriendRequests(UUID receiver);
	void saveFriendRequest(FriendRequestImpl request);
	void removeFriendRequest(UUID sender, UUID receiver);
	void removeFriendRequestsInvolving(UUID player);

	boolean isFriendBlocked(UUID owner, UUID target);
	void setFriendBlocked(UUID owner, UUID target, boolean blocked);
	boolean isFriendDoNotDisturb(UUID owner);
	void setFriendDoNotDisturb(UUID owner, boolean enabled);
	String getFriendNote(UUID owner, UUID friend);
	void setFriendNote(UUID owner, UUID friend, String note);

	List<FriendGroupImpl> getFriendGroups(UUID owner);
	FriendGroupImpl getFriendGroup(UUID owner, UUID groupId);
	void saveFriendGroup(FriendGroupImpl group);
	void removeFriendGroup(UUID owner, UUID groupId);
	void moveFriendToGroup(UUID owner, UUID friend, UUID groupId);
}
