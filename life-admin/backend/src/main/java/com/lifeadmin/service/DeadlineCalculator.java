package com.lifeadmin.service;
import com.lifeadmin.model.*;
import java.time.LocalDate; import java.time.temporal.ChronoUnit; import java.util.*;
/** Pure date logic, no Spring: easy to unit test. Thresholds follow the approved status system. */
public final class DeadlineCalculator {
  private DeadlineCalculator() {}
  public static StatusInfo compute(Item item, LocalDate today) {
    if (item.isResolved()) return new StatusInfo("GREY", "Resolved", null, null, null);
    boolean pending = item.getActions().stream().anyMatch(a -> !a.isCompleted());
    Map<String, LocalDate> ds = new LinkedHashMap<>();
    if (item.getReturnDeadline() != null) ds.put("Return deadline", item.getReturnDeadline());
    if (item.getWarrantyEnd() != null) ds.put("Warranty end", item.getWarrantyEnd());
    if (ds.isEmpty()) return new StatusInfo("GREY", "No deadline", null, null, null);
    var next = ds.entrySet().stream().filter(e -> !e.getValue().isBefore(today)).min(Map.Entry.comparingByValue());
    if (next.isPresent()) {
      long d = ChronoUnit.DAYS.between(today, next.get().getValue());
      String[] s = d <= 7 ? new String[]{"RED", "Urgent"} : d <= 14 ? new String[]{"YELLOW", "Take action"}
                 : d <= 60 ? new String[]{"PURPLE", "Plan ahead"} : new String[]{"BLUE", "All good"};
      return new StatusInfo(s[0], s[1], d, next.get().getKey(), next.get().getValue());
    }
    var last = ds.entrySet().stream().max(Map.Entry.comparingByValue()).get();
    long d = ChronoUnit.DAYS.between(today, last.getValue());
    return pending ? new StatusInfo("RED", "Overdue", d, last.getKey(), last.getValue())
                   : new StatusInfo("GREY", "Expired", d, last.getKey(), last.getValue());
  }
}
