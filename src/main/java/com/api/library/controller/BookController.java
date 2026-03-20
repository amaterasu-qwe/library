package com.api.library.controller;

import com.api.library.dto.bookDto.BookRequestDto;
import com.api.library.dto.bookDto.BookResponseDto;
import com.api.library.service.BookService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;


@RestController
@RequestMapping("/api/books")
public class BookController {
    
    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    public List<BookResponseDto> getAllBooks () {
        return bookService.getAllBooks();
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookResponseDto> getBook(@PathVariable Long id) {
       return ResponseEntity.ok(bookService.getBook(id));

    }

    @PostMapping
    public ResponseEntity<BookResponseDto> createBook (@RequestBody BookRequestDto requestDto) {
        BookResponseDto responseDto = bookService.createBook(requestDto);
        URI location = URI.create("/api/books/" + responseDto.getId());
        return ResponseEntity.created(location).body(responseDto);
    }

    @GetMapping("/search")
    public List<BookResponseDto> searchBooks(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String author,
            @RequestParam(required = false) String isbn,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Long cabinetId,
            @RequestParam(required = false) Integer shelfNumber,
            @RequestParam(required = false) Integer placeNumber
    ) {
        return bookService.searchBooks(
                title,
                author,
                isbn,
                year,
                cabinetId,
                shelfNumber,
                placeNumber
        );
    }

    @PatchMapping("/{id}/move-to-place")
    public ResponseEntity<BookResponseDto> moveToPlace (@PathVariable Long id, @RequestBody BookRequestDto requestDto) {
        return ResponseEntity.ok(bookService.moveToPlace(id, requestDto));
    }

    @PatchMapping("/{id}/move-to-cabinet/{cabinetId}")
    public ResponseEntity<BookResponseDto> moveToCabinet (@PathVariable Long id, @PathVariable Long cabinetId) {
        return ResponseEntity.ok(bookService.moveToCabinet(id, cabinetId));
    }

}
