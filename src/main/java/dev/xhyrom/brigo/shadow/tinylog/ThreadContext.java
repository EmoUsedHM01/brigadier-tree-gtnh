package dev.xhyrom.brigo.shadow.tinylog;

import dev.xhyrom.brigo.shadow.tinylog.provider.ContextProvider;
import dev.xhyrom.brigo.shadow.tinylog.provider.ProviderRegistry;
import java.util.Map;

public final class ThreadContext {
   private static final ContextProvider provider = ProviderRegistry.getLoggingProvider().getContextProvider();

   private ThreadContext() {
   }

   public static Map<String, String> getMapping() {
      return provider.getMapping();
   }

   public static String get(String key) {
      return provider.get(key);
   }

   public static void put(String key, Object value) {
      provider.put(key, value);
   }

   public static void remove(String key) {
      provider.remove(key);
   }

   public static void clear() {
      provider.clear();
   }
}
