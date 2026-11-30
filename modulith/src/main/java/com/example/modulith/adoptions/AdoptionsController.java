package com.example.modulith.adoptions;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.annotation.Id;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@ResponseBody
class AdoptionsController {

	private final AnimalRepository repository;

	private final ApplicationEventPublisher applicationEventPublisher;

	AdoptionsController(AnimalRepository repository, ApplicationEventPublisher applicationEventPublisher) {
		this.repository = repository;
		this.applicationEventPublisher = applicationEventPublisher;
	}

	@PostMapping("/animals/{animalId}/adoptions")
	void adopt(@PathVariable int animalId, @RequestParam String owner) {
		this.repository.findById(animalId).ifPresent(animal -> {
			var adopted = this.repository.save(new Animal(animal.id(), animal.name(), animal.description(), owner));
			IO.println("adopted " + adopted);
			this.applicationEventPublisher.publishEvent(new DogAdoptedEvent(animalId));
		});
	}

}

interface AnimalRepository extends ListCrudRepository<Animal, Integer> {

}

record Animal(@Id int id, String name, String description, String owner) {
}