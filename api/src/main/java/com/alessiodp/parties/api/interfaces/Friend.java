package com.alessiodp.parties.api.interfaces;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/** A friend as seen by one player. Notes are private to the owner. */
public interface Friend {
	@NotNull UUID getPlayerUUID();
	long getCreatedAt();
	@Nullable String getNote();
}
