package dev.xhyrom.brigo.shadow.tinylog.policies;

import java.util.Calendar;

public final class DailyPolicy extends AbstractDatePolicy {
   public DailyPolicy() {
      this(null);
   }

   public DailyPolicy(String argument) {
      super("daily policy", argument);
   }

   @Override
   protected void truncate(Calendar calendar, int hourOfDay, int minuteOfHour) {
      calendar.set(11, hourOfDay);
      calendar.set(12, minuteOfHour);
      calendar.set(13, 0);
      calendar.set(14, 0);
   }

   @Override
   protected void scrollBack(Calendar calendar) {
      calendar.add(5, -1);
   }

   @Override
   protected void scrollAhead(Calendar calendar) {
      calendar.add(5, 1);
   }
}
