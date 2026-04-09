package dev.xhyrom.brigo.shadow.brigadier.exceptions;

import dev.xhyrom.brigo.shadow.brigadier.ImmutableStringReader;
import dev.xhyrom.brigo.shadow.brigadier.Message;
import java.util.function.Function;

public class DynamicCommandExceptionType implements CommandExceptionType {
   private final Function<Object, Message> function;

   public DynamicCommandExceptionType(Function<Object, Message> function) {
      this.function = function;
   }

   public CommandSyntaxException create(Object arg) {
      return new CommandSyntaxException(this, this.function.apply(arg));
   }

   public CommandSyntaxException createWithContext(ImmutableStringReader reader, Object arg) {
      return new CommandSyntaxException(this, this.function.apply(arg), reader.getString(), reader.getCursor());
   }
}
