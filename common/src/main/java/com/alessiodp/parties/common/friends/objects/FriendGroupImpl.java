package com.alessiodp.parties.common.friends.objects;

import com.alessiodp.parties.api.interfaces.FriendGroup;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

@Getter
public class FriendGroupImpl implements FriendGroup {
	private final UUID id;
	private final UUID ownerUUID;
	private final String name;
	private final Set<UUID> members;

	public FriendGroupImpl(@NotNull UUID id, @NotNull UUID ownerUUID, @NotNull String name, Set<UUID> members) {
		this.id = id;
		this.ownerUUID = ownerUUID;
		this.name = name;
		this.members = members == null ? new LinkedHashSet<UUID>() : new LinkedHashSet<>(members);
	}

	@Override
	public @NotNull Set<UUID> getMembers() {
		return Collections.unmodifiableSet(members);
	}
}
