package com.alessiodp.parties.common.storage.dispatchers;

import com.alessiodp.core.common.ADPPlugin;
import com.alessiodp.core.common.storage.StorageType;
import com.alessiodp.core.common.storage.dispatchers.SQLDispatcher;
import com.alessiodp.core.common.storage.sql.connection.ConnectionFactory;
import com.alessiodp.core.common.storage.sql.connection.H2ConnectionFactory;
import com.alessiodp.core.common.storage.sql.connection.MariaDBConnectionFactory;
import com.alessiodp.core.common.storage.sql.connection.MySQLConnectionFactory;
import com.alessiodp.core.common.storage.sql.connection.PostgreSQLConnectionFactory;
import com.alessiodp.core.common.storage.sql.connection.SQLiteConnectionFactory;
import com.alessiodp.parties.common.configuration.PartiesConstants;
import com.alessiodp.parties.common.configuration.data.ConfigMain;
import com.alessiodp.parties.common.configuration.data.ConfigParties;
import com.alessiodp.parties.common.parties.objects.PartyHomeImpl;
import com.alessiodp.parties.common.parties.objects.PartyImpl;
import com.alessiodp.parties.common.players.objects.PartyPlayerImpl;
import com.alessiodp.parties.common.storage.PartiesDatabaseManager;
import com.alessiodp.parties.common.storage.interfaces.IPartiesDatabase;
import com.alessiodp.parties.common.storage.sql.dao.parties.H2PartiesDao;
import com.alessiodp.parties.common.storage.sql.dao.parties.PartiesDao;
import com.alessiodp.parties.common.storage.sql.dao.parties.PostgreSQLPartiesDao;
import com.alessiodp.parties.common.storage.sql.dao.parties.SQLitePartiesDao;
import com.alessiodp.parties.common.storage.sql.dao.players.H2PlayersDao;
import com.alessiodp.parties.common.storage.sql.dao.players.PlayersDao;
import com.alessiodp.parties.common.storage.sql.dao.players.PostgreSQLPlayersDao;
import com.alessiodp.parties.common.storage.sql.dao.players.SQLitePlayersDao;
import com.alessiodp.parties.common.friends.objects.FriendGroupImpl;
import com.alessiodp.parties.common.friends.objects.FriendImpl;
import com.alessiodp.parties.common.friends.objects.FriendRequestImpl;
import org.jdbi.v3.core.Handle;

import java.util.HashMap;
import java.util.ArrayList;
import java.util.Map;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;

public class PartiesSQLDispatcher extends SQLDispatcher implements IPartiesDatabase {
	
	protected Class<? extends PlayersDao> playersDao = PlayersDao.class;
	protected Class<? extends PartiesDao> partiesDao = PartiesDao.class;
	
	public PartiesSQLDispatcher(ADPPlugin plugin, StorageType storageType) {
		super(plugin, storageType);
	}
	
	@Override
	public ConnectionFactory initConnectionFactory() {
		ConnectionFactory ret = null;
		switch (storageType) {
			case MARIADB:
				ret = new MariaDBConnectionFactory();
				((MariaDBConnectionFactory) ret).setTablePrefix(ConfigMain.STORAGE_SETTINGS_GENERAL_SQL_PREFIX);
				((MariaDBConnectionFactory) ret).setCharset(ConfigMain.STORAGE_SETTINGS_REMOTE_SQL_CHARSET);
				((MariaDBConnectionFactory) ret).setServerName(ConfigMain.STORAGE_SETTINGS_REMOTE_SQL_ADDRESS);
				((MariaDBConnectionFactory) ret).setPort(ConfigMain.STORAGE_SETTINGS_REMOTE_SQL_PORT);
				((MariaDBConnectionFactory) ret).setDatabaseName(ConfigMain.STORAGE_SETTINGS_REMOTE_SQL_DATABASE);
				((MariaDBConnectionFactory) ret).setUsername(ConfigMain.STORAGE_SETTINGS_REMOTE_SQL_USERNAME);
				((MariaDBConnectionFactory) ret).setPassword(ConfigMain.STORAGE_SETTINGS_REMOTE_SQL_PASSWORD);
				((MariaDBConnectionFactory) ret).setMaximumPoolSize(ConfigMain.STORAGE_SETTINGS_REMOTE_SQL_POOLSIZE);
				((MariaDBConnectionFactory) ret).setMaxLifetime(ConfigMain.STORAGE_SETTINGS_REMOTE_SQL_CONNLIFETIME);
				((MariaDBConnectionFactory) ret).setAdditionalParameters(ConfigMain.STORAGE_SETTINGS_REMOTE_SQL_ADDITIONAL_PARAMETERS);
				break;
			case MYSQL:
				ret = new MySQLConnectionFactory();
				((MySQLConnectionFactory) ret).setTablePrefix(ConfigMain.STORAGE_SETTINGS_GENERAL_SQL_PREFIX);
				((MySQLConnectionFactory) ret).setCharset(ConfigMain.STORAGE_SETTINGS_REMOTE_SQL_CHARSET);
				((MySQLConnectionFactory) ret).setServerName(ConfigMain.STORAGE_SETTINGS_REMOTE_SQL_ADDRESS);
				((MySQLConnectionFactory) ret).setPort(ConfigMain.STORAGE_SETTINGS_REMOTE_SQL_PORT);
				((MySQLConnectionFactory) ret).setDatabaseName(ConfigMain.STORAGE_SETTINGS_REMOTE_SQL_DATABASE);
				((MySQLConnectionFactory) ret).setUsername(ConfigMain.STORAGE_SETTINGS_REMOTE_SQL_USERNAME);
				((MySQLConnectionFactory) ret).setPassword(ConfigMain.STORAGE_SETTINGS_REMOTE_SQL_PASSWORD);
				((MySQLConnectionFactory) ret).setMaximumPoolSize(ConfigMain.STORAGE_SETTINGS_REMOTE_SQL_POOLSIZE);
				((MySQLConnectionFactory) ret).setMaxLifetime(ConfigMain.STORAGE_SETTINGS_REMOTE_SQL_CONNLIFETIME);
				((MySQLConnectionFactory) ret).setUseSSL(ConfigMain.STORAGE_SETTINGS_REMOTE_SQL_USESSL);
				((MySQLConnectionFactory) ret).setAdditionalParameters(ConfigMain.STORAGE_SETTINGS_REMOTE_SQL_ADDITIONAL_PARAMETERS);
				break;
			case POSTGRESQL:
				ret = new PostgreSQLConnectionFactory();
				((PostgreSQLConnectionFactory) ret).setTablePrefix(ConfigMain.STORAGE_SETTINGS_GENERAL_SQL_PREFIX);
				((PostgreSQLConnectionFactory) ret).setCharset(ConfigMain.STORAGE_SETTINGS_REMOTE_SQL_CHARSET);
				((PostgreSQLConnectionFactory) ret).setServerName(ConfigMain.STORAGE_SETTINGS_REMOTE_SQL_ADDRESS);
				((PostgreSQLConnectionFactory) ret).setPort(ConfigMain.STORAGE_SETTINGS_REMOTE_SQL_PORT);
				((PostgreSQLConnectionFactory) ret).setDatabaseName(ConfigMain.STORAGE_SETTINGS_REMOTE_SQL_DATABASE);
				((PostgreSQLConnectionFactory) ret).setUsername(ConfigMain.STORAGE_SETTINGS_REMOTE_SQL_USERNAME);
				((PostgreSQLConnectionFactory) ret).setPassword(ConfigMain.STORAGE_SETTINGS_REMOTE_SQL_PASSWORD);
				((PostgreSQLConnectionFactory) ret).setMaximumPoolSize(ConfigMain.STORAGE_SETTINGS_REMOTE_SQL_POOLSIZE);
				((PostgreSQLConnectionFactory) ret).setMaxLifetime(ConfigMain.STORAGE_SETTINGS_REMOTE_SQL_CONNLIFETIME);
				playersDao = PostgreSQLPlayersDao.class;
				partiesDao = PostgreSQLPartiesDao.class;
				break;
			case SQLITE:
				ret = new SQLiteConnectionFactory(plugin, plugin.getFolder().resolve(ConfigMain.STORAGE_SETTINGS_SQLITE_DBFILE));
				((SQLiteConnectionFactory) ret).setTablePrefix(ConfigMain.STORAGE_SETTINGS_GENERAL_SQL_PREFIX);
				playersDao = SQLitePlayersDao.class;
				partiesDao = SQLitePartiesDao.class;
				break;
			case H2:
				ret = new H2ConnectionFactory(plugin, plugin.getFolder().resolve(ConfigMain.STORAGE_SETTINGS_H2_DBFILE));
				((H2ConnectionFactory) ret).setTablePrefix(ConfigMain.STORAGE_SETTINGS_GENERAL_SQL_PREFIX);
				playersDao = H2PlayersDao.class;
				partiesDao = H2PartiesDao.class;
				break;
			default:
				// Unsupported storage type
		}
		return ret;
	}
	
	@Override
	protected TreeSet<String> lookupMigrateScripts() {
		TreeSet<String> ret = super.lookupMigrateScripts();
		switch (storageType) {
			case MYSQL:
			case SQLITE:
				ret.add("0__Conversion.sql");
			case MARIADB:
			case POSTGRESQL:
			case H2:
				ret.add("1__Initial_database.sql");
				break;
		}
		ret.add("2__Added_open.sql");
		ret.add("3__Friends.sql");
		return ret;
	}
	
	@Override
	public void updatePlayer(PartyPlayerImpl player) {
		if (player.isPersistent()) {
			this.connectionFactory.getJdbi().useHandle(handle -> handle.attach(playersDao).update(
					player.getPlayerUUID().toString(),
					player.getPartyId() != null ? player.getPartyId().toString() : null,
					player.getPartyId() != null ? player.getRank() : 0,
					player.getPartyId() != null ? player.getNickname() : null,
					player.isChatParty(),
					player.isSpy(),
					player.isMuted()
			));
		} else {
			this.connectionFactory.getJdbi().useHandle(handle -> handle.attach(playersDao).remove(player.getPlayerUUID().toString()));
		}
	}
	
	@Override
	public PartyPlayerImpl getPlayer(UUID uuid) {
		return this.connectionFactory.getJdbi().withHandle(handle -> handle.attach(playersDao).get(uuid.toString())).orElse(null);
	}
	
	public int getListPlayersInPartyNumber() {
		// This method is only used by tests
		return this.connectionFactory.getJdbi().withHandle(handle -> handle.attach(playersDao).countAllInParty());
	}
	
	@Override
	public void updateParty(PartyImpl party) {
		this.connectionFactory.getJdbi().useHandle(handle -> handle.attach(partiesDao).update(
				party.getId().toString(),
				party.getName(),
				party.getTag(),
				party.getLeader() != null ? party.getLeader().toString() : null,
				party.getDescription(),
				party.getMotd(),
				party.getColor() != null ? party.getColor().getName() : null,
				party.getKills(),
				party.getPassword(),
				PartyHomeImpl.serializeMultiple(party.getHomes()),
				party.getProtection(),
				party.getExperience(),
				party.isFollowEnabled(),
				party.isOpenNullable()
		));
	}
	
	@Override
	public PartyImpl getParty(UUID id) {
		PartyImpl ret = this.connectionFactory.getJdbi().withHandle(handle -> handle.attach(partiesDao).get(id.toString())).orElse(null);
		if (ret != null) {
			ret.setAccessible(true);
			ret.setMembers(this.connectionFactory.getJdbi().withHandle(handle -> handle.attach(playersDao).getInParty(id.toString())));
			ret.setAccessible(false);
		}
		return ret;
	}
	
	@Override
	public PartyImpl getPartyByName(String name) {
		PartyImpl ret = this.connectionFactory.getJdbi().withHandle(handle -> handle.attach(partiesDao).getByName(name)).orElse(null);
		if (ret != null) {
			ret.setAccessible(true);
			ret.setMembers(this.connectionFactory.getJdbi().withHandle(handle -> handle.attach(playersDao).getInParty(ret.getId().toString())));
			ret.setAccessible(false);
		}
		return ret;
	}
	
	@Override
	public void removeParty(PartyImpl party) {
		this.connectionFactory.getJdbi().useHandle(handle -> handle.attach(partiesDao).remove(party.getId().toString()));
	}
	
	@Override
	public boolean existsParty(String name) {
		return this.connectionFactory.getJdbi().withHandle(handle -> handle.attach(partiesDao).exists(name));
	}
	
	@Override
	public boolean existsTag(String tag) {
		return this.connectionFactory.getJdbi().withHandle(handle -> handle.attach(partiesDao).existsTag(tag));
	}
	
	@Override
	public LinkedHashSet<PartyImpl> getListParties(PartiesDatabaseManager.ListOrder order, int limit, int offset) {
		LinkedHashSet<PartyImpl> ret;
		List<String> blacklist = ConfigParties.ADDITIONAL_LIST_HIDDENPARTIES;
		
		if (order == PartiesDatabaseManager.ListOrder.NAME)
			ret = this.connectionFactory.getJdbi().withHandle(handle -> handle.attach(partiesDao).getListByName(blacklist, limit, offset));
		else if (order == PartiesDatabaseManager.ListOrder.MEMBERS)
			ret = this.connectionFactory.getJdbi().withHandle(handle -> handle.attach(partiesDao).getListByMembers(blacklist, limit, offset));
		else if (order == PartiesDatabaseManager.ListOrder.KILLS)
			ret = this.connectionFactory.getJdbi().withHandle(handle -> handle.attach(partiesDao).getListByKills(blacklist, limit, offset));
		else if (order == PartiesDatabaseManager.ListOrder.EXPERIENCE)
			ret = this.connectionFactory.getJdbi().withHandle(handle -> handle.attach(partiesDao).getListByExperience(blacklist, limit, offset));
		else
			throw new IllegalStateException("Cannot get the list of parties with the order " + order.name());
		
		// Load members
		for (PartyImpl party : ret) {
			party.setAccessible(true);
			party.setMembers(this.connectionFactory.getJdbi().withHandle(handle -> handle.attach(playersDao).getInParty(party.getId().toString())));
			party.setAccessible(false);
		}
		
		return ret;
	}
	
	@Override
	public int getListPartiesNumber() {
		return this.connectionFactory.getJdbi().withHandle(handle -> handle.attach(partiesDao).getListNumber(ConfigParties.ADDITIONAL_LIST_HIDDENPARTIES));
	}
	
	@Override
	public Set<PartyImpl> getListFixed() {
		Set<PartyImpl> ret = this.connectionFactory.getJdbi().withHandle(handle -> handle.attach(partiesDao).getListFixed());
		// Load members
		for (PartyImpl party : ret) {
			party.setAccessible(true);
			party.setMembers(this.connectionFactory.getJdbi().withHandle(handle -> handle.attach(playersDao).getInParty(party.getId().toString())));
			party.setAccessible(false);
		}
		return ret;
	}

	// Friends storage -------------------------------------------------------
	@Override
	public Set<UUID> getFriends(UUID owner) {
		Set<UUID> ret = new LinkedHashSet<>();
		for (FriendImpl friend : getFriendEntries(owner)) ret.add(friend.getPlayerUUID());
		return ret;
	}

	@Override
	public List<FriendImpl> getFriendEntries(UUID owner) {
		return connectionFactory.getJdbi().withHandle(handle -> {
			List<FriendImpl> ret = new ArrayList<>();
			String friends = socialTable("friends");
			String notes = socialTable("friend_notes");
			String query = "SELECT CASE WHEN f.player_one = :owner THEN f.player_two ELSE f.player_one END AS friend, f.created_at, n.note " +
					"FROM " + friends + " f LEFT JOIN " + notes + " n ON n.owner = :owner AND n.friend = CASE WHEN f.player_one = :owner THEN f.player_two ELSE f.player_one END " +
					"WHERE f.player_one = :owner OR f.player_two = :owner";
			for (Map<String, Object> row : handle.createQuery(query).bind("owner", owner.toString()).mapToMap().list()) {
				try { ret.add(new FriendImpl(UUID.fromString(String.valueOf(row.get("friend"))), ((Number) row.get("created_at")).longValue(), (String) row.get("note"))); }
				catch (IllegalArgumentException ignored) {}
			}
			return ret;
		});
	}

	@Override
	public boolean areFriends(UUID first, UUID second) {
		String[] pair = friendshipPair(first, second);
		return connectionFactory.getJdbi().withHandle(handle -> handle.createQuery("SELECT COUNT(*) FROM " + socialTable("friends") + " WHERE player_one = :first AND player_two = :second")
				.bind("first", pair[0]).bind("second", pair[1]).mapTo(Integer.class).one() > 0);
	}

	@Override
	public void addFriendship(UUID first, UUID second, long createdAt) {
		String[] pair = friendshipPair(first, second);
		connectionFactory.getJdbi().useTransaction(handle -> {
			handle.createUpdate("DELETE FROM " + socialTable("friends") + " WHERE player_one = :first AND player_two = :second")
					.bind("first", pair[0]).bind("second", pair[1]).execute();
			handle.createUpdate("INSERT INTO " + socialTable("friends") + " (player_one, player_two, created_at) VALUES (:first, :second, :created)")
					.bind("first", pair[0]).bind("second", pair[1]).bind("created", createdAt).execute();
		});
	}

	@Override
	public void removeFriendship(UUID first, UUID second) {
		String[] pair = friendshipPair(first, second);
		connectionFactory.getJdbi().useTransaction(handle -> {
			handle.createUpdate("DELETE FROM " + socialTable("friends") + " WHERE player_one = :first AND player_two = :second")
					.bind("first", pair[0]).bind("second", pair[1]).execute();
			handle.createUpdate("DELETE FROM " + socialTable("friend_notes") + " WHERE (owner = :first AND friend = :second) OR (owner = :second AND friend = :first)")
					.bind("first", first.toString()).bind("second", second.toString()).execute();
			removeFriendFromGroups(handle, first, second);
			removeFriendFromGroups(handle, second, first);
		});
	}

	@Override
	public FriendRequestImpl getFriendRequest(UUID sender, UUID receiver) {
		return connectionFactory.getJdbi().withHandle(handle -> {
			List<Map<String, Object>> rows = handle.createQuery("SELECT expires_at FROM " + socialTable("friend_requests") + " WHERE sender = :sender AND receiver = :receiver")
					.bind("sender", sender.toString()).bind("receiver", receiver.toString()).mapToMap().list();
			if (rows.isEmpty()) return null;
			return new FriendRequestImpl(sender, receiver, ((Number) rows.get(0).get("expires_at")).longValue());
		});
	}

	@Override
	public List<FriendRequestImpl> getIncomingFriendRequests(UUID receiver) {
		return connectionFactory.getJdbi().withHandle(handle -> {
			List<FriendRequestImpl> ret = new ArrayList<>();
			for (Map<String, Object> row : handle.createQuery("SELECT sender, expires_at FROM " + socialTable("friend_requests") + " WHERE receiver = :receiver")
					.bind("receiver", receiver.toString()).mapToMap().list()) {
				try { ret.add(new FriendRequestImpl(UUID.fromString(String.valueOf(row.get("sender"))), receiver, ((Number) row.get("expires_at")).longValue())); }
				catch (IllegalArgumentException ignored) {}
			}
			return ret;
		});
	}

	@Override
	public void saveFriendRequest(FriendRequestImpl request) {
		connectionFactory.getJdbi().useTransaction(handle -> {
			handle.createUpdate("DELETE FROM " + socialTable("friend_requests") + " WHERE sender = :sender AND receiver = :receiver")
					.bind("sender", request.getSenderUUID().toString()).bind("receiver", request.getReceiverUUID().toString()).execute();
			handle.createUpdate("INSERT INTO " + socialTable("friend_requests") + " (sender, receiver, expires_at) VALUES (:sender, :receiver, :expires)")
					.bind("sender", request.getSenderUUID().toString()).bind("receiver", request.getReceiverUUID().toString()).bind("expires", request.getExpiresAt()).execute();
		});
	}

	@Override
	public void removeFriendRequest(UUID sender, UUID receiver) {
		connectionFactory.getJdbi().useHandle(handle -> handle.createUpdate("DELETE FROM " + socialTable("friend_requests") + " WHERE sender = :sender AND receiver = :receiver")
				.bind("sender", sender.toString()).bind("receiver", receiver.toString()).execute());
	}

	@Override
	public void removeFriendRequestsInvolving(UUID player) {
		connectionFactory.getJdbi().useHandle(handle -> handle.createUpdate("DELETE FROM " + socialTable("friend_requests") + " WHERE sender = :player OR receiver = :player")
				.bind("player", player.toString()).execute());
	}

	@Override
	public boolean isFriendBlocked(UUID owner, UUID target) {
		return connectionFactory.getJdbi().withHandle(handle -> handle.createQuery("SELECT COUNT(*) FROM " + socialTable("friend_blocks") + " WHERE owner = :owner AND blocked = :target")
				.bind("owner", owner.toString()).bind("target", target.toString()).mapTo(Integer.class).one() > 0);
	}

	@Override
	public void setFriendBlocked(UUID owner, UUID target, boolean blocked) {
		connectionFactory.getJdbi().useTransaction(handle -> {
			handle.createUpdate("DELETE FROM " + socialTable("friend_blocks") + " WHERE owner = :owner AND blocked = :target")
					.bind("owner", owner.toString()).bind("target", target.toString()).execute();
			if (blocked) handle.createUpdate("INSERT INTO " + socialTable("friend_blocks") + " (owner, blocked) VALUES (:owner, :target)")
					.bind("owner", owner.toString()).bind("target", target.toString()).execute();
		});
	}

	@Override
	public boolean isFriendDoNotDisturb(UUID owner) {
		return connectionFactory.getJdbi().withHandle(handle -> {
			List<Map<String, Object>> rows = handle.createQuery("SELECT dnd FROM " + socialTable("friend_settings") + " WHERE owner = :owner")
					.bind("owner", owner.toString()).mapToMap().list();
			return !rows.isEmpty() && ((Number) rows.get(0).get("dnd")).intValue() != 0;
		});
	}

	@Override
	public void setFriendDoNotDisturb(UUID owner, boolean enabled) {
		connectionFactory.getJdbi().useTransaction(handle -> {
			handle.createUpdate("DELETE FROM " + socialTable("friend_settings") + " WHERE owner = :owner").bind("owner", owner.toString()).execute();
			if (enabled) handle.createUpdate("INSERT INTO " + socialTable("friend_settings") + " (owner, dnd) VALUES (:owner, 1)").bind("owner", owner.toString()).execute();
		});
	}

	@Override
	public String getFriendNote(UUID owner, UUID friend) {
		return connectionFactory.getJdbi().withHandle(handle -> {
			List<Map<String, Object>> rows = handle.createQuery("SELECT note FROM " + socialTable("friend_notes") + " WHERE owner = :owner AND friend = :friend")
					.bind("owner", owner.toString()).bind("friend", friend.toString()).mapToMap().list();
			return rows.isEmpty() ? null : (String) rows.get(0).get("note");
		});
	}

	@Override
	public void setFriendNote(UUID owner, UUID friend, String note) {
		connectionFactory.getJdbi().useTransaction(handle -> {
			handle.createUpdate("DELETE FROM " + socialTable("friend_notes") + " WHERE owner = :owner AND friend = :friend")
					.bind("owner", owner.toString()).bind("friend", friend.toString()).execute();
			if (note != null && !note.isEmpty()) handle.createUpdate("INSERT INTO " + socialTable("friend_notes") + " (owner, friend, note) VALUES (:owner, :friend, :note)")
					.bind("owner", owner.toString()).bind("friend", friend.toString()).bind("note", note).execute();
		});
	}

	@Override
	public List<FriendGroupImpl> getFriendGroups(UUID owner) {
		return connectionFactory.getJdbi().withHandle(handle -> {
			List<FriendGroupImpl> ret = new ArrayList<>();
			for (Map<String, Object> row : handle.createQuery("SELECT id, name FROM " + socialTable("friend_groups") + " WHERE owner = :owner ORDER BY name")
					.bind("owner", owner.toString()).mapToMap().list()) {
				try {
					UUID id = UUID.fromString(String.valueOf(row.get("id")));
					Set<UUID> members = new LinkedHashSet<>();
					for (Map<String, Object> member : handle.createQuery("SELECT friend FROM " + socialTable("friend_group_members") + " WHERE group_id = :group")
							.bind("group", id.toString()).mapToMap().list()) {
						try { members.add(UUID.fromString(String.valueOf(member.get("friend")))); } catch (IllegalArgumentException ignored) {}
					}
					ret.add(new FriendGroupImpl(id, owner, String.valueOf(row.get("name")), members));
				} catch (IllegalArgumentException ignored) {}
			}
			return ret;
		});
	}

	@Override
	public FriendGroupImpl getFriendGroup(UUID owner, UUID groupId) {
		for (FriendGroupImpl group : getFriendGroups(owner)) if (group.getId().equals(groupId)) return group;
		return null;
	}

	@Override
	public void saveFriendGroup(FriendGroupImpl group) {
		connectionFactory.getJdbi().useTransaction(handle -> {
			handle.createUpdate("DELETE FROM " + socialTable("friend_groups") + " WHERE id = :id AND owner = :owner")
					.bind("id", group.getId().toString()).bind("owner", group.getOwnerUUID().toString()).execute();
			handle.createUpdate("INSERT INTO " + socialTable("friend_groups") + " (id, owner, name) VALUES (:id, :owner, :name)")
					.bind("id", group.getId().toString()).bind("owner", group.getOwnerUUID().toString()).bind("name", group.getName()).execute();
			handle.createUpdate("DELETE FROM " + socialTable("friend_group_members") + " WHERE group_id = :id").bind("id", group.getId().toString()).execute();
			for (UUID friend : group.getMembers()) handle.createUpdate("INSERT INTO " + socialTable("friend_group_members") + " (group_id, friend) VALUES (:id, :friend)")
					.bind("id", group.getId().toString()).bind("friend", friend.toString()).execute();
		});
	}

	@Override
	public void removeFriendGroup(UUID owner, UUID groupId) {
		connectionFactory.getJdbi().useTransaction(handle -> {
			handle.createUpdate("DELETE FROM " + socialTable("friend_group_members") + " WHERE group_id = :id").bind("id", groupId.toString()).execute();
			handle.createUpdate("DELETE FROM " + socialTable("friend_groups") + " WHERE id = :id AND owner = :owner")
					.bind("id", groupId.toString()).bind("owner", owner.toString()).execute();
		});
	}

	@Override
	public void moveFriendToGroup(UUID owner, UUID friend, UUID groupId) {
		connectionFactory.getJdbi().useTransaction(handle -> {
			removeFriendFromGroups(handle, owner, friend);
			handle.createUpdate("INSERT INTO " + socialTable("friend_group_members") + " (group_id, friend) VALUES (:id, :friend)")
					.bind("id", groupId.toString()).bind("friend", friend.toString()).execute();
		});
	}

	private void removeFriendFromGroups(Handle handle, UUID owner, UUID friend) {
		for (Map<String, Object> row : handle.createQuery("SELECT id FROM " + socialTable("friend_groups") + " WHERE owner = :owner")
				.bind("owner", owner.toString()).mapToMap().list()) {
			handle.createUpdate("DELETE FROM " + socialTable("friend_group_members") + " WHERE group_id = :id AND friend = :friend")
					.bind("id", String.valueOf(row.get("id"))).bind("friend", friend.toString()).execute();
		}
	}

	private String socialTable(String name) {
		return ConfigMain.STORAGE_SETTINGS_GENERAL_SQL_PREFIX + name;
	}

	private String[] friendshipPair(UUID first, UUID second) {
		String a = first.toString();
		String b = second.toString();
		return a.compareTo(b) < 0 ? new String[] { a, b } : new String[] { b, a };
	}
	
	@Override
	protected int getBackwardMigration() {
		switch (storageType) {
			case H2:
			case MARIADB:
			case POSTGRESQL:
				return -1;
			case MYSQL:
			case SQLITE:
			default:
				return 0;
		}
	}
	
	@Override
	public void performMigration(Handle transaction, LinkedList<String> queries, int version) {
		if ((storageType == StorageType.SQLITE || storageType == StorageType.MYSQL) && version == 0)
			performMySQLiteBackwardMigration(transaction, queries);
		else
			super.performMigration(transaction, queries, version);
	}
	
	// Both MySQL and SQLite
	private void performMySQLiteBackwardMigration(Handle transaction, LinkedList<String> queries) {
		// Check for migrations
		boolean existsPartiesList;
		if (storageType == StorageType.SQLITE) {
			existsPartiesList = transaction.createQuery(queries.get(0))
					.bind("table", ConfigMain.STORAGE_SETTINGS_GENERAL_SQL_PREFIX + "parties")
					.mapToMap().list().size() > 0;
		} else {
			// MySQL
			existsPartiesList = transaction.createQuery(queries.get(0))
					.bind("table", ConfigMain.STORAGE_SETTINGS_GENERAL_SQL_PREFIX + "parties")
					.bind("database", ConfigMain.STORAGE_SETTINGS_REMOTE_SQL_DATABASE)
					.mapToMap().list().size() > 0;
		}
		if (existsPartiesList) {
			plugin.getLoggerManager().log(
					storageType == StorageType.SQLITE ? PartiesConstants.DEBUG_MIGRATE_SQLITE : PartiesConstants.DEBUG_MIGRATE_MYSQL,
					true);
			
			// Make the new table with a different name
			transaction.execute(queries.get(1));
			
			HashMap<String, String> idParties = new HashMap<>();
			
			transaction.createQuery(queries.get(2)).mapToMap().forEach(party -> {
				String newUuid = UUID.randomUUID().toString();
				idParties.put(party.get("name").toString(), newUuid);
				transaction.execute(queries.get(3),
						newUuid, // UUID
						party.get("name"),
						"", // Tag
						party.get("leader"),
						party.get("description"),
						party.get("motd"),
						party.get("color"),
						party.get("kills"),
						party.get("password"),
						!party.get("home").toString().isEmpty() ? "default," + party.get("home") + "," : "",
						party.get("protection"),
						party.get("experience"),
						party.get("follow")
				);
			});
			
			transaction.execute(queries.get(4));
			
			transaction.createQuery(queries.get(5)).mapToMap().forEach(player -> {
				String party = !player.get("party").toString().isEmpty() ? idParties.get(player.get("party").toString()) : null;
				transaction.execute(queries.get(6),
						player.get("uuid"),
						party, // Party name to UUID
						player.get("rank"),
						null, // Nickname
						false, // Chat
						player.get("spy"),
						player.get("mute")
				);
			});
			
			// Delete old tables
			transaction.execute(queries.get(7));
			transaction.execute(queries.get(8));
			transaction.execute(queries.get(9));
			
			// Rename new tables
			transaction.execute(queries.get(10));
			transaction.execute(queries.get(11));
		}
	}
}
