package com.example.grpc_client;

import com.example.client.grpc.AllAnimalsRequest;
import com.example.client.grpc.Animal;
import com.example.client.grpc.AnimalType;
import com.example.client.grpc.AnimalsResponse;
import com.example.client.grpc.AnimalsServiceGrpc;
import com.example.client.grpc.FindAnimalByIdRequest;
import com.example.client.grpc.SearchAnimalsRequest;
import io.grpc.Server;
import io.grpc.Status;
import io.grpc.inprocess.InProcessServerBuilder;
import io.grpc.stub.StreamObserver;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.grpc.client.autoconfigure.GrpcChannelFactoryCustomizer;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;
import org.springframework.grpc.client.InProcessGrpcChannelFactory;

import java.io.IOException;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = "spring.grpc.client.channel.animals.target=in-process:" + AnimalsClientTests.SERVER_NAME)
class AnimalsClientTests {

	static final String SERVER_NAME = "animals-client-tests";

	private static final List<Animal> ANIMALS = List.of(animal(1, "Fido", "A friendly dog", AnimalType.ANIMAL_TYPE_DOG),
			animal(2, "Garfield", "A lazy orange cat", AnimalType.ANIMAL_TYPE_CAT));

	private static Server server;

	@Autowired
	private AnimalsClient animalsClient;

	@BeforeAll
	static void startServer() throws IOException {
		server = InProcessServerBuilder.forName(SERVER_NAME)
			.directExecutor()
			.addService(new FakeAnimalsService())
			.build()
			.start();
	}

	@AfterAll
	static void stopServer() {
		server.shutdownNow();
	}

	@Test
	void all() {
		assertThat(this.animalsClient.animals()).containsExactlyElementsOf(ANIMALS);
	}

	@Test
	void search() {
		assertThat(this.animalsClient.search("cat")).extracting(Animal::getName).containsExactly("Garfield");
	}

	@Test
	void animalById() {
		assertThat(this.animalsClient.animalById(1)).map(Animal::getName).contains("Fido");
	}

	@Test
	void animalByIdNotFound() {
		assertThat(this.animalsClient.animalById(999)).isEmpty();
	}

	private static Animal animal(int id, String name, String description, AnimalType type) {
		return Animal.newBuilder().setId(id).setName(name).setDescription(description).setType(type).build();
	}

	@TestConfiguration(proxyBeanMethods = false)
	static class InProcessChannelConfiguration {

		// Spring Boot 4.2 only resolves named channels
		// (spring.grpc.client.channel.<name>.target)
		// for the Netty channel factory, so teach the in-process factory to do the same
		@Bean
		GrpcChannelFactoryCustomizer inProcessVirtualTargetsCustomizer(Environment environment) {
			return factory -> {
				if (factory instanceof InProcessGrpcChannelFactory inProcess)
					inProcess.setVirtualTargets(
							name -> environment.getProperty("spring.grpc.client.channel." + name + ".target", name));
			};
		}

	}

	static class FakeAnimalsService extends AnimalsServiceGrpc.AnimalsServiceImplBase {

		@Override
		public void all(AllAnimalsRequest request, StreamObserver<AnimalsResponse> observer) {
			observer.onNext(AnimalsResponse.newBuilder().addAllAnimals(ANIMALS).build());
			observer.onCompleted();
		}

		@Override
		public void search(SearchAnimalsRequest request, StreamObserver<AnimalsResponse> observer) {
			var matches = ANIMALS.stream()
				.filter(animal -> animal.getDescription().contains(request.getQuery()))
				.toList();
			observer.onNext(AnimalsResponse.newBuilder().addAllAnimals(matches).build());
			observer.onCompleted();
		}

		@Override
		public void findById(FindAnimalByIdRequest request, StreamObserver<Animal> observer) {
			ANIMALS.stream().filter(animal -> animal.getId() == request.getId()).findFirst().ifPresentOrElse(animal -> {
				observer.onNext(animal);
				observer.onCompleted();
			}, () -> observer.onError(Status.NOT_FOUND.asRuntimeException()));
		}

	}

}
