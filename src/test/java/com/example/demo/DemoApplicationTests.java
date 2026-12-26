package com.example.demo;

import com.example.demo.Menu.MenuStart;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

// Requiere PostgreSQL en marcha y la clave en config/db-local.properties
@SpringBootTest(classes = MenuStart.class)
class DemoApplicationTests {

	@Test
	void contextLoads() {
	}

}
