package dev.xhyrom.brigo.network;

import dev.xhyrom.brigo.BrigoMod;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;

public class BrigoPacketHandler {
   public static SimpleNetworkWrapper INSTANCE;
   private static int packetId = 0;

   public static void init() {
      INSTANCE = NetworkRegistry.INSTANCE.newSimpleChannel(BrigoMod.MOD_ID);
      INSTANCE.registerMessage(
          CommandTreePacket.Handler.class,
          CommandTreePacket.class,
          packetId++,
          Side.CLIENT
      );
   }
}
