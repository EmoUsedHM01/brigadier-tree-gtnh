package dev.xhyrom.brigo.shadow.tinylog.pattern;

import dev.xhyrom.brigo.shadow.tinylog.Level;
import dev.xhyrom.brigo.shadow.tinylog.configuration.ServiceLoader;
import dev.xhyrom.brigo.shadow.tinylog.provider.InternalLogger;
import dev.xhyrom.brigo.shadow.tinylog.throwable.ThrowableFilter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

public final class FormatPatternParser {
   private static final Pattern SPLIT_PATTERN = Pattern.compile(",");
   private final List<ThrowableFilter> filters;

   public FormatPatternParser(String filters) {
      if (filters == null) {
         this.filters = Collections.emptyList();
      } else {
         this.filters = new ServiceLoader<>(ThrowableFilter.class, String.class).createList(filters);
      }
   }

   public Token parse(String pattern) {
      List<Token> tokens = new ArrayList<>();
      int start = 0;
      int count = 0;

      for (int i = 0; i < pattern.length(); i++) {
         char character = pattern.charAt(i);
         if (character == '{') {
            if (count == 0) {
               if (start < i) {
                  tokens.add(new PlainTextToken(pattern.substring(start, i)));
               }

               start = i;
            }

            count++;
         } else if (character == '}') {
            if (count == 0) {
               InternalLogger.log(Level.ERROR, "Opening curly bracket is missing: '" + pattern + "'");
            } else if (--count == 0) {
               tokens.add(this.parse(pattern.substring(start + 1, i)));
               start = i + 1;
            }
         }
      }

      if (count > 0) {
         InternalLogger.log(Level.ERROR, "Closing curly bracket is missing: '" + pattern + "'");
      }

      int splitIndex = pattern.indexOf(124, start);
      if (splitIndex == -1) {
         tokens.add(this.createPlainToken(pattern.substring(start)));
         return (Token)(tokens.size() == 1 ? tokens.get(0) : new BundleToken(tokens));
      } else {
         String token = pattern.substring(start, splitIndex).trim();
         tokens.add(this.createPlainToken(token));
         String[] styleOptions = SPLIT_PATTERN.split(pattern.substring(splitIndex + 1));
         return styleToken((Token)(tokens.size() == 1 ? tokens.get(0) : new BundleToken(tokens)), styleOptions);
      }
   }

   private Token createPlainToken(String placeholder) {
      int splitIndex = placeholder.indexOf(58);
      Token token;
      if (splitIndex == -1) {
         token = this.createPlainToken(placeholder.trim(), null);
      } else {
         String name = placeholder.substring(0, splitIndex).trim();
         String configuration = placeholder.substring(splitIndex + 1).trim();
         token = this.createPlainToken(name, configuration);
      }

      return (Token)(token == null ? new PlainTextToken(placeholder) : token);
   }

   private Token createPlainToken(String name, String configuration) {
      if (name.equals("date")) {
         return createDateToken(configuration);
      } else if ("timestamp".equals(name)) {
         return new TimestampToken(configuration);
      } else if ("uptime".equals(name)) {
         return configuration == null ? new UptimeToken() : new UptimeToken(configuration);
      } else if ("pid".equals(name)) {
         return new ProcessIdToken();
      } else if ("thread".equals(name)) {
         return new ThreadNameToken();
      } else if ("thread-id".equals(name)) {
         return new ThreadIdToken();
      } else if ("context".equals(name)) {
         return createThreadContextToken(configuration);
      } else if ("class".equals(name)) {
         return new FullClassNameToken();
      } else if ("class-name".equals(name)) {
         return new SimpleClassNameToken();
      } else if ("package".equals(name)) {
         return new PackageNameToken();
      } else if ("method".equals(name)) {
         return new MethodNameToken();
      } else if ("file".equals(name)) {
         return new FileNameToken();
      } else if ("line".equals(name)) {
         return new LineNumberToken();
      } else if ("tag".equals(name)) {
         return configuration == null ? new LoggerTagToken() : new LoggerTagToken(configuration);
      } else if ("level".equals(name)) {
         return new SeverityLevelToken();
      } else if ("level-code".equals(name)) {
         return new SeverityLevelIntegerToken();
      } else if ("message".equals(name)) {
         return new MessageAndExceptionToken(this.filters);
      } else if ("message-only".equals(name)) {
         return new MessageToken();
      } else if ("exception".equals(name)) {
         return new ExceptionToken(this.filters);
      } else if ("opening-curly-bracket".equals(name)) {
         return new PlainTextToken("{");
      } else if ("closing-curly-bracket".equals(name)) {
         return new PlainTextToken("}");
      } else {
         return "pipe".equals(name) ? new PlainTextToken("|") : null;
      }
   }

   private static Token createDateToken(String configuration) {
      if (configuration == null) {
         return new DateToken();
      } else {
         try {
            return new DateToken(configuration);
         } catch (IllegalArgumentException var2) {
            InternalLogger.log(Level.ERROR, "'" + configuration + "' is an invalid date format pattern");
            return new DateToken();
         }
      }
   }

   private static Token createThreadContextToken(String configuration) {
      if (configuration == null) {
         InternalLogger.log(Level.ERROR, "\"{context}\" requires a key");
         return new PlainTextToken("");
      } else {
         int splitIndex = configuration.indexOf(44);
         String key = splitIndex == -1 ? configuration.trim() : configuration.substring(0, splitIndex).trim();
         if (key.isEmpty()) {
            InternalLogger.log(Level.ERROR, "\"{context}\" requires a key");
            return new PlainTextToken("");
         } else {
            String defaultValue = splitIndex == -1 ? null : configuration.substring(splitIndex + 1).trim();
            return defaultValue == null ? new ThreadContextToken(key) : new ThreadContextToken(key, defaultValue);
         }
      }
   }

   private static Token styleToken(Token token, String[] options) {
      Token styledToken = token;

      for (String option : options) {
         int splitIndex = option.indexOf(61);
         if (splitIndex == -1) {
            InternalLogger.log(Level.ERROR, "No value set for '" + option.trim() + "'");
         } else {
            String key = option.substring(0, splitIndex).trim();
            String value = option.substring(splitIndex + 1).trim();

            int number;
            try {
               number = parsePositiveInteger(value);
            } catch (NumberFormatException var12) {
               InternalLogger.log(Level.ERROR, "'" + value + "' is an invalid value for '" + key + "'");
               continue;
            }

            if ("min-size".equals(key)) {
               styledToken = new MinimumSizeToken(styledToken, number);
            } else if ("max-size".equals(key)) {
               styledToken = new MaximumSizeToken(styledToken, number);
            } else if ("size".equals(key)) {
               styledToken = new SizeToken(styledToken, number);
            } else if ("indent".equals(key)) {
               styledToken = new IndentationToken(styledToken, number);
            } else {
               InternalLogger.log(Level.ERROR, "Unknown style option: '" + key + "'");
            }
         }
      }

      return styledToken;
   }

   private static int parsePositiveInteger(String value) throws NumberFormatException {
      int number = Integer.parseInt(value);
      if (number >= 0) {
         return number;
      } else {
         throw new NumberFormatException();
      }
   }
}
