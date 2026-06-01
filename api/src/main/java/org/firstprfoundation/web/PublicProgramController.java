package org.firstprfoundation.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.firstprfoundation.service.ProgramService;
import org.firstprfoundation.web.dto.ProgramDetailResponse;
import org.firstprfoundation.web.dto.ProgramSummaryResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Public programs", description = "Published program pages for the public site")
@RestController
@RequestMapping("/api/v1/public/programs")
public class PublicProgramController {

    private final ProgramService programService;

    public PublicProgramController(ProgramService programService) {
        this.programService = programService;
    }

    @Operation(summary = "List published programs")
    @GetMapping
    public List<ProgramSummaryResponse> listPrograms() {
        return programService.listPublished();
    }

    @Operation(summary = "Get published program by slug")
    @GetMapping("/{slug}")
    public ProgramDetailResponse getProgram(@PathVariable String slug) {
        return programService.getPublishedBySlug(slug);
    }
}
