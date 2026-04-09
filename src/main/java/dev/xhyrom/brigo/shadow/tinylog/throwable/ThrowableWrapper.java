package dev.xhyrom.brigo.shadow.tinylog.throwable;

import java.util.Arrays;
import java.util.List;

public final class ThrowableWrapper implements ThrowableData {
   private final Throwable throwable;

   public ThrowableWrapper(Throwable throwable) {
      this.throwable = throwable;
   }

   @Override
   public String getClassName() {
      return this.throwable.getClass().getName();
   }

   @Override
   public String getMessage() {
      return this.throwable.getMessage();
   }

   @Override
   public List<StackTraceElement> getStackTrace() {
      return Arrays.asList(this.throwable.getStackTrace());
   }

   public ThrowableWrapper getCause() {
      return this.throwable.getCause() == null ? null : new ThrowableWrapper(this.throwable.getCause());
   }
}
