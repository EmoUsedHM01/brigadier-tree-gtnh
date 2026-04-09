package dev.xhyrom.brigo.shadow.tinylog.provider;

import dev.xhyrom.brigo.shadow.tinylog.Level;
import dev.xhyrom.brigo.shadow.tinylog.format.MessageFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

public final class BundleLoggingProvider implements LoggingProvider {
   private final LoggingProvider[] loggingProviders;
   private final ContextProvider contextProvider;

   BundleLoggingProvider(Collection<LoggingProvider> providers) {
      this.loggingProviders = providers.toArray(new LoggingProvider[0]);
      this.contextProvider = createContextProvider(providers);
   }

   @Override
   public ContextProvider getContextProvider() {
      return this.contextProvider;
   }

   @Override
   public Level getMinimumLevel() {
      Level minimumLevel = Level.OFF;

      for (int i = 0; i < this.loggingProviders.length; i++) {
         Level level = this.loggingProviders[i].getMinimumLevel();
         if (level.ordinal() < minimumLevel.ordinal()) {
            minimumLevel = level;
         }
      }

      return minimumLevel;
   }

   @Override
   public Level getMinimumLevel(String tag) {
      Level minimumLevel = Level.OFF;

      for (int i = 0; i < this.loggingProviders.length; i++) {
         Level level = this.loggingProviders[i].getMinimumLevel(tag);
         if (level.ordinal() < minimumLevel.ordinal()) {
            minimumLevel = level;
         }
      }

      return minimumLevel;
   }

   @Override
   public boolean isEnabled(int depth, String tag, Level level) {
      for (LoggingProvider loggingProvider : this.loggingProviders) {
         if (loggingProvider.isEnabled(depth + 1, tag, level)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public boolean isEnabled(String loggerClassName, String tag, Level level) {
      for (LoggingProvider loggingProvider : this.loggingProviders) {
         if (loggingProvider.isEnabled(loggerClassName, tag, level)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public void log(int depth, String tag, Level level, Throwable exception, MessageFormatter formatter, Object obj, Object... arguments) {
      for (int i = 0; i < this.loggingProviders.length; i++) {
         this.loggingProviders[i].log(depth + 1, tag, level, exception, formatter, obj, arguments);
      }
   }

   @Override
   public void log(String loggerClassName, String tag, Level level, Throwable exception, MessageFormatter formatter, Object obj, Object... arguments) {
      for (int i = 0; i < this.loggingProviders.length; i++) {
         this.loggingProviders[i].log(loggerClassName, tag, level, exception, formatter, obj, arguments);
      }
   }

   @Override
   public void shutdown() throws InterruptedException {
      for (int i = 0; i < this.loggingProviders.length; i++) {
         this.loggingProviders[i].shutdown();
      }
   }

   private static ContextProvider createContextProvider(Collection<LoggingProvider> loggingProviders) {
      Collection<ContextProvider> contextProviders = new ArrayList<>(loggingProviders.size());

      for (LoggingProvider loggingProvider : loggingProviders) {
         contextProviders.add(loggingProvider.getContextProvider());
      }

      return new BundleContextProvider(contextProviders);
   }

   List<LoggingProvider> getLoggingProviders() {
      return Arrays.asList(this.loggingProviders);
   }
}
