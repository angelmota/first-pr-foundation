package org.firstprfoundation.service;

import org.firstprfoundation.domain.Program;
import org.firstprfoundation.domain.ProgramRepository;
import org.firstprfoundation.domain.ProgramStatus;
import org.firstprfoundation.events.EventTypes;
import org.firstprfoundation.exception.ConflictException;
import org.firstprfoundation.exception.ResourceNotFoundException;
import org.firstprfoundation.support.AuthSupport;
import org.firstprfoundation.web.dto.CreateProgramRequest;
import org.firstprfoundation.web.dto.ProgramDetailResponse;
import org.firstprfoundation.web.dto.ProgramMapper;
import org.firstprfoundation.web.dto.ProgramSummaryResponse;
import org.firstprfoundation.web.dto.UpdateProgramRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class ProgramService {

    private final ProgramRepository programRepository;
    private final OutboxService outboxService;
    private final Clock clock;

    public ProgramService(
            ProgramRepository programRepository, OutboxService outboxService, Clock clock) {
        this.programRepository = programRepository;
        this.outboxService = outboxService;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<ProgramSummaryResponse> listPublished() {
        Instant now = clock.instant();
        return programRepository.findPublished(ProgramStatus.PUBLISHED, now).stream()
                .map(ProgramMapper::toSummary)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProgramDetailResponse getPublishedBySlug(String slug) {
        Instant now = clock.instant();
        return programRepository
                .findPublishedBySlug(slug, ProgramStatus.PUBLISHED, now)
                .map(ProgramMapper::toDetail)
                .orElseThrow(() -> new ResourceNotFoundException("Program not found: " + slug));
    }

    @Transactional(readOnly = true)
    public List<ProgramDetailResponse> listAllForAdmin() {
        return programRepository.findAll().stream()
                .sorted((a, b) -> b.getUpdatedAt().compareTo(a.getUpdatedAt()))
                .map(ProgramMapper::toDetail)
                .toList();
    }

    @Transactional
    public ProgramDetailResponse create(CreateProgramRequest request) {
        if (programRepository.findBySlug(request.slug()).isPresent()) {
            throw new ConflictException("Program slug already exists: " + request.slug());
        }

        Program program = new Program();
        program.setSlug(request.slug());
        program.setTitle(request.title());
        program.setSummary(request.summary());
        program.setBodyMd(request.bodyMd());
        program.setStatus(ProgramStatus.DRAFT);

        Program saved = programRepository.save(program);
        emit(EventTypes.PROGRAM_CREATED, saved, programPayload(saved));
        return ProgramMapper.toDetail(saved);
    }

    @Transactional
    public ProgramDetailResponse update(UUID id, UpdateProgramRequest request) {
        Program program = getProgramOrThrow(id);
        if (program.getStatus() == ProgramStatus.ARCHIVED) {
            throw new IllegalStateException("Archived programs cannot be edited");
        }

        program.setTitle(request.title());
        program.setSummary(request.summary());
        program.setBodyMd(request.bodyMd());

        Program saved = programRepository.save(program);
        emit(EventTypes.PROGRAM_UPDATED, saved, programPayload(saved));
        return ProgramMapper.toDetail(saved);
    }

    @Transactional
    public ProgramDetailResponse publish(UUID id) {
        Program program = getProgramOrThrow(id);
        if (program.getStatus() == ProgramStatus.ARCHIVED) {
            throw new IllegalStateException("Archived programs cannot be published");
        }

        program.setStatus(ProgramStatus.PUBLISHED);
        program.setPublishedAt(clock.instant());

        Program saved = programRepository.save(program);
        emit(EventTypes.PROGRAM_PUBLISHED, saved, programPayload(saved));
        return ProgramMapper.toDetail(saved);
    }

    @Transactional
    public ProgramDetailResponse attachHeroAsset(UUID id, String assetKey) {
        Program program = getProgramOrThrow(id);
        program.setHeroAssetKey(assetKey);
        Program saved = programRepository.save(program);
        outboxService.append(
                EventTypes.ASSET_UPLOAD_CONFIRMED,
                "program",
                saved.getId(),
                AuthSupport.currentActorSub(),
                AuthSupport.currentCorrelationId(),
                Map.of(
                        "slug", saved.getSlug(),
                        "title", saved.getTitle(),
                        "heroAssetKey", assetKey));
        return ProgramMapper.toDetail(saved);
    }

    private Program getProgramOrThrow(UUID id) {
        return programRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Program not found: " + id));
    }

    private void emit(String type, Program program, Map<String, Object> payload) {
        outboxService.append(
                type,
                "program",
                program.getId(),
                AuthSupport.currentActorSub(),
                AuthSupport.currentCorrelationId(),
                payload);
    }

    private Map<String, Object> programPayload(Program program) {
        return Map.of(
                "slug", program.getSlug(),
                "title", program.getTitle(),
                "status", program.getStatus().name());
    }
}
