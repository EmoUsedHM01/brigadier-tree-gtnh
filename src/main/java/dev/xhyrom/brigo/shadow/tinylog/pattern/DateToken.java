package dev.xhyrom.brigo.shadow.tinylog.pattern;

import dev.xhyrom.brigo.shadow.tinylog.configuration.Configuration;
import dev.xhyrom.brigo.shadow.tinylog.core.LogEntry;
import dev.xhyrom.brigo.shadow.tinylog.core.LogEntryValue;
import dev.xhyrom.brigo.shadow.tinylog.runtime.RuntimeProvider;
import dev.xhyrom.brigo.shadow.tinylog.runtime.TimestampFormatter;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Collection;
import java.util.Collections;
import java.util.Locale;

final class DateToken implements Token {
   private static final String DEFAULT_DATE_FORMAT_PATTERN = "yyyy-MM-dd HH:mm:ss";
   private static final Locale locale = Configuration.getLocale();
   private final boolean formatted;
   private final TimestampFormatter formatter;

   DateToken() {
      this.formatted = false;
      this.formatter = RuntimeProvider.createTimestampFormatter("yyyy-MM-dd HH:mm:ss", locale);
   }

   DateToken(String pattern) {
      this.formatted = true;
      this.formatter = RuntimeProvider.createTimestampFormatter(pattern, locale);
   }

   @Override
   public Collection<LogEntryValue> getRequiredLogEntryValues() {
      return Collections.singletonList(LogEntryValue.DATE);
   }

   @Override
   public void render(LogEntry logEntry, StringBuilder builder) {
      builder.append(this.formatter.format(logEntry.getTimestamp()));
   }

   @Override
   public void apply(LogEntry logEntry, PreparedStatement statement, int index) throws SQLException {
      if (this.formatted) {
         statement.setString(index, this.formatter.format(logEntry.getTimestamp()));
      } else {
         statement.setTimestamp(index, logEntry.getTimestamp().toSqlTimestamp());
      }
   }
}
