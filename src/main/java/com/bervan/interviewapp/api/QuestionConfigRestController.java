package com.bervan.interviewapp.api;

import com.bervan.common.config.EntityConfigValidator;
import com.bervan.common.controller.OwnedResourceController;
import com.bervan.common.mapper.BervanDTOMapper;
import com.bervan.interviewapp.questionconfig.QuestionConfig;
import com.bervan.interviewapp.questionconfig.QuestionConfigService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/interview/question-configs")
public class QuestionConfigRestController extends OwnedResourceController<QuestionConfig, QuestionConfigDto> {

    protected QuestionConfigRestController(QuestionConfigService service, BervanDTOMapper mapper, EntityConfigValidator validator) {
        super(service, mapper, validator, QuestionConfig.class, QuestionConfigDto.class, "question-configs");
    }

    @GetMapping
    public ResponseEntity<Page<QuestionConfigDto>> list(
            @RequestParam MultiValueMap<String, String> allParams,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return super.search(allParams, page, size, QuestionConfigDto.class, QuestionConfig.class);
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody QuestionConfigDto req) {
        return super.create(req);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable UUID id, @RequestBody QuestionConfigDto req) {
        req.setId(id);
        return super.update(req);
    }
}
