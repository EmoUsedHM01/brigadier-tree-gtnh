package dev.xhyrom.brigo.shadow.tinylog.throwable;

public final class DropCauseThrowableFilter extends AbstractThrowableFilter {
   public DropCauseThrowableFilter() {
      this(null);
   }

   public DropCauseThrowableFilter(String arguments) {
      super(arguments);
   }

   @Override
   public ThrowableData filter(ThrowableData origin) {
      if (this.getArguments().isEmpty()) {
         return new ThrowableStore(origin.getClassName(), origin.getMessage(), origin.getStackTrace(), null);
      } else {
         String className = origin.getClassName();

         for (String filter : this.getArguments()) {
            if (className.equals(filter)) {
               return new ThrowableStore(origin.getClassName(), origin.getMessage(), origin.getStackTrace(), null);
            }
         }

         return origin;
      }
   }
}
