package dev.xhyrom.brigo.shadow.tinylog.converters;

import dev.xhyrom.brigo.shadow.tinylog.Level;
import dev.xhyrom.brigo.shadow.tinylog.provider.InternalLogger;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.zip.GZIPOutputStream;

final class GzipEncoder implements Runnable {
   static final String FILE_EXTENSION = ".gz";
   private static final int BUFFER_SIZE = 65536;
   private final File sourceFile;
   private final File targetFile;

   GzipEncoder(File file) {
      this.sourceFile = file;
      this.targetFile = new File(file.getAbsolutePath() + ".gz");

      try {
         if (!this.targetFile.createNewFile()) {
            InternalLogger.log(Level.ERROR, "Failed to pre-create file '" + this.targetFile + "'");
         }
      } catch (IOException var3) {
         InternalLogger.log(Level.ERROR, var3, "Failed to pre-create file '" + this.targetFile + "'");
      }
   }

   @Override
   public void run() {
      try {
         FileInputStream fileInputStream = new FileInputStream(this.sourceFile);

         try {
            FileOutputStream fileOutputStream = new FileOutputStream(this.targetFile);

            try {
               GZIPOutputStream gzipOutputStream = new GZIPOutputStream(fileOutputStream, 65536);

               try {
                  byte[] buffer = new byte[65536];

                  int count;
                  while ((count = fileInputStream.read(buffer)) >= 0) {
                     gzipOutputStream.write(buffer, 0, count);
                  }
               } finally {
                  gzipOutputStream.close();
               }
            } finally {
               fileOutputStream.close();
            }
         } finally {
            fileInputStream.close();
         }

         if (!this.sourceFile.delete()) {
            InternalLogger.log(Level.WARN, "Failed to delete original log file '" + this.sourceFile + "'");
         }
      } catch (IOException var24) {
         InternalLogger.log(Level.ERROR, var24, "Failed to compress log file '" + this.sourceFile + "'");
      }
   }
}
