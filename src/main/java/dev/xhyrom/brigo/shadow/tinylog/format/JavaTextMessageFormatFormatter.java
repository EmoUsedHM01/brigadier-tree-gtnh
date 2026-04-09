package dev.xhyrom.brigo.shadow.tinylog.format;

import dev.xhyrom.brigo.shadow.tinylog.Level;
import dev.xhyrom.brigo.shadow.tinylog.provider.InternalLogger;
import java.text.MessageFormat;
import java.util.Locale;

public class JavaTextMessageFormatFormatter extends AbstractMessageFormatter {
   private final Locale locale;

   public JavaTextMessageFormatFormatter(Locale locale) {
      this.locale = locale;
   }

   @Override
   public String format(String message, Object[] arguments) {
      try {
         return new MessageFormat(message, this.locale).format(resolve(arguments));
      } catch (IllegalArgumentException var4) {
         InternalLogger.log(Level.WARN, var4, "Illegal message format pattern '" + message + "'");
         return message;
      }
   }
}
