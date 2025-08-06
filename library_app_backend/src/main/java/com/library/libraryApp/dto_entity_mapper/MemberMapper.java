package com.library.libraryApp.dto_entity_mapper;

import com.library.libraryApp.dto.MemberDto;
import com.library.libraryApp.entity.Member;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class MemberMapper {

    //method to map entity to dto;
    public static MemberDto mapToMemberDto(Member member) {
        MemberDto memberDto = new MemberDto();
        memberDto.setId(member.getId());
        memberDto.setFirstName(member.getFirstName());
        memberDto.setLastName(member.getLastName());

        //we need to store localDate as string
        DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE;
        if (member.getDateOfBirth() != null) {
            memberDto.setDateOfBirth(formatter.format(member.getDateOfBirth()));
        }

        //map postalAddress
        if (member.getPostalAddress() != null) {
        memberDto.setAddress(AddressMapper.mapToAddressDto(member.getPostalAddress()));
        }
        memberDto.setEmail(member.getEmail());
        memberDto.setPhone(member.getPhone());

        if (member.getMembershipStarted() != null) {
            memberDto.setMembershipStarted(formatter.format(member.getMembershipStarted()));
        }

        if (member.getMembershipEnded() != null) {
            memberDto.setMembershipEnded(formatter.format(member.getMembershipEnded()));
        }

        memberDto.setIsActive(member.getIsActive());
        memberDto.setBarcodeNumber(member.getBarcodeNumber());

        return memberDto;
    }

    //method to map dto to entity
    public static Member mapToMemberEntity(MemberDto memberDto) {
        Member member = new Member();
        member.setId(memberDto.getId());
        member.setFirstName(memberDto.getFirstName());
        member.setLastName(memberDto.getLastName());

        //map String from dto to localDate
        member.setDateOfBirth(LocalDate.parse(memberDto.getDateOfBirth()));

        //postal address mapping
        if (memberDto.getAddress() != null) {
            member.setPostalAddress(AddressMapper.mapToPostalAddressEntity(memberDto.getAddress()));
        }
        member.setEmail(memberDto.getEmail());
        member.setPhone(memberDto.getPhone());

        member.setMembershipStarted(LocalDate.parse(memberDto.getMembershipStarted()));

        if (memberDto.getMembershipEnded() != null) {
            member.setMembershipEnded(LocalDate.parse(memberDto.getMembershipEnded()));
        }
        member.setIsActive(memberDto.getIsActive());
        member.setBarcodeNumber(memberDto.getBarcodeNumber());

        return member;
    }
}
