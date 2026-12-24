package com.blackclient.authentication;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

/**
 * Stored Minecraft account profile used by the Black Client Launcher.
 */
public class Account {
    public String id;
    public String username;
    public String uuid;
    public AccountType type = AccountType.OFFLINE;
    public String accessToken = "";
    public String refreshToken = "";
    public String xuid = "";
    public long expiresAtEpochSec = 0L;
    public long lastUsedEpochSec = 0L;

    public Account() {
    }

    public static Account createOffline(String username) {
        Account acc = new Account();
        acc.id = UUID.randomUUID().toString();
        acc.username = username.trim();
        acc.uuid = UUID.nameUUIDFromBytes(("OfflinePlayer:" + acc.username).getBytes(StandardCharsets.UTF_8))
                .toString()
                .replace("-", "");
        acc.type = AccountType.OFFLINE;
        acc.accessToken = "0";
        acc.lastUsedEpochSec = System.currentTimeMillis() / 1000L;
        return acc;
    }

    public boolean isExpired() {
        if (type == AccountType.OFFLINE) {
            return false;
        }
        return (System.currentTimeMillis() / 1000L) >= (expiresAtEpochSec - 60);
    }

    public String formattedUuid() {
        if (uuid == null) {
            return "";
        }
        String raw = uuid.replace("-", "");
        if (raw.length() != 32) {
            return uuid;
        }
        return raw.substring(0, 8) + "-" + raw.substring(8, 12) + "-" + raw.substring(12, 16) + "-"
                + raw.substring(16, 20) + "-" + raw.substring(20);
    }

    @Override
    public String toString() {
        return username + " (" + type.displayName + ")";
    }
}
