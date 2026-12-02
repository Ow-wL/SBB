package com.mysite.sbb.answer.service;

import com.mysite.sbb.answer.dto.AnswerDto;
import com.mysite.sbb.answer.entity.Answer;
import com.mysite.sbb.answer.repository.AnswerRepository;
import com.mysite.sbb.member.entity.Member;
import com.mysite.sbb.question.entity.Question;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AnswerService {

    private final AnswerRepository answerRepository;

    public void createAnswer(Answer answer) {
        Answer saved = answerRepository.save(answer);
        log.info("===========> Answer saved: {}", saved);
    }

    public void createAnswer(Question question, AnswerDto answerDto, Member author) {
        Answer answer = Answer.builder()
                .question(question)
                .content(answerDto.getContent())
                .author(author)
                .build();
        Answer saved = answerRepository.save(answer);
        log.info("===========> Answer saved: {}", saved);
    }

    public Answer getAnswer(Long id) {
        Answer answer = answerRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("해당 답변이 없습니다." + id)
        );
        return answer;
    }

    public void modify(Answer answer, @Valid AnswerDto answerDto) {
        answer.setContent(answerDto.getContent());
        answerRepository.save(answer);
    }

    public void delete(Long id) {
        answerRepository.deleteById(id);
    }
}
