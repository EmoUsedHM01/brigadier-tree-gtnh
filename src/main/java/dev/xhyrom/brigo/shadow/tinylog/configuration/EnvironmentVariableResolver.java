package dev.xhyrom.brigo.shadow.tinylog.configuration;

public final class EnvironmentVariableResolver implements Resolver {
   public static final EnvironmentVariableResolver INSTANCE = new EnvironmentVariableResolver();

   private EnvironmentVariableResolver() {
   }

   @Override
   public String getName() {
      return "environment variables";
   }

   @Override
   public char getPrefix() {
      return '$';
   }

   @Override
   public String resolve(String name) {
      return System.getenv(name);
   }
}
