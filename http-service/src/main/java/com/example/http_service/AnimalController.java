package com.example.http_service;

import com.example.domain_autoconfig.Animal;
import com.example.domain_autoconfig.AnimalsService;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

@Controller
@ResponseBody
class AnimalController {

    private final AnimalsService animalsService;

    private final Counter counter;

    AnimalController(MeterRegistry registry, AnimalsService animalsService) {
        this.animalsService = animalsService;
        this.counter = registry.counter("animals-requested");
    }

    @GetMapping("/animals")
    Collection<Animal> all() {
        this.counter.increment();
        return this.animalsService.all();

    }

    @GetMapping("/animals/search")
    Collection<Animal> search(@RequestParam String query) {
        return this.animalsService.search(query);
    }

    @PostMapping("/animals")
    Animal add(@RequestBody Animal animal) {
        return this.animalsService.add(animal);
    }

}
