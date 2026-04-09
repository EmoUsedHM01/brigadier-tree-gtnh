package dev.xhyrom.brigo.shadow.tinylog.core;

import dev.xhyrom.brigo.shadow.tinylog.Level;
import dev.xhyrom.brigo.shadow.tinylog.configuration.Configuration;
import dev.xhyrom.brigo.shadow.tinylog.provider.InternalLogger;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;

public final class ConfigurationParser {
   private ConfigurationParser() {
   }

   public static Level getGlobalLevel() {
      return parse(Configuration.get("level"), Level.TRACE);
   }

   public static Map<String, Level> getCustomLevels() {
      Map<String, Level> levels = new HashMap<>();

      for (Entry<String, String> entry : Configuration.getSiblings("level@").entrySet()) {
         String packageOrClass = entry.getKey().substring("level@".length());
         Level level = parse(entry.getValue(), null);
         if (level != null) {
            levels.put(packageOrClass, level);
         }
      }

      return levels;
   }

   public static List<String> getTags() {
      List<String> tags = new ArrayList<>();

      for (String writerProperty : Configuration.getSiblings("writer").keySet()) {
         String tag = Configuration.get(writerProperty + ".tag");
         if (tag != null && !tag.isEmpty() && !tag.equals("-")) {
            String[] tagArray = tag.split(",");

            for (String tagArrayItem : tagArray) {
               tagArrayItem = tagArrayItem.replaceAll("@.*", "").trim();
               if (!tags.contains(tagArrayItem) && !tagArrayItem.isEmpty()) {
                  tags.add(tagArrayItem);
               }
            }
         }
      }

      return tags;
   }

   public static boolean isWritingThreadEnabled() {
      String enabled = Configuration.get("writingthread");
      return enabled != null && Boolean.parseBoolean(enabled.trim());
   }

   public static boolean isAutoShutdownEnabled() {
      String enabled = Configuration.get("autoshutdown");
      return enabled == null || Boolean.parseBoolean(enabled.trim());
   }

   public static Level parse(String property, Level defaultValue) {
      if (property == null) {
         return defaultValue;
      } else {
         try {
            return Level.valueOf(property.trim().toUpperCase(Locale.ROOT));
         } catch (IllegalArgumentException var3) {
            InternalLogger.log(Level.ERROR, "Illegal severity level: " + property);
            return defaultValue;
         }
      }
   }
}
