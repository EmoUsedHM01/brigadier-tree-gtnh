package dev.xhyrom.brigo.shadow.tinylog.path;

import dev.xhyrom.brigo.shadow.tinylog.policies.DynamicPolicy;
import dev.xhyrom.brigo.shadow.tinylog.runtime.Timestamp;

public class DynamicSegment implements Segment {
   private static final Object mutex = new Object();
   private static boolean created;
   private static String text;

   DynamicSegment(String defaultValue) {
      synchronized (mutex) {
         if (text == null) {
            text = defaultValue;
         }
      }
   }

   public static String getText() {
      synchronized (mutex) {
         return text;
      }
   }

   public static void setText(String text) {
      synchronized (mutex) {
         if (DynamicSegment.text == null || !DynamicSegment.text.equals(text)) {
            DynamicSegment.text = text;
            if (created) {
               DynamicPolicy.setReset();
            }
         }
      }
   }

   @Override
   public String getStaticText() {
      synchronized (mutex) {
         created = true;
         return text;
      }
   }

   @Override
   public boolean validateToken(String token) {
      synchronized (mutex) {
         return text != null && text.equals(token);
      }
   }

   @Override
   public String createToken(String prefix, Timestamp timestamp) {
      return this.getStaticText();
   }
}
