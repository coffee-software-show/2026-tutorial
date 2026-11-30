package com.example.grpc_client;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
class AnimalsClientController {

	private final AnimalsClient animalsClient;

	AnimalsClientController(AnimalsClient animalsClient) {
		this.animalsClient = animalsClient;
	}

	@GetMapping("/animals.html")
	String animals(Model mav) {
		mav.addAttribute("animals", this.animalsClient.animals());
		return "animals";
	}

}
