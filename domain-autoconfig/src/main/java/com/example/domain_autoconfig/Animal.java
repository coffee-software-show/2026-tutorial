package com.example.domain_autoconfig;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table
public record Animal(@Id Integer id, String name, String description, Type type) {

	public enum Type {

		DOG, CAT, BIRD, FISH, REPTILE, OTHER

	}
}
