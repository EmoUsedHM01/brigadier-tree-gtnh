package dev.xhyrom.brigo.shadow.brigadier.exceptions;

import dev.xhyrom.brigo.shadow.brigadier.ImmutableStringReader;
import dev.xhyrom.brigo.shadow.brigadier.Message;

public class Dynamic2CommandExceptionType implements CommandExceptionType {
   private final Dynamic2CommandExceptionType.Function function;

   public Dynamic2CommandExceptionType(Dynamic2CommandExceptionType.Function function) {
      this.function = function;
   }

   public CommandSyntaxException create(Object a, Object b) {
      return new CommandSyntaxException(this, this.function.apply(a, b));
   }

   public CommandSyntaxException createWithContext(ImmutableStringReader reader, Object a, Object b) {
      return new CommandSyntaxException(this, this.function.apply(a, b), reader.getString(), reader.getCursor());
   }

   public interface Function {
      Message apply(Object var1, Object var2);
   }
}
