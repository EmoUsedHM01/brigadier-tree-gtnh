package dev.xhyrom.brigo.shadow.tinylog.path;

import java.io.Serializable;
import java.util.Comparator;

final class LastModifiedFileTupleComparator implements Comparator<FileTuple>, Serializable {
   static final LastModifiedFileTupleComparator INSTANCE = new LastModifiedFileTupleComparator();
   private static final long serialVersionUID = 1L;

   private LastModifiedFileTupleComparator() {
   }

   public int compare(FileTuple first, FileTuple second) {
      long firstModificationDate = first.getLastModified();
      long secondModificationDate = second.getLastModified();
      return firstModificationDate < secondModificationDate ? 1 : (firstModificationDate == secondModificationDate ? 0 : -1);
   }
}
