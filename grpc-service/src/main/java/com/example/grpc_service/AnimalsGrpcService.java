package com.example.grpc_service;

import com.example.animals.AllAnimalsRequest;
import com.example.animals.AnimalType;
import com.example.animals.AnimalsResponse;
import com.example.animals.AnimalsServiceGrpc;
import com.example.animals.FindAnimalByIdRequest;
import com.example.animals.SearchAnimalsRequest;
import com.example.domain_autoconfig.Animal;
import com.example.domain_autoconfig.AnimalsService;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.grpc.server.service.GrpcService;

import java.util.Collection;

@GrpcService
class AnimalsGrpcService extends AnimalsServiceGrpc.AnimalsServiceImplBase {

    private final Logger log = LoggerFactory.getLogger(getClass());

    private final AnimalsService animalsService;

    AnimalsGrpcService(AnimalsService animalsService) {
        this.animalsService = animalsService;
    }

    @Override
    public void all(AllAnimalsRequest request, StreamObserver<AnimalsResponse> responseObserver) {
        this.respond(this.animalsService.all(), responseObserver);
    }

    @Override
    public void search(SearchAnimalsRequest request, StreamObserver<AnimalsResponse> responseObserver) {
        this.respond(this.animalsService.search(request.getQuery()), responseObserver);
    }

    @Override
    public void findById(FindAnimalByIdRequest request,
                         StreamObserver<com.example.animals.Animal> responseObserver) {
        var id = request.getId();
        this.animalsService.findById(id).ifPresentOrElse(animal -> {
            responseObserver.onNext(this.toGrpc(animal));
            responseObserver.onCompleted();
        }, () -> responseObserver
                .onError(Status.NOT_FOUND.withDescription("no animal found with id " + id).asRuntimeException()));
    }

    private void respond(Collection<Animal> animals, StreamObserver<AnimalsResponse> responseObserver) {
        var response = AnimalsResponse.newBuilder().addAllAnimals(animals.stream().map(this::toGrpc).toList()).build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    private com.example.animals.Animal toGrpc(Animal animal) {
        var builder = com.example.animals.Animal.newBuilder().setType(this.toGrpc(animal.type()));
        if (animal.id() != null)
            builder.setId(animal.id());
        if (animal.name() != null)
            builder.setName(animal.name());
        if (animal.description() != null)
            builder.setDescription(animal.description());
        return builder.build();
    }

    private AnimalType toGrpc(Animal.Type type) {
        if (type == null)
            return AnimalType.ANIMAL_TYPE_UNSPECIFIED;
        try {
            return AnimalType.valueOf("ANIMAL_TYPE_" + type.name());
        } catch (IllegalArgumentException e) {
            this.log.warn("unknown animal type {}", type.name());
            return AnimalType.ANIMAL_TYPE_UNSPECIFIED;
        }
    }

}
