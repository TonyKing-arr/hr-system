package com.hr.person.service;

import com.hr.common.dto.PageDTO;
import com.hr.person.dto.*;
import com.hr.person.entity.Person;

/**
 * 人员管理服务接口
 */
public interface PersonService {

    // 入职管理
    Person onboard(OnboardingDTO dto);
    OnboardingStatusDTO getOnboardingStatus(Long personId);
    void completeOnboardingStep(Long personId, OnboardingStepDTO dto);

    // 离职管理
    void resign(ResignationDTO dto);

    // 异动管理
    ChangeResultDTO createChange(ChangeRequestDTO dto);
    PageDTO<ChangeResultDTO> getChanges(Long personId, long current, long size);

    // 人员查询
    PersonDetailDTO getPerson(Long id);
    PageDTO<Person> queryPersons(PersonQueryDTO query);
    Person updatePerson(Long id, PersonUpdateDTO dto);

    // 档案管理
    Object getEducations(Long personId);
    Object getWorkExps(Long personId);
    Object getFamilies(Long personId);

    // 合同管理
    Object getContracts(Long personId);
}