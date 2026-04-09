package dev.xhyrom.brigo.shadow.tinylog.path;

import dev.xhyrom.brigo.shadow.tinylog.runtime.Timestamp;

interface Segment {
   String getStaticText();

   boolean validateToken(String var1);

   String createToken(String var1, Timestamp var2);
}
