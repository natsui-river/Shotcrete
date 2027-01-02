package ohiro.nest.shotcrete.command;

import ohiro.nest.shotcrete.api.ShotcreteMode;
import ohiro.nest.shotcrete.core.ModeManager;
import ohiro.nest.shotcrete.lang.MessageManager;
import ohiro.nest.shotcrete.lang.PlayerLocaleManager;
import ohiro.nest.shotcrete.platform.CommandActor;
import ohiro.nest.shotcrete.platform.PlayerActor;
import ohiro.nest.shotcrete.platform.ServerView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.function.BiConsumer;

public class ShotcreteCommandHandler {

    private final ServerView server;
    private final ModeManager modes;
    private final BiConsumer<UUID, ShotcreteMode> modeSetter;
    private final MessageManager messages;
    private final PlayerLocaleManager locales;

    private final java.util.function.Supplier<String> reloader;

    public ShotcreteCommandHandler(ServerView server, ModeManager modes,
                                   BiConsumer<UUID, ShotcreteMode> modeSetter,
                                   MessageManager messages, PlayerLocaleManager locales,
                                   java.util.function.Supplier<String> reloader) {
        this.reloader = reloader;
        this.server = server;
        this.modes = modes;
        this.modeSetter = modeSetter;
        this.messages = messages;
        this.locales = locales;
    }

    public void execute(CommandActor sender, String[] args) {
        String sub = args.length == 0 ? "" : args[0].toLowerCase(Locale.ROOT);

        if (sub.equals("reload")) {
            handleReload(sender);
            return;
        }

        if (sub.equals("on") || sub.equals("off") || (sub.equals("advanced") && args.length >= 2)) {
            handleSetCommand(sender, sub, args);
            return;
        }

        if (!(sender instanceof PlayerActor)) {
            sender.sendMessage(message(sender, "error.player_only"));
            return;
        }

        PlayerActor player = (PlayerActor) sender;

        if (sub.equals("lang")) {
            handleLangCommand(player, args);
        } else if (sub.equals("advanced")) {
            boolean off = modes.get(player.uuid()) == ShotcreteMode.ADVANCED;
            changeAndNotify(player, off ? ShotcreteMode.OFF : ShotcreteMode.ADVANCED, "toggle.advanced_disabled");
        } else if (args.length == 0) {
            boolean off = modes.get(player.uuid()) != ShotcreteMode.OFF;
            changeAndNotify(player, off ? ShotcreteMode.OFF : ShotcreteMode.NORMAL, "toggle.disabled");
        } else {
            player.sendMessage(message(player, "error.unknown_sub"));
        }
    }

    private void handleReload(CommandActor sender) {
        if (!sender.hasPermission("shotcrete.admin")) {
            sender.sendMessage(message(sender, "error.no_permission"));
            return;
        }
        String failed = reloader.get();
        sender.sendMessage(failed == null ? message(sender, "reload.done")
                : message(sender, "reload.failed", "file", failed));
    }

    private void handleSetCommand(CommandActor sender, String sub, String[] args) {
        ShotcreteMode mode = sub.equals("on") ? ShotcreteMode.NORMAL
                : sub.equals("off") ? ShotcreteMode.OFF : ShotcreteMode.ADVANCED;

        if (args.length < 2) {
            if (sender instanceof PlayerActor) {
                changeAndNotify((PlayerActor) sender, mode, "toggle.disabled");
            } else {
                sender.sendMessage(message(sender, "error.specify_player"));
            }
            return;
        }

        List<? extends PlayerActor> targets = server.findPlayers(sender, args[1]);
        if (targets.isEmpty()) {
            sender.sendMessage(message(sender, "error.player_not_found", "player", args[1]));
            return;
        }
        for (PlayerActor target : targets) {
            if (!isSelf(sender, target) && !sender.hasPermission("shotcrete.others")) {
                sender.sendMessage(message(sender, "error.no_permission"));
                return;
            }
        }
        for (PlayerActor target : targets) {
            changeAndNotify(target, mode, "toggle.disabled");
            if (!isSelf(sender, target)) {
                sender.sendMessage(message(sender, "other.set",
                        "player", target.name(), "mode", mode.name().toLowerCase(Locale.ROOT)));
            }
        }
    }

    private void changeAndNotify(PlayerActor player, ShotcreteMode mode, String offKey) {
        modeSetter.accept(player.uuid(), mode);
        String key = mode == ShotcreteMode.NORMAL ? "toggle.enabled"
                : mode == ShotcreteMode.ADVANCED ? "toggle.advanced_enabled" : offKey;
        player.sendMessage(message(player, key));
    }

    private String message(CommandActor sender, String key, String... replacements) {
        return messages.get(locales.localeOf(sender), key, replacements);
    }

    private static boolean isSelf(CommandActor sender, PlayerActor target) {
        return sender instanceof PlayerActor && ((PlayerActor) sender).uuid().equals(target.uuid());
    }

    private void handleLangCommand(PlayerActor player, String[] args) {
        if (args.length < 2) {
            String current = locales.resolveLocale(player);
            String source = messages.get(current,
                    locales.hasManualLocale(player) ? "lang.manual" : "lang.auto");
            player.sendMessage(message(player, "lang.current", "locale", current, "source", source));
            player.sendMessage(message(player, "lang.usage"));
            sendLanguageList(player);
            return;
        }

        String input = args[1].toLowerCase(Locale.ROOT);

        if (input.equals("reset")) {
            locales.setLocale(player, null);
            player.sendMessage(message(player, "lang.reset"));
            return;
        }

        if (!messages.isSupported(input)) {
            player.sendMessage(message(player, "lang.invalid", "locale", input));
            sendLanguageList(player);
            return;
        }

        locales.setLocale(player, input);
        player.sendMessage(message(player, "lang.set", "locale", input));
    }

    private void sendLanguageList(PlayerActor player) {
        player.sendMessage(message(player, "lang.list",
                "list", String.join(", ", messages.getAvailableLocales())));
    }

    public List<String> complete(CommandActor sender, String[] args) {
        List<String> completions = new ArrayList<>();
        if (args.length == 1) {
            partial(args[0], Arrays.asList("advanced", "lang", "off", "on"), completions);
            if (sender.hasPermission("shotcrete.admin")) partial(args[0], Arrays.asList("reload"), completions);
        } else if (args.length == 2 && args[0].equalsIgnoreCase("lang")) {
            List<String> options = new ArrayList<>(messages.getAvailableLocales());
            options.add("reset");
            partial(args[1], options, completions);
        } else if (args.length == 2 && sender.hasPermission("shotcrete.others")
                && (args[0].equalsIgnoreCase("on") || args[0].equalsIgnoreCase("off")
                || args[0].equalsIgnoreCase("advanced"))) {
            List<String> names = new ArrayList<>();
            for (PlayerActor player : server.onlinePlayers()) {
                names.add(player.name());
            }
            partial(args[1], names, completions);
        }
        Collections.sort(completions);
        return completions;
    }

    private static void partial(String token, Iterable<String> candidates, List<String> out) {
        for (String candidate : candidates) {
            if (candidate.regionMatches(true, 0, token, 0, token.length())) out.add(candidate);
        }
    }
}
