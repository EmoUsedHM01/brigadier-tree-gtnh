package dev.xhyrom.brigo.shadow.tinylog.runtime;

import java.time.Instant;
import java.util.Date;
import org.codehaus.mojo.animal_sniffer.IgnoreJRERequirement;

public interface Timestamp {
   Date toDate();

   @IgnoreJRERequirement
   Instant toInstant();

   java.sql.Timestamp toSqlTimestamp();

   long calcDifferenceInNanoseconds(Timestamp var1);
}
