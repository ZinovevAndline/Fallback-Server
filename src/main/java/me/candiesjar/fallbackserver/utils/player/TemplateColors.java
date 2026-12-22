package me.candiesjar.fallbackserver.utils.player;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Translate legacy formatting in local templates before inserting player-facing components. */
public final class TemplateColors {
    private static final String CODES = "0123456789abcdefklmnor";
    private static final String[] TAGS = {
            "black", "dark_blue", "dark_green", "dark_aqua", "dark_red", "dark_purple",
            "gold", "gray", "dark_gray", "blue", "green", "aqua", "red", "light_purple",
            "yellow", "white", "obfuscated", "bold", "strikethrough", "underlined", "italic", "reset"
    };
    // Leave MiniMessage tags, including URLs and arguments, intact.
    private static final Pattern CODE = Pattern.compile(
            "(?i)<[^<>]+>|[&§](?:#[0-9a-f]{6}|x(?:[&§][0-9a-f]){6}|[0-9a-fk-or])");

    private TemplateColors() {}

    public static String normalize(String template) {
        if (template.indexOf('&') < 0 && template.indexOf('§') < 0) return template;
        return CODE.matcher(template).replaceAll(match -> {
            String token = match.group();
            if (token.startsWith("<")) return Matcher.quoteReplacement(token);
            char code = Character.toLowerCase(token.charAt(1));
            if (code == '#') return "<reset><" + token.substring(1) + ">";
            if (code == 'x') return "<reset><#" + token.substring(2).replace("&", "").replace("§", "") + ">";
            int index = CODES.indexOf(code);
            return (index < 16 ? "<reset>" : "") + "<" + TAGS[index] + ">";
        });
    }
}
