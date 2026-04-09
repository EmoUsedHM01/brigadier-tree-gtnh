package dev.xhyrom.brigo.shadow.tinylog.throwable;

import java.util.List;

public final class StripThrowableFilter extends AbstractStackTraceElementsFilter {
   public StripThrowableFilter() {
      this(null);
   }

   public StripThrowableFilter(String arguments) {
      super(arguments);
   }

   @Override
   protected boolean shouldKept(String className, List<String> filters) {
      for (String filter : filters) {
         if (this.match(className, filter)) {
            return false;
         }
      }

      return true;
   }
}
