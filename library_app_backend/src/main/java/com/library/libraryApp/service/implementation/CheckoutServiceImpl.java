package com.library.libraryApp.service.implementation;

import com.library.libraryApp.dto.CheckoutDto;
import com.library.libraryApp.dto_entity_mapper.CheckoutMapper;
import com.library.libraryApp.entity.CheckoutRegister;
import com.library.libraryApp.exception.ResourceNotFoundException;
import com.library.libraryApp.repository.CheckoutRepository;
import com.library.libraryApp.service.CheckoutService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class CheckoutServiceImpl implements CheckoutService {

    @Value("${library.loanPeriodInDays}")
    private int loanPeriodInDays;

    @Value("${library.overdueFineRate}")
    private double overdueFineRate;

    private static final Logger logger = LoggerFactory.getLogger(CheckoutServiceImpl.class);
    private final CheckoutMapper checkoutMapper;
    private final CheckoutRepository checkoutRepository;

    @Override
    public CheckoutDto createCheckoutRegister(CheckoutDto checkoutDto) {
        logger.info("Create checkout register: {}", checkoutDto);
        CheckoutRegister checkoutRegister = checkoutMapper.mapToCheckoutRegisterEntity(checkoutDto);

        //calculate due date
        logger.info("calculate due date");
        LocalDate dueDate = calculateDueDate(checkoutRegister.getCheckoutDate());
        checkoutRegister.setDueDate(dueDate);
        logger.info("due date successfully calculated: {}", dueDate);

        checkoutRegister = checkoutRepository.save(checkoutRegister);
        logger.info("Save checkout register to DB: {}", checkoutRegister);

        return checkoutMapper.mapToCheckoutDto(checkoutRegister);
    }

    @Override
    public List<CheckoutDto> getAllCheckouts() {
        logger.info("Get all checkouts");
     List<CheckoutRegister> checkoutRegisters = checkoutRepository.findAll();
        return checkoutRegisters.stream()
            .map(checkoutMapper::mapToCheckoutDto)
            .collect(Collectors.toList());
    }

    @Override
    public CheckoutDto getCheckoutById(Long id) {
        logger.info("Get checkout by id: {}", id);
        //Optional<CheckoutRegister> checkoutRegisterOptional = checkoutRepository.findById(id);
        //CheckoutRegister checkoutRegister = checkoutRegisterOptional.get();
        CheckoutRegister checkoutRegister = checkoutRepository.findById(id).orElseThrow(
            () -> new ResourceNotFoundException("CheckoutRegister","ID",id));
        return checkoutMapper.mapToCheckoutDto(checkoutRegister);
    }

    @Override
    public CheckoutDto updateCheckout( CheckoutDto checkoutDto) {
        logger.info("Update checkout: {}", checkoutDto);

        //find existing register by id
        Optional<CheckoutRegister> checkoutRegisterOptional = checkoutRepository.findById(checkoutDto.getId());
        CheckoutRegister checkoutRegisterToUpdate = checkoutRegisterOptional.orElseThrow(
            () -> new ResourceNotFoundException("CheckoutRegister","ID",checkoutDto.getId()));

        //do partial update
        updateCheckoutRegisterFromDto(checkoutRegisterToUpdate, checkoutDto);

        //save updated register
       CheckoutRegister updatedCheckoutRegister = checkoutRepository.save(checkoutRegisterToUpdate);

        //calculate overdue fine
        calculateOverdueFine(checkoutRegisterToUpdate);

        //save checkout DTO to DB using mapper
        return checkoutMapper.mapToCheckoutDto(updatedCheckoutRegister);
    }

    @Override
    public void deleteCheckout(Long id) {
        logger.info("Delete checkout register by id: {}", id);
        if (!checkoutRepository.existsById(id)) {
            throw new ResourceNotFoundException("Checkout","ID",id);
        }
        checkoutRepository.deleteById(id);
    }

    @Override
    public List<CheckoutDto> getCheckoutByMemberId(Long memberId) {
        logger.info("Get checkout register by memberId: {}", memberId);
        List<CheckoutRegister> checkoutRegisters = checkoutRepository.findByMemberId(memberId);
        return checkoutRegisters.stream()
            .map(checkoutMapper::mapToCheckoutDto)
            .collect(Collectors.toList());
    }

    @Override
    public List<CheckoutDto> getCheckoutByBookId(Long bookId) {
        logger.info("Get checkout register by bookId: {}", bookId);
        List<CheckoutRegister> checkoutRegisters = checkoutRepository.findByBookId(bookId);
        return checkoutRegisters.stream()
            .map(checkoutMapper::mapToCheckoutDto)
            .collect(Collectors.toList());
    }

    private void calculateOverdueFine(CheckoutRegister checkoutRegister) {
        logger.info("Calculate overdue fine");
        if (checkoutRegister.getReturnDate() != null &&
            checkoutRegister.getReturnDate().isAfter(checkoutRegister.getDueDate())) {
            long daysOverdue = ChronoUnit.DAYS.between(checkoutRegister.getDueDate(), checkoutRegister.getReturnDate());
            // overdueFine = daysOverdue * overdueFineRate
            double overdueFine = daysOverdue * overdueFineRate;
            checkoutRegister.setOverdueFine(overdueFine);
            logger.info("Overdue fine successfully calculated: {}", overdueFine);
        }
    }

    private void updateCheckoutRegisterFromDto(CheckoutRegister checkoutRegisterToUpdate, CheckoutDto checkoutDto) {
        //the agent can either prolong the book due date or record the return
        if (checkoutDto.getDueDate() != null) {
            checkoutRegisterToUpdate.setDueDate(LocalDate.parse(checkoutDto.getDueDate()));
        }
        if (checkoutDto.getReturnDate() != null) {
            checkoutRegisterToUpdate.setReturnDate(LocalDate.parse(checkoutDto.getReturnDate()));
        }
    }

    private LocalDate calculateDueDate(LocalDate checkoutDate) {
        return checkoutDate.plusDays(loanPeriodInDays);
    }
}
