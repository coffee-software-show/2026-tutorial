package com.example.ai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.document.Document;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Controller;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.Collection;
import java.util.List;

@SpringBootApplication
public class AiApplication {

	public static void main(String[] args) {
		SpringApplication.run(AiApplication.class, args);
	}

	@Bean
	QuestionAnswerAdvisor questionAnswerAdvisor(VectorStore vectorStore) {
		return QuestionAnswerAdvisor.builder(vectorStore).build();
	}

	private long count(JdbcClient db) {
		return db.sql("select count(*) from vector_store").query(Long.class).single();
	}

	@Bean
	ApplicationRunner initializationRunner(JdbcClient jdbcClient, VectorStore vectorStore,
			AnimalRepository repository) {
		return _ -> {
			if (this.count(jdbcClient) <= 0)
				repository.animals().forEach(animal -> {
					var dogument = new Document("id: %s, name: %s, description: %s".formatted(animal.id(),
							animal.name(), animal.description()));
					vectorStore.add(List.of(dogument));
				});
		};
	}

}

@Repository
class AnimalRepository {

	private final JdbcClient db;

	AnimalRepository(JdbcClient db) {
		this.db = db;
	}

	Collection<Animal> animals() {
		return this.db.sql("select * from animal")
			.query((rs, _) -> new Animal(rs.getInt("id"), rs.getString("name"), rs.getString("description")))
			.list();
	}

}

record Animal(int id, String name, String description) {
}

@Controller
@ResponseBody
class AdoptionAssistantController {

	private final ChatClient chatClient;

	AdoptionAssistantController(QuestionAnswerAdvisor questionAnswerAdvisor, ToolCallbackProvider tcp,
			ChatClient.Builder chatClient) {
		this.chatClient = chatClient.defaultSystem("""
				you are an AI powered assistant to help people adopt a dog from the adoptions agency
				named Pooch Palace with locations in Taipei, Utrecht, Seoul, Tokyo, Singapore, Paris,
				Mumbai, New Delhi, Barcelona, San Francisco, and London. Information about the dogs
				available will be presented below. If there is no information, then return a polite
				response suggesting wes don't have any dogs available. If somebody asks you about
				animals, and there's no information in the context, then feel free to source the answer
				from other places. If somebody asks for a time to pick up the dog, don't ask other questions:
				simply provide a time by consulting the tools you have available.
				""").defaultTools(tcp).defaultAdvisors(questionAnswerAdvisor).build();
	}

	@GetMapping("/ask")
	String ask(@RequestParam String question) {
		return this.chatClient.prompt(question).call().content();
	}

}