package dev.xhyrom.brigo.shadow.tinylog.format;

import dev.xhyrom.brigo.shadow.tinylog.Level;
import dev.xhyrom.brigo.shadow.tinylog.provider.InternalLogger;
import java.util.IllegalFormatException;
import java.util.Locale;

public class PrintfStyleFormatter extends AbstractMessageFormatter {
   private final Locale locale;

   public PrintfStyleFormatter(Locale locale) {
      this.locale = locale;
   }

   @Override
   public String format(String message, Object[] arguments) {
      try {
         return String.format(this.locale, message, resolve(arguments));
      } catch (IllegalFormatException var4) {
         InternalLogger.log(Level.WARN, var4, "Illegal printf format message '" + message + "'");
         return message;
      }
   }
}
