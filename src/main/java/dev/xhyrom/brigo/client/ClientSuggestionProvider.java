package dev.xhyrom.brigo.client;

import com.google.common.collect.Lists;
import dev.xhyrom.brigo.shadow.brigadier.context.CommandContext;
import dev.xhyrom.brigo.shadow.brigadier.suggestion.Suggestions;
import dev.xhyrom.brigo.shadow.brigadier.suggestion.SuggestionsBuilder;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.network.play.client.C14PacketTabComplete;
import org.jetbrains.annotations.Nullable;

public class ClientSuggestionProvider implements ISuggestionProvider {
   private final NetHandlerPlayClient connection;
   private final Minecraft mc;
   @Nullable
   private CompletableFuture<Suggestions> pendingSuggestionsFuture;
   public static String command;

   public ClientSuggestionProvider(NetHandlerPlayClient connection, Minecraft mc) {
      this.connection = connection;
      this.mc = mc;
   }

   @Override
   public Collection<String> getPlayerNames() {
      List<String> list = Lists.newArrayList();
      if (this.mc.thePlayer != null && this.mc.thePlayer.sendQueue != null) {
         @SuppressWarnings("unchecked")
         List<net.minecraft.client.gui.GuiPlayerInfo> playerInfoList =
             (List<net.minecraft.client.gui.GuiPlayerInfo>) this.mc.thePlayer.sendQueue.playerInfoList;
         for (net.minecraft.client.gui.GuiPlayerInfo info : playerInfoList) {
            list.add(info.name);
         }
      }
      return list;
   }

   @Override
   public CompletableFuture<Suggestions> getSuggestionsFromServer(CommandContext<ISuggestionProvider> context, SuggestionsBuilder suggestionsBuilder) {
      if (this.pendingSuggestionsFuture != null) {
         this.pendingSuggestionsFuture.cancel(false);
      }

      this.pendingSuggestionsFuture = new CompletableFuture<Suggestions>();
      command = context.getInput();
      this.connection.addToSendQueue(new C14PacketTabComplete(context.getInput()));
      return this.pendingSuggestionsFuture;
   }

   @Override
   public CompletableFuture<Suggestions> getSuggestionsFromServer() {
      if (this.pendingSuggestionsFuture != null) {
         this.pendingSuggestionsFuture.cancel(false);
      }

      this.pendingSuggestionsFuture = new CompletableFuture<Suggestions>();
      command = "/";
      this.connection.addToSendQueue(new C14PacketTabComplete("/"));
      return this.pendingSuggestionsFuture;
   }

   public void completeCustomSuggestions(Suggestions suggestions) {
      if (this.pendingSuggestionsFuture != null) {
         this.pendingSuggestionsFuture.complete(suggestions);
         this.pendingSuggestionsFuture = null;
      }
   }
}
