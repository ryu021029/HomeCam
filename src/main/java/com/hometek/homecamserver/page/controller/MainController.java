
package com.hometek.homecamserver.page.controller;

import com.hometek.homecamserver.user.entity.Member;
import com.hometek.homecamserver.user.repository.MemberRepository;
import com.hometek.homecamserver.user.service.MemberService;
import io.swagger.v3.oas.annotations.Hidden;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Slf4j
@RequiredArgsConstructor
@Controller
@Hidden
@RequestMapping(MainController.PATH)
public class MainController {

    private final MemberService memberService;
    private final MemberRepository memberRepository;
    public static final String PATH = "/v1/web";
    @GetMapping("/main")
    public String mainPage(HttpSession session, Model model) {
        String userId = (String)session.getAttribute("userId");
        Member me = memberService.search(userId);

        // 세션에 닉네임 저장 (필요시)
        model.addAttribute("userName", me.getUserName());
        model.addAttribute("userId", me.getUserId());

        return "/main"; // templates/main.html
    }

}
