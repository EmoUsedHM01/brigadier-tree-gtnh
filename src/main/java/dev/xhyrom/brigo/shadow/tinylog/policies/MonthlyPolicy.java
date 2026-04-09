package dev.xhyrom.brigo.shadow.tinylog.policies;

import java.util.Calendar;

public class MonthlyPolicy extends AbstractDatePolicy {
   public MonthlyPolicy() {
      this(null);
   }

   public MonthlyPolicy(String argument) {
      super("monthly policy", argument);
   }

   @Override
   protected void truncate(Calendar calendar, int hourOfDay, int minuteOfHour) {
      calendar.set(5, 1);
      calendar.set(11, hourOfDay);
      calendar.set(12, minuteOfHour);
      calendar.set(13, 0);
      calendar.set(14, 0);
   }

   @Override
   protected void scrollBack(Calendar calendar) {
      calendar.add(2, -1);
   }

   @Override
   protected void scrollAhead(Calendar calendar) {
      calendar.add(2, 1);
   }
}
