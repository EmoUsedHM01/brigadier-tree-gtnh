package dev.xhyrom.brigo.shadow.tinylog.provider;

import java.util.Collections;
import java.util.Map;

public final class NopContextProvider implements ContextProvider {
   @Override
   public Map<String, String> getMapping() {
      return Collections.emptyMap();
   }

   @Override
   public String get(String key) {
      return null;
   }

   @Override
   public void put(String key, Object value) {
   }

   @Override
   public void remove(String key) {
   }

   @Override
   public void clear() {
   }
}
