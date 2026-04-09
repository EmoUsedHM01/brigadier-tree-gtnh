package dev.xhyrom.brigo.shadow.brigadier;

import dev.xhyrom.brigo.shadow.brigadier.context.CommandContext;
import dev.xhyrom.brigo.shadow.brigadier.exceptions.CommandSyntaxException;

@FunctionalInterface
public interface SingleRedirectModifier<S> {
   S apply(CommandContext<S> var1) throws CommandSyntaxException;
}
