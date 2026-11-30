package com.example.grpc_client;

import com.example.client.grpc.AllAnimalsRequest;
import com.example.client.grpc.Animal;
import com.example.client.grpc.AnimalsServiceGrpc;
import com.example.client.grpc.FindAnimalByIdRequest;
import com.example.client.grpc.SearchAnimalsRequest;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Optional;

/**
 * Talks to the remote {@code animals.AnimalsService} over gRPC.
 */
@Component
class AnimalsClient {

	private final AnimalsServiceGrpc.AnimalsServiceBlockingStub stub;

	AnimalsClient(AnimalsServiceGrpc.AnimalsServiceBlockingStub stub) {
		this.stub = stub;
	}

	Collection<Animal> animals() {
		return this.stub.all(AllAnimalsRequest.getDefaultInstance()).getAnimalsList();
	}

	Collection<Animal> search(String query) {
		var request = SearchAnimalsRequest.newBuilder().setQuery(query).build();
		return this.stub.search(request).getAnimalsList();
	}

	Optional<Animal> animalById(int id) {
		try {
			var request = FindAnimalByIdRequest.newBuilder().setId(id).build();
			return Optional.of(this.stub.findById(request));
		}
		catch (StatusRuntimeException e) {
			if (e.getStatus().getCode() == Status.Code.NOT_FOUND)
				return Optional.empty();
			throw e;
		}
	}

}
