package dev.xhyrom.brigo.proxy;

import dev.xhyrom.brigo.handler.PlayerJoinHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.common.MinecraftForge;
import cpw.mods.fml.common.FMLCommonHandler;

public class CommonProxy {
   public void init(FMLInitializationEvent event) {
      PlayerJoinHandler handler = new PlayerJoinHandler();
      FMLCommonHandler.instance().bus().register(handler);
   }
}
