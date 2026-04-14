package com.example.resttemplateclient;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookClientController {
    private final String baseUrl;
    private final RestTemplate restTemplate;

    public BookClientController(@Value("${book.api.base-url}") String baseUrl, RestTemplate restTemplate) {
        this.baseUrl = baseUrl;
        this.restTemplate = restTemplate;
    }

    @GetMapping
    public ResponseEntity<?> getBooks() {
        ResponseEntity<List<Book>> response = restTemplate.exchange(
                baseUrl + "/api/books",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<Book>>() {}
        );
        if (response.getBody() == null) {
            return ResponseEntity.status(500).body("body null");
        }
        return ResponseEntity.ok(response.getBody());
    }

    // 단건 조회
    @GetMapping("/{id}")
    public ResponseEntity<Book> getBook(@PathVariable Integer id) {
        Book book = restTemplate.getForObject(
            baseUrl + "/api/books/" + id,
            Book.class
        );
        return ResponseEntity.ok(book);
    }

     @PostMapping
    public ResponseEntity<Book> createBook(@RequestBody Book book) {
        return restTemplate.postForEntity(baseUrl + "/api/books", book, Book.class);
    }

    @PutMapping("/{id}")
    public Book updateBook(@PathVariable Integer id, @RequestBody Book book) {
        HttpEntity<Book> request = new HttpEntity<>(book);
        return restTemplate.exchange(
            baseUrl + "/api/books/" + id,
            HttpMethod.PUT,
            request,
            Book.class
        ).getBody();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable Integer id) {
        restTemplate.delete(baseUrl + "/api/books/" + id);
        return ResponseEntity.noContent().build();
    }
}
 