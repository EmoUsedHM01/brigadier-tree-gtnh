package dev.xhyrom.brigo.shadow.tinylog.configuration;

public final class SystemPropertyResolver implements Resolver {
   public static final SystemPropertyResolver INSTANCE = new SystemPropertyResolver();

   private SystemPropertyResolver() {
   }

   @Override
   public String getName() {
      return "system properties";
   }

   @Override
   public char getPrefix() {
      return '#';
   }

   @Override
   public String resolve(String name) {
      return System.getProperty(name);
   }
}
