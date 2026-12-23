package net.dasik.social.api.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.ParseBox;
import net.minecraft.commands.SuggestionBox;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.Bootstrap;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class UniversalCommandRegistryTest {

    @BeforeAll
    public static void setUpAll() {
        try {
            SharedConstants.tryDetectVersion();
            Bootstrap.bootStrap();
        } catch (Throwable ignored) {
        }
    }

    @Test
    @DisplayName("Pillar 3 Brigadier AST: Validate standard command suite tree structure and subcommands")
    void testStandardSuiteTreeStructure() {
        CommandDispatcher<CommandSourceStack> dispatcher = new CommandDispatcher<>();
        GameRuleCommandBridge bridge = new GameRuleCommandBridge();
        bridge.registerInteger("speed", null, 10, 1, 100);
        bridge.registerBoolean("debug", null, false);

        UniversalCommandRegistry.builder("testmod", dispatcher)
                .withModName("Test Mod")
                .withBridge(bridge)
                .withCustomSubcommand(Commands.literal("custom"))
                .register();

        CommandNode<CommandSourceStack> root = dispatcher.getRoot().getChild("testmod");
        assertNotNull(root, "Root command 'testmod' must be registered");
        assertInstanceOf(LiteralCommandNode.class, root);

        // Verify standard subcommands exist in the AST
        assertNotNull(root.getChild("help"), "help subcommand must exist");
        assertNotNull(root.getChild("status"), "status subcommand must exist");
        assertNotNull(root.getChild("get"), "get subcommand must exist");
        assertNotNull(root.getChild("set"), "set subcommand must exist");
        assertNotNull(root.getChild("reset"), "reset subcommand must exist");
        assertNotNull(root.getChild("reload"), "reload subcommand must exist");
        assertNotNull(root.getChild("custom"), "custom subcommand must exist");

        // Verify 'get' requires a key argument
        CommandNode<CommandSourceStack> getNode = root.getChild("get");
        assertNotNull(getNode.getChild("key"), "get subcommand must require 'key' argument");

        // Verify 'set' requires key and value arguments
        CommandNode<CommandSourceStack> setNode = root.getChild("set");
        CommandNode<CommandSourceStack> setKey = setNode.getChild("key");
        assertNotNull(setKey, "set subcommand must require 'key' argument");
        assertNotNull(setKey.getChild("value"), "set key node must require 'value' argument");

        // Verify 26.4.1 SuggestionBox & ParseBox conversion succeeds (CustomSuggestion + PermissionProviderCheck)
        assertDoesNotThrow(() -> SuggestionBox.fromFullTree(dispatcher), "Command tree must convert cleanly via SuggestionBox.fromFullTree");
        assertDoesNotThrow(() -> ParseBox.fromFullTree(dispatcher), "Command tree must convert cleanly via ParseBox.fromFullTree");
    }

    @Test
    @DisplayName("Verify custom root literal and mod name configuration")
    void testCustomRootLiteral() {
        CommandDispatcher<CommandSourceStack> dispatcher = new CommandDispatcher<>();
        UniversalCommandRegistry.builder("advancedmod", dispatcher)
                .withRootLiteral("adv")
                .withModName("Advanced Mod")
                .register();

        assertNull(dispatcher.getRoot().getChild("advancedmod"), "Original modId should be overridden by custom root literal");
        assertNotNull(dispatcher.getRoot().getChild("adv"), "Custom root literal 'adv' must be registered");
    }

    @Test
    @DisplayName("Verify build() returns valid LiteralArgumentBuilder without direct dispatch")
    void testBuildWithoutDispatch() {
        UniversalCommandRegistry.Builder builder = UniversalCommandRegistry.builder("deferredmod")
                .withModName("Deferred Mod");

        LiteralArgumentBuilder<CommandSourceStack> tree = builder.build();
        assertNotNull(tree);
        assertEquals("deferredmod", tree.getLiteral());

        // Register to dispatcher later
        CommandDispatcher<CommandSourceStack> dispatcher = new CommandDispatcher<>();
        builder.register(dispatcher);
        assertNotNull(dispatcher.getRoot().getChild("deferredmod"));
    }

    private static class RecordingSource implements CommandSource {
        final List<Component> messages = new ArrayList<>();

        @Override
        public void sendSystemMessage(Component message) {
            this.messages.add(message);
        }

        @Override
        public boolean acceptsSuccess() {
            return true;
        }

        @Override
        public boolean acceptsFailure() {
            return true;
        }

        @Override
        public boolean shouldInformAdmins() {
            return false;
        }
    }

    private CommandSourceStack opSource(RecordingSource sink) {
        return new CommandSourceStack(
                sink,
                Vec3.ZERO,
                Vec2.ZERO,
                null,
                PermissionSet.ALL_PERMISSIONS,
                Component.literal("Admin"),
                null
        );
    }

    private void collectLeaves(Component component, List<Component> out) {
        out.add(component);
        for (Component sibling : component.getSiblings()) {
            collectLeaves(sibling, out);
        }
    }

    @Test
    @DisplayName("Pillar 3 Brigadier AST: Aliases build independent trees and register() returns primary root")
    void testAliasesAndBuildAll() {
        CommandDispatcher<CommandSourceStack> dispatcher = new CommandDispatcher<>();
        UniversalCommandRegistry.Builder builder = UniversalCommandRegistry.builder("betterdogs", dispatcher)
                .withModName("Better Dogs")
                .withAlias("bd")
                .withAlias("  BD ")
                .withAlias("betterdogs")
                .withAlias("   ");

        List<LiteralArgumentBuilder<CommandSourceStack>> trees = builder.buildAll();
        assertEquals(2, trees.size(), "buildAll() must contain primary literal and 1 deduplicated alias");
        assertEquals("betterdogs", trees.get(0).getLiteral());
        assertEquals("bd", trees.get(1).getLiteral());

        LiteralCommandNode<CommandSourceStack> primary = builder.register();
        assertNotNull(primary);
        assertEquals("betterdogs", primary.getLiteral());

        CommandNode<CommandSourceStack> aliasNode = dispatcher.getRoot().getChild("bd");
        assertNotNull(aliasNode, "Alias root 'bd' must be registered");
        assertNotNull(aliasNode.getChild("help"));
        assertNotNull(aliasNode.getChild("status"));
        assertNotNull(aliasNode.getChild("get"));
        assertNotNull(aliasNode.getChild("set"));
        assertNotNull(aliasNode.getChild("reset"));
        assertNotNull(aliasNode.getChild("reload"));
    }

    @Test
    @DisplayName("Pillar 3 Execution: Help line sibling isolation, custom subcommand metadata, and activeLiteral capture")
    void testHelpLineSiblingIsolationAndCustomSubcommandMetadata() throws Exception {
        CommandDispatcher<CommandSourceStack> dispatcher = new CommandDispatcher<>();
        GameRuleCommandBridge bridge = new GameRuleCommandBridge();
        bridge.registerBoolean("pack_ai", true);

        UniversalCommandRegistry.builder("betterdogs", dispatcher)
                .withModName("Better Dogs")
                .withAlias("bd")
                .withBridge(bridge)
                .withCustomSubcommand(Commands.literal("inspect"), "<target>", "Inspect a dog's active state")
                .register();

        RecordingSource sink = new RecordingSource();
        CommandSourceStack source = opSource(sink);

        // Execute /bd root hint
        assertEquals(1, dispatcher.execute("bd", source));
        assertEquals(1, sink.messages.size());
        String rootStr = sink.messages.get(0).getString();
        assertTrue(rootStr.contains("/bd help"), "Root hint on alias must mention /bd help");

        // Execute /bd help
        sink.messages.clear();
        assertEquals(1, dispatcher.execute("bd help", source));
        assertEquals(1, sink.messages.size());
        Component helpComponent = sink.messages.get(0);
        String helpText = helpComponent.getString();
        assertTrue(helpText.contains("/bd inspect <target>"), "Help must render custom subcommand syntaxSuffix");
        assertTrue(helpText.contains("Inspect a dog's active state"), "Help must render custom subcommand descriptionFallback");

        List<Component> allNodes = new ArrayList<>();
        collectLeaves(helpComponent, allNodes);

        boolean foundIsolatedHelpSyntax = false;
        boolean foundCustomSyntax = false;
        for (Component node : allNodes) {
            if (node.getContents() instanceof TranslatableContents tc) {
                assertNotNull(tc.getFallback(), "Bare translatable without fallback forbidden [ERR-20261115-001]: " + tc.getKey());
                if (tc.getKey().startsWith("dasiklibrary.command.")) {
                    assertNull(node.getStyle().getClickEvent(), "Description leaf must NOT carry ClickEvent [PAT-20261202-001]");
                    assertNull(node.getStyle().getHoverEvent(), "Description leaf must NOT carry HoverEvent [PAT-20261202-001]");
                }
            }
            if (node.getStyle().getClickEvent() instanceof ClickEvent.SuggestCommand suggest) {
                if ("/bd help".equals(suggest.command())) {
                    foundIsolatedHelpSyntax = true;
                }
                if ("/bd inspect ".equals(suggest.command())) {
                    foundCustomSyntax = true;
                }
            }
        }
        assertTrue(foundIsolatedHelpSyntax, "Help syntax token must carry SuggestCommand('/bd help')");
        assertTrue(foundCustomSyntax, "Custom subcommand syntax token must carry SuggestCommand('/bd inspect ')");

        // Execute /bd status and verify click suggestion uses /bd get
        sink.messages.clear();
        assertEquals(1, dispatcher.execute("bd status", source));
        List<Component> statusNodes = new ArrayList<>();
        collectLeaves(sink.messages.get(0), statusNodes);
        boolean foundAliasGetSuggest = statusNodes.stream().anyMatch(n ->
                n.getStyle().getClickEvent() instanceof ClickEvent.SuggestCommand sc && "/bd get pack_ai".equals(sc.command()));
        assertTrue(foundAliasGetSuggest, "Status line on alias must suggest '/bd get pack_ai'");
    }

    @Test
    @DisplayName("Pillar 3 Execution: Custom help, root hint, custom status, and bridge dump suppression")
    void testCustomBuildersAndBridgeDumpSuppression() throws Exception {
        CommandDispatcher<CommandSourceStack> dispatcher = new CommandDispatcher<>();
        GameRuleCommandBridge bridge = new GameRuleCommandBridge();
        bridge.registerInteger("hidden_key", 42, 1, 100);

        UniversalCommandRegistry.builder("custommod", dispatcher)
                .withAlias("cm")
                .withBridge(bridge)
                .withRootHintBuilder(lit -> Component.literal("ROOT:" + lit))
                .withHelpBuilder(lit -> Component.literal("HELP:" + lit))
                .withCustomStatus(level -> Component.literal("CUSTOM_STATUS"))
                .withSuppressBridgeStatusDump(true)
                .register();

        RecordingSource sink = new RecordingSource();
        CommandSourceStack source = opSource(sink);

        dispatcher.execute("cm", source);
        dispatcher.execute("cm help", source);
        dispatcher.execute("cm status", source);

        assertEquals(3, sink.messages.size());
        assertEquals("ROOT:cm", sink.messages.get(0).getString());
        assertEquals("HELP:cm", sink.messages.get(1).getString());
        String statusStr = sink.messages.get(2).getString();
        assertTrue(statusStr.contains("CUSTOM_STATUS"));
        assertFalse(statusStr.contains("hidden_key"), "Bridge dump must be suppressed when withSuppressBridgeStatusDump(true)");
    }
}
