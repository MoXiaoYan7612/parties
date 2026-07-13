package com.alessiodp.parties.common.friends;

import com.alessiodp.core.common.user.User;
import com.alessiodp.parties.api.enums.FriendAction;
import com.alessiodp.parties.api.enums.FriendResult;
import com.alessiodp.parties.common.PartiesPlugin;
import com.alessiodp.parties.common.messaging.PartiesPacket;

import java.util.UUID;

/** Executes only explicit social packet actions on the proxy authority. */
public final class FriendPacketHandler {
	private FriendPacketHandler() {}

	public static void handle(PartiesPlugin plugin, PartiesPacket packet) {
		if (!(packet.getCause() instanceof FriendAction) || packet.getPlayer() == null) return;
		FriendAction action = (FriendAction) packet.getCause();
		UUID actor = packet.getPlayer();
		User actorUser = plugin.getPlayer(actor);
		if (actorUser == null || !actorUser.hasPermission(permissionFor(action))) return;
		UUID target = packet.getSecondaryPlayer();
		FriendResult result;
		switch (action) {
			case REQUEST:
				if (target == null && packet.getText() != null) {
					for (User user : plugin.getOnlinePlayers()) {
						if (packet.getText().trim().equalsIgnoreCase(user.getName())) { target = user.getUUID(); break; }
					}
				}
				if (target == null || plugin.getPlayer(target) == null) { send(plugin, actor, "&cThat player is not online."); return; }
				result = plugin.getFriendManager().request(actor, target);
				if (result == FriendResult.SUCCESS) send(plugin, target, "&eYou have a new friend request. Open &b/party&e to respond.");
				break;
			case ACCEPT:
				result = target == null ? FriendResult.NOT_FOUND : plugin.getFriendManager().accept(actor, target);
				if (result == FriendResult.SUCCESS) send(plugin, target, "&aYour friend request was accepted. Open &b/party&a to view your friends.");
				break;
			case DENY: result = target == null ? FriendResult.NOT_FOUND : plugin.getFriendManager().deny(actor, target); break;
			case REMOVE: result = target == null ? FriendResult.NOT_FOUND : plugin.getFriendManager().remove(actor, target); break;
			case BLOCK: result = target == null ? FriendResult.NOT_FOUND : plugin.getFriendManager().block(actor, target); break;
			case UNBLOCK: result = target == null ? FriendResult.NOT_FOUND : plugin.getFriendManager().unblock(actor, target); break;
			case SET_NOTE: result = target == null ? FriendResult.NOT_FOUND : plugin.getFriendManager().setNote(actor, target, packet.getText()); break;
			case SET_DND: result = plugin.getFriendManager().setDoNotDisturb(actor, packet.isBool()); break;
			case CREATE_GROUP: result = plugin.getFriendManager().createGroup(actor, packet.getText() == null ? "" : packet.getText()); break;
			case DELETE_GROUP:
				try { result = plugin.getFriendManager().deleteGroup(actor, UUID.fromString(packet.getText())); }
				catch (Exception ignored) { result = FriendResult.GROUP_NOT_FOUND; }
				break;
			case MOVE_TO_GROUP:
				try { result = target == null ? FriendResult.NOT_FOUND : plugin.getFriendManager().moveToGroup(actor, target, UUID.fromString(packet.getText())); }
				catch (Exception ignored) { result = FriendResult.GROUP_NOT_FOUND; }
				break;
			case PRIVATE_MESSAGE:
				result = sendPrivateMessage(plugin, actor, target, packet.getText());
				break;
			default: return;
		}
		send(plugin, actor, result == FriendResult.SUCCESS ? "&aDone." : "&c" + result.name().toLowerCase().replace('_', ' ') + ".");
	}

	private static FriendResult sendPrivateMessage(PartiesPlugin plugin, UUID sender, UUID target, String message) {
		if (target == null) return FriendResult.NOT_FRIENDS;
		User receiver = plugin.getPlayer(target);
		User source = plugin.getPlayer(sender);
		if (receiver == null) return FriendResult.NOT_FOUND;
		FriendResult result = plugin.getFriendManager().checkPrivateMessage(sender, target, message);
		if (result != FriendResult.SUCCESS) return result;
		receiver.sendMessage("&d[From " + (source == null ? "Friend" : source.getName()) + "] &f" + (message == null ? "" : message), true);
		return FriendResult.SUCCESS;
	}

	private static void send(PartiesPlugin plugin, UUID player, String message) {
		User user = plugin.getPlayer(player);
		if (user != null) user.sendMessage(message, true);
	}

	private static String permissionFor(FriendAction action) {
		if (action == FriendAction.REQUEST || action == FriendAction.ACCEPT || action == FriendAction.DENY)
			return "parties.user.friends.request";
		if (action == FriendAction.PRIVATE_MESSAGE)
			return "parties.user.friends.message";
		return "parties.user.friends";
	}
}
