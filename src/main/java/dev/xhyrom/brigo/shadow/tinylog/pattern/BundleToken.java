package dev.xhyrom.brigo.shadow.tinylog.pattern;

import dev.xhyrom.brigo.shadow.tinylog.core.LogEntry;
import dev.xhyrom.brigo.shadow.tinylog.core.LogEntryValue;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Collection;
import java.util.EnumSet;

final class BundleToken implements Token {
   private final Token[] tokens;

   BundleToken(Collection<Token> tokens) {
      this.tokens = tokens.toArray(new Token[0]);
   }

   @Override
   public Collection<LogEntryValue> getRequiredLogEntryValues() {
      Collection<LogEntryValue> values = EnumSet.noneOf(LogEntryValue.class);

      for (Token token : this.tokens) {
         values.addAll(token.getRequiredLogEntryValues());
      }

      return values;
   }

   @Override
   public void render(LogEntry logEntry, StringBuilder builder) {
      for (int i = 0; i < this.tokens.length; i++) {
         this.tokens[i].render(logEntry, builder);
      }
   }

   @Override
   public void apply(LogEntry logEntry, PreparedStatement statement, int index) throws SQLException {
      StringBuilder builder = new StringBuilder();
      this.render(logEntry, builder);
      statement.setString(index, builder.toString());
   }
}
