package com.hometek.homecamserver.user.service;


import com.hometek.homecamserver.common.exception.CustomException;
import com.hometek.homecamserver.common.security.JwtTokenProvider;
import com.hometek.homecamserver.user.entity.Member;
import com.hometek.homecamserver.user.entity.MemberRole;
import com.hometek.homecamserver.user.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.crossstore.ChangeSetPersister;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MemberService {


    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationManager authenticationManager;


    @Transactional
    public void registerNewMember(Member member) {

        if (!memberRepository.existsByUserId(member.getUserId())) {
            member.setPassword(passwordEncoder.encode(member.getPassword()));
            memberRepository.save(member);
        } else {
            throw new CustomException("Username is already in use", HttpStatus.UNPROCESSABLE_ENTITY);
        }
    }
//    /**
//     * 새로운 MemberHistory 기록을 남깁니다.
//     *
//     * @param memberId      작업 대상의 사용자 ID
//     * @param eventType     이벤트 타입 (예: REGISTER, LOGIN, DELETE, UPDATE)
//     * @param eventDetails  이벤트 상세 정보
//     * @param actorId       작업을 수행한 사용자의 ID
//     * @param memberRole    작업을 수행한 사용자의 역할
//     */
//    @Transactional
//    public void logMemberEvent(String actorId, String eventType, String eventDetails, String memberId, MemberRole memberRole) {
//        MemberHistory history = new MemberHistory();
//        history.setMemberId(memberId);
//        history.setEventType(eventType);
//        LocalDateTime now = LocalDateTime.now();
//
//        // 날짜와 시간을 원하는 형식으로 포맷합니다.
//        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
//        String formattedDateTime = now.format(formatter);
//        history.setEventTimestamp(formattedDateTime);
//        history.setEventDetails(eventDetails);
//        history.setActorId(actorId);
//        history.setMemberRole(memberRole);
//
//        memberHistoryRepository.save(history);
//    }


//    public Page<MemberHistoryDto> searchMemberHistory(MemberHistoryRequestDto requestDto, Pageable pageable) {
//
//        String startDateTime="";
//        String endDateTime="";
//
//        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
//        if(!requestDto.getAuthDateBegin().isEmpty()){
//            LocalDate dateBegin = LocalDate.parse(requestDto.getAuthDateBegin());
//            startDateTime = dateBegin.atStartOfDay().format(formatter);
//        }
//        if(!requestDto.getAuthDateEnd().isEmpty()){
//            LocalDate dateEnd = LocalDate.parse(requestDto.getAuthDateEnd());
//            // LocalDate를 LocalDateTime으로 변환하여 23시 59분 59초를 설정
//            LocalDateTime localDateTime = dateEnd.atTime(23, 59, 59);
//
//            // 포매터를 사용하여 문자열로 변환
//            endDateTime = localDateTime.format(formatter);
//        }
//
//        Page<MemberHistory> memberHistories = memberHistoryRepository.findByActorIdAndEventTimestampBetween(
//                requestDto.getActorId(),
//                startDateTime,
//                endDateTime,
//                pageable);
//
////        Page<MemberHistory> memberHistories = memberHistoryRepository.findAll(pageable);
//        return memberHistories.map((memberHistory) ->MemberHistoryMapper.toDto(memberHistory));
//    }


//    public List<MemberResDto> getAllMembers() {
//        List<MemberResDto> memberResDtoList = MemberMapper.toMemberResDtoList(memberRepository.findAll());
//                return memberResDtoList;
//    }

    public String login(String userId, String password) {
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(userId, password));
            return jwtTokenProvider.createToken(userId,  memberRepository.findByUserId(userId).getMemberRoles());
        } catch (AuthenticationException e) {
//            throw new CustomException("Invalid username/password supplied", HttpStatus.UNPROCESSABLE_ENTITY);
            return null;
        }
    }
    public Member search(String userId) {
        Member member = memberRepository.findByUserId(userId);
        if (member == null) {
            throw new CustomException("The user doesn't exist", HttpStatus.NOT_FOUND);
        }
        return member;
    }
//    @Transactional
//    public void deleteMember(Long id) {
//        memberRepository.deleteById(id);
//    }
//    @Transactional
//    public Boolean updateMember(MemberUpdateDto memberUpdateDto) throws ChangeSetPersister.NotFoundException {
//
//
//        //ID check
//
//        Member existingMember = memberRepository.findById(Long.parseLong(memberUpdateDto.getId())).orElseThrow(() -> new ChangeSetPersister.NotFoundException());
//        //현재 비밀번호 체크
//
//        try {
//            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(memberUpdateDto.getUserId(), memberUpdateDto.getCurrentPassword()));
//            existingMember.setUserName(memberUpdateDto.getUserName());
//            existingMember.setPassword(passwordEncoder.encode(memberUpdateDto.getPassword()));
//
//            String sRole = existingMember.getMemberRoles().stream()
//                    .map(Enum::name)
//                    .collect(Collectors.joining(", "));
//            if(sRole.contains("ROLE_ADMIN")){
//                List<MemberRole> roles = new ArrayList<>();
//                if(memberUpdateDto.getRole().equals("ROLE_ADMIN")){
//                    roles.add(MemberRole.ROLE_ADMIN);
//                }
//                else {
//                    roles.add(MemberRole.ROLE_USER);
//                }
//                existingMember.setMemberRoles(roles);
//            }
//            memberRepository.save(existingMember);
//            return true;
//        } catch (AuthenticationException e) {
//            return false;
//        }
//       }
//    public Optional<Member> find(Long id) {
//        return memberRepository.findById(id);
//    }
//    @Transactional
//    public void deleteOldHistory() {
//        // 3년 전 날짜를 계산합니다.
//        LocalDateTime threeYearsAgo = LocalDateTime.now().minusYears(3);
////        LocalDateTime threeYearsAgo = LocalDateTime.now().minusHours(2);
//        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
//        String formattedDate = threeYearsAgo.format(formatter);
//
//        // 3년 이상된 기록을 삭제합니다.
//        memberHistoryRepository.deleteByEventTimestampBefore(formattedDate);
//    }
}
