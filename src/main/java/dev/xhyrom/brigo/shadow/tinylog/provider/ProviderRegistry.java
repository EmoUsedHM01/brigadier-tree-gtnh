package dev.xhyrom.brigo.shadow.tinylog.provider;

import dev.xhyrom.brigo.shadow.tinylog.Level;
import dev.xhyrom.brigo.shadow.tinylog.configuration.Configuration;
import dev.xhyrom.brigo.shadow.tinylog.configuration.ServiceLoader;
import dev.xhyrom.brigo.shadow.tinylog.runtime.RuntimeProvider;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public final class ProviderRegistry {
   private static final String PROVIDER_PROPERTY = "provider";
   private static final String NOP_PROVIDER_NAME = "nop";
   private static final LoggingProvider loggingProvider = loadLoggingProvider();

   private ProviderRegistry() {
   }

   public static LoggingProvider getLoggingProvider() {
      return loggingProvider;
   }

   public static List<LoggingProvider> getLoggingProviders() {
      return loggingProvider instanceof BundleLoggingProvider
         ? ((BundleLoggingProvider)loggingProvider).getLoggingProviders()
         : Collections.singletonList(loggingProvider);
   }

   private static LoggingProvider loadLoggingProvider() {
      if (RuntimeProvider.getProcessId() == Long.MIN_VALUE) {
         java.util.ServiceLoader.load(LoggingProvider.class);
      }

      ServiceLoader<LoggingProvider> loader = new ServiceLoader<>(LoggingProvider.class);
      String name = Configuration.get("provider");
      if (name == null) {
         Collection<LoggingProvider> providers = loader.createAll();
         switch (providers.size()) {
            case 0:
               InternalLogger.log(Level.WARN, "No logging framework implementation found in classpath. Add tinylog-impl.jar for outputting log entries.");
               return new NopLoggingProvider();
            case 1:
               return providers.iterator().next();
            default:
               return new BundleLoggingProvider(providers);
         }
      } else if ("nop".equalsIgnoreCase(name)) {
         return new NopLoggingProvider();
      } else {
         String[] nameItems = name.trim().split(",");
         Collection<LoggingProvider> providers = new ArrayList<>(nameItems.length);

         for (String nameItem : nameItems) {
            nameItem = nameItem.trim();
            if (nameItem.isEmpty()) {
               InternalLogger.log(Level.WARN, "Requested logging provider 'empty string' will be ignored.");
            } else {
               LoggingProvider provider = loader.create(nameItem);
               if (provider == null) {
                  InternalLogger.log(Level.ERROR, "Requested logging provider '" + nameItem + "' is not available.");
               } else {
                  providers.add(provider);
               }
            }
         }

         if (providers.size() == 0) {
            InternalLogger.log(Level.ERROR, "Requested logging provider '" + name + "' is not available. Logging will be disabled.");
            return new NopLoggingProvider();
         } else {
            return (LoggingProvider)(providers.size() == 1 ? providers.iterator().next() : new BundleLoggingProvider(providers));
         }
      }
   }
}
