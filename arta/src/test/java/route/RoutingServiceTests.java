package route;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class RoutingServiceTests {

	@Autowired
	private RoutingService routingService;

	@Test
	void testRouteExists() {
		List<String> route = routingService.findRoute("CZE", "ITA");
		assertNotNull(route);
		assertEquals("CZE", route.get(0));
		assertEquals("ITA", route.get(route.size() - 1));
	}

	@Test
	void testRouteNotExists() {
		List<String> route = routingService.findRoute("USA", "AUS");
		assertNull(route);
	}

	@Test
	void testInvalidCountry() {
		assertThrows(IllegalArgumentException.class, () -> routingService.findRoute("XXX", "ITA"));
	}
}