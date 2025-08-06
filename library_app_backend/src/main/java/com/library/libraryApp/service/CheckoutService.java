package com.library.libraryApp.service;

import com.library.libraryApp.dto.CheckoutDto;

import java.util.List;

public interface CheckoutService {

   CheckoutDto  createCheckoutRegister(CheckoutDto checkoutDto);

   List<CheckoutDto> getAllCheckouts();

   CheckoutDto getCheckoutById(Long id);

   CheckoutDto updateCheckout( CheckoutDto checkoutDto);

   void deleteCheckout(Long id);

   List<CheckoutDto> getCheckoutByMemberId(Long memberId);
   List<CheckoutDto> getCheckoutByBookId(Long bookId);

}
