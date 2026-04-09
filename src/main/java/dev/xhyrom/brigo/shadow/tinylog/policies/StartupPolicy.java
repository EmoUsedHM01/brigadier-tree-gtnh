package dev.xhyrom.brigo.shadow.tinylog.policies;

import dev.xhyrom.brigo.shadow.tinylog.Level;
import dev.xhyrom.brigo.shadow.tinylog.provider.InternalLogger;

public final class StartupPolicy implements Policy {
   public StartupPolicy() {
      this(null);
   }

   public StartupPolicy(String argument) {
      if (argument != null) {
         InternalLogger.log(Level.WARN, "Startup policy does not support arguments");
      }
   }

   @Override
   public boolean continueExistingFile(String path) {
      return false;
   }

   @Override
   public boolean continueCurrentFile(byte[] entry) {
      return true;
   }

   @Override
   public void reset() {
   }
}
