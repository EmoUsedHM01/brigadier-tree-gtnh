package dev.xhyrom.brigo;

import dev.xhyrom.brigo.command.serialization.ArgumentTypes;
import dev.xhyrom.brigo.compat.CompatRegistry;
import dev.xhyrom.brigo.shadow.tinylog.Logger;
import dev.xhyrom.brigo.shadow.tinylog.TaggedLogger;

public class BrigoClient {
   public static final String MOD_ID = "brigadiertreegtnh";
   public static final TaggedLogger LOGGER = Logger.tag("brigadiertreegtnh");

   public static void init() {
      ArgumentTypes.init();
      CompatRegistry.init();
      LOGGER.info("Brigo initialized.");
   }
}
