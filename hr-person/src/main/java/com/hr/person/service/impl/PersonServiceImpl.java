package com.hr.person.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hr.common.dto.PageDTO;
import com.hr.common.exception.BusinessException;
import com.hr.person.dto.*;
import com.hr.person.entity.*;
import com.hr.person.enums.ChangeType;
import com.hr.person.event.PersonEventPublisher;
import com.hr.person.mapper.*;
import com.hr.person.service.PersonService;
import com.hr.person.entity.PersonContract;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * 人员管理服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PersonServiceImpl implements PersonService {

    private final PersonMapper personMapper;
    private final PersonChangeMapper personChangeMapper;
    private final PersonEducationMapper personEducationMapper;
    private final PersonWorkExpMapper personWorkExpMapper;
    private final PersonFamilyMapper personFamilyMapper;
    private final PersonContractMapper personContractMapper;
    private final PersonEventPublisher eventPublisher;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Person onboard(OnboardingDTO dto) {
        Person person = new Person();
        BeanUtils.copyProperties(dto, person);
        person.setStatus("ONBOARDING");
        person.setEntryDate(dto.getEntryDate() != null ? dto.getEntryDate() : LocalDate.now());
        personMapper.insert(person);

        // 记录异动
        PersonChange change = new PersonChange();
        change.setPersonId(person.getId());
        change.setChangeType(ChangeType.ONBOARDING.getCode());
        change.setToOrgId(person.getOrgId());
        change.setToPostId(person.getPostId());
        change.setEffectiveDate(person.getEntryDate());
        change.setStatus("PENDING");
        personChangeMapper.insert(change);

        // 发送入职事件
        eventPublisher.publishOnboardingEvent(person);

        log.info("入职登记: employeeNo={}, name={}", person.getEmployeeNo(), person.getName());
        return person;
    }

    @Override
    public OnboardingStatusDTO getOnboardingStatus(Long personId) {
        Person person = personMapper.selectById(personId);
        if (person == null) throw new BusinessException("人员不存在");
        OnboardingStatusDTO status = new OnboardingStatusDTO();
        status.setPersonId(personId);
        status.setStatus(person.getStatus());
        return status;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void completeOnboardingStep(Long personId, OnboardingStepDTO dto) {
        Person person = personMapper.selectById(personId);
        if (person == null) throw new BusinessException("人员不存在");

        String step = dto.getStep();
        log.info("完成入职步骤: personId={}, step={}", personId, step);

        switch (step) {
            case "INFO_ENTRY":
                if (dto.getFields() != null) {
                    BeanUtils.copyProperties(dto.getFields(), person);
                    personMapper.updateById(person);
                }
                person.setStatus("INFO_COMPLETED");
                personMapper.updateById(person);
                break;
            case "DOCUMENT_UPLOAD":
                person.setStatus("DOC_UPLOADED");
                personMapper.updateById(person);
                break;
            case "CONTRACT_SIGN":
                person.setStatus("CONTRACT_SIGNED");
                personMapper.updateById(person);
                break;
            case "EQUIPMENT_ALLOCATE":
                person.setStatus("EQUIPMENT_ALLOCATED");
                personMapper.updateById(person);
                break;
            case "ONBOARDING_COMPLETE":
                person.setStatus("ACTIVE");
                personMapper.updateById(person);
                eventPublisher.publishOnboardingCompleteEvent(person);
                break;
            default:
                log.warn("未知入职步骤: {}", step);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resign(ResignationDTO dto) {
        Person person = personMapper.selectById(dto.getPersonId());
        if (person == null) throw new BusinessException("人员不存在");
        person.setStatus("RESIGNED");
        person.setResignDate(dto.getResignDate());
        personMapper.updateById(person);

        PersonChange change = new PersonChange();
        change.setPersonId(dto.getPersonId());
        change.setChangeType(ChangeType.RESIGNATION.getCode());
        change.setFromOrgId(person.getOrgId());
        change.setFromPostId(person.getPostId());
        change.setEffectiveDate(dto.getResignDate());
        change.setReason(dto.getReason());
        change.setStatus("COMPLETED");
        personChangeMapper.insert(change);

        eventPublisher.publishResignationEvent(person);
        log.info("离职办理: personId={}, date={}", dto.getPersonId(), dto.getResignDate());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ChangeResultDTO createChange(ChangeRequestDTO dto) {
        Person person = personMapper.selectById(dto.getPersonId());
        if (person == null) throw new BusinessException("人员不存在");

        PersonChange change = new PersonChange();
        BeanUtils.copyProperties(dto, change);
        change.setStatus("PENDING");
        personChangeMapper.insert(change);

        // 如果立即生效，更新人员信息
        if (dto.getEffectiveDate() != null && !dto.getEffectiveDate().isAfter(LocalDate.now())) {
            if (dto.getToOrgId() != null) person.setOrgId(dto.getToOrgId());
            if (dto.getToPostId() != null) person.setPostId(dto.getToPostId());
            personMapper.updateById(person);
            change.setStatus("COMPLETED");
            personChangeMapper.updateById(change);
        }

        eventPublisher.publishChangeEvent(change);

        ChangeResultDTO result = new ChangeResultDTO();
        BeanUtils.copyProperties(change, result);
        return result;
    }

    @Override
    public PageDTO<ChangeResultDTO> getChanges(Long personId, long current, long size) {
        LambdaQueryWrapper<PersonChange> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PersonChange::getPersonId, personId)
                .orderByDesc(PersonChange::getCreateTime);
        Page<PersonChange> page = new Page<>(current, size);
        Page<PersonChange> result = personChangeMapper.selectPage(page, wrapper);
        List<ChangeResultDTO> dtos = result.getRecords().stream().map(c -> {
            ChangeResultDTO dto = new ChangeResultDTO();
            BeanUtils.copyProperties(c, dto);
            return dto;
        }).toList();
        return PageDTO.of(result.getCurrent(), result.getSize(), result.getTotal(), dtos);
    }

    @Override
    public PersonDetailDTO getPerson(Long id) {
        Person person = personMapper.selectById(id);
        if (person == null) throw new BusinessException("人员不存在");
        PersonDetailDTO detail = new PersonDetailDTO();
        BeanUtils.copyProperties(person, detail);
        detail.setEducations(personEducationMapper.selectList(
                new LambdaQueryWrapper<PersonEducation>().eq(PersonEducation::getPersonId, id)));
        detail.setWorkExps(personWorkExpMapper.selectList(
                new LambdaQueryWrapper<PersonWorkExp>().eq(PersonWorkExp::getPersonId, id)));
        detail.setFamilies(personFamilyMapper.selectList(
                new LambdaQueryWrapper<PersonFamily>().eq(PersonFamily::getPersonId, id)));
        return detail;
    }

    @Override
    public PageDTO<Person> queryPersons(PersonQueryDTO query) {
        LambdaQueryWrapper<Person> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(query.getTenantId() != null, Person::getTenantId, query.getTenantId())
                .eq(query.getOrgId() != null, Person::getOrgId, query.getOrgId())
                .eq(query.getStatus() != null, Person::getStatus, query.getStatus())
                .like(query.getName() != null, Person::getName, query.getName())
                .like(query.getEmployeeNo() != null, Person::getEmployeeNo, query.getEmployeeNo());

        Page<Person> page = new Page<>(query.getCurrent(), query.getSize());
        Page<Person> result = personMapper.selectPage(page, wrapper);
        return PageDTO.of(result.getCurrent(), result.getSize(), result.getTotal(), result.getRecords());
    }

    @Override
    public Person updatePerson(Long id, PersonUpdateDTO dto) {
        Person person = personMapper.selectById(id);
        if (person == null) throw new BusinessException("人员不存在");
        BeanUtils.copyProperties(dto, person);
        personMapper.updateById(person);
        return person;
    }

    @Override
    public Object getEducations(Long personId) {
        return personEducationMapper.selectList(
                new LambdaQueryWrapper<PersonEducation>().eq(PersonEducation::getPersonId, personId));
    }

    @Override
    public Object getWorkExps(Long personId) {
        return personWorkExpMapper.selectList(
                new LambdaQueryWrapper<PersonWorkExp>().eq(PersonWorkExp::getPersonId, personId));
    }

    @Override
    public Object getFamilies(Long personId) {
        return personFamilyMapper.selectList(
                new LambdaQueryWrapper<PersonFamily>().eq(PersonFamily::getPersonId, personId));
    }

    @Override
    public Object getContracts(Long personId) {
        return personContractMapper.selectList(
                new LambdaQueryWrapper<PersonContract>()
                        .eq(PersonContract::getPersonId, personId)
                        .orderByDesc(PersonContract::getStartDate));
    }
}