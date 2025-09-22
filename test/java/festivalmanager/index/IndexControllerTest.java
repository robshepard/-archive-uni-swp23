package festivalmanager.index;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
public class IndexControllerTest {

	IndexController indexController = new IndexController();

	@Test
	void testIndexReturns() {
		assertThat(indexController.index()).isEqualTo("index");
		assertThat(indexController.indexindex()).isEqualTo("index");
	}
}
