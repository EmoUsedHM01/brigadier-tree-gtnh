package dev.xhyrom.brigo.shadow.brigadier;

import dev.xhyrom.brigo.shadow.brigadier.context.CommandContextBuilder;
import dev.xhyrom.brigo.shadow.brigadier.exceptions.CommandSyntaxException;
import dev.xhyrom.brigo.shadow.brigadier.tree.CommandNode;
import java.util.Collections;
import java.util.Map;

public class ParseResults<S> {
   private final CommandContextBuilder<S> context;
   private final Map<CommandNode<S>, CommandSyntaxException> exceptions;
   private final ImmutableStringReader reader;

   public ParseResults(CommandContextBuilder<S> context, ImmutableStringReader reader, Map<CommandNode<S>, CommandSyntaxException> exceptions) {
      this.context = context;
      this.reader = reader;
      this.exceptions = exceptions;
   }

   public ParseResults(CommandContextBuilder<S> context) {
      this(context, new StringReader(""), Collections.emptyMap());
   }

   public CommandContextBuilder<S> getContext() {
      return this.context;
   }

   public ImmutableStringReader getReader() {
      return this.reader;
   }

   public Map<CommandNode<S>, CommandSyntaxException> getExceptions() {
      return this.exceptions;
   }
}
