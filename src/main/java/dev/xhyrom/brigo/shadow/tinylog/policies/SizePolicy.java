package dev.xhyrom.brigo.shadow.tinylog.policies;

import java.io.File;
import java.util.Locale;

public final class SizePolicy implements Policy {
   private static final long KB = 1024L;
   private static final long MB = 1048576L;
   private static final long GB = 1073741824L;
   private final long maximum;
   private long count;

   public SizePolicy() {
      this(null);
   }

   public SizePolicy(String argument) {
      if (argument != null && !argument.isEmpty()) {
         try {
            this.maximum = parse(argument.toLowerCase(Locale.ROOT));
         } catch (NumberFormatException var3) {
            throw new IllegalArgumentException("Invalid size \"" + argument + "\" for size policy");
         }

         if (this.maximum <= 0L) {
            throw new IllegalArgumentException("Invalid size \"" + argument + "\" for size policy");
         }
      } else {
         throw new IllegalArgumentException("No maximum size defined for size policy");
      }
   }

   @Override
   public boolean continueExistingFile(String path) {
      File file = new File(path);
      this.count = file.length();
      return this.count <= this.maximum;
   }

   @Override
   public boolean continueCurrentFile(byte[] entry) {
      this.count += entry.length;
      return this.count <= this.maximum;
   }

   @Override
   public void reset() {
      this.count = 0L;
   }

   private static long parse(String argument) throws NumberFormatException {
      if (argument.endsWith("gb")) {
         return Long.parseLong(argument.substring(0, argument.length() - "gb".length()).trim()) * 1073741824L;
      } else if (argument.endsWith("mb")) {
         return Long.parseLong(argument.substring(0, argument.length() - "mb".length()).trim()) * 1048576L;
      } else if (argument.endsWith("kb")) {
         return Long.parseLong(argument.substring(0, argument.length() - "kb".length()).trim()) * 1024L;
      } else {
         return argument.endsWith("bytes")
            ? Long.parseLong(argument.substring(0, argument.length() - "bytes".length()).trim())
            : Long.parseLong(argument.trim());
      }
   }
}
