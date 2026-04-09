package dev.xhyrom.brigo.shadow.tinylog.converters;

public interface FileConverter {
   String getBackupSuffix();

   void open(String var1);

   byte[] write(byte[] var1);

   void close();

   void shutdown() throws InterruptedException;
}
