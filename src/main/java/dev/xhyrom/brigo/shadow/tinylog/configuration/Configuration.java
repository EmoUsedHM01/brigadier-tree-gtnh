package dev.xhyrom.brigo.shadow.tinylog.configuration;

import dev.xhyrom.brigo.shadow.tinylog.Level;
import dev.xhyrom.brigo.shadow.tinylog.provider.InternalLogger;
import dev.xhyrom.brigo.shadow.tinylog.runtime.RuntimeProvider;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Map.Entry;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public final class Configuration {
   static final String PROPERTIES_PREFIX = "tinylog.";
   private static final int MAX_LOCALE_ARGUMENTS = 3;
   private static final String LOCALE_KEY = "locale";
   private static final String ESCAPING_ENABLED_KEY = "escaping.enabled";
   private static final String CONFIGURATION_LOADER_CLASS_PROPERTY = "tinylog.configurationloader";
   private static final Resolver[] resolvers = new Resolver[]{
      EnvironmentVariableResolver.INSTANCE, JndiValueResolver.INSTANCE, SystemPropertyResolver.INSTANCE
   };
   private static final ReadWriteLock lock = new ReentrantReadWriteLock();
   private static final Properties properties = load();
   private static boolean frozen;

   private Configuration() {
   }

   private static Properties load() {
      if (RuntimeProvider.getProcessId() == Long.MIN_VALUE) {
         java.util.ServiceLoader.load(ConfigurationLoader.class);
      }

      ConfigurationLoader loader = null;
      ServiceLoader<ConfigurationLoader> serviceLoader = new ServiceLoader<>(ConfigurationLoader.class);
      String loaderName = System.getProperty("tinylog.configurationloader");
      if (loaderName != null) {
         loader = serviceLoader.create(loaderName);
      } else {
         Collection<ConfigurationLoader> loaders = serviceLoader.createAll();
         ConfigurationLoader internalLoader = null;

         for (ConfigurationLoader currentLoader : loaders) {
            if (currentLoader.getClass().equals(PropertiesConfigurationLoader.class)) {
               internalLoader = currentLoader;
            } else if (loader == null) {
               loader = currentLoader;
            } else {
               InternalLogger.log(Level.WARN, "Multiple configuration loaders found. Configuration loader " + currentLoader.getClass() + " will be ignored.");
            }
         }

         if (loader == null) {
            loader = internalLoader;
         }
      }

      Properties currentProps = load(loader);
      mergeSystemProperties(currentProps);
      resolveProperties(currentProps, resolvers);
      return currentProps;
   }

   private static Properties load(ConfigurationLoader loader) {
      if (loader == null) {
         return new Properties();
      } else {
         try {
            Properties currentProps = loader.load();
            return currentProps != null ? currentProps : new Properties();
         } catch (Exception var2) {
            InternalLogger.log(Level.ERROR, "Configuration loader error: '" + var2 + "'");
            return new Properties();
         }
      }
   }

   public static Locale getLocale() {
      String tag = get("locale");
      if (tag == null) {
         return Locale.ROOT;
      } else {
         String[] splitTag = tag.trim().split("_", 3);
         if (splitTag.length == 1) {
            return new Locale(splitTag[0]);
         } else {
            return splitTag.length == 2 ? new Locale(splitTag[0], splitTag[1]) : new Locale(splitTag[0], splitTag[1], splitTag[2]);
         }
      }
   }

   public static boolean isEscapingEnabled() {
      String enabled = get("escaping.enabled");
      return enabled != null && Boolean.parseBoolean(enabled.trim());
   }

   public static String get(String key) {
      String var1;
      try {
         lock.readLock().lock();
         frozen = true;
         var1 = (String)properties.get(key);
      } finally {
         lock.readLock().unlock();
      }

      return var1;
   }

   public static Map<String, String> getSiblings(String prefix) {
      Object var7;
      try {
         lock.readLock().lock();
         frozen = true;
         Map<String, String> map = new HashMap<>();
         Enumeration<Object> enumeration = properties.keys();

         while (enumeration.hasMoreElements()) {
            String key = (String)enumeration.nextElement();
            if (key.startsWith(prefix) && (prefix.endsWith("@") || key.indexOf(46, prefix.length()) == -1)) {
               map.put(key, (String)properties.get(key));
            }
         }

         var7 = map;
      } finally {
         lock.readLock().unlock();
      }

      return (Map<String, String>)var7;
   }

   public static Map<String, String> getChildren(String key) {
      Object var8;
      try {
         lock.readLock().lock();
         frozen = true;
         String prefix = key + ".";
         Map<String, String> map = new HashMap<>();
         Enumeration<Object> enumeration = properties.keys();

         while (enumeration.hasMoreElements()) {
            String property = (String)enumeration.nextElement();
            if (property.startsWith(prefix)) {
               map.put(property.substring(prefix.length()), (String)properties.get(property));
            }
         }

         var8 = map;
      } finally {
         lock.readLock().unlock();
      }

      return (Map<String, String>)var8;
   }

   public static void set(String key, String value) throws UnsupportedOperationException {
      try {
         lock.writeLock().lock();
         if (frozen) {
            throw new UnsupportedOperationException("Configuration cannot be changed after applying to tinylog");
         }

         properties.put(key, value);
      } finally {
         lock.writeLock().unlock();
      }
   }

   public static void replace(Map<String, String> configuration) throws UnsupportedOperationException {
      try {
         lock.writeLock().lock();
         if (frozen) {
            throw new UnsupportedOperationException("Configuration cannot be changed after applying to tinylog");
         }

         properties.clear();
         properties.putAll(configuration);
      } finally {
         lock.writeLock().unlock();
      }
   }

   public static String resolve(String value, Resolver resolver) {
      StringBuilder builder = new StringBuilder();
      int position = 0;
      String prefix = resolver.getPrefix() + "{";
      String postfix = "}";

      for (int index = value.indexOf(prefix); index != -1; index = value.indexOf(prefix, position)) {
         builder.append(value, position, index);
         int start = index + 2;
         int end = value.indexOf(postfix, start);
         if (end == -1) {
            InternalLogger.log(Level.WARN, "Closing curly bracket is missing for '" + value + "'");
            return value;
         }

         String name = value.substring(start, end);
         if (name.length() == 0) {
            InternalLogger.log(Level.WARN, "Empty variable names cannot be resolved: " + value);
            return value;
         }

         String[] colonSplittedName = name.split(":", -1);
         if (colonSplittedName.length > 2) {
            InternalLogger.log(Level.WARN, "Multiple default values found: " + value);
            return value;
         }

         String key = colonSplittedName[0];
         String defaultValue = colonSplittedName.length == 2 ? colonSplittedName[1] : null;
         String data = resolver.resolve(key);
         if (data == null) {
            if (defaultValue == null) {
               InternalLogger.log(Level.WARN, "'" + key + "' could not be found in " + resolver.getName());
               return value;
            }

            data = defaultValue;
         }

         builder.append(data);
         position = end + 1;
      }

      builder.append(value, position, value.length());
      return builder.toString();
   }

   public static void mergeSystemProperties(Properties properties) {
      for (Object key : new ArrayList<>(System.getProperties().keySet())) {
         String name = (String)key;
         if (name.startsWith("tinylog.")) {
            properties.put(name.substring("tinylog.".length()), System.getProperty(name));
         }
      }
   }

   public static void resolveProperties(Properties properties, Resolver... resolvers) {
      if (resolvers != null) {
         for (Entry<Object, Object> entry : properties.entrySet()) {
            String value = (String)entry.getValue();
            if (value.indexOf(123) != -1) {
               for (Resolver resolver : resolvers) {
                  value = resolve(value, resolver);
               }

               properties.put(entry.getKey(), value);
            }
         }
      }
   }

   public static boolean isFrozen() {
      return frozen;
   }
}
