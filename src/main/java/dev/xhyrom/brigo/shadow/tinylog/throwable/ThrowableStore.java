package dev.xhyrom.brigo.shadow.tinylog.throwable;

import java.util.List;

public final class ThrowableStore implements ThrowableData {
   private String className;
   private String message;
   private List<StackTraceElement> stackTrace;
   private ThrowableData cause;

   public ThrowableStore(String className, String message, List<StackTraceElement> stackTrace, ThrowableData cause) {
      this.className = className;
      this.message = message;
      this.stackTrace = stackTrace;
      this.cause = cause;
   }

   @Override
   public String getClassName() {
      return this.className;
   }

   @Override
   public String getMessage() {
      return this.message;
   }

   @Override
   public List<StackTraceElement> getStackTrace() {
      return this.stackTrace;
   }

   @Override
   public ThrowableData getCause() {
      return this.cause;
   }
}
