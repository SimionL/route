package route;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/routing")
public class RoutingController {

	private final RoutingService routingService;

	public RoutingController(RoutingService routingService) {
		this.routingService = routingService;
	}

	@GetMapping("/{origin}/{destination}")
	public ResponseEntity<Map<String, List<String>>> getRoute(
			@PathVariable String origin,
			@PathVariable String destination) {

		try {
			List<String> route = routingService.findRoute(origin.toUpperCase(), destination.toUpperCase());
			if (route == null) {
				return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
			}
			Map<String, List<String>> response = new HashMap<>();
			response.put("route", route);
			return ResponseEntity.ok(response);
		} catch (IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
		}
	}
}