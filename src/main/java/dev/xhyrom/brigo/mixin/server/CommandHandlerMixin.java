package dev.xhyrom.brigo.mixin.server;

import com.google.common.collect.Maps;
import dev.xhyrom.brigo.accessor.CommandHandlerExtras;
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
import java.util.Map;
import net.minecraft.command.CommandHandler;
import net.minecraft.command.ICommand;
import net.minecraft.entity.player.EntityPlayerMP;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CommandHandler.class)
public class CommandHandlerMixin implements CommandHandlerExtras {
   @Unique
   private final CommandDispatcher<CommandSource> brigo$dispatcher = new CommandDispatcher<CommandSource>();

   @Inject(method = "func_71560_a", at = @At("HEAD"))
   private void onRegisterCommand(ICommand command, CallbackInfoReturnable<ICommand> cir) {
      this.brigo$registerBrigoCommand(command);
   }

   @Unique
   private void brigo$registerBrigoCommand(ICommand command) {
      LiteralCommandNode<CommandSource> node;
      if (CompatRegistry.hasCompatFor(command.getClass())) {
         node = CompatRegistry.getCompatCommand(command.getClass());
      } else {
         node = LiteralArgumentBuilder.<CommandSource>literal(command.getCommandName()).then(this.brigo$createParameterArgument()).build();
      }

      this.brigo$dispatcher.getRoot().addChild(node);
      for (Object aliasObj : command.getCommandAliases()) {
         String alias = (String) aliasObj;
         if (!alias.equals(command.getCommandName())) {
            this.brigo$dispatcher.register(LiteralArgumentBuilder.<CommandSource>literal(alias).redirect(node));
         }
      }
   }

   @Unique
   private RequiredArgumentBuilder<CommandSource, String> brigo$createParameterArgument() {
      return RequiredArgumentBuilder.<CommandSource, String>argument("params", StringArgumentType.greedyString())
         .suggests((context, suggestions) -> suggestions.buildFuture());
   }

   @Unique
   @Override
   public void brigo$sendCommands(@NotNull EntityPlayerMP player) {
      CommandSource source = CommandSource.adapt(player);
      RootCommandNode<ISuggestionProvider> clientRoot = this.brigo$buildClientCommandTree(source);
      byte[] data = CommandsPacket.create(clientRoot);
      BrigoPacketHandler.INSTANCE.sendTo(new CommandTreePacket(data), player);
   }

   @Unique
   private RootCommandNode<ISuggestionProvider> brigo$buildClientCommandTree(CommandSource source) {
      Map<CommandNode<CommandSource>, CommandNode<ISuggestionProvider>> nodeMapping = Maps.newHashMap();
      RootCommandNode<ISuggestionProvider> clientRoot = new RootCommandNode<ISuggestionProvider>();
      nodeMapping.put(this.brigo$dispatcher.getRoot(), clientRoot);
      new CommandTreeConverter(nodeMapping, source).convertChildren(this.brigo$dispatcher.getRoot(), clientRoot);
      return clientRoot;
   }

   @Unique
   @Override
   public CommandDispatcher<CommandSource> brigo$dispatcher() {
      return this.brigo$dispatcher;
   }
}
