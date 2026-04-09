package dev.xhyrom.brigo.shadow.tinylog.provider;

import dev.xhyrom.brigo.shadow.tinylog.Level;
import dev.xhyrom.brigo.shadow.tinylog.format.MessageFormatter;

public interface LoggingProvider {
   ContextProvider getContextProvider();

   Level getMinimumLevel();

   Level getMinimumLevel(String var1);

   boolean isEnabled(int var1, String var2, Level var3);

   boolean isEnabled(String var1, String var2, Level var3);

   void log(int var1, String var2, Level var3, Throwable var4, MessageFormatter var5, Object var6, Object... var7);

   void log(String var1, String var2, Level var3, Throwable var4, MessageFormatter var5, Object var6, Object... var7);

   void shutdown() throws InterruptedException;
}
