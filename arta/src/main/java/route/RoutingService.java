package route;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

import jakarta.annotation.PostConstruct;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;


@Service
public class RoutingService {

	private static final String DATA_URL = "https://raw.githubusercontent.com/mledoze/countries/master/countries.json";
	private Map<String, Country> countryMap = new HashMap<>();

	@PostConstruct
	public void init() throws IOException {
	    ObjectMapper mapper = new ObjectMapper();

	    URL url = new URL(DATA_URL);
	    HttpURLConnection connection = (HttpURLConnection) url.openConnection();
	    connection.setRequestMethod("GET");
	    connection.setRequestProperty("User-Agent", "Mozilla/5.0");

	    try (InputStream inputStream = connection.getInputStream()) {
	        List<Country> countries = mapper.readValue(
	                inputStream,
	                new TypeReference<List<Country>>() {}
	        );

	        for (Country country : countries) {
	            if (country.getCca3() != null) {
	                countryMap.put(country.getCca3(), country);
	            }
	        }
	    }
	}

	public List<String> findRoute(String origin, String destination) {
		if (!countryMap.containsKey(origin) || !countryMap.containsKey(destination)) {
			throw new IllegalArgumentException("Invalid country code");
		}

		Queue<List<String>> queue = new LinkedList<>();
		Set<String> visited = new HashSet<>();

		queue.add(List.of(origin));
		visited.add(origin);

		while (!queue.isEmpty()) {
			List<String> path = queue.poll();
			String lastCountry = path.get(path.size() - 1);

			if (lastCountry.equals(destination)) {
				return path;
			}

			Country country = countryMap.get(lastCountry);
			if (country.getBorders() != null) {
				for (String neighbor : country.getBorders()) {
					if (!visited.contains(neighbor)) {
						visited.add(neighbor);
						List<String> newPath = new ArrayList<>(path);
						newPath.add(neighbor);
						queue.add(newPath);
					}
				}
			}
		}

		return null;
	}
}