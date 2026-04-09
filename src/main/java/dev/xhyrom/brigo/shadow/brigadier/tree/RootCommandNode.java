package dev.xhyrom.brigo.shadow.brigadier.tree;

import dev.xhyrom.brigo.shadow.brigadier.StringReader;
import dev.xhyrom.brigo.shadow.brigadier.builder.ArgumentBuilder;
import dev.xhyrom.brigo.shadow.brigadier.context.CommandContext;
import dev.xhyrom.brigo.shadow.brigadier.context.CommandContextBuilder;
import dev.xhyrom.brigo.shadow.brigadier.exceptions.CommandSyntaxException;
import dev.xhyrom.brigo.shadow.brigadier.suggestion.Suggestions;
import dev.xhyrom.brigo.shadow.brigadier.suggestion.SuggestionsBuilder;
import java.util.Collection;
import java.util.Collections;
import java.util.concurrent.CompletableFuture;

public class RootCommandNode<S> extends CommandNode<S> {
   public RootCommandNode() {
      super(null, c -> true, null, s -> Collections.singleton(s.getSource()), false);
   }

   @Override
   public String getName() {
      return "";
   }

   @Override
   public String getUsageText() {
      return "";
   }

   @Override
   public void parse(StringReader reader, CommandContextBuilder<S> contextBuilder) throws CommandSyntaxException {
   }

   @Override
   public CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
      return Suggestions.empty();
   }

   @Override
   public boolean isValidInput(String input) {
      return false;
   }

   @Override
   public boolean equals(Object o) {
      if (this == o) {
         return true;
      } else {
         return !(o instanceof RootCommandNode) ? false : super.equals(o);
      }
   }

   @Override
   public ArgumentBuilder<S, ?> createBuilder() {
      throw new IllegalStateException("Cannot convert root into a builder");
   }

   @Override
   protected String getSortedKey() {
      return "";
   }

   @Override
   public Collection<String> getExamples() {
      return Collections.emptyList();
   }

   @Override
   public String toString() {
      return "<root>";
   }
}
