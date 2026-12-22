package com.ottech.call.shared.helper;

import com.ottech.call.shared.exception.BadRequestException;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * One definition of a valid username, used by chat (REST) and voice (WebSocket).
 */
public final class UsernameRules {

    public static final String REGEX = "^[A-Za-z0-9_.-]{2,30}$";
    public static final String MESSAGE = "must be 2-30 characters: letters, digits, dot, dash or underscore";

    private static final Pattern PATTERN = Pattern.compile(REGEX);

    private UsernameRules() {
    }

    public static boolean isValid(String raw) {
        return raw != null && PATTERN.matcher(raw.trim()).matches();
    }

    public static String normalize(String raw) {
        return raw == null ? "" : raw.trim().toLowerCase(Locale.ROOT);
    }

    /** Returns the normalized username or throws 400. */
    public static String require(String raw) {
        if (!isValid(raw)) {
            throw new BadRequestException("Invalid username: " + MESSAGE);
        }
        return normalize(raw);
    }
}
