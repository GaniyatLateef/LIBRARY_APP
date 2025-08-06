package com.library.libraryApp.dto_entity_mapper;

import com.library.libraryApp.dto.BookDto;
import com.library.libraryApp.entity.Book;

public class BookMapper {

    //method to map entity to dto;
    public static BookDto mapToBookDto(Book book) {
        BookDto bookDto = new BookDto();
        bookDto.setBookId(book.getId());
        bookDto.setTitle(book.getTitle());
        bookDto.setAuthor(book.getAuthor());
        bookDto.setIsbn(book.getIsbn());
        bookDto.setPublisher(book.getPublisher());
        bookDto.setYearOfPublication(book.getYearOfPublication());
        bookDto.setPlaceOfPublication(book.getPlaceOfPublication());
        bookDto.setNoOfAvailableCopies(book.getNoOfAvailableCopies());
        bookDto.setBarcodeNumber(book.getBarcodeNumber());
        return bookDto;
    }

    //method to map dto to entity
    public static Book mapToBookEntity(BookDto bookDto) {
        Book book = new Book();
        book.setId(bookDto.getBookId());
        book.setTitle(bookDto.getTitle());
        book.setAuthor(bookDto.getAuthor());
        book.setIsbn(bookDto.getIsbn());
        book.setPublisher(bookDto.getPublisher());
        book.setYearOfPublication(bookDto.getYearOfPublication());
        book.setPlaceOfPublication(bookDto.getPlaceOfPublication());
        book.setNoOfAvailableCopies(bookDto.getNoOfAvailableCopies());
        book.setBarcodeNumber(bookDto.getBarcodeNumber());
        return book;
    }
}
