package dev.xhyrom.brigo.shadow.tinylog.policies;

public interface Policy {
   boolean continueExistingFile(String var1);

   boolean continueCurrentFile(byte[] var1);

   void reset();
}
