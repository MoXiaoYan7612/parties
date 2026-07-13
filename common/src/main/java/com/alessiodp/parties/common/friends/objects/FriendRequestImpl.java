package com.alessiodp.parties.common.friends.objects;

import com.alessiodp.parties.api.interfaces.FriendRequest;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

@Getter
@AllArgsConstructor
public class FriendRequestImpl implements FriendRequest {
	private final UUID senderUUID;
	private final UUID receiverUUID;
	private final long expiresAt;
}
