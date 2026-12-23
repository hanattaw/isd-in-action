package tacos.web.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import tacos.Taco;
import tacos.data.TacoRepository;

class TacoControllerTest {

  private final TacoRepository tacoRepository = mock(TacoRepository.class);
  private final TacoController controller = new TacoController(tacoRepository);

  @Test
  void tacoByIdReturnsTacoWhenFound() {
    Taco taco = new Taco();
    taco.setName("Veg-Out");
    when(tacoRepository.findById(1L)).thenReturn(Optional.of(taco));

    assertEquals(taco, controller.tacoById(1L));
  }

  @Test
  void tacoByIdReturnsNotFoundWhenMissing() {
    when(tacoRepository.findById(99L)).thenReturn(Optional.empty());

    ResponseStatusException exception = assertThrows(
        ResponseStatusException.class, () -> controller.tacoById(99L));

    assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
  }
}
