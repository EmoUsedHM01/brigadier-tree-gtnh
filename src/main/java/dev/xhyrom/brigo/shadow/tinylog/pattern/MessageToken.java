package dev.xhyrom.brigo.shadow.tinylog.pattern;

import dev.xhyrom.brigo.shadow.tinylog.core.LogEntry;
import dev.xhyrom.brigo.shadow.tinylog.core.LogEntryValue;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Collection;
import java.util.Collections;

final class MessageToken implements Token {
   private static final String NEW_LINE = System.getProperty("line.separator");

   @Override
   public Collection<LogEntryValue> getRequiredLogEntryValues() {
      return Collections.singleton(LogEntryValue.MESSAGE);
   }

   @Override
   public void render(LogEntry logEntry, StringBuilder builder) {
      String message = logEntry.getMessage();
      if (message != null) {
         int cartridgeReturn = message.indexOf(13);
         int lineFeed = message.indexOf(10);
         int position = 0;

         while (true) {
            while (cartridgeReturn < 0 || lineFeed >= 0 && cartridgeReturn >= lineFeed) {
               if (lineFeed < 0) {
                  builder.append(message, position, message.length());
                  return;
               }

               if (position == 0 || message.charAt(position - 1) != '\r') {
                  builder.append(message, position, lineFeed);
                  builder.append(NEW_LINE);
               }

               position = lineFeed + 1;
               lineFeed = message.indexOf(10, position);
            }

            builder.append(message, position, cartridgeReturn);
            builder.append(NEW_LINE);
            position = cartridgeReturn + 1;
            cartridgeReturn = message.indexOf(13, position);
         }
      }
   }

   @Override
   public void apply(LogEntry logEntry, PreparedStatement statement, int index) throws SQLException {
      statement.setString(index, logEntry.getMessage());
   }
}
