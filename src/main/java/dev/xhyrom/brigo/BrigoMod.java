package dev.xhyrom.brigo;

import dev.xhyrom.brigo.network.BrigoPacketHandler;
import dev.xhyrom.brigo.proxy.CommonProxy;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

@Mod(
    modid = BrigoMod.MOD_ID,
    name = BrigoMod.MOD_NAME,
    version = Tags.VERSION,
    acceptedMinecraftVersions = "[1.7.10]"
)
public class BrigoMod {
   public static final String MOD_ID = "brigadiertreegtnh";
   public static final String MOD_NAME = "Brigadier Tree GTNH";

   @Mod.Instance(MOD_ID)
   public static BrigoMod instance;

   @SidedProxy(
       clientSide = "dev.xhyrom.brigo.proxy.ClientProxy",
       serverSide = "dev.xhyrom.brigo.proxy.CommonProxy"
   )
   public static CommonProxy proxy;

   @Mod.EventHandler
   public void preInit(FMLPreInitializationEvent event) {
      BrigoClient.init();
      BrigoPacketHandler.init();
   }

   @Mod.EventHandler
   public void init(FMLInitializationEvent event) {
      proxy.init(event);
   }
}
