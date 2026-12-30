package com.bervan.interviewapp.api;

import com.bervan.common.config.EntityConfigValidator;
import com.bervan.common.controller.OwnedResourceController;
import com.bervan.common.mapper.BervanDTOMapper;
import com.bervan.common.search.model.SortDirection;
import com.bervan.interviewapp.interviewquestions.InterviewQuestionService;
import com.bervan.interviewapp.interviewquestions.Question;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/interview/questions")
public class InterviewQuestionsRestController extends OwnedResourceController<Question, InterviewQuestionDto> {

    private final InterviewQuestionService questionService;

    protected InterviewQuestionsRestController(InterviewQuestionService service, BervanDTOMapper mapper, EntityConfigValidator validator) {
        super(service, mapper, validator, Question.class, InterviewQuestionDto.class, "questions");
        this.questionService = service;
    }

    @GetMapping("/tags")
    public ResponseEntity<List<String>> getTags() {
        Set<String> tags = questionService.getAllDistinctTags();
        return ResponseEntity.ok(tags.stream().sorted().toList());
    }

    @GetMapping("/by-tag-difficulty")
    public ResponseEntity<List<InterviewQuestionDto>> getByTagAndDifficulty(
            @RequestParam String tag,
            @RequestParam Integer difficulty) {
        List<Question> questions = questionService.findByTagsAndDifficulty(List.of(tag), difficulty);
        List<InterviewQuestionDto> dtos = questions.stream()
                .map(q -> mapper.map(q, InterviewQuestionDto.class))
                .toList();
        return ResponseEntity.ok(dtos);
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody InterviewQuestionDto req) {
        return super.create(req);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable UUID id, @RequestBody InterviewQuestionDto req) {
        req.setId(id);
        return super.update(req);
    }

    @GetMapping
    public ResponseEntity<Page<InterviewQuestionDto>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return super.load(page, size, InterviewQuestionDto.class, "id", SortDirection.ASC);
    }
}
