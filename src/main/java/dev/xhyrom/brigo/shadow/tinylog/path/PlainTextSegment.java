package dev.xhyrom.brigo.shadow.tinylog.path;

import dev.xhyrom.brigo.shadow.tinylog.runtime.Timestamp;

final class PlainTextSegment implements Segment {
   private final String text;

   PlainTextSegment(String text) {
      this.text = text;
   }

   @Override
   public String getStaticText() {
      return this.text;
   }

   @Override
   public boolean validateToken(String token) {
      return this.text.equals(token);
   }

   @Override
   public String createToken(String prefix, Timestamp timestamp) {
      return this.text;
   }
}
