package dev.xhyrom.brigo.shadow.tinylog.provider;

import dev.xhyrom.brigo.shadow.tinylog.Level;
import dev.xhyrom.brigo.shadow.tinylog.format.MessageFormatter;

public final class NopLoggingProvider implements LoggingProvider {
   private static final ContextProvider contextProvider = new NopContextProvider();

   @Override
   public ContextProvider getContextProvider() {
      return contextProvider;
   }

   @Override
   public Level getMinimumLevel() {
      return Level.OFF;
   }

   @Override
   public Level getMinimumLevel(String tag) {
      return Level.OFF;
   }

   @Override
   public boolean isEnabled(int depth, String tag, Level level) {
      return false;
   }

   @Override
   public boolean isEnabled(String loggerClassName, String tag, Level level) {
      return false;
   }

   @Override
   public void log(int depth, String tag, Level level, Throwable exception, MessageFormatter formatter, Object obj, Object... arguments) {
   }

   @Override
   public void log(String loggerClassName, String tag, Level level, Throwable exception, MessageFormatter formatter, Object obj, Object... arguments) {
   }

   @Override
   public void shutdown() {
   }
}
