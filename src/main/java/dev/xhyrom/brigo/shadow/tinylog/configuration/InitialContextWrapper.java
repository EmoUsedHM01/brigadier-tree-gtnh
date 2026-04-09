package dev.xhyrom.brigo.shadow.tinylog.configuration;

import dev.xhyrom.brigo.shadow.tinylog.Level;
import dev.xhyrom.brigo.shadow.tinylog.provider.InternalLogger;
import javax.naming.InitialContext;
import javax.naming.NameNotFoundException;
import javax.naming.NamingException;

final class InitialContextWrapper {
   private InitialContextWrapper() {
   }

   static String resolve(String name) {
      try {
         Object value = InitialContext.doLookup(name);
         return value == null ? null : value.toString();
      } catch (NameNotFoundException var2) {
         return null;
      } catch (NamingException var3) {
         InternalLogger.log(Level.ERROR, var3, "Failed to look up \"" + name + "\"");
         return null;
      }
   }
}
