package com.hr.person.controller;

import com.hr.common.dto.PageDTO;
import com.hr.common.dto.Result;
import com.hr.person.dto.*;
import com.hr.person.entity.Person;
import com.hr.person.service.PersonService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 人员管理接口
 */
@RestController
@RequestMapping("/api/v1/person")
@RequiredArgsConstructor
public class PersonController {

    private final PersonService personService;

    // ========== 入职管理 ==========

    @PostMapping("/onboarding")
    public Result<Person> onboard(@Valid @RequestBody OnboardingDTO dto) {
        return Result.success(personService.onboard(dto));
    }

    @GetMapping("/onboarding/{personId}/status")
    public Result<OnboardingStatusDTO> getOnboardingStatus(@PathVariable Long personId) {
        return Result.success(personService.getOnboardingStatus(personId));
    }

    @PutMapping("/onboarding/{personId}/step")
    public Result<Void> completeOnboardingStep(
            @PathVariable Long personId, @Valid @RequestBody OnboardingStepDTO dto) {
        personService.completeOnboardingStep(personId, dto);
        return Result.success(null);
    }

    // ========== 离职管理 ==========

    @PostMapping("/resignation")
    public Result<Void> resign(@Valid @RequestBody ResignationDTO dto) {
        personService.resign(dto);
        return Result.success(null);
    }

    // ========== 异动管理 ==========

    @PostMapping("/changes")
    public Result<ChangeResultDTO> createChange(@Valid @RequestBody ChangeRequestDTO dto) {
        return Result.success(personService.createChange(dto));
    }

    @GetMapping("/changes/{personId}")
    public Result<PageDTO<ChangeResultDTO>> getChanges(
            @PathVariable Long personId,
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "20") long size) {
        return Result.success(personService.getChanges(personId, current, size));
    }

    // ========== 人员查询 ==========

    @GetMapping("/{id}")
    public Result<PersonDetailDTO> getPerson(@PathVariable Long id) {
        return Result.success(personService.getPerson(id));
    }

    @PostMapping("/query")
    public Result<PageDTO<Person>> queryPersons(@RequestBody PersonQueryDTO query) {
        return Result.success(personService.queryPersons(query));
    }

    @PutMapping("/{id}")
    public Result<Person> updatePerson(@PathVariable Long id, @Valid @RequestBody PersonUpdateDTO dto) {
        return Result.success(personService.updatePerson(id, dto));
    }

    // ========== 档案管理 ==========

    @GetMapping("/{personId}/educations")
    public Result<?> getEducations(@PathVariable Long personId) {
        return Result.success(personService.getEducations(personId));
    }

    @GetMapping("/{personId}/work-exps")
    public Result<?> getWorkExps(@PathVariable Long personId) {
        return Result.success(personService.getWorkExps(personId));
    }

    @GetMapping("/{personId}/families")
    public Result<?> getFamilies(@PathVariable Long personId) {
        return Result.success(personService.getFamilies(personId));
    }

    // ========== 合同管理 ==========

    @GetMapping("/{personId}/contracts")
    public Result<?> getContracts(@PathVariable Long personId) {
        return Result.success(personService.getContracts(personId));
    }
}