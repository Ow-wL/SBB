package com.mysite.sbb.answer.controller;

import com.mysite.sbb.answer.dto.AnswerDto;
import com.mysite.sbb.answer.entity.Answer;
import com.mysite.sbb.answer.service.AnswerService;
import com.mysite.sbb.member.entity.Member;
import com.mysite.sbb.member.service.MemberService;
import com.mysite.sbb.question.entity.Question;
import com.mysite.sbb.question.service.QuestionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.time.LocalDateTime;

@Controller
@RequiredArgsConstructor
@Slf4j
@RequestMapping("/answer")
public class AnswerController {

    // final 필수 RequiredArgsConstructor 필수 -> 미작성 시 NullPointException 발생
    private final QuestionService questionService;
    private final AnswerService answerService;
    private final MemberService memberService;

//    @PostMapping("/answer/create/{id}")
//    public String createAnswer(@PathVariable("id") Long id,
//                               @RequestParam(value = "content") String content){
//        log.info("===========> id : {}, content : {}", id, content);
//        Question question = questionService.getQuestion(id);
//        Answer answer = Answer.builder()
//                .question(question)
//                .content(content)
//                .created(LocalDateTime.now())
//                .build();
//        answerService.createAnswer(answer);
//        return "redirect:/question/" + question.getId();
//    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/create/{id}")
    public String createAnswer(@PathVariable("id") Long id,
                               @Valid AnswerDto answerDto,
                               BindingResult bindingResult,
                               Principal principal,
                               Model model){
        log.info("===========> id : {}, answerDto : {}", id, answerDto);

        Question question = questionService.getQuestion(id);

        if(bindingResult.hasErrors()) {
            model.addAttribute("question", question);
            return "question/detail";
        }

        Member author = memberService.getMember(principal.getName());
        answerService.createAnswer(question, answerDto, author);
        return "redirect:/question/" + question.getId();
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/modify/{id}")
    public String modify(@PathVariable("id") Long id,
                         AnswerDto answerDto, Principal principal) {
        Answer answer = answerService.getAnswer(id);
        if(!answer.getAuthor().getUsername().equals(principal.getName())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "수정 권한이 없습니다.");
        }
        answerDto.setContent(answer.getContent());

        return "answer/modifyForm";
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/modify/{id}")
    public String modify(@PathVariable("id") Long id,
                         @Valid AnswerDto answerDto,
                         BindingResult bindingResult,
                         Principal principal) {
        if(bindingResult.hasErrors()) {
            return "answer/modifyForm";
        }

        Answer answer = answerService.getAnswer(id);
        if(!answer.getAuthor().getUsername().equals(principal.getName())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "수정 권한이 없습니다.");
        }

        answerService.modify(answer, answerDto);
        return "redirect:/question/" + answer.getQuestion().getId();
    }

    @PreAuthorize("isAuthenticated()") // 로그인한 사용자만 접근 가능
    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id,
                         AnswerDto answerDto,
                         Principal principal) {
        Answer answer = answerService.getAnswer(id);
        if(!answer.getAuthor().getUsername().equals(principal.getName())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "삭제 권한이 없습니다.");
        }
        answerService.delete(id);
        return "redirect:/question/" + answer.getQuestion().getId();
    }
}
