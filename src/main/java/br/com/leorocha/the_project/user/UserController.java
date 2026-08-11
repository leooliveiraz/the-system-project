package br.com.leorocha.the_project.user;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {

	private final UserRepository userRepository;

	public UserController(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	@GetMapping
	public List<User> findUsers(@RequestParam(required = false) String name) {
		if (name == null || name.isBlank()) {
			return userRepository.findAll();
		}
		return userRepository.findByNameContainingIgnoreCase(name);
	}
}
