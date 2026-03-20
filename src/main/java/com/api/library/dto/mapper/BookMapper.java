package com.api.library.dto.mapper;

import com.api.library.dto.bookDto.BookRequestDto;
import com.api.library.dto.bookDto.BookResponseDto;
import com.api.library.entity.Book;
import com.api.library.entity.BookLocation;
import com.api.library.entity.Cabinet;
import org.springframework.stereotype.Component;

@Component
public class BookMapper {

    public Book toEntity(BookRequestDto dto, Cabinet cabinet) {
        Book book = new Book();

        book.setTitle(dto.getTitle());
        book.setAuthor(dto.getAuthor());
        book.setIsbn(dto.getIsbn());
        book.setYear(dto.getYear());

        BookLocation location = new BookLocation();

        location.setCabinet(cabinet);
        location.setShelfNumber(dto.getShelfNumber());
        location.setPlaceNumber(dto.getPlaceNumber());

        book.setLocation(location);

        location.setBook(book);

        return book;

    };

    public BookResponseDto toResponseDto (Book book) {

        BookResponseDto responseDto = new BookResponseDto();

        responseDto.setId(book.getId());
        responseDto.setTitle(book.getTitle());
        responseDto.setAuthor(book.getAuthor());
        responseDto.setIsbn(book.getIsbn());
        responseDto.setYear(book.getYear());

        BookLocation location = book.getLocation();

        responseDto.setCabinetId(location.getCabinet().getId());
        responseDto.setShelfNumber(location.getShelfNumber());
        responseDto.setPlaceNumber(location.getPlaceNumber());

        return responseDto;
    };



}
