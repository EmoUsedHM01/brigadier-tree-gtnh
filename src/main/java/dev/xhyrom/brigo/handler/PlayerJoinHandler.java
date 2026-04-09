package dev.xhyrom.brigo.handler;

import com.google.common.collect.Maps;
import dev.xhyrom.brigo.client.ISuggestionProvider;
import dev.xhyrom.brigo.client.network.CommandsPacket;
import dev.xhyrom.brigo.command.CommandSource;
import dev.xhyrom.brigo.command.CommandTreeConverter;
import dev.xhyrom.brigo.compat.CompatRegistry;
import dev.xhyrom.brigo.network.BrigoPacketHandler;
import dev.xhyrom.brigo.network.CommandTreePacket;
import dev.xhyrom.brigo.shadow.brigadier.CommandDispatcher;
import dev.xhyrom.brigo.shadow.brigadier.arguments.StringArgumentType;
import dev.xhyrom.brigo.shadow.brigadier.builder.LiteralArgumentBuilder;
import dev.xhyrom.brigo.shadow.brigadier.builder.RequiredArgumentBuilder;
import dev.xhyrom.brigo.shadow.brigadier.tree.CommandNode;
import dev.xhyrom.brigo.shadow.brigadier.tree.LiteralCommandNode;
import dev.xhyrom.brigo.shadow.brigadier.tree.RootCommandNode;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.command.ICommand;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;

public class PlayerJoinHandler {
   @SubscribeEvent
   public void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
      if (event.player instanceof EntityPlayerMP) {
         EntityPlayerMP player = (EntityPlayerMP) event.player;
         sendCommands(player);
      }
   }

   @SuppressWarnings("unchecked")
   private void sendCommands(EntityPlayerMP player) {
      CommandDispatcher<CommandSource> dispatcher = new CommandDispatcher<CommandSource>();
      Map<String, ICommand> commandMap = (Map<String, ICommand>) MinecraftServer.getServer().getCommandManager().getCommands();

      // Deduplicate: commandMap contains both primary names and aliases pointing to the same ICommand
      Set<ICommand> seen = new HashSet<ICommand>();
      for (ICommand command : commandMap.values()) {
         if (seen.add(command)) {
            registerBrigoCommand(dispatcher, command);
         }
      }

      // Convert to client-side tree and send
      CommandSource source = CommandSource.adapt(player);
      Map<CommandNode<CommandSource>, CommandNode<ISuggestionProvider>> nodeMapping = Maps.newHashMap();
      RootCommandNode<ISuggestionProvider> clientRoot = new RootCommandNode<ISuggestionProvider>();
      nodeMapping.put(dispatcher.getRoot(), clientRoot);
      new CommandTreeConverter(nodeMapping, source).convertChildren(dispatcher.getRoot(), clientRoot);

      byte[] data = CommandsPacket.create(clientRoot);
      BrigoPacketHandler.INSTANCE.sendTo(new CommandTreePacket(data), player);
   }

   @SuppressWarnings("unchecked")
   private void registerBrigoCommand(CommandDispatcher<CommandSource> dispatcher, ICommand command) {
      LiteralCommandNode<CommandSource> node;
      if (CompatRegistry.hasCompatFor(command.getClass())) {
         node = CompatRegistry.getCompatCommand(command.getClass());
      } else {
         node = LiteralArgumentBuilder.<CommandSource>literal(command.getCommandName())
            .then(
               RequiredArgumentBuilder.<CommandSource, String>argument("params", StringArgumentType.greedyString())
                  .suggests((context, suggestions) -> suggestions.buildFuture())
            )
            .build();
      }

      dispatcher.getRoot().addChild(node);
      java.util.List<?> aliases = command.getCommandAliases();
      if (aliases != null) {
         for (Object aliasObj : aliases) {
            String alias = (String) aliasObj;
            if (!alias.equals(command.getCommandName())) {
               dispatcher.register(LiteralArgumentBuilder.<CommandSource>literal(alias).redirect(node));
            }
         }
      }
   }
}
