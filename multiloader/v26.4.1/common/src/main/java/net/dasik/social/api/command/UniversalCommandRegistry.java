package net.dasik.social.api.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.tree.LiteralCommandNode;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import net.dasik.social.api.annotation.DasikApiStatus;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Universal fluent Brigadier tree builder constructing standard studio command suites
 * (/<root> help, status, get, set, reset, reload).
 */
@DasikApiStatus.Public
public final class UniversalCommandRegistry {
    private static final Logger LOGGER = LoggerFactory.getLogger(UniversalCommandRegistry.class);

    private UniversalCommandRegistry() {
    }

    public static Builder builder(String modId, CommandDispatcher<CommandSourceStack> dispatcher) {
        return new Builder(modId, dispatcher);
    }

    public static Builder builder(String modId) {
        return new Builder(modId, null);
    }

    private static final class CustomSubcommandMeta {
        final LiteralArgumentBuilder<CommandSourceStack> subcmd;
        final String syntaxSuffix;
        final String descriptionFallback;

        CustomSubcommandMeta(LiteralArgumentBuilder<CommandSourceStack> subcmd, String syntaxSuffix, String descriptionFallback) {
            this.subcmd = subcmd;
            this.syntaxSuffix = syntaxSuffix != null ? syntaxSuffix.trim() : "";
            this.descriptionFallback = (descriptionFallback != null && !descriptionFallback.isBlank())
                    ? descriptionFallback
                    : "Custom subcommand";
        }
    }

    public static class Builder {
        private final String modId;
        private CommandDispatcher<CommandSourceStack> dispatcher;
        private String rootLiteral;
        private final Set<String> aliases = new LinkedHashSet<>();
        private String modName;
        private GameRuleCommandBridge bridge;
        private Function<ServerLevel, List<String>> statusSupplier;
        private Function<ServerLevel, Component> customStatusBuilder;
        private boolean suppressBridgeStatusDump;
        private Function<String, Component> helpBuilder;
        private Function<String, Component> rootHintBuilder;
        private Consumer<MinecraftServer> reloadAction;
        private final List<CustomSubcommandMeta> customSubcommands = new ArrayList<>();

        public Builder(String modId, CommandDispatcher<CommandSourceStack> dispatcher) {
            this.modId = Objects.requireNonNull(modId, "modId cannot be null");
            this.dispatcher = dispatcher;
            this.rootLiteral = modId.toLowerCase(Locale.ROOT);
            this.modName = formatDefaultModName(modId);
        }

        public Builder withDispatcher(CommandDispatcher<CommandSourceStack> dispatcher) {
            this.dispatcher = dispatcher;
            return this;
        }

        public Builder withRootLiteral(String rootLiteral) {
            this.rootLiteral = Objects.requireNonNull(rootLiteral, "rootLiteral cannot be null").toLowerCase(Locale.ROOT);
            this.aliases.remove(this.rootLiteral);
            return this;
        }

        public Builder withAlias(String alias) {
            if (alias != null) {
                String normalized = alias.trim().toLowerCase(Locale.ROOT);
                if (!normalized.isEmpty() && !normalized.equals(this.rootLiteral)) {
                    this.aliases.add(normalized);
                }
            }
            return this;
        }

        public Builder withModName(String modName) {
            this.modName = Objects.requireNonNull(modName, "modName cannot be null");
            return this;
        }

        public Builder withBridge(GameRuleCommandBridge bridge) {
            this.bridge = bridge;
            return this;
        }

        public Builder withStatusSupplier(Function<ServerLevel, List<String>> statusSupplier) {
            this.statusSupplier = statusSupplier;
            return this;
        }

        public Builder withCustomStatus(Function<ServerLevel, Component> customStatusBuilder) {
            this.customStatusBuilder = customStatusBuilder;
            return this;
        }

        public Builder withSuppressBridgeStatusDump(boolean suppress) {
            this.suppressBridgeStatusDump = suppress;
            return this;
        }

        public Builder withHelpBuilder(Function<String, Component> helpBuilder) {
            this.helpBuilder = helpBuilder;
            return this;
        }

        public Builder withRootHintBuilder(Function<String, Component> rootHintBuilder) {
            this.rootHintBuilder = rootHintBuilder;
            return this;
        }

        public Builder withReloadAction(Consumer<MinecraftServer> reloadAction) {
            this.reloadAction = reloadAction;
            return this;
        }

        public Builder withCustomSubcommand(LiteralArgumentBuilder<CommandSourceStack> subcmd) {
            return withCustomSubcommand(subcmd, "", "Custom subcommand");
        }

        public Builder withCustomSubcommand(LiteralArgumentBuilder<CommandSourceStack> subcmd, String syntaxSuffix, String descriptionFallback) {
            if (subcmd != null) {
                this.customSubcommands.add(new CustomSubcommandMeta(subcmd, syntaxSuffix, descriptionFallback));
            }
            return this;
        }

        public LiteralArgumentBuilder<CommandSourceStack> build() {
            return buildForLiteral(this.rootLiteral);
        }

        public List<LiteralArgumentBuilder<CommandSourceStack>> buildAll() {
            List<LiteralArgumentBuilder<CommandSourceStack>> trees = new ArrayList<>(1 + this.aliases.size());
            trees.add(buildForLiteral(this.rootLiteral));
            for (String alias : this.aliases) {
                if (!alias.equals(this.rootLiteral)) {
                    trees.add(buildForLiteral(alias));
                }
            }
            return trees;
        }

        private LiteralArgumentBuilder<CommandSourceStack> buildForLiteral(String activeLiteral) {
            LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal(activeLiteral)
                    .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_ALL))
                    .executes(ctx -> executeRoot(ctx, activeLiteral));

            // Help subcommand (LEVEL_ALL)
            LiteralArgumentBuilder<CommandSourceStack> helpNode = Commands.literal("help")
                    .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_ALL))
                    .executes(ctx -> executeHelp(ctx, activeLiteral));
            root.then(helpNode);

            // Status subcommand (LEVEL_ALL)
            LiteralArgumentBuilder<CommandSourceStack> statusNode = Commands.literal("status")
                    .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_ALL))
                    .executes(ctx -> executeStatus(ctx, activeLiteral));
            root.then(statusNode);

            // Get subcommand (LEVEL_ALL)
            LiteralArgumentBuilder<CommandSourceStack> getNode = Commands.literal("get")
                    .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_ALL))
                    .then(Commands.argument("key", StringArgument.string())
                            .suggests(SuggestionProviders.serverOnly((server, ctx, suggestionsBuilder) -> {
                                if (bridge != null) {
                                    return SuggestionContext.suggest(bridge.getRegisteredKeys(), suggestionsBuilder);
                                }
                                return Suggestions.empty();
                            }))
                            .executes(this::executeGet));
            root.then(getNode);

            // Set subcommand (LEVEL_GAMEMASTERS)
            LiteralArgumentBuilder<CommandSourceStack> setNode = Commands.literal("set")
                    .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
                    .then(Commands.argument("key", StringArgument.string())
                            .suggests(SuggestionProviders.serverOnly((server, ctx, suggestionsBuilder) -> {
                                if (bridge != null) {
                                    return SuggestionContext.suggest(bridge.getRegisteredKeys(), suggestionsBuilder);
                                }
                                return Suggestions.empty();
                            }))
                            .then(Commands.argument("value", StringArgument.greedyString())
                                    .suggests(SuggestionProviders.serverOnly((server, ctx, suggestionsBuilder) -> {
                                        try {
                                            String key = StringArgument.getString(ctx, "key");
                                            if (bridge != null) {
                                                GameRuleCommandBridge.RuleEntry entry = bridge.getRuleEntry(key);
                                                if (entry != null) {
                                                    if (entry.getType() == GameRuleCommandBridge.Type.BOOLEAN) {
                                                        return SuggestionContext.suggest(List.of("true", "false"), suggestionsBuilder);
                                                    } else if (entry.getDefaultValue() != null) {
                                                        return SuggestionContext.suggest(List.of(String.valueOf(entry.getDefaultValue())), suggestionsBuilder);
                                                    }
                                                }
                                            }
                                        } catch (Exception ignored) {
                                        }
                                        return Suggestions.empty();
                                    }))
                                    .executes(this::executeSet)));
            root.then(setNode);

            // Reset subcommand (LEVEL_GAMEMASTERS)
            LiteralArgumentBuilder<CommandSourceStack> resetNode = Commands.literal("reset")
                    .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
                    .executes(this::executeReset);
            root.then(resetNode);

            // Reload subcommand (LEVEL_GAMEMASTERS)
            LiteralArgumentBuilder<CommandSourceStack> reloadNode = Commands.literal("reload")
                    .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
                    .executes(this::executeReload);
            root.then(reloadNode);

            // Custom subcommands
            for (CustomSubcommandMeta meta : customSubcommands) {
                root.then(meta.subcmd);
            }

            return root;
        }

        public LiteralCommandNode<CommandSourceStack> register() {
            if (this.dispatcher == null) {
                throw new IllegalStateException("Cannot register command tree without a CommandDispatcher. Call withDispatcher(...) first.");
            }
            List<LiteralArgumentBuilder<CommandSourceStack>> trees = buildAll();
            LiteralCommandNode<CommandSourceStack> primaryNode = null;
            for (int i = 0; i < trees.size(); i++) {
                LiteralCommandNode<CommandSourceStack> registered = this.dispatcher.register(trees.get(i));
                if (i == 0) {
                    primaryNode = registered;
                }
            }
            return primaryNode;
        }

        public LiteralCommandNode<CommandSourceStack> register(CommandDispatcher<CommandSourceStack> dispatcher) {
            this.dispatcher = dispatcher;
            return register();
        }

        private int executeRoot(CommandContext<CommandSourceStack> context, String activeLiteral) {
            CommandSourceStack source = context.getSource();
            if (rootHintBuilder != null) {
                Component customHint = rootHintBuilder.apply(activeLiteral);
                if (customHint != null) {
                    source.sendSuccess(() -> customHint, false);
                    return 1;
                }
            }
            source.sendSuccess(() -> CommandFeedbackFormatter.info(modName,
                    Component.literal("Type ")
                            .append(Component.literal("§f/" + activeLiteral + " help§b")
                                    .withStyle(style -> style
                                            .withClickEvent(new ClickEvent.SuggestCommand("/" + activeLiteral + " help"))
                                            .withHoverEvent(new HoverEvent.ShowText(Component.literal("Click to suggest /" + activeLiteral + " help")))))
                            .append(" to view available commands.")), false);
            return 1;
        }

        private int executeHelp(CommandContext<CommandSourceStack> context, String activeLiteral) {
            CommandSourceStack source = context.getSource();
            if (helpBuilder != null) {
                Component customHelp = helpBuilder.apply(activeLiteral);
                if (customHelp != null) {
                    source.sendSuccess(() -> customHelp, false);
                    return 1;
                }
            }
            MutableComponent sheet = Component.literal("§6=== [" + modName + "] Commands Cheat Sheet ===§r\n");

            sheet.append(buildHelpLine("/" + activeLiteral + " help", "dasiklibrary.command.help.desc", "Show this command cheat sheet", "/" + activeLiteral + " help"))
                    .append("\n")
                    .append(buildHelpLine("/" + activeLiteral + " status", "dasiklibrary.command.status.desc", "Display current configuration state", "/" + activeLiteral + " status"))
                    .append("\n")
                    .append(buildHelpLine("/" + activeLiteral + " get <key>", "dasiklibrary.command.get.desc", "Query a configuration rule value", "/" + activeLiteral + " get "))
                    .append("\n")
                    .append(buildHelpLine("/" + activeLiteral + " set <key> <val>", "dasiklibrary.command.set.desc", "Modify a configuration rule value", "/" + activeLiteral + " set "))
                    .append("\n")
                    .append(buildHelpLine("/" + activeLiteral + " reset", "dasiklibrary.command.reset.desc", "Reset all configuration rules to defaults", "/" + activeLiteral + " reset"))
                    .append("\n")
                    .append(buildHelpLine("/" + activeLiteral + " reload", "dasiklibrary.command.reload.desc", "Reload configuration from disk", "/" + activeLiteral + " reload"));

            for (CustomSubcommandMeta meta : customSubcommands) {
                String subLiteral = meta.subcmd.getLiteral();
                String syntax = "/" + activeLiteral + " " + subLiteral + (meta.syntaxSuffix.isEmpty() ? "" : " " + meta.syntaxSuffix);
                String suggest = "/" + activeLiteral + " " + subLiteral + (meta.syntaxSuffix.isEmpty() ? "" : " ");
                sheet.append("\n")
                        .append(buildHelpLine(syntax, "dasiklibrary.command.custom.desc", meta.descriptionFallback, suggest));
            }

            sheet = CommandFeedbackFormatter.appendSupportFooters(sheet);
            final Component finalSheet = sheet;
            source.sendSuccess(() -> finalSheet, false);
            return 1;
        }

        private MutableComponent buildHelpLine(String syntax, String transKey, String fallback, String suggestCmd) {
            MutableComponent clickableSyntax = Component.literal("§b" + syntax)
                    .withStyle(style -> style
                            .withClickEvent(new ClickEvent.SuggestCommand(suggestCmd))
                            .withHoverEvent(new HoverEvent.ShowText(Component.literal("Click to suggest " + suggestCmd))));
            return Component.empty()
                    .append(clickableSyntax)
                    .append(Component.literal(" §7- "))
                    .append(Component.translatableWithFallback(transKey, fallback));
        }

        private int executeStatus(CommandContext<CommandSourceStack> context, String activeLiteral) {
            CommandSourceStack source = context.getSource();
            ServerLevel level = resolveLevel(source);
            MutableComponent msg = null;
            boolean hasContent = false;

            if (customStatusBuilder != null) {
                try {
                    Component custom = customStatusBuilder.apply(level);
                    if (custom != null) {
                        msg = Component.empty().append(custom);
                        hasContent = true;
                    }
                } catch (Exception e) {
                    LOGGER.error("Failed to query customStatusBuilder for {}", modName, e);
                }
            }

            if (msg == null) {
                msg = Component.literal("§6=== [" + modName + "] Configuration Status ===§r\n");
            }

            if (statusSupplier != null) {
                try {
                    List<String> customLines = statusSupplier.apply(level);
                    if (customLines != null && !customLines.isEmpty()) {
                        if (hasContent && !msg.getString().endsWith("\n")) {
                            msg.append("\n");
                        }
                        for (String cl : customLines) {
                            msg.append(Component.literal("§7- §e" + cl + "\n"));
                            hasContent = true;
                        }
                    }
                } catch (Exception e) {
                    LOGGER.error("Failed to query statusSupplier for {}", modName, e);
                }
            }

            if (bridge != null && !suppressBridgeStatusDump) {
                Set<String> keys = bridge.getRegisteredKeys();
                if (!keys.isEmpty() && hasContent && !msg.getString().endsWith("\n")) {
                    msg.append("\n");
                }
                for (String key : keys) {
                    Object val = bridge.getValue(level, key);
                    GameRuleCommandBridge.RuleEntry entry = bridge.getRuleEntry(key);
                    Object defVal = entry != null ? entry.getDefaultValue() : "?";
                    msg.append(Component.literal("§7- §f" + key + "§7: §b" + val + " §8(default: " + defVal + ")\n")
                            .withStyle(style -> style
                                    .withClickEvent(new ClickEvent.SuggestCommand("/" + activeLiteral + " get " + key))
                                    .withHoverEvent(new HoverEvent.ShowText(Component.literal("Click to query " + key)))));
                    hasContent = true;
                }
            }

            if (!hasContent) {
                msg.append(Component.literal("§7No active configuration rules registered."));
            }

            final Component finalMsg = msg;
            source.sendSuccess(() -> finalMsg, false);
            return 1;
        }

        private int executeGet(CommandContext<CommandSourceStack> context) {
            CommandSourceStack source = context.getSource();
            String key = StringArgument.getString(context, "key");
            if (bridge == null) {
                source.sendFailure(CommandFeedbackFormatter.error(modName, "No configuration bridge registered."));
                return 0;
            }
            GameRuleCommandBridge.RuleEntry entry = bridge.getRuleEntry(key);
            if (entry == null) {
                source.sendFailure(CommandFeedbackFormatter.error(modName, "Unknown configuration key '" + key + "'."));
                return 0;
            }
            Object val = bridge.getValue(resolveLevel(source), key);
            source.sendSuccess(() -> CommandFeedbackFormatter.info(modName, "§f" + key + " §7= §b" + val), false);
            return 1;
        }

        private int executeSet(CommandContext<CommandSourceStack> context) {
            CommandSourceStack source = context.getSource();
            String key = StringArgument.getString(context, "key");
            String val = StringArgument.getString(context, "value");
            if (bridge == null) {
                source.sendFailure(CommandFeedbackFormatter.error(modName, "No configuration bridge registered."));
                return 0;
            }
            GameRuleCommandBridge.SetResult result = bridge.setValue(resolveLevel(source), key, val);
            switch (result.getStatus()) {
                case SUCCESS -> {
                    source.sendSuccess(() -> CommandFeedbackFormatter.success(modName,
                            "Set §f" + key + "§a to §b" + result.getValue()), true);
                    return 1;
                }
                case SATURATED_WARNING -> {
                    source.sendSuccess(() -> CommandFeedbackFormatter.warning(modName, result.getMessage()), true);
                    return 1;
                }
                case ERROR_NOT_FOUND, ERROR_PARSE -> {
                    source.sendFailure(CommandFeedbackFormatter.error(modName, result.getMessage()));
                    return 0;
                }
            }
            return 0;
        }

        private int executeReset(CommandContext<CommandSourceStack> context) {
            CommandSourceStack source = context.getSource();
            if (bridge == null) {
                source.sendFailure(CommandFeedbackFormatter.error(modName, "No configuration bridge registered."));
                return 0;
            }
            bridge.resetToDefaults(resolveLevel(source));
            source.sendSuccess(() -> CommandFeedbackFormatter.success(modName, "Reset all configuration settings to default values."), true);
            return 1;
        }

        private static ServerLevel resolveLevel(CommandSourceStack source) {
            if (source == null) {
                return null;
            }
            ServerLevel level = source.getLevel();
            if (level != null) {
                return level;
            }
            MinecraftServer server = source.getServer();
            if (server != null) {
                try {
                    return server.overworld();
                } catch (Exception ignored) {
                }
            }
            return null;
        }

        private int executeReload(CommandContext<CommandSourceStack> context) {
            CommandSourceStack source = context.getSource();
            if (reloadAction != null) {
                try {
                    reloadAction.accept(source.getServer());
                    source.sendSuccess(() -> CommandFeedbackFormatter.success(modName, "Configuration reloaded successfully."), true);
                    return 1;
                } catch (Exception e) {
                    LOGGER.error("Failed to execute reloadAction for {}", modName, e);
                    source.sendFailure(CommandFeedbackFormatter.error(modName, "Failed to reload configuration: " + e.getMessage()));
                    return 0;
                }
            } else {
                source.sendSuccess(() -> CommandFeedbackFormatter.info(modName, "No reload action registered."), false);
                return 1;
            }
        }

        private static String formatDefaultModName(String modId) {
            if (modId == null || modId.isEmpty()) {
                return "Mod";
            }
            String cleaned = modId.replace('-', ' ').replace('_', ' ');
            String[] parts = cleaned.split("\\s+");
            StringBuilder sb = new StringBuilder();
            for (String part : parts) {
                if (!part.isEmpty()) {
                    sb.append(Character.toUpperCase(part.charAt(0)));
                    if (part.length() > 1) {
                        sb.append(part.substring(1));
                    }
                    sb.append(" ");
                }
            }
            return sb.toString().trim();
        }
    }
}
