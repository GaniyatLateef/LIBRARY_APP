package com.library.libraryApp.repository;

import com.library.libraryApp.entity.CheckoutRegister;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CheckoutRepository extends JpaRepository<CheckoutRegister, Long> {

   List<CheckoutRegister> findByMemberId(Long memberId);

   List<CheckoutRegister> findByBookId(Long bookId);


}
