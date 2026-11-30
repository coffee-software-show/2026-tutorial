package com.example.ai;

import org.springaicommunity.agent.tools.SkillsTool;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.session.advisor.SessionMemoryAdvisor;
import org.springframework.ai.session.compaction.TurnCountTrigger;
import org.springframework.ai.session.compaction.WindowCompactionStrategy;
import org.springframework.ai.session.tool.SessionRecallTools;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Controller;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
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
        return QuestionAnswerAdvisor
                .builder(vectorStore) //
                .promptTemplate(new PromptTemplate("""
                        
                        {query}
                        
            			Context information is below, surrounded by ---------------------
                        
                        if there's no information, then consider skills or information in the prompt to answer it.
                        
                        ---------------------
			            {question_answer_context}
			            ---------------------
                        """))
                //
                .build();
    }

    private long count(JdbcClient db) {
        return db.sql("select count(*) from vector_store").query(Long.class).single();
    }

    @Bean
    ApplicationRunner initializationRunner(JdbcClient jdbcClient, //
                                           VectorStore vectorStore,//
                                           AnimalRepository repository //
    ) {
        return _ -> {
            if (this.count(jdbcClient) <= 0)
                repository.animals().forEach(animal -> {
                    var dogument = new Document("id: %s, name: %s, description: %s".formatted(animal.id(),
                            animal.name(), animal.description()));
                    vectorStore.add(List.of(dogument));
                });
        };
    }

    @Bean
    ToolCallback skillsTool() {
        return SkillsTool//
                .builder() //
                .addSkillsResource(new ClassPathResource("/META-INF/skills")) //
                .build();
    }

}

@Controller
@ResponseBody
class AdoptionAssistantController {

    private final ChatClient chatClient;

    AdoptionAssistantController(
            ToolCallback skillsTool,
            QuestionAnswerAdvisor questionAnswerAdvisor,
            ToolCallbackProvider tcp, SessionService sessionService,
            ChatClient.Builder chatClient
    ) {
        var sessionRecallTools = SessionRecallTools.builder(sessionService).build();
        var sessionAdvisors = SessionAdvisors.builder(sessionService)
                .compaction(new TurnCountTrigger(20), WindowCompactionStrategy.builder().lastTurns(10).build())
                .build();

        this.chatClient = chatClient //
                .defaultSystem("""
                        you are an ai powered assistant to help people adopt an animal from Pooch Palace, with locations in various cities including san francisco, singapore, paris, and sydney.
                        
                        include whatever information you source from the skills.
                        """)
                .defaultAdvisors(as -> as.advisors(sessionAdvisors).advisors(questionAnswerAdvisor))
                .defaultTools(tcp, skillsTool, sessionRecallTools)
                .build();
    }

    @GetMapping("/{user}/ask")
    String ask(@PathVariable String user,
               @RequestParam String question) {
        return this.chatClient
                .prompt(question)
                .advisors(a -> a.param(SessionMemoryAdvisor.SESSION_ID_CONTEXT_KEY, user))
                .call()
                .content();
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
