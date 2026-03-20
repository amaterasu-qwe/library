package com.api.library.repository;

import com.api.library.entity.BookLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookLocationRepository extends JpaRepository<BookLocation, Long> {

    boolean existsByCabinetIdAndShelfNumberAndPlaceNumberAndBookIdNot(
            Long cabinetId,
            Integer shelfNumber,
            Integer placeNumber,
            Long bookId
    );

    boolean existsByCabinetIdAndShelfNumberAndPlaceNumber(
            Long cabinetId,
            Integer shelfNumber,
            Integer placeNumber
    );

    List<BookLocation> findByCabinetId (Long cabinetID);
}
