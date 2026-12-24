package com.blackclient.authentication;

import com.blackclient.utilities.FileUtil;
import com.blackclient.utilities.JsonUtil;
import com.blackclient.utilities.LoggerUtil;
import com.blackclient.utilities.PlatformUtil;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Persists Black Client account metadata inside {@code ~/.blackclient/accounts.json}.
 */
public class AccountStore {
    private static final String LOG_TAG = "Accounts";

    public static class StoreData {
        public String activeAccountId;
        public String microsoftClientId = "";
        public List<Account> accounts = new ArrayList<>();
    }

    private final Path filePath;
    private StoreData data = new StoreData();

    public AccountStore() {
        this(PlatformUtil.blackClientDir().resolve("accounts.json"));
    }

    public AccountStore(Path filePath) {
        this.filePath = filePath;
    }

    public void load() {
        try {
            if (!Files.exists(filePath)) {
                data = new StoreData();
                save();
                return;
            }
            StoreData loaded = JsonUtil.fromJson(FileUtil.readString(filePath), StoreData.class);
            if (loaded != null) {
                if (loaded.accounts == null) {
                    loaded.accounts = new ArrayList<>();
                }
                data = loaded;
            }
        } catch (Exception ex) {
            LoggerUtil.error(LOG_TAG, "Failed to load accounts store", ex);
            data = new StoreData();
        }
    }

    public void save() {
        try {
            FileUtil.writeStringAtomic(filePath, JsonUtil.toJson(data));
        } catch (IOException ex) {
            LoggerUtil.error(LOG_TAG, "Failed to save accounts store", ex);
        }
    }

    public List<Account> all() {
        return List.copyOf(data.accounts);
    }

    public String microsoftClientId() {
        String env = System.getenv("BLACKCLIENT_MSA_CLIENT_ID");
        if (env != null && !env.isBlank()) {
            return env.trim();
        }
        return data.microsoftClientId != null ? data.microsoftClientId.trim() : "";
    }

    public void setMicrosoftClientId(String clientId) {
        data.microsoftClientId = clientId != null ? clientId.trim() : "";
        save();
    }

    public Optional<Account> activeAccount() {
        if (data.activeAccountId == null) {
            return data.accounts.stream().findFirst();
        }
        return data.accounts.stream()
                .filter(a -> data.activeAccountId.equals(a.id))
                .findFirst()
                .or(() -> data.accounts.stream().findFirst());
    }

    public void setActive(Account account) {
        if (account != null) {
            data.activeAccountId = account.id;
            account.lastUsedEpochSec = System.currentTimeMillis() / 1000L;
            save();
        }
    }

    public void addOrUpdate(Account account) {
        data.accounts.removeIf(a -> a.id != null && a.id.equals(account.id));
        data.accounts.add(account);
        if (data.activeAccountId == null) {
            data.activeAccountId = account.id;
        }
        save();
    }

    public void remove(String accountId) {
        data.accounts.removeIf(a -> accountId != null && accountId.equals(a.id));
        if (accountId != null && accountId.equals(data.activeAccountId)) {
            data.activeAccountId = data.accounts.isEmpty() ? null : data.accounts.get(0).id;
        }
        save();
    }
}
