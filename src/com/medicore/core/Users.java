package com.medicore.core;

import com.medicore.data.Table;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;

/** Accounts saved on disk with salted PBKDF2 password hashes. */
public final class Users {
    private final Table<User> table;

    public Users(Path dir) {
        table = new Table<>(dir, "core-users", User::encode, User::decode);
        if (table.count() == 0) {
            // Demo accounts. Change these passwords before real use.
            create("admin", "admin123", "ADMIN", "Administrator", "", 0);
            create("reception", "reception123", "RECEPTIONIST", "Front Desk", "", 0);
            create("doctor", "doctor123", "DOCTOR", "Dr. Meera Sample", "Cardiology", 1);
            create("nurse", "nurse123", "NURSE", "Nurse Sample", "Cardiology", 0);
        }
    }

    public synchronized User create(String username, String password, String role, String fullName,
                                    String department, long doctorId) {
        if (byName(username).isPresent()) throw new IllegalArgumentException("Username already exists");
        String salt = newSalt();
        User user = new User(table.nextId(), username, role, salt, hash(password, salt), fullName, "", "",
                department, doctorId, true);
        table.save(user.id(), user);
        return user;
    }

    public synchronized void save(User user) { table.save(user.id(), user); }

    public User withPassword(User u, String password) {
        String salt = newSalt();
        return new User(u.id(), u.username(), u.role(), salt, hash(password, salt), u.fullName(), u.phone(),
                u.email(), u.department(), u.doctorId(), u.active());
    }

    public Optional<User> find(long id) { return table.find(id); }
    public List<User> all() { return table.all(); }

    public Optional<User> byName(String username) {
        return table.all().stream().filter(u -> u.username().equalsIgnoreCase(username)).findFirst();
    }

    public boolean passwordMatches(User user, String password) {
        return MessageDigest.isEqual(HexFormat.of().parseHex(user.hash()),
                HexFormat.of().parseHex(hash(password, user.salt())));
    }

    public Optional<User> verify(String username, String password) {
        return byName(username).filter(u -> u.active() && passwordMatches(u, password));
    }

    private static String newSalt() {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return HexFormat.of().formatHex(salt);
    }

    private static String hash(String password, String salt) {
        try {
            var spec = new PBEKeySpec(password.toCharArray(), HexFormat.of().parseHex(salt), 120_000, 256);
            return HexFormat.of().formatHex(
                    SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded());
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }
}
