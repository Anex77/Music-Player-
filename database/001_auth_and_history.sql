DELIMITER $$

DROP PROCEDURE IF EXISTS apply_music_player_auth_migration$$

CREATE PROCEDURE apply_music_player_auth_migration()
BEGIN
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        SET FOREIGN_KEY_CHECKS = 1;
        RESIGNAL;
    END;

    IF NOT EXISTS (
        SELECT 1 FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'users' AND COLUMN_NAME = 'full_name'
    ) THEN
        ALTER TABLE users ADD COLUMN full_name VARCHAR(100) NOT NULL DEFAULT '';
    END IF;

    IF NOT EXISTS (
        SELECT 1 FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'users' AND COLUMN_NAME = 'password_hash'
    ) THEN
        ALTER TABLE users ADD COLUMN password_hash VARCHAR(100) NULL;
    END IF;

    IF NOT EXISTS (
        SELECT 1 FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'users' AND COLUMN_NAME = 'role'
    ) THEN
        ALTER TABLE users ADD COLUMN role VARCHAR(16) NOT NULL DEFAULT 'USER';
    END IF;

    IF NOT EXISTS (
        SELECT 1 FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'users'
          AND COLUMN_NAME = 'password_change_required'
    ) THEN
        ALTER TABLE users ADD COLUMN password_change_required BOOLEAN NOT NULL DEFAULT TRUE;
    END IF;

    IF NOT EXISTS (
        SELECT 1 FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'songs'
          AND COLUMN_NAME = 'song_id' AND EXTRA LIKE '%auto_increment%'
    ) THEN
        SET FOREIGN_KEY_CHECKS = 0;
        ALTER TABLE songs MODIFY song_id INT NOT NULL AUTO_INCREMENT;
        SET FOREIGN_KEY_CHECKS = 1;
    END IF;

    IF NOT EXISTS (
        SELECT 1 FROM information_schema.TABLE_CONSTRAINTS
        WHERE CONSTRAINT_SCHEMA = DATABASE() AND TABLE_NAME = 'users'
          AND CONSTRAINT_NAME = 'chk_users_role'
    ) THEN
        ALTER TABLE users ADD CONSTRAINT chk_users_role CHECK (role IN ('ADMIN', 'USER'));
    END IF;

    CREATE TABLE IF NOT EXISTS recently_played (
        history_id BIGINT NOT NULL AUTO_INCREMENT,
        user_id INT NOT NULL,
        song_id INT NOT NULL,
        played_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
        PRIMARY KEY (history_id),
        INDEX idx_recently_played_user_time (user_id, played_at),
        CONSTRAINT fk_recently_played_user FOREIGN KEY (user_id)
            REFERENCES users(user_id) ON DELETE CASCADE,
        CONSTRAINT fk_recently_played_song FOREIGN KEY (song_id)
            REFERENCES songs(song_id) ON DELETE CASCADE
    ) ENGINE=InnoDB;

    CREATE TABLE IF NOT EXISTS app_schema_migrations (
        migration_key VARCHAR(100) NOT NULL PRIMARY KEY,
        applied_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
    ) ENGINE=InnoDB;
END$$

CALL apply_music_player_auth_migration()$$
DROP PROCEDURE apply_music_player_auth_migration$$

DELIMITER ;

INSERT IGNORE INTO app_schema_migrations (migration_key) VALUES ('001_auth_history_song_ids');
