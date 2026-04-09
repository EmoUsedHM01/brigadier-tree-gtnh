package dev.xhyrom.brigo.shadow.tinylog.path;

import dev.xhyrom.brigo.shadow.tinylog.runtime.Timestamp;
import java.io.File;

final class CountSegment implements Segment {
   @Override
   public String getStaticText() {
      return null;
   }

   @Override
   public String createToken(String prefix, Timestamp timestamp) {
      int separator = Math.max(prefix.lastIndexOf(File.separatorChar), prefix.lastIndexOf(47));
      File directory;
      String filePrefix;
      if (separator == -1) {
         directory = new File("").getAbsoluteFile();
         filePrefix = prefix;
      } else {
         directory = new File(prefix.substring(0, separator));
         filePrefix = separator == prefix.length() - 1 ? "" : prefix.substring(separator + 1);
      }

      long count = 0L;
      if (directory.isDirectory()) {
         String[] entries = directory.list();
         if (entries != null) {
            for (String entry : entries) {
               if (entry.startsWith(filePrefix)) {
                  Long foundCount = parseDigits(entry, filePrefix.length());
                  if (foundCount != null && foundCount + 1L > count) {
                     count = foundCount + 1L;
                  }
               }
            }
         }
      }

      return Long.toString(count);
   }

   @Override
   public boolean validateToken(String token) {
      try {
         Long.parseLong(token);
         return true;
      } catch (NumberFormatException var3) {
         return false;
      }
   }

   private static Long parseDigits(String text, int start) {
      for (int i = start; i < text.length(); i++) {
         char character = text.charAt(i);
         if (character < '0' || character > '9') {
            return parseLong(text.substring(start, i));
         }
      }

      return parseLong(text.substring(start));
   }

   private static Long parseLong(String text) {
      if (text.length() == 0) {
         return null;
      } else {
         try {
            return Long.parseLong(text);
         } catch (NumberFormatException var2) {
            return null;
         }
      }
   }
}
