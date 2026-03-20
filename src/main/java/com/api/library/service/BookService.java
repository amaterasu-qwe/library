package com.api.library.service;

import com.api.library.dto.bookDto.BookRequestDto;
import com.api.library.dto.bookDto.BookResponseDto;
import com.api.library.dto.mapper.BookMapper;
import com.api.library.entity.Book;
import com.api.library.entity.BookLocation;
import com.api.library.entity.Cabinet;
import com.api.library.exception.BookNotFoundException;
import com.api.library.exception.IsbnAlreadyExistsException;
import com.api.library.exception.LocationOccupiedException;
import com.api.library.repository.BookLocationRepository;
import com.api.library.repository.BookRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.*;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class BookService {

    @PersistenceContext
    private EntityManager entityManager;

    private final BookRepository bookRepository;
    private final BookMapper bookMapper;
    private final CabinetService cabinetService;
    private final BookLocationRepository bookLocationRepository;

    public BookService(BookRepository bookRepository, BookMapper bookMapper, CabinetService cabinetService, BookLocationRepository bookLocationRepository) {
        this.bookRepository = bookRepository;
        this.bookMapper = bookMapper;
        this.cabinetService = cabinetService;
        this.bookLocationRepository = bookLocationRepository;
    }

    public List<BookResponseDto> getAllBooks () {
        return bookRepository.findAll()
                .stream()
                .map(bookMapper::toResponseDto)
                .toList();
    }

    public BookResponseDto getBook (Long id) {
        Book book = bookRepository.findById(id).orElseThrow(() -> new BookNotFoundException(id));
        return bookMapper.toResponseDto(book);
    }

    public BookResponseDto createBook (BookRequestDto requestDto) {
        if (bookRepository.existsByIsbn(requestDto.getIsbn())) {
            throw new IsbnAlreadyExistsException(requestDto.getIsbn());
        }
        Cabinet cabinet = cabinetService.getCabinet(requestDto.getCabinetId());
        if (bookLocationRepository.existsByCabinetIdAndShelfNumberAndPlaceNumber(cabinet.getId(), requestDto.getShelfNumber(), requestDto.getPlaceNumber())) {
            throw new LocationOccupiedException(cabinet.getId(), requestDto.getShelfNumber(), requestDto.getPlaceNumber());
        }
        Book book = bookMapper.toEntity(requestDto, cabinet);
        Book savedBook = bookRepository.save(book);
        return bookMapper.toResponseDto(savedBook);
    }

    public List<BookResponseDto> searchBooks(
            String title,
            String author,
            String isbn,
            Integer year,
            Long cabinetId,
            Integer shelfNumber,
            Integer placeNumber
    ) {

        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Book> query = cb.createQuery(Book.class);
        Root<Book> root = query.from(Book.class);

        Join<Book, BookLocation> location = root.join("location", JoinType.LEFT);
        Join<BookLocation, Cabinet> cabinet = location.join("cabinet", JoinType.LEFT);

        root.fetch("location", JoinType.LEFT)
                .fetch("cabinet", JoinType.LEFT);

        List<Predicate> predicates = new ArrayList<>();

        if (isbn != null) {
            predicates.add(cb.equal(root.get("isbn"), isbn));
        }

        if (title != null) {
            predicates.add(cb.equal(cb.lower(root.get("title")), title.toLowerCase()));
        }

        if (author != null) {
            predicates.add(cb.equal(cb.lower(root.get("author")), author.toLowerCase()));
        }

        if (year != null) {
            predicates.add(cb.equal(root.get("year"), year));
        }

        if (cabinetId != null) {
            predicates.add(cb.equal(cabinet.get("id"), cabinetId));
        }

        if (shelfNumber != null) {
            predicates.add(cb.equal(location.get("shelfNumber"), shelfNumber));
        }

        if (placeNumber != null) {
            predicates.add(cb.equal(location.get("placeNumber"), placeNumber));
        }

        query.select(root)
                .where(cb.and(predicates.toArray(new Predicate[0])))
                .distinct(true);

        List<Book> books = entityManager.createQuery(query).getResultList();

        return books.stream()
                .map(bookMapper::toResponseDto)
                .toList();
    }

    @Transactional
    public BookResponseDto moveToPlace (Long id, BookRequestDto requestDto) {
        Book book = bookRepository.findById(id).orElseThrow(() -> new BookNotFoundException(id));
        if (bookLocationRepository.existsByCabinetIdAndShelfNumberAndPlaceNumberAndBookIdNot(requestDto.getCabinetId(), requestDto.getShelfNumber(), requestDto.getPlaceNumber(), id)) {
            throw new LocationOccupiedException(requestDto.getCabinetId(), requestDto.getShelfNumber(), requestDto.getPlaceNumber());
        }

        Cabinet cabinet = cabinetService.getCabinet(requestDto.getCabinetId());

        BookLocation location = book.getLocation();
        location.setCabinet(cabinet);
        location.setShelfNumber(requestDto.getShelfNumber());
        location.setPlaceNumber(requestDto.getPlaceNumber());

        return bookMapper.toResponseDto(book);
    }


    @Transactional
    public BookResponseDto moveToCabinet(Long bookId, Long cabinetId) {

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new BookNotFoundException(bookId));

        Cabinet cabinet = cabinetService.getCabinet(cabinetId);

        List<BookLocation> occupied =
                bookLocationRepository.findByCabinetId(cabinetId);

        Set<String> occupiedPlaces = occupied.stream()
                .map(loc -> loc.getShelfNumber() + "-" + loc.getPlaceNumber())
                .collect(Collectors.toSet());

        Integer freeShelf = null;
        Integer freePlace = null;

        outer:
        for (int shelf = 1; shelf <= 4; shelf++) {
            for (int place = 1; place <= 20; place++) {

                String key = shelf + "-" + place;

                if (!occupiedPlaces.contains(key)) {
                    freeShelf = shelf;
                    freePlace = place;
                    break outer;
                }
            }
        }

        if (freeShelf == null) {
            throw new LocationOccupiedException(cabinetId, book.getLocation().getShelfNumber(),book.getLocation().getPlaceNumber());
        }

        BookLocation location = book.getLocation();
        location.setCabinet(cabinet);
        location.setShelfNumber(freeShelf);
        location.setPlaceNumber(freePlace);

        return bookMapper.toResponseDto(book);
    }
}
