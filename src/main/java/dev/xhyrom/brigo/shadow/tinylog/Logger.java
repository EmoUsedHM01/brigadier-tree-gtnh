package dev.xhyrom.brigo.shadow.tinylog;

import dev.xhyrom.brigo.shadow.tinylog.configuration.Configuration;
import dev.xhyrom.brigo.shadow.tinylog.format.AdvancedMessageFormatter;
import dev.xhyrom.brigo.shadow.tinylog.format.MessageFormatter;
import dev.xhyrom.brigo.shadow.tinylog.provider.LoggingProvider;
import dev.xhyrom.brigo.shadow.tinylog.provider.ProviderRegistry;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public final class Logger {
   private static final int STACKTRACE_DEPTH = 2;
   private static final MessageFormatter formatter = new AdvancedMessageFormatter(Configuration.getLocale(), Configuration.isEscapingEnabled());
   private static final LoggingProvider provider = ProviderRegistry.getLoggingProvider();
   private static final boolean MINIMUM_LEVEL_COVERS_TRACE = isCoveredByMinimumLevel(Level.TRACE);
   private static final boolean MINIMUM_LEVEL_COVERS_DEBUG = isCoveredByMinimumLevel(Level.DEBUG);
   private static final boolean MINIMUM_LEVEL_COVERS_INFO = isCoveredByMinimumLevel(Level.INFO);
   private static final boolean MINIMUM_LEVEL_COVERS_WARN = isCoveredByMinimumLevel(Level.WARN);
   private static final boolean MINIMUM_LEVEL_COVERS_ERROR = isCoveredByMinimumLevel(Level.ERROR);
   private static final TaggedLogger instance = new TaggedLogger((String)null);
   private static final ConcurrentMap<Set<String>, TaggedLogger> loggers = new ConcurrentHashMap<>();

   private Logger() {
   }

   public static TaggedLogger tag(String tag) {
      return tag != null && !tag.isEmpty() ? tags(tag) : instance;
   }

   public static TaggedLogger tags(String... tags) {
      if (tags != null && tags.length != 0) {
         Set<String> tagsSet = toUnmodifiableTagsSet(tags);
         TaggedLogger logger = loggers.get(tagsSet);
         if (logger == null) {
            logger = new TaggedLogger(tagsSet);
            TaggedLogger existing = loggers.putIfAbsent(tagsSet, logger);
            return existing == null ? logger : existing;
         } else {
            return logger;
         }
      } else {
         return instance;
      }
   }

   private static Set<String> toUnmodifiableTagsSet(String... tags) {
      Set<String> set = new HashSet<>();

      for (String entry : tags) {
         if (entry != null && !entry.isEmpty()) {
            set.add(entry);
         } else {
            set.add(null);
         }
      }

      return Collections.unmodifiableSet(set);
   }

   public static boolean isTraceEnabled() {
      return MINIMUM_LEVEL_COVERS_TRACE && provider.isEnabled(2, null, Level.TRACE);
   }

   public static void trace(Object message) {
      if (MINIMUM_LEVEL_COVERS_TRACE) {
         provider.log(2, null, Level.TRACE, null, null, message, (Object[])null);
      }
   }

   public static void trace(Supplier<?> message) {
      if (MINIMUM_LEVEL_COVERS_TRACE) {
         provider.log(2, null, Level.TRACE, null, null, message, (Object[])null);
      }
   }

   public static void trace(String message, Object... arguments) {
      if (MINIMUM_LEVEL_COVERS_TRACE) {
         provider.log(2, null, Level.TRACE, null, formatter, message, arguments);
      }
   }

   public static void trace(String message, Supplier<?>... arguments) {
      if (MINIMUM_LEVEL_COVERS_TRACE) {
         provider.log(2, null, Level.TRACE, null, formatter, message, arguments);
      }
   }

   public static void trace(Throwable exception) {
      if (MINIMUM_LEVEL_COVERS_TRACE) {
         provider.log(2, null, Level.TRACE, exception, null, null, (Object[])null);
      }
   }

   public static void trace(Throwable exception, String message) {
      if (MINIMUM_LEVEL_COVERS_TRACE) {
         provider.log(2, null, Level.TRACE, exception, null, message, (Object[])null);
      }
   }

   public static void trace(Throwable exception, Supplier<String> message) {
      if (MINIMUM_LEVEL_COVERS_TRACE) {
         provider.log(2, null, Level.TRACE, exception, null, message, (Object[])null);
      }
   }

   public static void trace(Throwable exception, String message, Object... arguments) {
      if (MINIMUM_LEVEL_COVERS_TRACE) {
         provider.log(2, null, Level.TRACE, exception, formatter, message, arguments);
      }
   }

   public static void trace(Throwable exception, String message, Supplier<?>... arguments) {
      if (MINIMUM_LEVEL_COVERS_TRACE) {
         provider.log(2, null, Level.TRACE, exception, formatter, message, arguments);
      }
   }

   public static boolean isDebugEnabled() {
      return MINIMUM_LEVEL_COVERS_DEBUG && provider.isEnabled(2, null, Level.DEBUG);
   }

   public static void debug(Object message) {
      if (MINIMUM_LEVEL_COVERS_DEBUG) {
         provider.log(2, null, Level.DEBUG, null, null, message, (Object[])null);
      }
   }

   public static void debug(Supplier<?> message) {
      if (MINIMUM_LEVEL_COVERS_DEBUG) {
         provider.log(2, null, Level.DEBUG, null, null, message, (Object[])null);
      }
   }

   public static void debug(String message, Object... arguments) {
      if (MINIMUM_LEVEL_COVERS_DEBUG) {
         provider.log(2, null, Level.DEBUG, null, formatter, message, arguments);
      }
   }

   public static void debug(String message, Supplier<?>... arguments) {
      if (MINIMUM_LEVEL_COVERS_DEBUG) {
         provider.log(2, null, Level.DEBUG, null, formatter, message, arguments);
      }
   }

   public static void debug(Throwable exception) {
      if (MINIMUM_LEVEL_COVERS_DEBUG) {
         provider.log(2, null, Level.DEBUG, exception, null, null, (Object[])null);
      }
   }

   public static void debug(Throwable exception, String message) {
      if (MINIMUM_LEVEL_COVERS_DEBUG) {
         provider.log(2, null, Level.DEBUG, exception, null, message, (Object[])null);
      }
   }

   public static void debug(Throwable exception, Supplier<String> message) {
      if (MINIMUM_LEVEL_COVERS_DEBUG) {
         provider.log(2, null, Level.DEBUG, exception, null, message, (Object[])null);
      }
   }

   public static void debug(Throwable exception, String message, Object... arguments) {
      if (MINIMUM_LEVEL_COVERS_DEBUG) {
         provider.log(2, null, Level.DEBUG, exception, formatter, message, arguments);
      }
   }

   public static void debug(Throwable exception, String message, Supplier<?>... arguments) {
      if (MINIMUM_LEVEL_COVERS_DEBUG) {
         provider.log(2, null, Level.DEBUG, exception, formatter, message, arguments);
      }
   }

   public static boolean isInfoEnabled() {
      return MINIMUM_LEVEL_COVERS_INFO && provider.isEnabled(2, null, Level.INFO);
   }

   public static void info(Object message) {
      if (MINIMUM_LEVEL_COVERS_INFO) {
         provider.log(2, null, Level.INFO, null, null, message, (Object[])null);
      }
   }

   public static void info(Supplier<?> message) {
      if (MINIMUM_LEVEL_COVERS_INFO) {
         provider.log(2, null, Level.INFO, null, null, message, (Object[])null);
      }
   }

   public static void info(String message, Object... arguments) {
      if (MINIMUM_LEVEL_COVERS_INFO) {
         provider.log(2, null, Level.INFO, null, formatter, message, arguments);
      }
   }

   public static void info(String message, Supplier<?>... arguments) {
      if (MINIMUM_LEVEL_COVERS_INFO) {
         provider.log(2, null, Level.INFO, null, formatter, message, arguments);
      }
   }

   public static void info(Throwable exception) {
      if (MINIMUM_LEVEL_COVERS_INFO) {
         provider.log(2, null, Level.INFO, exception, null, null, (Object[])null);
      }
   }

   public static void info(Throwable exception, String message) {
      if (MINIMUM_LEVEL_COVERS_INFO) {
         provider.log(2, null, Level.INFO, exception, null, message, (Object[])null);
      }
   }

   public static void info(Throwable exception, Supplier<String> message) {
      if (MINIMUM_LEVEL_COVERS_INFO) {
         provider.log(2, null, Level.INFO, exception, null, message, (Object[])null);
      }
   }

   public static void info(Throwable exception, String message, Object... arguments) {
      if (MINIMUM_LEVEL_COVERS_INFO) {
         provider.log(2, null, Level.INFO, exception, formatter, message, arguments);
      }
   }

   public static void info(Throwable exception, String message, Supplier<?>... arguments) {
      if (MINIMUM_LEVEL_COVERS_INFO) {
         provider.log(2, null, Level.INFO, exception, formatter, message, arguments);
      }
   }

   public static boolean isWarnEnabled() {
      return MINIMUM_LEVEL_COVERS_WARN && provider.isEnabled(2, null, Level.WARN);
   }

   public static void warn(Object message) {
      if (MINIMUM_LEVEL_COVERS_WARN) {
         provider.log(2, null, Level.WARN, null, null, message, (Object[])null);
      }
   }

   public static void warn(Supplier<?> message) {
      if (MINIMUM_LEVEL_COVERS_WARN) {
         provider.log(2, null, Level.WARN, null, null, message, (Object[])null);
      }
   }

   public static void warn(String message, Object... arguments) {
      if (MINIMUM_LEVEL_COVERS_WARN) {
         provider.log(2, null, Level.WARN, null, formatter, message, arguments);
      }
   }

   public static void warn(String message, Supplier<?>... arguments) {
      if (MINIMUM_LEVEL_COVERS_WARN) {
         provider.log(2, null, Level.WARN, null, formatter, message, arguments);
      }
   }

   public static void warn(Throwable exception) {
      if (MINIMUM_LEVEL_COVERS_WARN) {
         provider.log(2, null, Level.WARN, exception, null, null, (Object[])null);
      }
   }

   public static void warn(Throwable exception, String message) {
      if (MINIMUM_LEVEL_COVERS_WARN) {
         provider.log(2, null, Level.WARN, exception, null, message, (Object[])null);
      }
   }

   public static void warn(Throwable exception, Supplier<String> message) {
      if (MINIMUM_LEVEL_COVERS_WARN) {
         provider.log(2, null, Level.WARN, exception, null, message, (Object[])null);
      }
   }

   public static void warn(Throwable exception, String message, Object... arguments) {
      if (MINIMUM_LEVEL_COVERS_WARN) {
         provider.log(2, null, Level.WARN, exception, formatter, message, arguments);
      }
   }

   public static void warn(Throwable exception, String message, Supplier<?>... arguments) {
      if (MINIMUM_LEVEL_COVERS_WARN) {
         provider.log(2, null, Level.WARN, exception, formatter, message, arguments);
      }
   }

   public static boolean isErrorEnabled() {
      return MINIMUM_LEVEL_COVERS_ERROR && provider.isEnabled(2, null, Level.ERROR);
   }

   public static void error(Object message) {
      if (MINIMUM_LEVEL_COVERS_ERROR) {
         provider.log(2, null, Level.ERROR, null, null, message, (Object[])null);
      }
   }

   public static void error(Supplier<?> message) {
      if (MINIMUM_LEVEL_COVERS_ERROR) {
         provider.log(2, null, Level.ERROR, null, null, message, (Object[])null);
      }
   }

   public static void error(String message, Object... arguments) {
      if (MINIMUM_LEVEL_COVERS_ERROR) {
         provider.log(2, null, Level.ERROR, null, formatter, message, arguments);
      }
   }

   public static void error(String message, Supplier<?>... arguments) {
      if (MINIMUM_LEVEL_COVERS_ERROR) {
         provider.log(2, null, Level.ERROR, null, formatter, message, arguments);
      }
   }

   public static void error(Throwable exception) {
      if (MINIMUM_LEVEL_COVERS_ERROR) {
         provider.log(2, null, Level.ERROR, exception, null, null, (Object[])null);
      }
   }

   public static void error(Throwable exception, String message) {
      if (MINIMUM_LEVEL_COVERS_ERROR) {
         provider.log(2, null, Level.ERROR, exception, null, message, (Object[])null);
      }
   }

   public static void error(Throwable exception, Supplier<String> message) {
      if (MINIMUM_LEVEL_COVERS_ERROR) {
         provider.log(2, null, Level.ERROR, exception, null, message, (Object[])null);
      }
   }

   public static void error(Throwable exception, String message, Object... arguments) {
      if (MINIMUM_LEVEL_COVERS_ERROR) {
         provider.log(2, null, Level.ERROR, exception, formatter, message, arguments);
      }
   }

   public static void error(Throwable exception, String message, Supplier<?>... arguments) {
      if (MINIMUM_LEVEL_COVERS_ERROR) {
         provider.log(2, null, Level.ERROR, exception, formatter, message, arguments);
      }
   }

   private static boolean isCoveredByMinimumLevel(Level level) {
      return provider.getMinimumLevel(null).ordinal() <= level.ordinal();
   }

   static {
      loggers.put(toUnmodifiableTagsSet((String)null), instance);
   }
}
