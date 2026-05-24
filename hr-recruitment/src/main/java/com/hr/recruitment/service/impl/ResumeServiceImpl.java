package com.hr.recruitment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hr.common.dto.PageDTO;
import com.hr.common.exception.BusinessException;
import com.hr.recruitment.dto.*;
import com.hr.recruitment.entity.Resume;
import com.hr.recruitment.mapper.ResumeMapper;
import com.hr.recruitment.service.ResumeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ResumeServiceImpl implements ResumeService {

    private final ResumeMapper resumeMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String importResume(ResumeImportDTO dto) {
        Resume resume = new Resume();
        BeanUtils.copyProperties(dto, resume);
        resume.setResumeNo("RS" + System.currentTimeMillis());
        resume.setStatus("NEW");
        resumeMapper.insert(resume);
        log.info("简历导入: resumeNo={}, name={}", resume.getResumeNo(), dto.getName());
        return resume.getResumeNo();
    }

    @Override
    public PageDTO<ResumeDTO> searchResumes(ResumeSearchDTO query) {
        LambdaQueryWrapper<Resume> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(query.getTenantId() != null, Resume::getTenantId, query.getTenantId())
                .eq(query.getStatus() != null, Resume::getStatus, query.getStatus())
                .like(query.getName() != null, Resume::getName, query.getName())
                .like(query.getSkills() != null, Resume::getSkills, query.getSkills())
                .eq(query.getEducation() != null, Resume::getEducation, query.getEducation())
                .orderByDesc(Resume::getCreateTime);

        Page<Resume> page = new Page<>(query.getCurrent(), query.getSize());
        Page<Resume> result = resumeMapper.selectPage(page, wrapper);

        List<ResumeDTO> dtos = result.getRecords().stream().map(r -> {
            ResumeDTO dto = new ResumeDTO();
            BeanUtils.copyProperties(r, dto);
            return dto;
        }).collect(Collectors.toList());
        return PageDTO.of(result.getCurrent(), result.getSize(), result.getTotal(), dtos);
    }

    @Override
    public ResumeDTO getResumeDetail(String resumeNo) {
        Resume resume = resumeMapper.selectOne(
                new LambdaQueryWrapper<Resume>().eq(Resume::getResumeNo, resumeNo));
        if (resume == null) throw new BusinessException("简历不存在: " + resumeNo);
        ResumeDTO dto = new ResumeDTO();
        BeanUtils.copyProperties(resume, dto);
        return dto;
    }

    @Override
    public List<ResumeDTO> findDuplicates(String resumeNo) {
        Resume resume = resumeMapper.selectOne(
                new LambdaQueryWrapper<Resume>().eq(Resume::getResumeNo, resumeNo));
        if (resume == null) return List.of();

        List<Resume> duplicates = resumeMapper.selectList(
                new LambdaQueryWrapper<Resume>()
                        .ne(Resume::getResumeNo, resumeNo)
                        .and(w -> w.eq(Resume::getPhone, resume.getPhone())
                                .or().eq(Resume::getEmail, resume.getEmail())
                                .or().eq(Resume::getName, resume.getName())));

        return duplicates.stream().map(r -> {
            ResumeDTO dto = new ResumeDTO();
            BeanUtils.copyProperties(r, dto);
            return dto;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markDuplicate(String resumeNo, Long masterResumeId) {
        Resume resume = resumeMapper.selectOne(
                new LambdaQueryWrapper<Resume>().eq(Resume::getResumeNo, resumeNo));
        if (resume == null) throw new BusinessException("简历不存在");
        resume.setDedupStatus("DUPLICATE");
        resume.setDedupMasterId(masterResumeId);
        resumeMapper.updateById(resume);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateResumeTags(String resumeNo, List<String> tags) {
        Resume resume = resumeMapper.selectOne(
                new LambdaQueryWrapper<Resume>().eq(Resume::getResumeNo, resumeNo));
        if (resume == null) throw new BusinessException("简历不存在");
        resume.setTags(String.join(",", tags));
        resumeMapper.updateById(resume);
    }
}