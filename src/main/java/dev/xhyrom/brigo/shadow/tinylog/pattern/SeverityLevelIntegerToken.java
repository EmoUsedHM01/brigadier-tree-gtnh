package dev.xhyrom.brigo.shadow.tinylog.pattern;

import dev.xhyrom.brigo.shadow.tinylog.Level;
import dev.xhyrom.brigo.shadow.tinylog.core.LogEntry;
import dev.xhyrom.brigo.shadow.tinylog.core.LogEntryValue;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Collection;
import java.util.Collections;

final class SeverityLevelIntegerToken implements Token {
   private static final int LEVEL_COUNT = Level.OFF.ordinal();

   @Override
   public Collection<LogEntryValue> getRequiredLogEntryValues() {
      return Collections.singleton(LogEntryValue.LEVEL);
   }

   @Override
   public void render(LogEntry logEntry, StringBuilder builder) {
      builder.append(this.getReverseOfOrdinalAsLevelValue(logEntry));
   }

   @Override
   public void apply(LogEntry logEntry, PreparedStatement statement, int index) throws SQLException {
      statement.setInt(index, this.getReverseOfOrdinalAsLevelValue(logEntry));
   }

   private int getReverseOfOrdinalAsLevelValue(LogEntry logEntry) {
      return LEVEL_COUNT - logEntry.getLevel().ordinal();
   }
}
