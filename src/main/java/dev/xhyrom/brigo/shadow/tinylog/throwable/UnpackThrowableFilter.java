package dev.xhyrom.brigo.shadow.tinylog.throwable;

import java.util.List;

public final class UnpackThrowableFilter extends AbstractThrowableFilter {
   public UnpackThrowableFilter() {
      this(null);
   }

   public UnpackThrowableFilter(String arguments) {
      super(arguments);
   }

   @Override
   public ThrowableData filter(ThrowableData origin) {
      ThrowableData cause = origin.getCause();
      if (cause != null) {
         List<String> classNames = this.getArguments();
         if (classNames.isEmpty()) {
            return this.filter(cause);
         }

         for (String className : classNames) {
            if (className.equals(origin.getClassName())) {
               return this.filter(cause);
            }
         }
      }

      return origin;
   }
}
