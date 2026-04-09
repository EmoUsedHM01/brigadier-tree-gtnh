package dev.xhyrom.brigo.shadow.tinylog.throwable;

import java.util.List;

public final class KeepThrowableFilter extends AbstractStackTraceElementsFilter {
   public KeepThrowableFilter() {
      this(null);
   }

   public KeepThrowableFilter(String arguments) {
      super(arguments);
   }

   @Override
   protected boolean shouldKept(String className, List<String> filters) {
      for (String filter : filters) {
         if (this.match(className, filter)) {
            return true;
         }
      }

      return false;
   }
}
