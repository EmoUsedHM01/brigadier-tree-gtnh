package dev.xhyrom.brigo.shadow.tinylog.format;

import java.util.Iterator;

class EndlessIterator<E> implements Iterator<E> {
   private final E value;

   EndlessIterator(E value) {
      this.value = value;
   }

   @Override
   public boolean hasNext() {
      return true;
   }

   @Override
   public E next() {
      return this.value;
   }
}
