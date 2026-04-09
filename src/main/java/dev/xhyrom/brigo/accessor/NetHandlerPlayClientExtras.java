package dev.xhyrom.brigo.accessor;

import dev.xhyrom.brigo.client.ClientSuggestionProvider;
import dev.xhyrom.brigo.client.ISuggestionProvider;
import dev.xhyrom.brigo.shadow.brigadier.CommandDispatcher;
import org.jetbrains.annotations.NotNull;

public interface NetHandlerPlayClientExtras {
   ClientSuggestionProvider brigo$suggestionsProvider();

   @NotNull
   CommandDispatcher<ISuggestionProvider> brigo$commands();

   void brigo$setCommands(@NotNull CommandDispatcher<ISuggestionProvider> dispatcher);
}
