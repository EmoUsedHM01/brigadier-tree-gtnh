package dev.xhyrom.brigo.network;

import dev.xhyrom.brigo.accessor.NetHandlerPlayClientExtras;
import dev.xhyrom.brigo.client.ISuggestionProvider;
import dev.xhyrom.brigo.client.network.CommandsPacket;
import dev.xhyrom.brigo.shadow.brigadier.CommandDispatcher;
import dev.xhyrom.brigo.shadow.brigadier.tree.RootCommandNode;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.network.PacketBuffer;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;

public class CommandTreePacket implements IMessage {
   private byte[] treeData;

   public CommandTreePacket() {
   }

   public CommandTreePacket(byte[] treeData) {
      this.treeData = treeData;
   }

   @Override
   public void fromBytes(ByteBuf buf) {
      int length = buf.readInt();
      this.treeData = new byte[length];
      buf.readBytes(this.treeData);
   }

   @Override
   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.treeData.length);
      buf.writeBytes(this.treeData);
   }

   public static class Handler implements IMessageHandler<CommandTreePacket, IMessage> {
      @Override
      public IMessage onMessage(CommandTreePacket message, MessageContext ctx) {
         final byte[] data = message.treeData;
         Minecraft.getMinecraft().func_152344_a(new Runnable() {
            @Override
            public void run() {
               try {
                  RootCommandNode<ISuggestionProvider> root = CommandsPacket.read(data);
                  NetHandlerPlayClientExtras extras = (NetHandlerPlayClientExtras) Minecraft.getMinecraft().getNetHandler();
                  if (extras != null) {
                     extras.brigo$setCommands(new CommandDispatcher<ISuggestionProvider>(root));
                  }
               } catch (Exception e) {
                  // Silently handle malformed packets
               }
            }
         });
         return null;
      }
   }
}
