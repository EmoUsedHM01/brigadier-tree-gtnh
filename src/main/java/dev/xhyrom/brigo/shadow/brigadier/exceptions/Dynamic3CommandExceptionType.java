package dev.xhyrom.brigo.shadow.brigadier.exceptions;

import dev.xhyrom.brigo.shadow.brigadier.ImmutableStringReader;
import dev.xhyrom.brigo.shadow.brigadier.Message;

public class Dynamic3CommandExceptionType implements CommandExceptionType {
   private final Dynamic3CommandExceptionType.Function function;

   public Dynamic3CommandExceptionType(Dynamic3CommandExceptionType.Function function) {
      this.function = function;
   }

   public CommandSyntaxException create(Object a, Object b, Object c) {
      return new CommandSyntaxException(this, this.function.apply(a, b, c));
   }

   public CommandSyntaxException createWithContext(ImmutableStringReader reader, Object a, Object b, Object c) {
      return new CommandSyntaxException(this, this.function.apply(a, b, c), reader.getString(), reader.getCursor());
   }

   public interface Function {
      Message apply(Object var1, Object var2, Object var3);
   }
}
