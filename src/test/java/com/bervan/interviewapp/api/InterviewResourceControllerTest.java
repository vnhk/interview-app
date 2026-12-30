package com.bervan.interviewapp.api;

import com.bervan.common.config.EntityConfigValidator;
import com.bervan.common.mapper.BervanDTOMapper;
import com.bervan.common.search.SearchRequest;
import com.bervan.common.search.model.SortDirection;
import com.bervan.interviewapp.codingtask.CodingTask;
import com.bervan.interviewapp.codingtask.CodingTaskService;
import com.bervan.interviewapp.interviewquestions.InterviewQuestionService;
import com.bervan.interviewapp.questionconfig.QuestionConfigService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.hamcrest.Matchers.startsWith;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class InterviewResourceControllerTest {
    private static final String TASKS = "/api/interview/coding-tasks";
    private final CodingTaskService tasks = mock(CodingTaskService.class);
    private final InterviewQuestionService questions = mock(InterviewQuestionService.class);
    private final QuestionConfigService configs = mock(QuestionConfigService.class);
    private final BervanDTOMapper mapper = mock(BervanDTOMapper.class);
    private MockMvc mvc;

    @BeforeEach
    void configure() {
        var validator = mock(EntityConfigValidator.class);
        var controller = new CodingTaskRestController(tasks, mapper, validator);
        ReflectionTestUtils.setField(controller, "objectMapper", new ObjectMapper());
        mvc = MockMvcBuilders.standaloneSetup(controller,
                new InterviewQuestionsRestController(questions, mapper, validator),
                new QuestionConfigRestController(configs, mapper, validator)).build();
    }

    @Test
    void detailUpdateAndDeleteRespectPathIdentity() throws Exception {
        var id = UUID.randomUUID();
        var original = new CodingTask();
        original.setId(id);
        var dto = new CodingTaskDto();
        dto.setId(id);
        when(tasks.loadById(id)).thenReturn(Optional.of(original));
        when(tasks.save(original)).thenReturn(original);
        when(mapper.map(original, CodingTaskDto.class)).thenReturn(dto);
        when(mapper.map(any(CodingTaskDto.class))).thenReturn(new CodingTask());

        mvc.perform(get(TASKS + "/" + id)).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(id.toString()));
        mvc.perform(put(TASKS + "/" + id).contentType("application/json")
                .content("{\"id\":\"" + UUID.randomUUID() + "\"}")).andExpect(status().isOk());
        verify(mapper).map(argThat((CodingTaskDto input) -> id.equals(input.getId())));
        verify(tasks).save(same(original));
        mvc.perform(delete(TASKS + "/" + id)).andExpect(status().isNoContent());
        verify(tasks).delete(same(original));
        mvc.perform(delete(TASKS + "/" + UUID.randomUUID())).andExpect(status().isNotFound());
    }

    @Test
    void exportUsesTheResourceNameAndImportDiscardsTheSubmittedId() throws Exception {
        var file = new MockMultipartFile("file", "items.json", "application/json",
                ("[{\"id\":\"" + UUID.randomUUID() + "\",\"name\":\"Example\"}]").getBytes());
        var task = new CodingTask();
        when(mapper.map(any(CodingTaskDto.class))).thenAnswer(call -> {
            CodingTaskDto input = call.getArgument(0);
            assertNull(input.getId());
            return task;
        });
        mvc.perform(multipart(TASKS + "/import").file(file))
                .andExpect(status().isOk()).andExpect(jsonPath("$.imported").value(1));
        verify(tasks).save(task);
        mvc.perform(get(TASKS + "/export")).andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", startsWith("attachment; filename=\"coding-tasks-export-")));
        verify(tasks).load(any(SearchRequest.class), eq(PageRequest.of(0, 100_000)));
    }

    @Test
    void listsKeepIndependentPageSizesAndSpecializedQuestionRoutes() throws Exception {
        mvc.perform(get(TASKS)).andExpect(status().isOk());
        mvc.perform(get("/api/interview/question-configs")).andExpect(status().isOk());
        verify(tasks).load(any(), eq(PageRequest.of(0, 1000)), eq("id"), eq(SortDirection.ASC));
        verify(configs).load(any(), eq(PageRequest.of(0, 20)), eq("id"), eq(SortDirection.ASC));
        when(questions.getAllDistinctTags()).thenReturn(Set.of("SQL", "Java"));
        mvc.perform(get("/api/interview/questions/tags")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value("Java"));
    }
}
