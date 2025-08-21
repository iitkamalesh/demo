package edu.ai.kamalesh.demo

import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import

@SpringBootTest
@Import(ChatModelMockConfig::class)
class DemoApplicationTests {

	@Test
	fun contextLoads() {
	}

}
