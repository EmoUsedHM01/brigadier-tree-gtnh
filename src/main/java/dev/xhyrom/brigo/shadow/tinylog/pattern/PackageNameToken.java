package dev.xhyrom.brigo.shadow.tinylog.pattern;

import dev.xhyrom.brigo.shadow.tinylog.core.LogEntry;
import dev.xhyrom.brigo.shadow.tinylog.core.LogEntryValue;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Collection;
import java.util.Collections;

final class PackageNameToken implements Token {
   @Override
   public Collection<LogEntryValue> getRequiredLogEntryValues() {
      return Collections.singleton(LogEntryValue.CLASS);
   }

   @Override
   public void render(LogEntry logEntry, StringBuilder builder) {
      String packageName = getPackage(logEntry.getClassName());
      if (packageName != null) {
         builder.append(packageName);
      }
   }

   @Override
   public void apply(LogEntry logEntry, PreparedStatement statement, int index) throws SQLException {
      statement.setString(index, getPackage(logEntry.getClassName()));
   }

   private static String getPackage(String fullyQualifiedClassName) {
      if (fullyQualifiedClassName == null) {
         return null;
      } else {
         int dotIndex = fullyQualifiedClassName.lastIndexOf(46);
         return dotIndex == -1 ? null : fullyQualifiedClassName.substring(0, dotIndex);
      }
   }
}
