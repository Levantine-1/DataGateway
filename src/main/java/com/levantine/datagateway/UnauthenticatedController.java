package com.levantine.datagateway;

import org.springframework.web.bind.annotation.*;


@RestController
public class UnauthenticatedController {

	@GetMapping("/mousey")
	public Greeting mousey(@RequestParam(value = "name", defaultValue = "Mousey") String name) {
		return new Greeting(String.format(name));
	}
}
