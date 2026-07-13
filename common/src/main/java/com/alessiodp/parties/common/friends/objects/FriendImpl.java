package com.alessiodp.parties.common.friends.objects;

import com.alessiodp.parties.api.interfaces.Friend;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

@Getter
@AllArgsConstructor
public class FriendImpl implements Friend {
	private final UUID playerUUID;
	private final long createdAt;
	@Nullable private final String note;
}
