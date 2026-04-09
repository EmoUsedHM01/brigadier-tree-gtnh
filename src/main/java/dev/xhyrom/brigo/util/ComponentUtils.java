package dev.xhyrom.brigo.util;

import dev.xhyrom.brigo.shadow.brigadier.Message;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ChatComponentText;

public class ComponentUtils {
   public static IChatComponent fromMessage(Message message) {
      return (message instanceof IChatComponent) ? (IChatComponent) message : new ChatComponentText(message.getString());
   }
}
