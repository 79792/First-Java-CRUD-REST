package com.example.crudwithvaadin;

import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/customers")
public class CustomerRestController {

	private final CustomerRepository repository;

	public CustomerRestController(CustomerRepository repository) {
		this.repository = repository;
	}

	// GET /api/customers and /api/customers?name=John
	@GetMapping
	public List<Customer> getAll(@RequestParam(required = false) String name) {
		if (StringUtils.hasText(name)) {
			return repository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(name, name);
		}
		return repository.findAll();
	}
   // GET /api/customers/statistics
	@GetMapping("/statistics")
	public Map<String, Object> statistics() {
	    return Map.of(
	            "totalCustomers", repository.count(),
	            "contributorStudentId", "ЕГО_ID");
	}

	// GET /api/customers/{id}
	@GetMapping("/{id}")
	public ResponseEntity<Customer> getById(@PathVariable Long id) {
		return repository.findById(id)
				.map(ResponseEntity::ok)
				.orElse(ResponseEntity.notFound().build());
	}

	// POST /api/customers
	@PostMapping
	public ResponseEntity<?> create(@RequestBody Customer body) {
		String error = validate(body);
		if (error != null) {
			return ResponseEntity.badRequest().body(Map.of("error", error));
		}
		Customer saved = repository.save(new Customer(body.getFirstName(), body.getLastName(), body.getEmail()));
		return ResponseEntity.created(URI.create("/api/customers/" + saved.getId())).body(saved);
	}

	// PUT /api/customers/{id}
	@PutMapping("/{id}")
	public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Customer body) {
		String error = validate(body);
		if (error != null) {
			return ResponseEntity.badRequest().body(Map.of("error", error));
		}
		return repository.findById(id)
				.<ResponseEntity<?>>map(c -> {
					c.setFirstName(body.getFirstName());
					c.setLastName(body.getLastName());
					c.setEmail(body.getEmail());
					return ResponseEntity.ok(repository.save(c));
				})
				.orElse(ResponseEntity.notFound().build());
	}

	// DELETE /api/customers/{id}
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		if (!repository.existsById(id)) {
			return ResponseEntity.notFound().build();
		}
		repository.deleteById(id);
		return ResponseEntity.noContent().build();
	}

	// Simple input check, null = valid
	private String validate(Customer c) {
		if (c == null) return "Request body is required";
		if (!StringUtils.hasText(c.getFirstName())) return "firstName is required";
		if (!StringUtils.hasText(c.getLastName())) return "lastName is required";
		if (!StringUtils.hasText(c.getEmail()) || !c.getEmail().contains("@")) return "valid email is required";
		return null;
	}
}
