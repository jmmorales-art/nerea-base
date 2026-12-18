package es.nerea.base;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@Disabled("Pending isolated PostgreSQL with Testcontainers")
@ActiveProfiles("test")
@SpringBootTest
class NereaBaseBackendApplicationIT {

	@Test
	void contextLoads() {
	}

}
