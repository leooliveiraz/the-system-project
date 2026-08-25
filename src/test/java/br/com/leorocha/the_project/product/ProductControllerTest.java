package br.com.leorocha.the_project.product;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private ProductRepository productRepository;

	@Test
	void findProducts_returnsAllProducts() throws Exception {
		when(productRepository.findAll()).thenReturn(List.of(
				new Product("Mouse", new BigDecimal("49.90")),
				new Product("Teclado", new BigDecimal("129.90"))));

		mockMvc.perform(get("/products"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(2))
				.andExpect(jsonPath("$[0].name").value("Mouse"))
				.andExpect(jsonPath("$[1].price").value(129.90));
	}

	@Test
	void findProducts_withName_returnsMatchingProducts() throws Exception {
		when(productRepository.findByNameContainingIgnoreCase("mouse")).thenReturn(List.of(
				new Product("Mouse", new BigDecimal("49.90"))));

		mockMvc.perform(get("/products").param("name", "mouse"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].name").value("Mouse"));
	}

	@Test
	void createProduct_returnsCreatedProduct() throws Exception {
		when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

		mockMvc.perform(post("/products")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"name\":\"Monitor\",\"price\":899.90}"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.name").value("Monitor"))
				.andExpect(jsonPath("$.price").value(899.90));

		verify(productRepository).save(any(Product.class));
	}

	@Test
	void updateProduct_updatesExistingProduct() throws Exception {
		Product existing = new Product("Antigo", new BigDecimal("10.00"));
		when(productRepository.findById(1L)).thenReturn(Optional.of(existing));
		when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

		mockMvc.perform(put("/products/1")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"name\":\"Novo\",\"price\":20.00}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("Novo"))
				.andExpect(jsonPath("$.price").value(20.00));

		verify(productRepository).save(existing);
	}

	@Test
	void updateProduct_notFound_returns404() throws Exception {
		when(productRepository.findById(99L)).thenReturn(Optional.empty());

		mockMvc.perform(put("/products/99")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"name\":\"Ninguem\",\"price\":1.00}"))
				.andExpect(status().isNotFound());
	}

	@Test
	void deleteProduct_returnsNoContent() throws Exception {
		when(productRepository.existsById(1L)).thenReturn(true);
		doNothing().when(productRepository).deleteById(1L);

		mockMvc.perform(delete("/products/1"))
				.andExpect(status().isNoContent());

		verify(productRepository).deleteById(1L);
	}

	@Test
	void deleteProduct_notFound_returns404() throws Exception {
		when(productRepository.existsById(99L)).thenReturn(false);

		mockMvc.perform(delete("/products/99"))
				.andExpect(status().isNotFound());
	}
}
