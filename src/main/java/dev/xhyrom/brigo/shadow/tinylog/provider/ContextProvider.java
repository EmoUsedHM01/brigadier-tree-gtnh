package dev.xhyrom.brigo.shadow.tinylog.provider;

import java.util.Map;

public interface ContextProvider {
   Map<String, String> getMapping();

   String get(String var1);

   void put(String var1, Object var2);

   void remove(String var1);

   void clear();
}
