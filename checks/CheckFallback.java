package me.candiesjar.fallbackserver.listeners;

import me.candiesjar.fallbackserver.utils.player.ChatUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.bungeecord.BungeeComponentSerializer;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.chat.TranslatableComponent;
import net.md_5.bungee.api.chat.BaseComponent;

public class CheckFallback {
    static void check(boolean ok, String data) {
        if (!ok) throw new AssertionError(data);
    }
    static String test(BaseComponent kick, String template, String expected) {
        String legacy = kick == null ? "Lost Connection" : BaseComponent.toLegacyText(kick).trim();
        Component rendered = new FallbackMessage("lobby", kick, legacy).render(template);
        String plain = PlainTextComponentSerializer.plainText().serialize(rendered);
        check(plain.equals(expected), "Wrong message: " + plain);
        String json = GsonComponentSerializer.gson().serialize(rendered);
        BaseComponent[] wire = BungeeComponentSerializer.get().serialize(rendered);
        check(BaseComponent.toPlainText(wire).equals(expected), "Wire: " + BaseComponent.toPlainText(wire));
        System.out.println(json);
        return json;
    }
    public static void main(String[] args) {
        String title = "✦ ANDLINE • БЛОКИРОВКА";
        String body = "\nПричина: Античит\nДо: 22.12.2026 18:56 UTC";
        TextComponent ban = new TextComponent(title);
        ban.setColor(ChatColor.of("#da45ab"));
        ban.setBold(true);
        TextComponent detail = new TextComponent(body);
        detail.setColor(ChatColor.GOLD);
        detail.setBold(false);
        ban.addExtra(detail);
        check(!ServerStop.matches(ban, "Lost connection"), "ban");
        for (String kick : new String[]{"✦ ANDLINE • КИК\nРестарт", "Вы заблокированы\nServer closed",
                "Kicked by admin", "Кик за спам", "Server restart spam", ""}) {
            check(!ServerStop.matches(new TextComponent(kick), "Lost connection"), kick);
        }
        for (String stop : new String[]{"Server closed", "Server is restarting!", "§eПерезагрузка сервера\nПодождите",
                "✦ ANDLINE • ПЕРЕЗАГРУЗКА", "Сервер перезапускается...", "Crashed", "Связь потеряна"}) {
            check(ServerStop.matches(new TextComponent(stop), "Связь потеряна"), stop);
        }
        check(ServerStop.matches(new TranslatableComponent("multiplayer.disconnect.server_shutdown"), ""), "shutdown");
        check(!ServerStop.matches(new TranslatableComponent("multiplayer.disconnect.kicked"), ""), "kick");
        String json = test(ban, "<white>Причина: %reason%", title + body);
        check(json.toLowerCase().contains("#da45ab") && json.contains("gold") && json.contains("bold"), json);
        test(ban, "<gray>Reason: <aqua>%reason%</aqua>", title + body);
        test(ban, "Вы были перемещены в <green>%server%</green>", "Вы были перемещены в lobby");
        test(ban, "<gray>Причина:</gray> <white>%reason%</white>", title + body);
        test(null, "Причина: %reason%", "Причина: Lost Connection");
        test(new TextComponent("Сбой ANDLINE"), "Причина: %reason%", "Причина: Сбой ANDLINE");
        test(new TextComponent("<red>%server%</red>"), "Причина: %reason%", "Причина: <red>%server%</red>");
        String moved = test(ban, "&fВы были перемещены в &alobby", "Вы были перемещены в lobby");
        check(moved.contains("green") && moved.contains("white"), moved);
        test(ban, "&fПричина: %reason%", title + body);
        test(ban, "&fПричина: &c%reason%", title + body);
        test(new TextComponent("Рестарт"), "&fПричина: &c%reason%", "Причина: Рестарт");
        test(new TextComponent("&c<red>"), "&fПричина: %reason%", "Причина: &c<red>");
        ChatUtil chat = new ChatUtil(null);
        Component heading = chat.asComponent("&#33E900&lПЕРЕЗАГРУЗКА");
        String headingJson = GsonComponentSerializer.gson().serialize(heading);
        check(PlainTextComponentSerializer.plainText().serialize(heading).equals("ПЕРЕЗАГРУЗКА")
                && headingJson.toLowerCase().contains("#33e900") && headingJson.contains("bold"), headingJson);
        Component sub = chat.asComponent("&fВы были перемещены в лобби.");
        check(PlainTextComponentSerializer.plainText().serialize(sub).equals("Вы были перемещены в лобби.")
                && GsonComponentSerializer.gson().serialize(sub).contains("white"), sub.toString());
        String mixed = test(ban, "§x§1§2§3§4§5§6Тест &r<green>%server%</green>", "Тест lobby");
        check(mixed.contains("#123456") && mixed.contains("green"), mixed);
        test(ban, "", "");
        TextComponent gradient = new TextComponent("✦ ANDLINE ");
        for (String hex : new String[]{"#fe1020", "#861080", "#2010fe"}) {
            TextComponent letter = new TextComponent("X");
            letter.setColor(ChatColor.of(hex));
            gradient.addExtra(letter);
        }
        String colors = test(gradient, "Причина: %reason%", "✦ ANDLINE XXX").toLowerCase();
        check(colors.contains("#fe1020") && colors.contains("#861080") && colors.contains("#2010fe"), colors);
        test(ban, "%server% — Причина: %reason%", "lobby — " + title + body);
    }
}
