package dev.xhyrom.brigo.shadow.brigadier.suggestion;

import dev.xhyrom.brigo.shadow.brigadier.context.CommandContext;
import dev.xhyrom.brigo.shadow.brigadier.exceptions.CommandSyntaxException;
import java.util.concurrent.CompletableFuture;

@FunctionalInterface
public interface SuggestionProvider<S> {
   CompletableFuture<Suggestions> getSuggestions(CommandContext<S> var1, SuggestionsBuilder var2) throws CommandSyntaxException;
}
