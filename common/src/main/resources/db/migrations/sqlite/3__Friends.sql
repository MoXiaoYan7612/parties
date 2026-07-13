CREATE TABLE IF NOT EXISTS `<prefix>friends` (`player_one` TEXT NOT NULL, `player_two` TEXT NOT NULL, `created_at` INTEGER NOT NULL, PRIMARY KEY (`player_one`, `player_two`));
CREATE TABLE IF NOT EXISTS `<prefix>friend_requests` (`sender` TEXT NOT NULL, `receiver` TEXT NOT NULL, `expires_at` INTEGER NOT NULL, PRIMARY KEY (`sender`, `receiver`));
CREATE TABLE IF NOT EXISTS `<prefix>friend_notes` (`owner` TEXT NOT NULL, `friend` TEXT NOT NULL, `note` TEXT, PRIMARY KEY (`owner`, `friend`));
CREATE TABLE IF NOT EXISTS `<prefix>friend_groups` (`id` TEXT NOT NULL PRIMARY KEY, `owner` TEXT NOT NULL, `name` TEXT NOT NULL);
CREATE TABLE IF NOT EXISTS `<prefix>friend_group_members` (`group_id` TEXT NOT NULL, `friend` TEXT NOT NULL, PRIMARY KEY (`group_id`, `friend`));
CREATE TABLE IF NOT EXISTS `<prefix>friend_blocks` (`owner` TEXT NOT NULL, `blocked` TEXT NOT NULL, PRIMARY KEY (`owner`, `blocked`));
CREATE TABLE IF NOT EXISTS `<prefix>friend_settings` (`owner` TEXT NOT NULL PRIMARY KEY, `dnd` INTEGER NOT NULL DEFAULT 0);
