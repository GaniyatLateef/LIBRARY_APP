package com.library.libraryApp.service.implementation;

import com.library.libraryApp.dto.AddressDto;
import com.library.libraryApp.dto.MemberDto;
import com.library.libraryApp.dto_entity_mapper.AddressMapper;
import com.library.libraryApp.dto_entity_mapper.MemberMapper;
import com.library.libraryApp.entity.Member;
import com.library.libraryApp.entity.PostalAddress;
import com.library.libraryApp.exception.ResourceNotFoundException;
import com.library.libraryApp.repository.AddressRepository;
import com.library.libraryApp.repository.MemberRepository;
import com.library.libraryApp.service.MemberService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
@Transactional
public class MemberServiceImpl implements MemberService {

    private static final Logger logger = LoggerFactory.getLogger(MemberServiceImpl.class);

    private final MemberRepository memberRepository;

    private final AddressRepository addressRepository;

    private final AddressServiceImpl addressService;

    private final EntityManager entityManager;

    @Override
    public MemberDto addMember(MemberDto memberDto) {

        logger.info("addMember: {}", memberDto);

        PostalAddress postalAddress = new PostalAddress();

        //1.deal with postal address
        AddressDto addressDto = memberDto.getAddress();
        if (addressDto != null) {
            postalAddress = AddressMapper.mapToPostalAddressEntity(addressDto);
            postalAddress = addressRepository.save(postalAddress);
        }

        //convert memberDto to member Entity
        Member member = MemberMapper.mapToMemberEntity(memberDto);

        //add the address in the entity (setting postalAddress field
        if (postalAddress != null) member.setPostalAddress(postalAddress);

        //save the entity in the DB
        member = memberRepository.save(member);

        //convert Entity back to Dto and return it
        return MemberMapper.mapToMemberDto(member);
    }

    @Override
    public List<MemberDto> getAllMembers() {
        logger.info("getAllMembers");
        List<Member> members = memberRepository.findAll();
        return members.stream()
            .map(MemberMapper::mapToMemberDto)
            .collect(Collectors.toList());
    }

    @Override
    public MemberDto getMemberById(Long id) {
        logger.info("getMemberById: {}", id);
       Optional<Member> optionalMember =  memberRepository.findById(id);
       Member member = optionalMember.orElseThrow(
           () -> new ResourceNotFoundException("Member", "ID", id));
       return MemberMapper.mapToMemberDto(member);
    }

    @Override
    @Transactional
    public  MemberDto updateMember(MemberDto memberDto) {
        logger.info("updateMember: {}", memberDto);
        //1.find existing member by id
        Optional<Member> optionalMember = memberRepository.findById(memberDto.getId());
        Member memberToUpdate = optionalMember.orElseThrow(
            () -> new ResourceNotFoundException("Member", "ID", memberDto.getId())
        );

        //2. do partial update of the member (only non-null field)
        updateMemberEntityFromDto(memberToUpdate, memberDto);

        //3.save updated member
        memberToUpdate = memberRepository.save(memberToUpdate);

        //return updated memberDto
        return MemberMapper.mapToMemberDto(memberToUpdate);
    }

    @Override
    public void deleteMember(Long id) {
        logger.info("deleteMember by id: {}", id);
        if (!memberRepository.existsById(id)) {
            throw new ResourceNotFoundException("Member", "ID", id);
        }
        memberRepository.deleteById(id);
    }

    @Override
    public List<MemberDto> findMembersByCriteria(Long id, String firstName, String lastName, String barcodeNumber) {
        logger.info("find Members by Criteria: {}{}{}{}", id, firstName, lastName, barcodeNumber);
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Member> cq = cb.createQuery(Member.class);
        Root<Member> memberRoot = cq.from(Member.class);
        List<Predicate> predicates = new ArrayList<>();

        if (id != null) predicates.add(cb.equal(memberRoot.get("id"), id));
        if (firstName != null) predicates.add(cb.like(cb.lower(memberRoot.get("firstName")),
            "%" + firstName.toLowerCase() + "%"));
        if (lastName != null) predicates.add(cb.like(cb.lower(memberRoot.get("lastName")),
            "%" + lastName.toLowerCase() + "%"));
        if (barcodeNumber != null) predicates.add(cb.like(cb.lower(memberRoot.get("barcodeNumber")),
            "%" + barcodeNumber.toLowerCase() + "%"));

        cq.where(cb. and (predicates.toArray(new Predicate[0])));

        List<Member> result = entityManager.createQuery(cq).getResultList();

        return result.stream()
            .map(MemberMapper::mapToMemberDto)
            .collect(Collectors.toList());
    }

    private void updateMemberEntityFromDto(Member memberToUpdate, MemberDto memberDto) {
        if (memberDto.getFirstName() != null)
            memberToUpdate.setFirstName(memberDto.getFirstName());
        if (memberDto.getLastName() != null)
            memberToUpdate.setLastName(memberDto.getLastName());
        if (memberDto.getDateOfBirth() != null)
            memberToUpdate.setDateOfBirth(LocalDate.parse(memberDto.getDateOfBirth()));
        if (memberDto.getEmail() != null)
            memberToUpdate.setEmail(memberDto.getEmail());
        if (memberDto.getPhone() != null)
            memberToUpdate.setPhone(memberDto.getPhone());
        if (memberDto.getBarcodeNumber() != null)
            memberToUpdate.setBarcodeNumber(memberDto.getBarcodeNumber());
        if (memberDto.getMembershipStarted() != null)
            memberToUpdate.setMembershipStarted(LocalDate.parse(memberDto.getMembershipStarted()));

        //the member is active if membershipEnded = null
        if (memberDto.getMembershipEnded() != null) {
            if (memberDto.getMembershipEnded().isEmpty()) {
                memberToUpdate.setMembershipEnded(null);
                memberToUpdate.setIsActive(true);
            } else {
                memberToUpdate.setMembershipEnded(LocalDate.parse(memberDto.getMembershipEnded()));
                memberToUpdate.setIsActive(false);
            }

         //updating the address
        if (memberDto.getAddress() != null) {
            //if the member already has the address, update it
            //otherwise create a new PostalAddress entity
            PostalAddress addressToUpdate;
            if (memberToUpdate.getPostalAddress() != null) {
                addressToUpdate = memberToUpdate.getPostalAddress();
            } else {
                addressToUpdate = new PostalAddress();
            }
            //to update PostalAddress entity, we will use existing address service
            addressService.updateAddressEntityFromDto(addressToUpdate, memberDto.getAddress());
            //save the updated address to DB
            addressRepository.save(addressToUpdate);
            //associate the updated address to member
            memberToUpdate.setPostalAddress(addressToUpdate);
        }
            }
        }
    }

