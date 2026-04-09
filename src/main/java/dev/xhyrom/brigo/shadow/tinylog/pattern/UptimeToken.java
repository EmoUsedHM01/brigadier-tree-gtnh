package dev.xhyrom.brigo.shadow.tinylog.pattern;

import dev.xhyrom.brigo.shadow.tinylog.core.LogEntry;
import dev.xhyrom.brigo.shadow.tinylog.core.LogEntryValue;
import dev.xhyrom.brigo.shadow.tinylog.runtime.RuntimeProvider;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

final class UptimeToken implements Token {
   private static final String DEFAULT_PATTERN = "HH:mm:ss";
   private static final long DECIMAL_BASE = 10L;
   private static final long MAX_FRACTION_DIGITS = 9L;
   private static final long MAX_SECOND = 60L;
   private static final long MAX_MINUTE = 60L;
   private static final long MAX_HOUR = 24L;
   private static final long SECOND_IN_NANOS = 1000000000L;
   private static final long MINUTE_IN_NANOS = 60000000000L;
   private static final long HOUR_IN_NANOS = 3600000000000L;
   private static final long DAY_IN_NANOS = 86400000000000L;
   private final boolean formatted;
   private final List<UptimeToken.Segment> segments;

   UptimeToken() {
      this.formatted = false;
      this.segments = parse("HH:mm:ss");
   }

   UptimeToken(String pattern) {
      this.formatted = true;
      this.segments = parse(pattern);
   }

   @Override
   public Collection<LogEntryValue> getRequiredLogEntryValues() {
      return Collections.singletonList(LogEntryValue.DATE);
   }

   @Override
   public void render(LogEntry logEntry, StringBuilder builder) {
      long nanoseconds = logEntry.getTimestamp().calcDifferenceInNanoseconds(RuntimeProvider.getStartTime());
      this.format(builder, nanoseconds);
   }

   @Override
   public void apply(LogEntry logEntry, PreparedStatement statement, int index) throws SQLException {
      long nanoseconds = logEntry.getTimestamp().calcDifferenceInNanoseconds(RuntimeProvider.getStartTime());
      if (this.formatted) {
         StringBuilder builder = new StringBuilder();
         this.format(builder, nanoseconds);
         statement.setString(index, builder.toString());
      } else {
         statement.setLong(index, nanoseconds);
      }
   }

   private static List<UptimeToken.Segment> parse(String pattern) {
      List<UptimeToken.Segment> segments = new ArrayList<>();
      long maxDivisor = 1L;

      for (int i = 0; i < pattern.length(); i++) {
         char character = pattern.charAt(i);
         int length = count(pattern, i, character);
         switch (character) {
            case '\'':
               int end = pattern.indexOf(39, i + 1);
               if (end == -1) {
                  segments.add(new UptimeToken.StringSegment("'"));
               } else if (end == i + 1) {
                  segments.add(new UptimeToken.StringSegment("'"));
                  i++;
               } else {
                  segments.add(new UptimeToken.StringSegment(pattern.substring(i + 1, end)));
                  i = end;
               }
               break;
            case 'H':
               segments.add(new UptimeToken.TimeSegment(length, 3600000000000L, 24L));
               maxDivisor = Math.max(maxDivisor, 3600000000000L);
               i += length - 1;
               break;
            case 'S':
               long divisor = (long)Math.pow(10.0, Math.max(0L, 9L - length));
               long modulo = (long)Math.pow(10.0, Math.min(9L, (long)length));
               segments.add(new UptimeToken.TimeSegment(length, divisor, modulo));
               maxDivisor = Math.max(maxDivisor, divisor);
               i += length - 1;
               break;
            case 'd':
               segments.add(new UptimeToken.TimeSegment(length, 86400000000000L, 0L));
               maxDivisor = Math.max(maxDivisor, 86400000000000L);
               i += length - 1;
               break;
            case 'm':
               segments.add(new UptimeToken.TimeSegment(length, 60000000000L, 60L));
               maxDivisor = Math.max(maxDivisor, 60000000000L);
               i += length - 1;
               break;
            case 's':
               segments.add(new UptimeToken.TimeSegment(length, 1000000000L, 60L));
               maxDivisor = Math.max(maxDivisor, 1000000000L);
               i += length - 1;
               break;
            default:
               segments.add(new UptimeToken.StringSegment(Character.toString(character)));
         }
      }

      for (int i = 0; i < segments.size(); i++) {
         UptimeToken.Segment segment = segments.get(i);
         if (segment instanceof UptimeToken.TimeSegment) {
            UptimeToken.TimeSegment timeSegment = (UptimeToken.TimeSegment)segment;
            if (timeSegment.divisor == maxDivisor) {
               segments.set(i, new UptimeToken.TimeSegment(timeSegment.digits, timeSegment.divisor, 0L));
            }
         }
      }

      return segments;
   }

   private static int count(String pattern, int start, char character) {
      int index = start;

      while (index < pattern.length() && pattern.charAt(index) == character) {
         index++;
      }

      return index - start;
   }

   private void format(StringBuilder builder, long nanoseconds) {
      for (UptimeToken.Segment segment : this.segments) {
         segment.render(builder, nanoseconds);
      }
   }

   private interface Segment {
      void render(StringBuilder var1, long var2);
   }

   private static class StringSegment implements UptimeToken.Segment {
      private final String text;

      StringSegment(String text) {
         this.text = text;
      }

      @Override
      public void render(StringBuilder builder, long nanoseconds) {
         builder.append(this.text);
      }
   }

   private static class TimeSegment implements UptimeToken.Segment {
      private final int digits;
      private final long divisor;
      private final long modulus;

      TimeSegment(int digits, long divisor, long modulus) {
         this.digits = digits;
         this.divisor = divisor;
         this.modulus = modulus;
      }

      @Override
      public void render(StringBuilder builder, long nanoseconds) {
         long result = nanoseconds / this.divisor;
         if (this.modulus > 0L) {
            result %= this.modulus;
         }

         String rendered = Long.toString(result);

         for (int i = 0; i < this.digits - rendered.length(); i++) {
            builder.append('0');
         }

         builder.append(rendered);
      }
   }
}
