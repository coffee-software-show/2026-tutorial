package com.example.domain_autoconfig;

import org.springframework.data.elasticsearch.core.RefreshPolicy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

public interface AnimalsService {

	void deleteAll();

	Animal add(Animal animal);

	Collection<Animal> search(String query);

	Collection<Animal> all();

	Optional<Animal> findById(Integer id);

}

@Service
@Transactional
class DefaultAnimalsService implements AnimalsService {

	private final AnimalRepository animalRepository;

	private final AnimalSearchRepository animalSearchRepository;

	DefaultAnimalsService(AnimalRepository animalRepository, AnimalSearchRepository animalSearchRepository) {
		this.animalRepository = animalRepository;
		this.animalSearchRepository = animalSearchRepository;
	}

	@Override
	public Collection<Animal> all() {
		return this.animalRepository.findAll();
	}

	@Override
	public Optional<Animal> findById(Integer id) {
		return this.animalRepository.findById(id);
	}

	@Override
	public Collection<Animal> search(String query) {
		var ranked = this.animalSearchRepository.search(query)
			.stream()
			.map(AnimalDocument::id)
			.map(Integer::valueOf)
			.toList();
		if (ranked.isEmpty())
			return List.of();
		var byId = this.animalRepository.findAllById(ranked)
			.stream()
			.collect(Collectors.toMap(Animal::id, Function.identity()));
		return ranked.stream().map(byId::get).filter(Objects::nonNull).toList();
	}

	@Override
	public Animal add(Animal animal) {
		var saved = this.animalRepository.save(animal);
		this.animalSearchRepository.save(AnimalDocument.from(saved), RefreshPolicy.IMMEDIATE);
		return saved;
	}

	@Override
	public void deleteAll() {
		this.animalRepository.deleteAll();
		this.animalSearchRepository.deleteAll(RefreshPolicy.IMMEDIATE);
	}

}
