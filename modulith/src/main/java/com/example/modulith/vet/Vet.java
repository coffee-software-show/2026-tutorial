package com.example.modulith.vet;

import com.example.modulith.adoptions.DogAdoptedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
class Vet {

	@EventListener
	void adopt(DogAdoptedEvent adoptedEvent) throws Exception {
		Thread.sleep(5_000);
		IO.println("adopted " + adoptedEvent);
	}

}
