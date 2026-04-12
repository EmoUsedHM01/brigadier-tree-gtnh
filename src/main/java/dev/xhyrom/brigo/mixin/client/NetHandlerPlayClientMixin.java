package dev.xhyrom.brigo.mixin.client;

import dev.xhyrom.brigo.accessor.NetHandlerPlayClientExtras;
import dev.xhyrom.brigo.client.ClientSuggestionProvider;
import dev.xhyrom.brigo.client.ISuggestionProvider;
import dev.xhyrom.brigo.shadow.brigadier.CommandDispatcher;
import dev.xhyrom.brigo.shadow.brigadier.arguments.StringArgumentType;
import dev.xhyrom.brigo.shadow.brigadier.builder.LiteralArgumentBuilder;
import dev.xhyrom.brigo.shadow.brigadier.builder.RequiredArgumentBuilder;
import dev.xhyrom.brigo.shadow.brigadier.context.StringRange;
import dev.xhyrom.brigo.shadow.brigadier.suggestion.Suggestion;
import dev.xhyrom.brigo.shadow.brigadier.suggestion.Suggestions;
import dev.xhyrom.brigo.util.SuggestionProviders;
import java.util.Arrays;
import java.util.List;
import java.util.ArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.network.play.server.S19PacketEntityStatus;
import net.minecraft.network.play.server.S3APacketTabComplete;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NetHandlerPlayClient.class)
public class NetHandlerPlayClientMixin implements NetHandlerPlayClientExtras {
   @Shadow(remap = false)
   private Minecraft field_147299_f; // gameController

   @Unique
   private ClientSuggestionProvider brigo$suggestionsProvider;
   @Unique
   private CommandDispatcher<ISuggestionProvider> brigo$commands = new CommandDispatcher<ISuggestionProvider>();
   @Unique
   private boolean brigo$entityStatusReceived = false;

   @Inject(method = "<init>", at = @At("RETURN"))
   private void onInit(CallbackInfo ci) {
      this.brigo$suggestionsProvider = new ClientSuggestionProvider((NetHandlerPlayClient)(Object)this, this.field_147299_f);
   }

   @Inject(method = "func_147274_a", at = @At("TAIL"))
   private void handleTabComplete(S3APacketTabComplete packetIn, CallbackInfo ci) {
      String command = ClientSuggestionProvider.command;
      if (command == null) return;
      String[] matches = packetIn.func_149630_c();
      int lastSpace = command.lastIndexOf(32);
      int replaceStart = lastSpace == -1 ? 0 : lastSpace + 1;
      int replaceEnd = command.length();
      StringRange replacementRange = StringRange.between(replaceStart, replaceEnd);
      List<Suggestion> suggestions = new ArrayList<Suggestion>();
      for (String match : matches) {
         suggestions.add(new Suggestion(replacementRange, match));
      }
      this.brigo$suggestionsProvider.completeCustomSuggestions(new Suggestions(replacementRange, suggestions));
   }

   @Inject(method = "func_147236_a", at = @At("TAIL"))
   private void handleEntityStatus(S19PacketEntityStatus packetIn, CallbackInfo ci) {
      if (this.brigo$commands.getRoot().getChildren().isEmpty() && !this.brigo$entityStatusReceived) {
         this.brigo$entityStatusReceived = true;
         this.brigo$suggestionsProvider()
            .getSuggestionsFromServer()
            .thenAccept(
               commands -> {
                  for (Suggestion suggestion : commands.getList()) {
                     this.brigo$commands
                        .register(
                           LiteralArgumentBuilder.<ISuggestionProvider>literal(suggestion.getText().substring(1))
                              .then(
                                 RequiredArgumentBuilder.<ISuggestionProvider, String>argument("params", StringArgumentType.greedyString())
                                    .suggests(SuggestionProviders.ASK_SERVER)
                              )
                        );
                  }
               }
            );
      }
   }

   @Unique
   @Override
   public ClientSuggestionProvider brigo$suggestionsProvider() {
      return this.brigo$suggestionsProvider;
   }

   @Unique
   @NotNull
   @Override
   public CommandDispatcher<ISuggestionProvider> brigo$commands() {
      return this.brigo$commands;
   }

   @Unique
   @Override
   public void brigo$setCommands(@NotNull CommandDispatcher<ISuggestionProvider> dispatcher) {
      this.brigo$commands = dispatcher;
   }
}
