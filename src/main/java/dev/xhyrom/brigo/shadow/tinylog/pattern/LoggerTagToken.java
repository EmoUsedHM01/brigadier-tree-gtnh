package dev.xhyrom.brigo.shadow.tinylog.pattern;

import dev.xhyrom.brigo.shadow.tinylog.core.LogEntry;
import dev.xhyrom.brigo.shadow.tinylog.core.LogEntryValue;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Collection;
import java.util.Collections;

final class LoggerTagToken implements Token {
   private static final String DEFAULT_EMPTY_TAG = "";
   private final String empty;

   LoggerTagToken() {
      this.empty = "";
   }

   LoggerTagToken(String empty) {
      this.empty = empty;
   }

   @Override
   public Collection<LogEntryValue> getRequiredLogEntryValues() {
      return Collections.singleton(LogEntryValue.TAG);
   }

   @Override
   public void render(LogEntry logEntry, StringBuilder builder) {
      String tag = logEntry.getTag();
      if (tag == null) {
         builder.append(this.empty);
      } else {
         builder.append(tag);
      }
   }

   @Override
   public void apply(LogEntry logEntry, PreparedStatement statement, int index) throws SQLException {
      String tag = logEntry.getTag();
      if (tag == null) {
         statement.setString(index, "".equals(this.empty) ? null : this.empty);
      } else {
         statement.setString(index, tag);
      }
   }
}
