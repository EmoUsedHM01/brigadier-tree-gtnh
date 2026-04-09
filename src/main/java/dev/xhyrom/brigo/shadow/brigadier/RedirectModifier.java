package dev.xhyrom.brigo.shadow.brigadier;

import dev.xhyrom.brigo.shadow.brigadier.context.CommandContext;
import dev.xhyrom.brigo.shadow.brigadier.exceptions.CommandSyntaxException;
import java.util.Collection;

@FunctionalInterface
public interface RedirectModifier<S> {
   Collection<S> apply(CommandContext<S> var1) throws CommandSyntaxException;
}
