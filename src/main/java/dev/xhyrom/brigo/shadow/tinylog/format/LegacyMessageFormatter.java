package dev.xhyrom.brigo.shadow.tinylog.format;

public class LegacyMessageFormatter extends AbstractMessageFormatter {
   @Override
   public String format(String message, Object[] arguments) {
      int length = message.length();
      StringBuilder builder = new StringBuilder(length + 32);
      int argumentIndex = 0;

      for (int index = 0; index < length; index++) {
         char character = message.charAt(index);
         if (character == '{' && index + 1 < length && message.charAt(index + 1) == '}' && argumentIndex < arguments.length) {
            builder.append(resolve(arguments[argumentIndex++]));
            index++;
         } else {
            builder.append(character);
         }
      }

      return builder.toString();
   }
}
