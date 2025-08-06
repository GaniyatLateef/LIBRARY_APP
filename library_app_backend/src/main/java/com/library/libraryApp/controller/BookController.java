package com.library.libraryApp.controller;

import com.library.libraryApp.dto.BookDto;
import com.library.libraryApp.service.BookService;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/books")
@AllArgsConstructor
public class BookController {

    public static final Logger logger = LoggerFactory.getLogger(BookController.class);

    private BookService bookService;

    /*
    * CRUD = Create, Read, Update, Delete
    * C = POST request
    * R = GET request
    * U = PUT or PATCH request
    * D = DELETE request
    **/

    @PostMapping("addBook")
    // URL: http://localhost:8080/api/books/addBook
    public ResponseEntity<BookDto> addBook(@RequestBody BookDto bookDto) {
       logger.info("Adding a book...");
      BookDto savedBookDto = bookService.addBook(bookDto);
      logger.info("Saved book DTO: {}", savedBookDto);
      return new ResponseEntity<>(savedBookDto, HttpStatus.CREATED);
    }

    @GetMapping("listAll")
    // URL: http://localhost:8080/api/books/listAll
    public ResponseEntity<List<BookDto>> getAllBooks() {
        logger.info("Getting all books...");
        List<BookDto> allBooks = bookService.getAllBooks();
        return new ResponseEntity<>(allBooks, HttpStatus.OK);
    }

    @GetMapping("{id}")
    //URL: http://localhost:8080/api/books/1
    public ResponseEntity<BookDto> getBookById(@PathVariable("id") Long bookId) {
        logger.info("Getting a book by id...");
        BookDto bookDto = bookService.getBookById(bookId);
        return new ResponseEntity<>(bookDto, HttpStatus.OK);
    }

    @PutMapping("updateBook/{id}")
    //URL: http://localhost:8080/api/books/updateBook/1
    public ResponseEntity<BookDto> updateBook(@PathVariable("id") Long bookId, @RequestBody BookDto bookDto) {
        logger.info("Updating book...");
        bookDto.setBookId(bookId);
        BookDto updatedBook = bookService.updateBook(bookDto);
        return new ResponseEntity<>(updatedBook, HttpStatus.OK);
    }

    @DeleteMapping("deleteBook/{id}")
    //URL: http://localhost:8080/api/books/deleteBook/1
    public ResponseEntity<String> deleteBook(@PathVariable("id") Long bookId) {
        logger.info("Deleting book...");
        bookService.deleteBook(bookId);
        return new ResponseEntity<>(" Book successfully deleted", HttpStatus.OK);
    }

    @GetMapping("search-title")
    //URL: http://localhost:8080/api/books/search-title?title=lord of the Rings
    public ResponseEntity<List<BookDto>> getBooksByTitle(@RequestParam("title") String title) {
        logger.info("Getting books by title");
        List<BookDto> books = bookService.getBooksByTitle(title);
        return new ResponseEntity<>(books, HttpStatus.OK);
    }

    @GetMapping("search-title-author")
    //URL: http://localhost:8080/api/books/search-title-author?title=success&author=Lateef
    public ResponseEntity<List<BookDto>> getBooksByTitleAndAuthor(@RequestParam String title,
                                                                  @RequestParam String author) {
        logger.info("Getting books by title and author");
        List<BookDto> books = bookService.getBooksByTitleAndAuthor(title, author);
        return new ResponseEntity<>(books, HttpStatus.OK);
    }


    @GetMapping("search")
    //URL: http://localhost:8080/api/books/search?title=success&author=lateef&isbn=1234&barcodeNumber
    public ResponseEntity<List<BookDto>> getBooks(@RequestParam(required = false) String title,
                                                  @RequestParam(required = false) String author,
                                                  @RequestParam(required = false)String isbn,
                                                  @RequestParam(required = false) String barcodeNumber) {
        logger.info("Getting books by criteria");
        List<BookDto> books = bookService.getBooksByCriteria(title, author, isbn, barcodeNumber);
        return new ResponseEntity<>(books, HttpStatus.OK);


    }


}
