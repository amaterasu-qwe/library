package com.api.library.entity;


import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "book_location",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_location_unique_place",
                        columnNames = {"cabinet_id", "shelf_number", "place_number"}
                )
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BookLocation {

    @Id
    private Long id; // = book_id

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "book_id",
            foreignKey = @ForeignKey(name = "fk_location_book"))
    @JsonBackReference
    private Book book;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cabinet_id",
            foreignKey = @ForeignKey(name = "fk_location_cabinet"))
    @JsonIgnoreProperties("locations")
    private Cabinet cabinet;

    @Column(name = "shelf_number", nullable = false)
    @Min(1)
    @Max(4)
    private Integer shelfNumber;

    @Column(name = "place_number", nullable = false)
    @Min(1)
    @Max(20)
    private Integer placeNumber;
}