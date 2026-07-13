CREATE TABLE IF NOT EXISTS `<prefix>friends` (
  `player_one` VARCHAR(36) NOT NULL,
  `player_two` VARCHAR(36) NOT NULL,
  `created_at` BIGINT NOT NULL,
  PRIMARY KEY (`player_one`, `player_two`)
);
CREATE TABLE IF NOT EXISTS `<prefix>friend_requests` (`sender` VARCHAR(36) NOT NULL, `receiver` VARCHAR(36) NOT NULL, `expires_at` BIGINT NOT NULL, PRIMARY KEY (`sender`, `receiver`));
CREATE TABLE IF NOT EXISTS `<prefix>friend_notes` (`owner` VARCHAR(36) NOT NULL, `friend` VARCHAR(36) NOT NULL, `note` VARCHAR(255), PRIMARY KEY (`owner`, `friend`));
CREATE TABLE IF NOT EXISTS `<prefix>friend_groups` (`id` VARCHAR(36) NOT NULL PRIMARY KEY, `owner` VARCHAR(36) NOT NULL, `name` VARCHAR(255) NOT NULL);
CREATE TABLE IF NOT EXISTS `<prefix>friend_group_members` (`group_id` VARCHAR(36) NOT NULL, `friend` VARCHAR(36) NOT NULL, PRIMARY KEY (`group_id`, `friend`));
CREATE TABLE IF NOT EXISTS `<prefix>friend_blocks` (`owner` VARCHAR(36) NOT NULL, `blocked` VARCHAR(36) NOT NULL, PRIMARY KEY (`owner`, `blocked`));
CREATE TABLE IF NOT EXISTS `<prefix>friend_settings` (`owner` VARCHAR(36) NOT NULL PRIMARY KEY, `dnd` INT NOT NULL DEFAULT 0);
