package com.library.libraryApp.service.implementation;

import com.library.libraryApp.dto.BookDto;
import com.library.libraryApp.dto_entity_mapper.BookMapper;
import com.library.libraryApp.entity.Book;
import com.library.libraryApp.exception.ResourceNotFoundException;
import com.library.libraryApp.repository.BookRepository;
import com.library.libraryApp.service.BookService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class BookServiceImpl implements BookService {

    private static final Logger logger = LoggerFactory.getLogger(BookServiceImpl.class);
    private final BookRepository bookRepository;
    private final EntityManager entityManager;

    @Override
    public BookDto addBook(BookDto bookDto) {

        //save book to database
        logger.info(" Trying to add a book: {}", bookDto);
        Book book = BookMapper.mapToBookEntity(bookDto);
        logger.info("Book entity after mapping: {}", book);
        book = bookRepository.save(book);
        logger.info("The book successfully saved to the DB: {}", book);
        return BookMapper.mapToBookDto(book);
    }

    @Override
    public List<BookDto> getAllBooks() {
        logger.info(" Trying to retrieve all books");
        List<Book> books = bookRepository.findAll();

        //we have to iterate over the list of entities,
        //then map every entity to dto
        //then return list of dto
        return books.stream()
                    .map(BookMapper::mapToBookDto)
                    .collect(Collectors.toList());

    }

    @Override
    public BookDto getBookById(Long bookId) {
        //Optional<Book>optionalBook = bookRepository.findById(bookId);
        //Book book = optionalBook.get();
        logger.info(" Trying to retrieve a book by id: {}", bookId);
        Book book = bookRepository.findById(bookId).orElseThrow(
            () -> new ResourceNotFoundException("Book", "ID", bookId));
        return BookMapper.mapToBookDto(book);
    }

    @Override
    public BookDto updateBook(BookDto bookDto) {

        //1. find the existing book by id
        logger.info(" Trying to update a book: {}", bookDto);
        Optional<Book> optionalBook = bookRepository.findById(bookDto.getBookId());
        Book bookToUpdate = optionalBook.orElseThrow(
            () -> new ResourceNotFoundException("Book", "ID", bookDto.getBookId()));

        //2. do partial update of the book(update only non-null fields)
        updateBookEntityFromDTO(bookToUpdate, bookDto);
        logger.info("Book entity after mapping: {}", bookToUpdate);

        //save updated book to database
        Book updatedBook = bookRepository.save(bookToUpdate);
        logger.info("The updated book successfully saved to the DB: {}", updatedBook);

        //return BookDto using mapper
        return BookMapper.mapToBookDto(updatedBook);
    }
    @Override
    public void deleteBook(Long bookId) {
        if (!bookRepository.existsById(bookId)) {
            throw new ResourceNotFoundException("Book", "ID", bookId);
        }
        logger.info("Deleting a book by id: {}", bookId);
        bookRepository.deleteById(bookId);

    }

    @Override
    public List<BookDto> getBooksByTitle(String title) {
        logger.info(" Trying to retrieve books by title: {}", title);
        List<Book> books = bookRepository.findByTitleContainingIgnoreCase(title);
        return books.stream()
            .map(BookMapper::mapToBookDto)
            .collect(Collectors.toList());
    }

    @Override
    public List<BookDto> getBooksByTitleAndAuthor(String title, String author) {
        logger.info(" Trying to retrieve books by title and author: {}{}", title, author);
        List<Book> books = bookRepository.findByTitleAndAuthor(title, author);
        return books.stream()
            .map(BookMapper::mapToBookDto)
            .collect(Collectors.toList());
    }

    @Override
    public List<BookDto> getBooksByCriteria(String title, String author, String isbn, String barcodeNumber) {
        logger.info(" Trying to retrieve books by criteria: {}{}{}{}", title, author, isbn, barcodeNumber);
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Book> cq = cb.createQuery(Book.class);
        Root<Book> book = cq.from(Book.class);
        List<Predicate> predicates = new ArrayList<>();
        if(title != null && !title.isEmpty()) {
            predicates.add(cb.like(cb.lower(book.get("title")), "%" + title.toLowerCase() + "%"));
        }
        if(author != null && !author.isEmpty()) {
            predicates.add(cb.like(cb.lower(book.get("author")), "%" + author.toLowerCase() + "%"));
        }
        if(isbn != null && !isbn.isEmpty()) {
            predicates.add(cb.like(cb.lower(book.get("isbn")), "%" + isbn.toLowerCase() + "%"));
        }
        if(barcodeNumber != null && !barcodeNumber.isEmpty()) {
            predicates.add(cb.like(cb.lower(book.get("barcodeNumber")), "%" + barcodeNumber.toLowerCase() + "%"));
        }
        cq.where(cb.and(predicates.toArray(new Predicate[0])));
        List<Book> result = entityManager.createQuery(cq).getResultList();
        return result.stream()
            .map(BookMapper::mapToBookDto)
            .collect(Collectors.toList());
    }

    private void updateBookEntityFromDTO(Book bookToUpdate, BookDto bookDto) {
        if(bookDto.getTitle() != null) {
            bookToUpdate.setTitle(bookDto.getTitle());
        }
        if(bookDto.getAuthor() != null) {
            bookToUpdate.setAuthor(bookDto.getAuthor());
        }
        if(bookDto.getIsbn() != null) {
            bookToUpdate.setIsbn(bookDto.getIsbn());
        }
        if(bookDto.getPublisher() != null) {
            bookToUpdate.setPublisher(bookDto.getPublisher());
        }
        if(bookDto.getYearOfPublication() != null) {
            bookToUpdate.setYearOfPublication(bookDto.getYearOfPublication());
        }
        if(bookDto.getPlaceOfPublication() != null) {
            bookToUpdate.setPlaceOfPublication(bookDto.getPlaceOfPublication());
        }
        if(bookDto.getNoOfAvailableCopies() != null) {
            bookToUpdate.setNoOfAvailableCopies(bookDto.getNoOfAvailableCopies());
        }
        if(bookDto.getBarcodeNumber() != null) {
            bookToUpdate.setBarcodeNumber(bookDto.getBarcodeNumber());
        }
    }

}
