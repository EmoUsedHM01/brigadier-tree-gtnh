package dev.xhyrom.brigo.compat;

import com.google.common.collect.Maps;
import dev.xhyrom.brigo.BrigoClient;
import dev.xhyrom.brigo.command.CommandSource;
import dev.xhyrom.brigo.compat.mods.BaublesMod;
import dev.xhyrom.brigo.compat.mods.MinecraftMod;
import dev.xhyrom.brigo.compat.mods.ThaumcraftMod;
import dev.xhyrom.brigo.platform.Services;
import dev.xhyrom.brigo.shadow.brigadier.tree.LiteralCommandNode;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.function.Supplier;
import me.lucko.commodore.file.CommodoreFileReader;
import org.jetbrains.annotations.NotNull;

public class CompatRegistry {
   private static final Map<String, LiteralCommandNode<CommandSource>> REGISTERED_COMMANDS = Maps.newHashMap();

   public static void init() {
      register("minecraft", MinecraftMod::new);
      register("baubles", BaublesMod::new);
      register("thaumcraft", ThaumcraftMod::new);
   }

   public static boolean hasCompatFor(Class<?> clazz) {
      return REGISTERED_COMMANDS.containsKey(clazz.getName());
   }

   public static LiteralCommandNode<CommandSource> getCompatCommand(Class<?> clazz) {
      return REGISTERED_COMMANDS.get(clazz.getName());
   }

   private static InputStream getResource(String path) {
      return CompatRegistry.class.getResourceAsStream("/assets/brigo/commands/" + path);
   }

   private static void register(@NotNull String modId, @NotNull Supplier<CompatMod> lazyMod) {
      if (modId.equals("minecraft") || Services.AGNOS.isModLoaded(modId)) {
         BrigoClient.LOGGER.info("Loading compatibility for mod: {}", modId);
         CompatMod mod = lazyMod.get();
         mod.commands().forEach(clazz -> {
            BrigoClient.LOGGER.info("Registering compatibility command: {}", clazz);

            try {
               REGISTERED_COMMANDS.put(clazz, CommodoreFileReader.INSTANCE.parse(getResource(mod.identifier() + "/" + clazz + ".commodore")));
               BrigoClient.LOGGER.info("Registered compatibility command: {}", clazz);
            } catch (IOException var3) {
               BrigoClient.LOGGER.error("Failed to load compatibility for {} in mod {}", clazz, mod.identifier(), var3);
            }
         });
      }
   }
}
