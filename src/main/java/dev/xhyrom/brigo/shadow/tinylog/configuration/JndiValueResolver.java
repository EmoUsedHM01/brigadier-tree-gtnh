package dev.xhyrom.brigo.shadow.tinylog.configuration;

public final class JndiValueResolver implements Resolver {
   public static final JndiValueResolver INSTANCE = new JndiValueResolver();
   private static final String DEFAULT_PREFIX = "java:comp/env/";

   private JndiValueResolver() {
   }

   @Override
   public String getName() {
      return "JNDI values";
   }

   @Override
   public char getPrefix() {
      return '@';
   }

   @Override
   public String resolve(String name) {
      String fullName = name.contains(":") ? name : "java:comp/env/" + name;
      return InitialContextWrapper.resolve(fullName);
   }
}
