package dev.xhyrom.brigo.shadow.tinylog.throwable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class AbstractThrowableFilter implements ThrowableFilter {
   private final List<String> arguments;

   public AbstractThrowableFilter(String arguments) {
      if (arguments == null) {
         this.arguments = Collections.emptyList();
      } else {
         this.arguments = new ArrayList<>();

         for (String argument : arguments.split("\\|")) {
            argument = argument.trim();
            if (!argument.isEmpty()) {
               this.arguments.add(argument);
            }
         }
      }
   }

   protected final List<String> getArguments() {
      return this.arguments;
   }
}
