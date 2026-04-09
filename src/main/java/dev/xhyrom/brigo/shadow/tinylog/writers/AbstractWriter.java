package dev.xhyrom.brigo.shadow.tinylog.writers;

import java.util.Map;

public abstract class AbstractWriter implements Writer {
   private final Map<String, String> properties;

   public AbstractWriter(Map<String, String> properties) {
      this.properties = properties;
   }

   public String getStringValue(String key) {
      String value = this.properties.get(key);
      return value == null ? null : value.trim();
   }

   public boolean getBooleanValue(String key) {
      return Boolean.parseBoolean(this.getStringValue(key));
   }
}
