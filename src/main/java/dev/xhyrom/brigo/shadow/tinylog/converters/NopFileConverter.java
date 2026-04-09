package dev.xhyrom.brigo.shadow.tinylog.converters;

public final class NopFileConverter implements FileConverter {
   @Override
   public String getBackupSuffix() {
      return null;
   }

   @Override
   public void open(String fileName) {
   }

   @Override
   public byte[] write(byte[] data) {
      return data;
   }

   @Override
   public void close() {
   }

   @Override
   public void shutdown() {
   }
}
