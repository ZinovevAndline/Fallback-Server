package me.candiesjar.fallbackserver.listeners;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.bungeecord.BungeeComponentSerializer;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.TextComponent;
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
        String json = test(ban, "<white>Причина: %reason%", title + body);
        check(json.toLowerCase().contains("#da45ab") && json.contains("gold") && json.contains("bold"), json);
        test(ban, "<gray>Reason: <aqua>%reason%</aqua>", title + body);
        test(ban, "Вы были перемещены в <green>%server%</green>", "Вы были перемещены в lobby");
        test(ban, "<gray>Причина:</gray> <white>%reason%</white>", title + body);
        test(null, "Причина: %reason%", "Причина: Lost Connection");
        test(new TextComponent("Сбой ANDLINE"), "Причина: %reason%", "Причина: Сбой ANDLINE");
        test(new TextComponent("<red>%server%</red>"), "Причина: %reason%", "Причина: <red>%server%</red>");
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
