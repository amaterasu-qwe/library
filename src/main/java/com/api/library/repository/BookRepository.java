package com.api.library.repository;

import com.api.library.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    public boolean existsByIsbn (String isbn);
    public List<Book> findAllByTitle (String title);
    public List<Book> findAllByAuthor (String author);
    public Optional<Book> findByIsbn (String Isbn);
    public List<Book> findAllByYear (Integer year);

}
