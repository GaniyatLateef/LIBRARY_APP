package com.library.libraryApp.repository;

import com.library.libraryApp.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    //we have inherited all CRUD-related methods
    List<Book> findByTitle(String title);

    List<Book> findByTitleContaining(String title);

    List<Book> findByTitleContainingIgnoreCase(String title);

    List<Book> findByTitleAndAuthor(String title, String author);

    //perform search by using CriteriaBuilder and CriteriaQuery

}
