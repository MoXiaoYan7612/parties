package com.alessiodp.parties.api.interfaces;

import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.UUID;

public interface FriendGroup {
	@NotNull UUID getId();
	@NotNull UUID getOwnerUUID();
	@NotNull String getName();
	@NotNull Set<UUID> getMembers();
}
