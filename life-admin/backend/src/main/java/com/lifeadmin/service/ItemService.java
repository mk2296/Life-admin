package com.lifeadmin.service;
import com.lifeadmin.model.*; import com.lifeadmin.repository.*;
import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
import java.time.*; import java.util.*;
@Service @Transactional
public class ItemService {
  public static class NotFound extends RuntimeException { public NotFound(String m){ super(m);} }
  public static class BadInput extends RuntimeException { public BadInput(String m){ super(m);} }
  public record Dashboard(int total, int upcoming, int attention, int overdue) {}
  private final ItemRepository items; private final ActionRepository actions;
  public ItemService(ItemRepository i, ActionRepository a){ items=i; actions=a; }

  private Item decorate(Item i){ i.setStatus(DeadlineCalculator.compute(i, LocalDate.now())); return i; }
  private Item find(Long id){ return decorate(items.findById(id).orElseThrow(() -> new NotFound("Item " + id + " not found"))); }
  private static int rank(Item i){ var s=i.getStatus(); return s.code().equals("GREY") ? 1_000_000 : (s.daysLeft()==null?900_000:s.daysLeft().intValue()); }

  @Transactional(readOnly = true)
  public List<Item> list(String search, String category, String status) {
    String q = search == null ? "" : search.trim().toLowerCase();
    return items.findAll().stream().map(this::decorate)
      .filter(i -> q.isEmpty() || (i.getName()+" "+i.getNotes()+" "+i.getReceiptRef()).toLowerCase().contains(q))
      .filter(i -> category == null || category.isBlank() || i.getCategory().equalsIgnoreCase(category))
      .filter(i -> status == null || status.isBlank() || i.getStatus().code().equalsIgnoreCase(status))
      .sorted(Comparator.comparingInt(ItemService::rank)).toList();
  }
  @Transactional(readOnly = true) public Item get(Long id){ return find(id); }

  public Item create(Item in) {
    check(in); in.setId(null); in.setResolved(false); in.getActions().clear();
    List<String> defaults = new ArrayList<>(List.of("Check receipt", "Test product"));
    if (in.getReturnDeadline() != null) defaults.add("Review return window");
    for (String t : defaults) addTo(in, t);
    return decorate(items.save(in));
  }
  public Item update(Long id, Item in) {
    check(in); Item i = find(id);
    i.setName(in.getName()); i.setCategory(in.getCategory()); i.setPurchaseDate(in.getPurchaseDate());
    i.setWarrantyEnd(in.getWarrantyEnd()); i.setReturnDeadline(in.getReturnDeadline());
    i.setReceiptRef(in.getReceiptRef()); i.setNotes(in.getNotes());
    return decorate(items.save(i));
  }
  public void delete(Long id){ items.delete(find(id)); }
  public Item resolve(Long id){ Item i = find(id); i.setResolved(!i.isResolved()); return decorate(items.save(i)); }

  public Item addAction(Long itemId, String title) {
    if (title == null || title.isBlank()) throw new BadInput("Action title is required");
    Item i = find(itemId); addTo(i, title.trim()); return decorate(items.save(i));
  }
  public Item setCompleted(Long actionId, boolean done) {
    Action a = actions.findById(actionId).orElseThrow(() -> new NotFound("Action " + actionId + " not found"));
    a.setCompleted(done); a.setCompletedAt(done ? LocalDateTime.now() : null); actions.save(a);
    return find(a.getItem().getId());
  }
  public Item deleteAction(Long actionId) {
    Action a = actions.findById(actionId).orElseThrow(() -> new NotFound("Action " + actionId + " not found"));
    Item i = a.getItem(); i.getActions().remove(a); items.save(i); return decorate(i);
  }
  @Transactional(readOnly = true)
  public Dashboard dashboard() {
    var all = items.findAll().stream().map(this::decorate).toList();
    int up = 0, att = 0, over = 0;
    for (Item i : all) { var s = i.getStatus();
      if (s.label().equals("Overdue")) over++;
      else if (s.code().equals("YELLOW") || s.code().equals("RED")) att++;
      if (s.daysLeft() != null && s.daysLeft() >= 0 && s.daysLeft() <= 30 && !s.code().equals("GREY")) up++; }
    return new Dashboard(all.size(), up, att, over);
  }
  private void addTo(Item i, String title){ Action a = new Action(); a.setTitle(title); a.setItem(i); i.getActions().add(a); }
  private void check(Item in) {
    if (in.getWarrantyEnd() != null && in.getWarrantyEnd().isBefore(in.getPurchaseDate())) throw new BadInput("Warranty end cannot be before the purchase date");
    if (in.getReturnDeadline() != null && in.getReturnDeadline().isBefore(in.getPurchaseDate())) throw new BadInput("Return deadline cannot be before the purchase date");
  }
}
