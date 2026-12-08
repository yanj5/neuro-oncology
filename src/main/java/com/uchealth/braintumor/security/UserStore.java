package com.uchealth.braintumor.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.regex.Pattern;

/** Demo account store: one line per user, "username:bcryptHash:ROLE:email". Not for production. */
@Component
public class UserStore {

    public record AppUser(String username, String passwordHash, String role, String email) {}
    public record UserSummary(String username, String email, String role) {}

    private static final Pattern USERNAME = Pattern.compile("[A-Za-z0-9._-]{3,30}");
    private static final Pattern EMAIL = Pattern.compile("[^\\s:@]+@[^\\s:@]+\\.[^\\s:@]+");
    private static final Set<String> ROLES = Set.of("ADMIN", "RESEARCHER", "PHYSICIAN", "USER");

    private final Path file;
    private final PasswordEncoder encoder;
    private final Map<String, AppUser> users = new LinkedHashMap<>();

    public UserStore(@Value("${demo.users.file:./data/users.txt}") String path, PasswordEncoder encoder) {
        this.file = Path.of(path);
        this.encoder = encoder;
        load();
    }

    public synchronized Optional<AppUser> find(String username) {
        return Optional.ofNullable(users.get(username.trim().toLowerCase()));
    }

    public synchronized void register(String username, String email, String rawPassword) {
//        String name = username == null ? "" : username.trim();
//        String mail = email == null ? "" : email.trim();
//        if (!USERNAME.matcher(name).matches())
//            throw new IllegalArgumentException("Username must be 3-30 characters: letters, digits, dot, dash or underscore.");
//        if (!EMAIL.matcher(mail).matches())
//            throw new IllegalArgumentException("Enter a valid email address.");
//        if (rawPassword == null || rawPassword.length() < 8)
//            throw new IllegalArgumentException("Password must be at least 8 characters.");
//        if (users.containsKey(name.toLowerCase()))
//            throw new IllegalArgumentException("That username is already taken.");
//
//        users.put(name.toLowerCase(), new AppUser(name, encoder.encode(rawPassword), "USER", mail));
//        save();
    	
    	create(username, email, rawPassword, "USER");        // public signup is always a regular user
    }
    
    public synchronized List<UserSummary> list() {
        return users.values().stream()
                .map(u -> new UserSummary(u.username(), u.email(), u.role()))
                .sorted(Comparator.comparing(UserSummary::username, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }
    
    public synchronized void setRole(String username, String newRole, String actingUser) {
        String role = newRole == null ? "" : newRole.trim().toUpperCase();
        if (!ROLES.contains(role))
            throw new IllegalArgumentException("Unknown role.");

        AppUser u = users.get(username.trim().toLowerCase());
        if (u == null)
            throw new IllegalArgumentException("User not found.");
        if (u.username().equalsIgnoreCase(actingUser))
            throw new IllegalArgumentException("You can't change your own role.");
        if ("ADMIN".equals(u.role()) && !"ADMIN".equals(role)) {
            long admins = users.values().stream().filter(x -> "ADMIN".equals(x.role())).count();
            if (admins <= 1)
                throw new IllegalArgumentException("At least one admin is required.");
        }

        users.put(u.username().toLowerCase(), new AppUser(u.username(), u.passwordHash(), role, u.email()));
        save();
    }

    private void load() {
        try {
            if (!Files.exists(file)) return;
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                if (line.isBlank() || line.startsWith("#")) continue;
                String[] p = line.split(":", 4);
                if (p.length < 3) continue;
                users.put(p[0].toLowerCase(), new AppUser(p[0], p[1], p[2], p.length > 3 ? p[3] : ""));
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read " + file, e);
        }
    }

    private void save() {
        try {
            if (file.getParent() != null) Files.createDirectories(file.getParent());
            List<String> lines = new ArrayList<>();
            lines.add("# demo users - username:bcryptHash:ROLE:email");
            users.values().forEach(u -> lines.add(u.username() + ":" + u.passwordHash() + ":" + u.role() + ":" + u.email()));
            Files.write(file, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot write " + file, e);
        }
    }
    
    public synchronized void delete(String username, String actingUser) {
        AppUser u = users.get(username.trim().toLowerCase());
        if (u == null)
            throw new IllegalArgumentException("User not found.");
        if (u.username().equalsIgnoreCase(actingUser))
            throw new IllegalArgumentException("You can't delete your own account.");
        if ("ADMIN".equals(u.role())) {
            long admins = users.values().stream().filter(x -> "ADMIN".equals(x.role())).count();
            if (admins <= 1)
                throw new IllegalArgumentException("At least one admin is required.");
        }
        users.remove(u.username().toLowerCase());
        save();
    }
    
    public synchronized void create(String username, String email, String rawPassword, String role) {
        String r = role == null ? "" : role.trim().toUpperCase();
        if (!Set.of("ADMIN", "RESEARCHER", "PHYSICIAN", "USER").contains(r))
            throw new IllegalArgumentException("Unknown role.");

        String name = username == null ? "" : username.trim();
        String mail = email == null ? "" : email.trim();
        if (!USERNAME.matcher(name).matches())
            throw new IllegalArgumentException("Username must be 3-30 characters: letters, digits, dot, dash or underscore.");
        if (!EMAIL.matcher(mail).matches())
            throw new IllegalArgumentException("Enter a valid email address.");
        if (rawPassword == null || rawPassword.length() < 8)
            throw new IllegalArgumentException("Password must be at least 8 characters.");
        if (users.containsKey(name.toLowerCase()))
            throw new IllegalArgumentException("That username is already taken.");

        users.put(name.toLowerCase(), new AppUser(name, encoder.encode(rawPassword), r, mail));
        save();
    }
}
