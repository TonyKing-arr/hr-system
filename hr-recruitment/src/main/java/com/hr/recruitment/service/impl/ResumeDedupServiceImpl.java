package com.hr.recruitment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hr.recruitment.dto.DedupResultDTO;
import com.hr.recruitment.entity.Resume;
import com.hr.recruitment.mapper.ResumeMapper;
import com.hr.recruitment.service.ResumeDedupService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ResumeDedupServiceImpl implements ResumeDedupService {

    private final ResumeMapper resumeMapper;

    @Override
    public List<DedupResultDTO> detectDuplicates(String tenantId) {
        List<Resume> allResumes = resumeMapper.selectList(
                new LambdaQueryWrapper<Resume>().eq(Resume::getTenantId, tenantId));
        List<DedupResultDTO> results = new ArrayList<>();

        for (int i = 0; i < allResumes.size(); i++) {
            for (int j = i + 1; j < allResumes.size(); j++) {
                Resume r1 = allResumes.get(i);
                Resume r2 = allResumes.get(j);
                if (isDuplicate(r1, r2)) {
                    DedupResultDTO dto = new DedupResultDTO();
                    dto.setResumeNo1(r1.getResumeNo());
                    dto.setResumeNo2(r2.getResumeNo());
                    dto.setMatchReason("手机号/邮箱/姓名匹配");
                    results.add(dto);
                }
            }
        }
        return results;
    }

    @Override
    public void mergeDuplicates(String masterResumeNo, List<String> duplicateResumeNos) {
        for (String dupNo : duplicateResumeNos) {
            Resume dup = resumeMapper.selectOne(
                    new LambdaQueryWrapper<Resume>().eq(Resume::getResumeNo, dupNo));
            if (dup != null) {
                dup.setDedupStatus("MERGED");
                Resume master = resumeMapper.selectOne(
                        new LambdaQueryWrapper<Resume>().eq(Resume::getResumeNo, masterResumeNo));
                if (master != null) {
                    dup.setDedupMasterId(master.getId());
                }
                resumeMapper.updateById(dup);
            }
        }
        log.info("简历合并: master={}, duplicates={}", masterResumeNo, duplicateResumeNos.size());
    }

    private boolean isDuplicate(Resume r1, Resume r2) {
        if (r1.getPhone() != null && r1.getPhone().equals(r2.getPhone())) return true;
        if (r1.getEmail() != null && r1.getEmail().equals(r2.getEmail())) return true;
        return r1.getName() != null && r1.getName().equals(r2.getName());
    }
}