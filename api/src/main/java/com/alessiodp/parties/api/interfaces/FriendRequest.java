package com.alessiodp.parties.api.interfaces;

import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public interface FriendRequest {
	@NotNull UUID getSenderUUID();
	@NotNull UUID getReceiverUUID();
	long getExpiresAt();
}
