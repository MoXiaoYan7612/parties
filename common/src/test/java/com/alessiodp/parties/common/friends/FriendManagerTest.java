package com.alessiodp.parties.common.friends;

import com.alessiodp.parties.api.enums.FriendResult;
import com.alessiodp.parties.common.PartiesPlugin;
import com.alessiodp.parties.common.configuration.data.ConfigFriends;
import com.alessiodp.parties.common.friends.objects.FriendRequestImpl;
import com.alessiodp.parties.common.storage.PartiesDatabaseManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FriendManagerTest {
	private PartiesDatabaseManager database;
	private FriendManager friends;
	private UUID first;
	private UUID second;

	@BeforeEach
	void setup() {
		PartiesPlugin plugin = mock(PartiesPlugin.class);
		database = mock(PartiesDatabaseManager.class);
		when(plugin.getDatabaseManager()).thenReturn(database);
		when(database.getFriends(any(UUID.class))).thenReturn(Collections.<UUID>emptySet());
		when(database.getFriendGroups(any(UUID.class))).thenReturn(Collections.emptyList());
		when(database.isFriendBlocked(any(UUID.class), any(UUID.class))).thenReturn(false);
		when(database.isFriendDoNotDisturb(any(UUID.class))).thenReturn(false);
		when(database.areFriends(any(UUID.class), any(UUID.class))).thenReturn(false);

		ConfigFriends.ENABLE = true;
		ConfigFriends.LIMIT = -1;
		ConfigFriends.REQUEST_TIMEOUT = 60;
		ConfigFriends.REQUEST_COOLDOWN = 0;
		ConfigFriends.NOTE_MAX_LENGTH = 32;
		ConfigFriends.GROUP_LIMIT = 5;
		ConfigFriends.GROUP_MIN_LENGTH = 1;
		ConfigFriends.GROUP_MAX_LENGTH = 16;
		ConfigFriends.GROUP_ALLOWED_CHARACTERS = "[a-zA-Z0-9 _-]+";
		ConfigFriends.MESSAGE_COOLDOWN = 0;
		ConfigFriends.MESSAGE_MAX_LENGTH = 256;

		friends = new FriendManager(plugin);
		first = UUID.randomUUID();
		second = UUID.randomUUID();
	}

	@Test
	void requestRejectsSelfAndStoresValidRequest() {
		assertEquals(FriendResult.SELF, friends.request(first, first));
		assertEquals(FriendResult.SUCCESS, friends.request(first, second));
		verify(database).saveFriendRequest(any(FriendRequestImpl.class));
	}

	@Test
	void requestHonoursBlockAndDoNotDisturb() {
		when(database.isFriendBlocked(first, second)).thenReturn(true);
		assertEquals(FriendResult.BLOCKED, friends.request(first, second));
		verify(database, never()).saveFriendRequest(any(FriendRequestImpl.class));

		when(database.isFriendBlocked(first, second)).thenReturn(false);
		when(database.isFriendDoNotDisturb(second)).thenReturn(true);
		assertEquals(FriendResult.DO_NOT_DISTURB, friends.request(first, second));
	}

	@Test
	void acceptCreatesMutualRelationshipAndRemovesRequest() {
		when(database.getFriendRequest(first, second)).thenReturn(new FriendRequestImpl(first, second, System.currentTimeMillis() + 60000));
		assertEquals(FriendResult.SUCCESS, friends.accept(second, first));
		verify(database).removeFriendRequest(first, second);
		verify(database).removeFriendRequest(second, first);
		verify(database).addFriendship(eq(first), eq(second), anyLong());
	}

	@Test
	void requestReplacesExpiredRequestButRejectsReciprocalPendingRequest() {
		when(database.getFriendRequest(first, second)).thenReturn(new FriendRequestImpl(first, second, System.currentTimeMillis() - 1));
		assertEquals(FriendResult.SUCCESS, friends.request(first, second));
		verify(database).removeFriendRequest(first, second);
		verify(database).saveFriendRequest(any(FriendRequestImpl.class));

		when(database.getFriendRequest(second, first)).thenReturn(new FriendRequestImpl(second, first, System.currentTimeMillis() + 60000));
		assertEquals(FriendResult.ALREADY_PENDING, friends.request(first, second));
	}

	@Test
	void acceptKeepsRequestWhenFriendLimitIsReached() {
		ConfigFriends.LIMIT = 1;
		when(database.getFriendRequest(first, second)).thenReturn(new FriendRequestImpl(first, second, System.currentTimeMillis() + 60000));
		when(database.getFriends(first)).thenReturn(Collections.singleton(UUID.randomUUID()));

		assertEquals(FriendResult.LIMIT_REACHED, friends.accept(second, first));
		verify(database, never()).removeFriendRequest(first, second);
		verify(database, never()).addFriendship(any(UUID.class), any(UUID.class), anyLong());
	}

	@Test
	void selfIsNotTreatedAsAFriend() {
		assertEquals(false, friends.areFriends(first, first));
		assertEquals(FriendResult.SELF, friends.setNote(first, first, "note"));
	}

	@Test
	void privateMessageRejectsEmptyMessagesAndHonoursCooldown() {
		when(database.areFriends(first, second)).thenReturn(true);
		ConfigFriends.MESSAGE_MAX_LENGTH = 5;
		ConfigFriends.MESSAGE_COOLDOWN = 60;

		assertEquals(FriendResult.INVALID_MESSAGE, friends.checkPrivateMessage(first, second, " "));
		assertEquals(FriendResult.INVALID_MESSAGE, friends.checkPrivateMessage(first, second, "toolong"));
		assertEquals(FriendResult.SUCCESS, friends.checkPrivateMessage(first, second, "hello"));
		assertEquals(FriendResult.COOLDOWN, friends.checkPrivateMessage(first, second, "again"));
	}

	@Test
	void blockRemovesRelationshipAndPendingRequests() {
		assertEquals(FriendResult.SUCCESS, friends.block(first, second));
		verify(database).removeFriendship(first, second);
		verify(database).removeFriendRequest(first, second);
		verify(database).removeFriendRequest(second, first);
		verify(database).setFriendBlocked(first, second, true);
	}

	@Test
	void groupNamesAreValidated() {
		assertEquals(FriendResult.INVALID_NAME, friends.createGroup(first, "bad!"));
		assertEquals(FriendResult.SUCCESS, friends.createGroup(first, "Raid Team"));
	}
}
