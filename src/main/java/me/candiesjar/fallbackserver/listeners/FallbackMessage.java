package me.candiesjar.fallbackserver.listeners;

import me.candiesjar.fallbackserver.utils.player.TemplateColors;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.serializer.bungeecord.BungeeComponentSerializer;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.BaseComponent;

import java.util.regex.Pattern;

/** Only the local template is MiniMessage. The kick reason is already formatted. */
final class FallbackMessage {
    private static final MiniMessage MINI = MiniMessage.miniMessage();
    private static final Pattern HEADER = Pattern.compile("(?iU)^\\s*(?:✦\\s*)?ANDLINE\\b");
    private static final Pattern LABEL_ONLY = Pattern.compile("(?iU)(?:причина|reason)\\h*[:：]\\h*%reason%");
    private static final Pattern LABEL = Pattern.compile(
            "(?iU)\\b(?:причина|reason)\\h*[:：]\\h*(?=(?:<[^>]+>\\h*)*%reason%)");

    private final Component reason;
    private final boolean andline;
    private final String server;

    FallbackMessage(String server, BaseComponent original, String legacy) {
        this.server = server;
        this.andline = HEADER.matcher(ChatColor.stripColor(legacy)).find();
        this.reason = convert(original, legacy);
    }

    private static Component convert(BaseComponent original, String legacy) {
        if (original != null) {
            try {
                return BungeeComponentSerializer.get().deserialize(new BaseComponent[]{original});
            } catch (RuntimeException | LinkageError unsupported) {
                // Older proxy serializers may not understand newer component types.
            }
        }
        return LegacyComponentSerializer.legacySection().deserialize(legacy);
    }

    Component render(String template) {
        template = TemplateColors.normalize(template);
        if (andline && template.contains("%reason%")) {
            // Avoid inheriting the label's styles or leaving spaces between its closing tags.
            if (LABEL_ONLY.matcher(MINI.stripTags(template).strip()).matches()) return reason;
            template = LABEL.matcher(template).replaceAll("");
        }
        return MINI.deserialize(template.replace("%server%", "<fallback_server>")
                        .replace("%reason%", "<fallback_reason>"),
                Placeholder.unparsed("fallback_server", server),
                Placeholder.component("fallback_reason", reason));
    }
}
