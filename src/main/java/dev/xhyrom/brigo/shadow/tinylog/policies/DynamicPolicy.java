package dev.xhyrom.brigo.shadow.tinylog.policies;

import dev.xhyrom.brigo.shadow.tinylog.Level;
import dev.xhyrom.brigo.shadow.tinylog.provider.InternalLogger;

public final class DynamicPolicy implements Policy {
   private static volatile boolean reset;

   public DynamicPolicy() {
      this(null);
   }

   public DynamicPolicy(String argument) {
      if (argument != null) {
         InternalLogger.log(Level.WARN, "Dynamic policy does not support arguments");
      }
   }

   @Override
   public boolean continueExistingFile(String path) {
      return true;
   }

   @Override
   public boolean continueCurrentFile(byte[] entry) {
      return !reset;
   }

   @Override
   public void reset() {
      reset = false;
   }

   public static void setReset() {
      reset = true;
   }
}
