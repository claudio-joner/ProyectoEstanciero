package com.example.demo;

import com.example.demo.Menu.MenuStart;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

// Requiere PostgreSQL en marcha y la variable de entorno DB_PASSWORD
@SpringBootTest(classes = MenuStart.class)
class DemoApplicationTests {

	@Test
	void contextLoads() {
	}

}
