package me.candiesjar.fallbackserver.listeners;

import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TranslatableComponent;

import java.util.regex.Pattern;

/** A backend sends the same Kick packet for a shutdown and a player kick. */
final class ServerStop {
    private static final Pattern HEADER = Pattern.compile(
            "(?iu)(?:(?:✦\\s*)?(?:\\[ANDLINE]|ANDLINE)\\s*[•:—-]?\\s*)?"
            + "(?:(?:the )?server (?:is )?(?:closed|stopped|stopping|restarting|shutting down|shutdown|restart)"
            + "|(?:restart(?:ing)?|shutdown|shutting down)(?: (?:the )?server)?"
            + "|(?:перезагрузка|перезапуск|рестарт|остановка|выключение)(?: сервера)?"
            + "|сервер (?:закрыт|остановлен|перезагружается|перезапускается|выключается|останавливается)"
            + "|crashed|lost connection)[.!…]*");

    private ServerStop() {}

    static boolean matches(BaseComponent reason, String lostConnection) {
        if (reason == null) return true;
        if (reason instanceof TranslatableComponent) {
            String key = ((TranslatableComponent) reason).getTranslate();
            return "multiplayer.disconnect.server_shutdown".equals(key)
                    || "multiplayer.disconnect.server_restart".equals(key)
                    || "multiplayer.disconnect.server_closed".equals(key);
        }
        // Never scan the punishment body, which can quote a restart message.
        String plain = ChatColor.stripColor(reason.toPlainText()).strip();
        if (lostConnection != null && !plain.isEmpty() && plain.equals(ChatColor.stripColor(lostConnection))) return true;
        return HEADER.matcher(plain.lines().findFirst().orElse("").strip()).matches();
    }
}
