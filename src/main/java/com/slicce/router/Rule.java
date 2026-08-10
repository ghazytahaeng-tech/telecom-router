package com.slicce.router;

import java.util.regex.Pattern;

public record Rule(
        int id,
        String from,
        String to,
        String destination,
        boolean enabled
) {

    public boolean matches(Message message) {
        if (!enabled || message == null) {
            return false;
        }
        return matchPattern(this.from, message.from()) && matchPattern(this.to, message.to());
    }

    private static boolean matchPattern(String pattern, String value) {
        if (pattern == null || value == null) {
            return false;
        }
        if ("*".equals(pattern)) {
            return true;
        }

        String regex = "^" + Pattern.quote(pattern).replace("*", "\\E.*\\Q") + "$";
        return Pattern.compile(regex).matcher(value).matches();
    }
}