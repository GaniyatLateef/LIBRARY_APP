package com.library.libraryApp.service;

import com.library.libraryApp.dto.BookDto;
import com.library.libraryApp.entity.Book;

import java.util.List;


public interface BookService {
     BookDto addBook(BookDto bookDto);

     List<BookDto> getAllBooks();

     BookDto getBookById(Long id);

     BookDto updateBook(BookDto bookDto);

     void deleteBook(Long id);

     List<BookDto> getBooksByTitle(String title);

     List<BookDto> getBooksByTitleAndAuthor(String title, String author);

     List<BookDto> getBooksByCriteria(String title, String author, String isbn, String barcodeNumber);

}
