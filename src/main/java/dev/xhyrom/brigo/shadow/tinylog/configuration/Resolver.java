package dev.xhyrom.brigo.shadow.tinylog.configuration;

interface Resolver {
   String getName();

   char getPrefix();

   String resolve(String var1);
}
