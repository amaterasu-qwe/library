package com.api.library.dto.bookDto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class BookResponseDto {

    private Long id;

    private String title;

    private String author;

    private String isbn;

    private Integer year;

    private Long cabinetId;

    private Integer shelfNumber;

    private Integer placeNumber;

}
