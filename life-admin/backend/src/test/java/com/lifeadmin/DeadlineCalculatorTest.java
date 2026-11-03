package com.lifeadmin;
import com.lifeadmin.model.*; import com.lifeadmin.service.DeadlineCalculator;
import org.junit.jupiter.api.Test; import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;
class DeadlineCalculatorTest {
  static final LocalDate TODAY = LocalDate.of(2026, 10, 21);
  Item item(Integer ret, Integer war) { Item i = new Item(); i.setPurchaseDate(TODAY.minusDays(100));
    if (ret != null) i.setReturnDeadline(TODAY.plusDays(ret)); if (war != null) i.setWarrantyEnd(TODAY.plusDays(war)); return i; }
  @Test void blueWhenMoreThan60Days() { assertEquals("BLUE", DeadlineCalculator.compute(item(null, 90), TODAY).code()); }
  @Test void purpleBetween15And60() { assertEquals("PURPLE", DeadlineCalculator.compute(item(null, 30), TODAY).code()); }
  @Test void yellowWithin14Days() { assertEquals("YELLOW", DeadlineCalculator.compute(item(10, null), TODAY).code()); }
  @Test void redWithin7Days() { assertEquals("RED", DeadlineCalculator.compute(item(3, null), TODAY).code()); }
  @Test void nearestDeadlineWins() { assertEquals("Return deadline", DeadlineCalculator.compute(item(5, 200), TODAY).deadlineType()); }
  @Test void overdueWhenPastAndActionPending() {
    Item i = item(-6, null); Action a = new Action(); a.setTitle("Call seller"); i.getActions().add(a);
    var s = DeadlineCalculator.compute(i, TODAY); assertEquals("Overdue", s.label()); assertEquals(-6, s.daysLeft()); }
  @Test void expiredGreyWhenPastAndNothingPending() { assertEquals("Expired", DeadlineCalculator.compute(item(-6, null), TODAY).label()); }
  @Test void missingDeadlinesAreGreyNotCrash() { assertEquals("No deadline", DeadlineCalculator.compute(item(null, null), TODAY).label()); }
  @Test void resolvedIsGrey() { Item i = item(1, null); i.setResolved(true); assertEquals("Resolved", DeadlineCalculator.compute(i, TODAY).label()); }
}
