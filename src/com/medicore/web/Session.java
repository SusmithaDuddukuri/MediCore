package com.medicore.web;

import com.medicore.core.User;

/** A signed-in user. The CSRF token must come back with every form post. */
public final class Session {
    private final String id;
    private final String csrf;
    private volatile User user;
    private volatile String passwordHash;
    private volatile String flash;
    private volatile long lastSeen = System.currentTimeMillis();

    public Session(String id, User user, String csrf) {
        this.id = id;
        this.user = user;
        this.passwordHash = user.hash();
        this.csrf = csrf;
    }

    private volatile String look = "";
    private volatile int unread;
    private volatile int userCount;

    public void chrome(String look, int unread, int userCount) {
        this.look = look;
        this.unread = unread;
        this.userCount = userCount;
    }

    public String look() { return look; }
    public int unread() { return unread; }
    public int userCount() { return userCount; }
    public String id() { return id; }
    public User user() { return user; }
    public String username() { return user.username(); }
    public String role() { return user.role(); }
    public String csrf() { return csrf; }
    public boolean isAdmin() { return "ADMIN".equals(user.role()); }
    public long lastSeen() { return lastSeen; }
    public void touch() { lastSeen = System.currentTimeMillis(); }
    public void flash(String message) { flash = message; }

    /** Takes the latest account details, so a role change applies at once. */
    public void refresh(User latest) { user = latest; }

    public void passwordChanged(User latest) {
        user = latest;
        passwordHash = latest.hash();
    }

    /** False once the account is disabled or its password was changed elsewhere. */
    public boolean stillValid(User latest) { return latest.active() && latest.hash().equals(passwordHash); }

    public String takeFlash() {
        String message = flash;
        flash = null;
        return message;
    }
}
