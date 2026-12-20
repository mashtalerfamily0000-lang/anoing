package com.annoyingworld.command;

import com.annoyingworld.AnnoyingWorld;
import com.annoyingworld.event.AnnoyingEvent;
import com.annoyingworld.event.Category;
import com.annoyingworld.event.EventHistoryData;
import com.annoyingworld.event.EventManager;
import com.annoyingworld.event.EventRegistry;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** /annoying trigger|random|stop|list|enable|disable|history|stats */
@Mod.EventBusSubscriber(modid = AnnoyingWorld.MODID)
public final class AnnoyingCommand {
    private static final SuggestionProvider<CommandSourceStack> EVENT_IDS =
            (ctx, builder) -> SharedSuggestionProvider.suggest(EventRegistry.ids(), builder);

    @SubscribeEvent
    public static void onRegister(RegisterCommandsEvent e) {
        CommandDispatcher<CommandSourceStack> d = e.getDispatcher();
        d.register(Commands.literal("annoying")
                .then(Commands.literal("trigger").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("event", StringArgumentType.word()).suggests(EVENT_IDS)
                                .executes(c -> trigger(c, null))
                                .then(Commands.argument("player", EntityArgument.player())
                                        .executes(c -> trigger(c, EntityArgument.getPlayer(c, "player"))))))
                .then(Commands.literal("random").requires(s -> s.hasPermission(2)).executes(AnnoyingCommand::random))
                .then(Commands.literal("stop").requires(s -> s.hasPermission(2)).executes(c -> {
                    EventManager.stopAll();
                    c.getSource().sendSuccess(() -> Component.literal("All running events were stopped."), true);
                    return 1;
                }))
                .then(Commands.literal("list").executes(AnnoyingCommand::list))
                .then(Commands.literal("enable").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("event", StringArgumentType.word()).suggests(EVENT_IDS)
                                .executes(c -> toggle(c, false))))
                .then(Commands.literal("disable").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("event", StringArgumentType.word()).suggests(EVENT_IDS)
                                .executes(c -> toggle(c, true))))
                .then(Commands.literal("history").executes(c -> {
                    EventManager.sendHistory(c.getSource().getPlayerOrException());
                    return 1;
                }))
                .then(Commands.literal("stats").executes(AnnoyingCommand::stats)));
    }

    private static AnnoyingEvent find(CommandContext<CommandSourceStack> c) {
        String id = StringArgumentType.getString(c, "event");
        AnnoyingEvent ev = EventRegistry.get(id);
        if (ev == null) {
            c.getSource().sendFailure(Component.literal("Unknown event '" + id + "'. Use /annoying list."));
        }
        return ev;
    }

    private static int trigger(CommandContext<CommandSourceStack> c, ServerPlayer only) {
        AnnoyingEvent ev = find(c);
        if (ev == null) {
            return 0;
        }
        int n = EventManager.trigger(c.getSource().getServer(), ev, only);
        c.getSource().sendSuccess(() -> Component.literal("Triggered '" + ev.title + "' for " + n + " player(s)."), true);
        return n;
    }

    private static int random(CommandContext<CommandSourceStack> c) {
        AnnoyingEvent ev = EventManager.pick(c.getSource().getServer());
        if (ev == null) {
            c.getSource().sendFailure(Component.literal("No event is currently eligible (all disabled?)."));
            return 0;
        }
        return EventManager.trigger(c.getSource().getServer(), ev, null);
    }

    private static int toggle(CommandContext<CommandSourceStack> c, boolean disable) {
        AnnoyingEvent ev = find(c);
        if (ev == null) {
            return 0;
        }
        EventManager.setDisabled(ev.id, disable);
        c.getSource().sendSuccess(() -> Component.literal("Event '" + ev.id + "' is now " + (disable ? "disabled." : "enabled.")), true);
        return 1;
    }

    private static int list(CommandContext<CommandSourceStack> c) {
        CommandSourceStack s = c.getSource();
        s.sendSuccess(() -> Component.literal("Annoying World: " + EventRegistry.all().size() + " events").withStyle(ChatFormatting.GOLD), false);
        for (Category cat : Category.values()) {
            List<String> ids = new ArrayList<>();
            for (AnnoyingEvent ev : EventRegistry.all()) {
                if (ev.category == cat) {
                    ids.add(EventManager.isDisabled(ev.id) ? ev.id + " (off)" : ev.id);
                }
            }
            s.sendSuccess(() -> Component.literal(cat.label + " [" + ids.size() + "]: ").withStyle(ChatFormatting.YELLOW)
                    .append(Component.literal(String.join(", ", ids)).withStyle(ChatFormatting.GRAY)), false);
        }
        return EventRegistry.all().size();
    }

    private static int stats(CommandContext<CommandSourceStack> c) {
        EventHistoryData data = EventHistoryData.get(c.getSource().getServer());
        c.getSource().sendSuccess(() -> Component.literal("Events triggered in this world: " + data.total()
                + " (" + data.counts().size() + " different)").withStyle(ChatFormatting.GOLD), false);
        data.counts().entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(5)
                .forEach(en -> {
                    AnnoyingEvent ev = EventRegistry.get(en.getKey());
                    String name = ev == null ? en.getKey() : ev.title;
                    c.getSource().sendSuccess(() -> Component.literal(" " + en.getValue() + "x " + name), false);
                });
        return data.total();
    }

    private AnnoyingCommand() {
    }
}
