package com.hometek.homecamserver.user.controller;


import com.hometek.homecamserver.user.dto.MemberResDto;
import com.hometek.homecamserver.user.dto.MemberDto;
import com.hometek.homecamserver.user.entity.Member;
import com.hometek.homecamserver.user.entity.MemberRole;
import com.hometek.homecamserver.user.service.MemberService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StopWatch;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Controller
@RequestMapping("/v1/user")
@RequiredArgsConstructor
@Slf4j
public class MemberController {

    private final MemberService memberService;
    private static final long EXPIRATION_TIME = TimeUnit.MINUTES.toMillis(30); // 30분
    private static final long DURATION_TIME = TimeUnit.MINUTES.toMillis(60); // 30분
//    private static final PassiveExpiringMap<String, LoginAttempt> loginAttemptsMap =
//            new PassiveExpiringMap<>(DURATION_TIME);

    @GetMapping("/register")
    public String registerForm(Model model) {
//        String sRole = (String) session.getAttribute("roles");
//        if(sRole==null || !sRole.equals("ROLE_ADMIN")){
//            model.addAttribute("authorityError", true);
//            model.addAttribute("errorMessage", "관리자 권한이 없습니다.");
//        }
        return "/register";
    }

    @PostMapping("/register")
    public String registerMember(@ModelAttribute MemberDto memberDto, Model model) {
//        String sRole = (String) session.getAttribute("roles");
//        if (sRole == null || !sRole.equals("ROLE_ADMIN")) {
//            model.addAttribute("authorityError", true);
//            model.addAttribute("errorMessage", "관리자 권한이 없습니다.");
//            String sLog  = String.format("LoginID: %s  등록할 UserID: %s  ",session.getAttribute("userId"),memberDto.getUserId());
//            log.error("[사용자 등록 실패 - 관리자 권한이 없습니다]  " + sLog);
//
//            return "/register"; // 에러 메시지와 함께 등록 페이지로 돌아감
//        }

        // Password validation regex
        String passwordPattern = "^(?=.*[A-Za-z])(?=.*\\d)(?=.*[!@#$%^&*])[A-Za-z\\d!@#$%^&*]{8,16}$";
        if (!memberDto.getPassword().matches(passwordPattern)) {
            model.addAttribute("registerError", true);
            model.addAttribute("errorMessage", "비밀번호는 8-16 자리이며 특수문자, 영문자, 숫자를 혼용해야 합니다.");
//            String sLog  = String.format("LoginID: %s  등록할 UserID: %s  ",session.getAttribute("userId"),memberDto.getUserId());
            log.error("[사용자 등록 실패- 비밀번호는 8-16 자리이며 특수문자, 영문자, 숫자를 혼용해야 합니다.]  ");

            return "/register";  // 에러 메시지와 함께 등록 페이지로 돌아감
        }

        Member member = new Member();
        member.setUserId(memberDto.getUserId());
        member.setPassword(memberDto.getPassword());
        member.setUserName(memberDto.getUserName());
        List<MemberRole> roles = new ArrayList<>();
        if(memberDto.getRole().equals("ROLE_ADMIN")){
            roles.add(MemberRole.ROLE_ADMIN);
        }
        else {
            roles.add(MemberRole.ROLE_USER);
        }
        member.setMemberRoles(roles);
        memberService.registerNewMember(member);


        // MemberHistory 기록
//        Member adminMember = memberService.search((String) session.getAttribute("userId"));
//        memberService.logMemberEvent(adminMember.getUserId(), "REGISTER", "New member registered", member.getUserId(), roles.get(0));
//
//
//        String sLog  = String.format("LoginID: %s  등록할 UserID: %s  Role: %s",session.getAttribute("userId"), member.getUserId(),member.getMemberRoles().toString());
//        log.error("[사용자 등록 성공]  " + sLog);

        return "redirect:/v1/user/login";

    }
    @GetMapping("/login")
    public String loginForm(@RequestParam(required = false) Boolean expiredToken,Model model) {
        if(expiredToken !=null){
            model.addAttribute("expiredToken",expiredToken);
        }
        return "/login";
    }
    @PostMapping("/plogin")
    public String plogin(@RequestParam String userId, @RequestParam String password, HttpSession session, Model model) {
        long currentTime = System.currentTimeMillis();

        String sToken = memberService.login(userId, password);

        if (sToken == null) {

            model.addAttribute("loginError", true);
            model.addAttribute("errorMessage", "ID 또는 Password 가 없거나 잘못 입력되었습니다.");

            String sLog  = String.format("UserID: %s ", userId);
            log.error("[사용자 로그인 실패]  " + sLog);
            return "/login";
        } else {
            // 로그인 성공 시 실패 횟수 초기화

            session.setAttribute("token", sToken);
            session.setAttribute("userId", userId);
            session.setAttribute("roles", memberService.search(userId).getMemberRoles().iterator().next().name());
            String sLog  = String.format("Login UserID : %s  Role: %s", userId,session.getAttribute("roles"));
            log.error("[사용자 로그인 성공]  " + sLog);

            // MemberHistory 기록
//            Member member = memberService.search(userId);

            return "redirect:/v1/web/main";
        }
    }

    private static class LoginAttempt {
        private int attempts;
        private long lastAttemptTime;

        public LoginAttempt(int attempts, long lastAttemptTime) {
            this.attempts = attempts;
            this.lastAttemptTime = lastAttemptTime;
        }

        public int getAttempts() {
            return attempts;
        }

        public long getLastAttemptTime() {
            return lastAttemptTime;
        }

        public void incrementAttempts() {
            this.attempts++;
        }

        public void setLastAttemptTime(long lastAttemptTime) {
            this.lastAttemptTime = lastAttemptTime;
        }
    }
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();  // 세션 전체를 무효화
        return "redirect:/v1/user/login";  // 로그아웃 후 로그인 페이지로 리다이렉트
    }


//    @PostMapping("/delete/{id}")
//    public String deleteMember(@PathVariable Long id,HttpSession session) {
//        String roles = (String) session.getAttribute("roles");
//        Optional<Member> member = memberService.find(id);
//        if(roles.equals("ROLE_ADMIN")){
//
////            if(member.get().getUserId().equals("admin")){
////                throw new CommonException(CommonException.ErrorCode.UNAUTHORIZED,"admin 계정은 삭제할수 업습니다.");
//            if(member.get().getUserId().equals("gsretail")){
//                throw new CommonException(CommonException.ErrorCode.UNAUTHORIZED,"gsretail 계정은 삭제할수 업습니다.");
//            }
//            memberService.deleteMember(id);
//            // MemberHistory 기록
//            Member adminMember = memberService.search((String) session.getAttribute("userId"));
//            memberService.logMemberEvent(adminMember.getUserId(), "DELETE", "Member deleted", member.get().getUserId(), member.get().getMemberRoles().get(0));
//
//
//            String sLog  = String.format("Login ID: %s , 삭제할 UserID: %s  ",  session.getAttribute("userId"), member.get().getUserId());
//            log.error("[사용자 삭제 성공]  " + sLog);
//        }
//        else {
//            String sLog  = String.format("Login ID: %s , 삭제할 UserID: %s  ",  session.getAttribute("userId"), member.get().getUserId());
//            log.error("[사용자 삭제 실패 - 권한이 없슴]  " + sLog);
//
//            throw new CommonException(CommonException.ErrorCode.UNAUTHORIZED,"삭제 권한이 없습니다.");
//
//        }
//        return "redirect:/v1/web/manage";
//    }
    @GetMapping("/update/{id}")
    public Object update( @RequestParam(required = false) Boolean passwordChangeErr,Model model,HttpSession session) {
        StopWatch sw = new StopWatch("Controller | Integration");
        sw.start("04. 멤버리스트 가져오기");
        String userId = (String)session.getAttribute("userId");
        Member member = memberService.search(userId);


        if (passwordChangeErr != null) {
            model.addAttribute("passwordChangeErr", passwordChangeErr);
        }
        model.addAttribute("member", member);
        sw.stop();
        log.debug(sw.getTotalTimeSeconds() + " sec, " + sw.prettyPrint());
//        System.out.printf("%f sec, %s%n", sw.getTotalTimeSeconds(), sw.prettyPrint());


        return "/update";
    }
//    @PostMapping("/update")
//    public String updateMember(@ModelAttribute MemberUpdateDto memberUpdateDto, HttpSession session,Model model) throws ChangeSetPersister.NotFoundException {
//        // Password validation regex
//        String passwordPattern = "^(?=.*[A-Za-z])(?=.*\\d)(?=.*[!@#$%^&*])[A-Za-z\\d!@#$%^&*]{8,16}$";
//        if (!memberUpdateDto.getPassword().matches(passwordPattern)) {
//            model.addAttribute("passwordChangeErr", true);
//            model.addAttribute("errorMessage", "비밀번호는 8-16 자리이며 특수문자, 영문자, 숫자를 혼용해야 합니다.");
//            return "redirect:/v1/user/update/" + memberUpdateDto.getId();  // 에러 메시지와 함께 등록 페이지로 돌아감
//        }
//
//            Boolean bResult = memberService.updateMember(memberUpdateDto);
//            if (bResult) {
//                String sLog  = String.format("Login ID: %s , 갱신 UserID: %s  ",  session.getAttribute("userId"), memberUpdateDto.getUserId());
//                log.error("[사용자 갱신 성공]  " + sLog);
//                // MemberHistory 기록
//                Member member = memberService.search((String) session.getAttribute("userId"));
//                List<MemberRole> roles = new ArrayList<>();
//                if(memberUpdateDto.getRole()!=null){
//                    if(memberUpdateDto.getRole().equals("ROLE_ADMIN")){
//                        roles.add(MemberRole.ROLE_ADMIN);
//                    }
//                    else {
//                        roles.add(MemberRole.ROLE_USER);
//                    }
//                }
//                else {
//                    roles.add(MemberRole.ROLE_USER);
//                }
//                memberService.logMemberEvent(member.getUserId(), "UPDATE", "Member updated", memberUpdateDto.getUserId(), roles.get(0));
//
//
//                if (session.getAttribute("userId") != null && session.getAttribute("userId").equals(memberUpdateDto.getUserId())) {
//                    return "redirect:/v1/user/login";
//                }
//                else {
//                    return "redirect:/v1/web/manage";
//                }
//            }
//            else {
//                String sLog  = String.format("Login ID: %s , 갱신 UserID: %s  ",  session.getAttribute("userId"), memberUpdateDto.getUserId());
//                log.error("[사용자 갱신 실패 ]  " + sLog);
//
//                model.addAttribute("passwordChangeErr", true);
//                return "redirect:/v1/user/update/" + memberUpdateDto.getId();
//            }
//
//    }
//
//    @GetMapping("/history")
//    public String searchMemberHistory(
//            @RequestParam(value = "page", defaultValue = "1") int page,
//            @RequestParam(value = "size", defaultValue = "10") int size,
//            @RequestParam(value = "startDate", defaultValue = "") String authDateBegin,
//            @RequestParam(value = "endDate", defaultValue = "") String authDateEnd,
//            @RequestParam(value = "actorId", defaultValue = "") String actorId,
//            Model model, HttpSession session
//            ) {
//
//            StopWatch sw = new StopWatch("Controller | Integration");
//            sw.start("03.로그 정보 리스트를 가져오기");
//            Pageable pageable = PageRequest.of(page - 1, size);
//
//
//            MemberHistoryRequestDto requestDto = new MemberHistoryRequestDto(actorId,authDateBegin,authDateEnd);
//
//            Page<MemberHistoryDto> memberHistories = memberService.searchMemberHistory(requestDto,pageable);
//
//
//            model.addAttribute("memberHistories", memberHistories);
//            model.addAttribute("search",requestDto);
//
//            int totalPages = memberHistories.getTotalPages();
//            int currentPage = memberHistories.getNumber();
//            int startPage = Math.max(0, (currentPage / 5) * 5);
//            int endPage = Math.min(totalPages, startPage + 5);
//
//            List<Integer> pageNumbers = IntStream.range(startPage, endPage)
//                    .boxed()
//                    .collect(Collectors.toList());
//
//            model.addAttribute("pageNumbers", pageNumbers);
//            model.addAttribute("currentPage", currentPage);
//            model.addAttribute("totalPages", totalPages);
//            model.addAttribute("startPage", startPage);
//            model.addAttribute("endPage", endPage);
//
//        return "/historySearch";
//    }

}
