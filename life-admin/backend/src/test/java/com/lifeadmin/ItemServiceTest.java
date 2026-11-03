package com.lifeadmin;
import com.lifeadmin.model.*; import com.lifeadmin.repository.*; import com.lifeadmin.service.ItemService;
import org.junit.jupiter.api.Test; import org.mockito.Mockito; import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*; import static org.mockito.ArgumentMatchers.any;
class ItemServiceTest {
  ItemRepository repo = Mockito.mock(ItemRepository.class); ActionRepository arepo = Mockito.mock(ActionRepository.class);
  ItemService svc = new ItemService(repo, arepo);
  Item base() { Item i = new Item(); i.setName("Kettle"); i.setCategory("Kitchen"); i.setPurchaseDate(LocalDate.now().minusDays(5)); return i; }
  @Test void createAddsSuggestedActionsIncludingReturnWindow() {
    Mockito.when(repo.save(any(Item.class))).thenAnswer(x -> x.getArgument(0));
    Item i = base(); i.setReturnDeadline(LocalDate.now().plusDays(20));
    assertEquals(3, svc.create(i).getActions().size()); }
  @Test void rejectsWarrantyBeforePurchase() {
    Item i = base(); i.setWarrantyEnd(LocalDate.now().minusDays(30));
    assertThrows(ItemService.BadInput.class, () -> svc.create(i)); }
  @Test void missingItemThrowsNotFound() { assertThrows(ItemService.NotFound.class, () -> svc.get(99L)); }
}
