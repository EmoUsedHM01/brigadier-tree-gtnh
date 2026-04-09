package dev.xhyrom.brigo.shadow.tinylog.pattern;

import dev.xhyrom.brigo.shadow.tinylog.core.LogEntry;
import dev.xhyrom.brigo.shadow.tinylog.core.LogEntryValue;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Collection;
import java.util.Collections;

final class SimpleClassNameToken implements Token {
   @Override
   public Collection<LogEntryValue> getRequiredLogEntryValues() {
      return Collections.singleton(LogEntryValue.CLASS);
   }

   @Override
   public void render(LogEntry logEntry, StringBuilder builder) {
      builder.append(getSimpleClassName(logEntry.getClassName()));
   }

   @Override
   public void apply(LogEntry logEntry, PreparedStatement statement, int index) throws SQLException {
      statement.setString(index, getSimpleClassName(logEntry.getClassName()));
   }

   private static String getSimpleClassName(String fullyQualifiedClassName) {
      if (fullyQualifiedClassName == null) {
         return null;
      } else {
         int dotIndex = fullyQualifiedClassName.lastIndexOf(46);
         return dotIndex < 0 ? fullyQualifiedClassName : fullyQualifiedClassName.substring(dotIndex + 1);
      }
   }
}
