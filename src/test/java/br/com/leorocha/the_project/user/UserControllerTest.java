package br.com.leorocha.the_project.user;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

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

@WebMvcTest(UserController.class)
class UserControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private UserRepository userRepository;

	@Test
	void findUsers_returnsAllUsers() throws Exception {
		when(userRepository.findAll()).thenReturn(List.of(
				new User("Alice Silva", "alice@example.com"),
				new User("Bruno Souza", "bruno@example.com")));

		mockMvc.perform(get("/users"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(2))
				.andExpect(jsonPath("$[0].name").value("Alice Silva"))
				.andExpect(jsonPath("$[1].email").value("bruno@example.com"));
	}

	@Test
	void findUsers_withName_returnsMatchingUsers() throws Exception {
		when(userRepository.findByNameContainingIgnoreCase("ali")).thenReturn(List.of(
				new User("Alice Silva", "alice@example.com")));

		mockMvc.perform(get("/users").param("name", "ali"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].name").value("Alice Silva"));
	}

	@Test
	void createUser_returnsCreatedUser() throws Exception {
		when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

		mockMvc.perform(post("/users")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"name\":\"Carla Lima\",\"email\":\"carla@example.com\"}"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.name").value("Carla Lima"))
				.andExpect(jsonPath("$.email").value("carla@example.com"));

		verify(userRepository).save(any(User.class));
	}

	@Test
	void updateUser_updatesExistingUser() throws Exception {
		User existing = new User("Antigo Nome", "antigo@example.com");
		when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
		when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

		mockMvc.perform(put("/users/1")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"name\":\"Novo Nome\",\"email\":\"novo@example.com\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("Novo Nome"))
				.andExpect(jsonPath("$.email").value("novo@example.com"));

		verify(userRepository).save(existing);
	}

	@Test
	void updateUser_notFound_returns404() throws Exception {
		when(userRepository.findById(99L)).thenReturn(Optional.empty());

		mockMvc.perform(put("/users/99")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"name\":\"Ninguem\",\"email\":\"ninguem@example.com\"}"))
				.andExpect(status().isNotFound());
	}

	@Test
	void deleteUser_returnsNoContent() throws Exception {
		when(userRepository.existsById(1L)).thenReturn(true);
		doNothing().when(userRepository).deleteById(1L);

		mockMvc.perform(delete("/users/1"))
				.andExpect(status().isNoContent());

		verify(userRepository).deleteById(1L);
	}

	@Test
	void deleteUser_notFound_returns404() throws Exception {
		when(userRepository.existsById(99L)).thenReturn(false);

		mockMvc.perform(delete("/users/99"))
				.andExpect(status().isNotFound());
	}
}
