package org.firstprfoundation.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.firstprfoundation.service.ProgramService;
import org.firstprfoundation.web.dto.AttachHeroRequest;
import org.firstprfoundation.web.dto.CreateProgramRequest;
import org.firstprfoundation.web.dto.ProgramDetailResponse;
import org.firstprfoundation.web.dto.UpdateProgramRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@Tag(name = "Admin programs", description = "Create, update, publish programs and attach hero images")
@SecurityRequirement(name = "bearer-jwt")
@RestController
@RequestMapping("/api/v1/admin/programs")
@PreAuthorize("hasAnyRole('program_manager', 'admin')")
public class AdminProgramController {

    private final ProgramService programService;

    public AdminProgramController(ProgramService programService) {
        this.programService = programService;
    }

    @Operation(summary = "List all programs", description = "Returns drafts and published programs for admin users.")
    @GetMapping
    public List<ProgramDetailResponse> listPrograms() {
        return programService.listAllForAdmin();
    }

    @Operation(summary = "Create program draft")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProgramDetailResponse createProgram(@Valid @RequestBody CreateProgramRequest request) {
        return programService.create(request);
    }

    @Operation(summary = "Update program draft")
    @PutMapping("/{id}")
    public ProgramDetailResponse updateProgram(
            @PathVariable UUID id, @Valid @RequestBody UpdateProgramRequest request) {
        return programService.update(id, request);
    }

    @Operation(summary = "Publish program", description = "Requires publisher or admin role.")
    @PostMapping("/{id}/publish")
    @PreAuthorize("hasAnyRole('publisher', 'admin')")
    public ProgramDetailResponse publishProgram(@PathVariable UUID id) {
        return programService.publish(id);
    }

    @Operation(summary = "Attach hero image", description = "Links a MinIO asset key to the program.")
    @PostMapping("/{id}/hero")
    public ProgramDetailResponse attachHero(
            @PathVariable UUID id, @Valid @RequestBody AttachHeroRequest request) {
        return programService.attachHeroAsset(id, request.assetKey());
    }
}
