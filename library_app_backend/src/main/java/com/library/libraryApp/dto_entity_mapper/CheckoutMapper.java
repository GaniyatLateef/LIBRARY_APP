package com.library.libraryApp.dto_entity_mapper;

import com.library.libraryApp.dto.CheckoutDto;
import com.library.libraryApp.entity.Book;
import com.library.libraryApp.entity.CheckoutRegister;
import com.library.libraryApp.entity.Member;
import com.library.libraryApp.repository.BookRepository;
import com.library.libraryApp.repository.MemberRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@AllArgsConstructor
@Component
public class CheckoutMapper {

    private MemberRepository memberRepository;
    private BookRepository bookRepository;

    //method to map entity to dto;
    public  CheckoutDto mapToCheckoutDto(CheckoutRegister checkoutRegister) {
        CheckoutDto checkoutDto = new CheckoutDto();
        checkoutDto.setId(checkoutRegister.getId());
        checkoutDto.setMemberId(checkoutRegister.getMember().getId());
        checkoutDto.setBookId(checkoutRegister.getBook().getId());

        //convert dates to Strings
        DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE;
        checkoutDto.setCheckoutDate(checkoutRegister.getCheckoutDate().format(formatter));
        checkoutDto.setDueDate(checkoutRegister.getDueDate().format(formatter));
        if (checkoutRegister.getReturnDate() != null) {
            checkoutDto.setReturnDate(checkoutRegister.getReturnDate().format(formatter));
        }
        checkoutDto.setOverdueFine(checkoutRegister.getOverdueFine());
        return checkoutDto;
    }

    //method to map dto to entity
    public  CheckoutRegister mapToCheckoutRegisterEntity(CheckoutDto checkoutDto) {
        CheckoutRegister checkoutRegister = new CheckoutRegister();
        checkoutRegister.setId(checkoutDto.getId());

        //fetch the member by id
        Member member = memberRepository.findById(checkoutDto.getMemberId()).get();
        checkoutRegister.setMember(member);
        Book book = bookRepository.findById(checkoutDto.getBookId()).get();
        checkoutRegister.setBook(book);

        //parse dates
        checkoutRegister.setCheckoutDate(LocalDate.parse(checkoutDto.getCheckoutDate()));
        if (checkoutDto.getDueDate() != null) {
            checkoutRegister.setDueDate(LocalDate.parse(checkoutDto.getDueDate()));
        }
        if (checkoutDto.getReturnDate() != null) {
            checkoutRegister.setReturnDate(LocalDate.parse(checkoutDto.getReturnDate()));
        }

        checkoutRegister.setOverdueFine(checkoutDto.getOverdueFine());
        return checkoutRegister;
    }
}
