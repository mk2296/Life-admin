package com.lifeadmin.controller;
import com.lifeadmin.model.Item; import com.lifeadmin.service.ItemService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus; import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api")
public class ItemController {
  private final ItemService svc;
  public ItemController(ItemService s){ svc = s; }
  @GetMapping("/items") public List<Item> list(@RequestParam(required=false) String search, @RequestParam(required=false) String category, @RequestParam(required=false) String status){ return svc.list(search, category, status); }
  @GetMapping("/items/{id}") public Item get(@PathVariable Long id){ return svc.get(id); }
  @PostMapping("/items") @ResponseStatus(HttpStatus.CREATED) public Item create(@Valid @RequestBody Item i){ return svc.create(i); }
  @PutMapping("/items/{id}") public Item update(@PathVariable Long id, @Valid @RequestBody Item i){ return svc.update(id, i); }
  @DeleteMapping("/items/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id){ svc.delete(id); }
  @PostMapping("/items/{id}/resolve") public Item resolve(@PathVariable Long id){ return svc.resolve(id); }
  @GetMapping("/dashboard") public ItemService.Dashboard dashboard(){ return svc.dashboard(); }
  @PostMapping("/items/{id}/actions") @ResponseStatus(HttpStatus.CREATED) public Item addAction(@PathVariable Long id, @RequestBody Map<String,String> b){ return svc.addAction(id, b.get("title")); }
  @PatchMapping("/actions/{id}") public Item toggle(@PathVariable Long id, @RequestBody Map<String,Boolean> b){ return svc.setCompleted(id, Boolean.TRUE.equals(b.get("completed"))); }
  @DeleteMapping("/actions/{id}") public Item deleteAction(@PathVariable Long id){ return svc.deleteAction(id); }
}
