package com.library.libraryApp.dto;

import lombok.Data;

@Data
public class BookDto {
    private Long bookId;
    private String title;
    private String author;
    private String isbn;
    private String publisher;
    private String yearOfPublication;
    private String placeOfPublication;
    private Integer noOfAvailableCopies;
    private String barcodeNumber;
}
