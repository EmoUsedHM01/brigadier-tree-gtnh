package dev.xhyrom.brigo.shadow.tinylog.format;

import dev.xhyrom.brigo.shadow.tinylog.Supplier;

public abstract class AbstractMessageFormatter implements MessageFormatter {
   protected static final int ADDITIONAL_STRING_BUILDER_CAPACITY = 32;

   protected AbstractMessageFormatter() {
   }

   protected static Object[] resolve(Object[] arguments) {
      Object[] resolvedArguments = new Object[arguments.length];

      for (int i = 0; i < arguments.length; i++) {
         resolvedArguments[i] = resolve(arguments[i]);
      }

      return resolvedArguments;
   }

   protected static Object resolve(Object argument) {
      return argument instanceof Supplier ? ((Supplier)argument).get() : argument;
   }
}
