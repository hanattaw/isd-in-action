package tacos.web.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import tacos.TacoOrder;
import tacos.data.OrderRepository;

class OrderApiControllerTest {

  private final OrderRepository repository = mock(OrderRepository.class);
  private final OrderApiController controller = new OrderApiController(repository);

  @Test
  void patchOrderUpdatesOnlyProvidedFields() {
    TacoOrder existing = new TacoOrder();
    existing.setDeliveryName("Before");
    existing.setDeliveryStreet("123 Main Street");
    TacoOrder patch = new TacoOrder();
    patch.setDeliveryName("After");
    when(repository.findById(1L)).thenReturn(Optional.of(existing));
    when(repository.save(any(TacoOrder.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    TacoOrder result = controller.patchOrder(1L, patch);

    assertEquals("After", result.getDeliveryName());
    assertEquals("123 Main Street", result.getDeliveryStreet());
  }

  @Test
  void patchOrderReturnsNotFoundWhenOrderIsMissing() {
    when(repository.findById(99L)).thenReturn(Optional.empty());

    ResponseStatusException exception = assertThrows(
        ResponseStatusException.class, () -> controller.patchOrder(99L, new TacoOrder()));

    assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
  }

  @Test
  void deleteOrderDelegatesToRepository() {
    controller.deleteOrder(7L);

    verify(repository).deleteById(7L);
  }
}
