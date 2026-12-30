package com.bervan.interviewapp.api;

import com.bervan.common.config.EntityConfigValidator;
import com.bervan.common.controller.OwnedResourceController;
import com.bervan.common.mapper.BervanDTOMapper;
import com.bervan.interviewapp.codingtask.CodingTask;
import com.bervan.interviewapp.codingtask.CodingTaskService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/interview/coding-tasks")
public class CodingTaskRestController extends OwnedResourceController<CodingTask, CodingTaskDto> {

    protected CodingTaskRestController(CodingTaskService service, BervanDTOMapper mapper, EntityConfigValidator validator) {
        super(service, mapper, validator, CodingTask.class, CodingTaskDto.class, "coding-tasks");
    }

    @GetMapping
    public ResponseEntity<Page<CodingTaskDto>> list(
            @RequestParam MultiValueMap<String, String> allParams,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "1000") int size) {
        return super.search(allParams, page, size, CodingTaskDto.class, CodingTask.class);
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody CodingTaskDto req) {
        return super.create(req);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable UUID id, @RequestBody CodingTaskDto req) {
        req.setId(id);
        return super.update(req);
    }
}
