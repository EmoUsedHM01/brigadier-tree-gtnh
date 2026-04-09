package dev.xhyrom.brigo.shadow.tinylog.path;

import dev.xhyrom.brigo.shadow.tinylog.configuration.Configuration;
import dev.xhyrom.brigo.shadow.tinylog.runtime.RuntimeProvider;
import dev.xhyrom.brigo.shadow.tinylog.runtime.Timestamp;
import dev.xhyrom.brigo.shadow.tinylog.runtime.TimestampFormatter;
import java.util.Locale;

final class DateSegment implements Segment {
   private static final Locale locale = Configuration.getLocale();
   private final TimestampFormatter formatter;

   DateSegment(String format) {
      this.formatter = RuntimeProvider.createTimestampFormatter(format, locale);
   }

   @Override
   public String getStaticText() {
      return null;
   }

   @Override
   public boolean validateToken(String token) {
      return this.formatter.isValid(token);
   }

   @Override
   public String createToken(String prefix, Timestamp timestamp) {
      return this.formatter.format(timestamp);
   }
}
