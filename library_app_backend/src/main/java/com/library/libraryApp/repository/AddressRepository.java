package com.library.libraryApp.repository;

import com.library.libraryApp.entity.PostalAddress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AddressRepository extends JpaRepository<PostalAddress, Long> {
}
