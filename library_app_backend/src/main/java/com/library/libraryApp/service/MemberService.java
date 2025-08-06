package com.library.libraryApp.service;

import com.library.libraryApp.dto.MemberDto;

import java.util.List;

public interface MemberService {

    MemberDto addMember(MemberDto memberDto);

    List<MemberDto> getAllMembers();

    MemberDto getMemberById(Long id);

    MemberDto updateMember(MemberDto memberDto);

    void deleteMember(Long id);

    List<MemberDto> findMembersByCriteria(Long id, String firstName, String lastName, String barcodeNumber);
}
