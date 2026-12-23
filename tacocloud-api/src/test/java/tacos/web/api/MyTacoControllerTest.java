package tacos.web.api;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

import tacos.Taco;
import tacos.data.TacoRepository;

class MyTacoControllerTest {

  private final TacoRepository tacoRepository = mock(TacoRepository.class);
  private final MyTacoController controller = new MyTacoController(tacoRepository);

  @Test
  void postTacoSavesAndReturnsTaco() {
    Taco taco = new Taco();
    when(tacoRepository.save(taco)).thenReturn(taco);

    Taco result = controller.postTaco(taco);

    assertSame(taco, result);
    verify(tacoRepository).save(taco);
  }
}
