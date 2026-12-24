package com.blackclient.authentication;

/**
 * Authentication mode for a Black Client profile.
 */
public enum AccountType {
    MICROSOFT("Microsoft Account"),
    OFFLINE("Offline / Dev Profile");

    public final String displayName;

    AccountType(String displayName) {
        this.displayName = displayName;
    }
}
