package com.library.libraryApp.controller;

import com.library.libraryApp.dto.MemberDto;
import com.library.libraryApp.service.MemberService;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("api/members")
public class MemberController {

    private static final Logger logger = LoggerFactory.getLogger(MemberController.class);

    private final MemberService memberService;

    @PostMapping("addMember")
    //URL: http://localhost:8080/api/members/addMember
    public ResponseEntity<MemberDto> addMember(@RequestBody MemberDto memberDto) {

        logger.info("adding a member");
        MemberDto savedMember = memberService.addMember(memberDto);
        return new ResponseEntity<>(savedMember, HttpStatus.CREATED);
    }

    @GetMapping("listAll")
    //URL: http://localhost:8080/api/members/listAll
    public ResponseEntity<List<MemberDto>> getAllMembers() {
        logger.info("getting all members");
        List<MemberDto> allMembers = memberService.getAllMembers();
        return new ResponseEntity<>(allMembers, HttpStatus.OK);
    }

    @GetMapping("{id}")
    //URL: http://localhost:8080/api/members/1
    public ResponseEntity<MemberDto> getMemberById(@PathVariable Long id) {
        logger.info("getting member by id");
        MemberDto memberDto = memberService.getMemberById(id);
        return new ResponseEntity<>(memberDto, HttpStatus.OK);
    }

    @PutMapping("updateMember/{id}")
    //URL: http://localhost:8080/api/members/updateMember/1
    public ResponseEntity<MemberDto> updateMember(@PathVariable Long id, @RequestBody MemberDto memberDto) {
        logger.info("updating member by id");
        memberDto.setId(id);
        MemberDto updatedMember = memberService.updateMember(memberDto);
        return new ResponseEntity<>(updatedMember, HttpStatus.OK);
    }

    @DeleteMapping("deleteMember/{id}")
    //URL: http://localhost:8080/api/members/deleteMember/1
    public ResponseEntity<String> deleteMember(@PathVariable Long id) {
        logger.info("deleting member by id");
        memberService.deleteMember(id);
        return new ResponseEntity<>("Member successfully deleted", HttpStatus.OK);
    }

    @GetMapping("search")
    //URL: http://localhost:8080/api/members/search?firstName=jer&lastName=can
    public ResponseEntity<List<MemberDto>> searchMembers(
        @RequestParam(required = false) Long cardNumber,
        @RequestParam(required = false) String firstName,
        @RequestParam(required = false) String lastName,
        @RequestParam(required = false) String barcodeNumber) {
        logger.info("searching for members");
        List<MemberDto> members = memberService.findMembersByCriteria(cardNumber, firstName, lastName, barcodeNumber);
        return new ResponseEntity<>(members, HttpStatus.OK);
    }


}
