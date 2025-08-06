package com.library.libraryApp.controller;

import com.library.libraryApp.dto.CheckoutDto;
import com.library.libraryApp.service.CheckoutService;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/checkout")
@AllArgsConstructor
public class CheckoutController {

    private static final Logger logger = LoggerFactory.getLogger(CheckoutController.class);

    private final CheckoutService checkoutService;

    @PostMapping("createRegister")
    //URL: http://localhost:8080/api/checkout/createRegister
    public ResponseEntity<CheckoutDto> createRegister(@RequestBody CheckoutDto checkoutDto) {
        logger.info("creating a checkout register");
        CheckoutDto register = checkoutService.createCheckoutRegister(checkoutDto);
        return new ResponseEntity<>(register, HttpStatus.CREATED);
    }

    @GetMapping("listAll")
    //URL: http://localhost:8080/api/checkout/listAll
    public ResponseEntity<List<CheckoutDto>> getAllCheckouts() {
        logger.info("getting all checkout registers");
      List<CheckoutDto> register = checkoutService.getAllCheckouts();
      return new ResponseEntity<>(register, HttpStatus.OK);
    }

    @GetMapping("{id}")
    //URL: http://localhost:8080/api/checkout/1
    public ResponseEntity<CheckoutDto> getCheckoutById(@PathVariable Long id) {
        logger.info("getting a checkout register by id");
        CheckoutDto register = checkoutService.getCheckoutById(id);
        return new ResponseEntity<>(register, HttpStatus.OK);
    }

    @PutMapping("updateRegister/{id}")
    //URL: http://localhost:8080/api/checkout/updateRegister/1
    public ResponseEntity<CheckoutDto> updateRegister(@PathVariable Long id,
                                                      @RequestBody CheckoutDto checkoutDto) {
        logger.info("updating a checkout register by id");
        checkoutDto.setId(id);
        CheckoutDto updatedRegister = checkoutService.updateCheckout(checkoutDto);
        return new ResponseEntity<>(updatedRegister, HttpStatus.OK);
    }

    @DeleteMapping("deleteRegister/{id}")
   //URL: http://localhost:8080/api/checkout/deleteRegister/1
    public ResponseEntity<String> deleteRegister(@PathVariable Long id) {
        logger.info("deleting a checkout register by id");
        checkoutService.deleteCheckout(id);
        return new ResponseEntity<>("Checkout Register deleted", HttpStatus.OK);
    }

    @GetMapping("member/{memberId}")
    //URL: http://localhost:8080/api/checkout/member/1
    public ResponseEntity<List<CheckoutDto>> getCheckoutByMember(@PathVariable Long memberId) {
        logger.info("getting a checkout register by member");
       List<CheckoutDto> registers = checkoutService.getCheckoutByMemberId(memberId);
       return new ResponseEntity<>(registers, HttpStatus.OK);
    }

    @GetMapping("book/{bookId}")
    //URL: http://localhost:8080/api/checkout/book/1
    public ResponseEntity<List<CheckoutDto>> getCheckoutByBook(@PathVariable Long bookId) {
        logger.info("getting a checkout register by book");
        List<CheckoutDto> registers = checkoutService.getCheckoutByBookId(bookId);
        return new ResponseEntity<>(registers, HttpStatus.OK);
    }

}
