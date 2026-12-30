package com.cts;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.cts.controller.ProductController;
import com.cts.controller.service.ProductService;
import com.cts.exception.GlobalExceptionHandler;
import com.cts.repository.ProductRepository;

@SpringBootTest
class SpringrestCrudApplicationTests {

	@Test
	void contextLoads() {
	}

	@Test
	void missingProductReturnsStructuredNotFoundResponse() throws Exception {
		MockMvc mockMvc = MockMvcBuilders
				.standaloneSetup(new ProductController(new ProductService(new ProductRepository())))
				.setControllerAdvice(new GlobalExceptionHandler())
				.build();

		mockMvc.perform(get("/api/products/999"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.message").value("Product not found with id: 999"))
				.andExpect(jsonPath("$.details").value("uri=/api/products/999"))
				.andExpect(jsonPath("$.timestamp").exists());
	}

	@Test
	void postProductCreatesAndReturnsProduct() throws Exception {
		MockMvc mockMvc = MockMvcBuilders
				.standaloneSetup(new ProductController(new ProductService(new ProductRepository())))
				.build();

		mockMvc.perform(post("/api/products")
				.contentType(APPLICATION_JSON)
				.content("{\"id\":4,\"name\":\"Monitor\",\"price\":299.99}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(4))
				.andExpect(jsonPath("$.name").value("Monitor"))
				.andExpect(jsonPath("$.price").value(299.99));

		mockMvc.perform(get("/api/products/4"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("Monitor"));
	}
}
