package dev.xhyrom.brigo.shadow.brigadier;

import dev.xhyrom.brigo.shadow.brigadier.context.CommandContext;
import dev.xhyrom.brigo.shadow.brigadier.exceptions.CommandSyntaxException;

@FunctionalInterface
public interface Command<S> {
   int SINGLE_SUCCESS = 1;

   int run(CommandContext<S> var1) throws CommandSyntaxException;
}
