package com.hr.recruitment.service;

import com.hr.recruitment.dto.*;
import java.util.List;

public interface ResumeService {
    String importResume(ResumeImportDTO dto);
    List<ResumeSearchDTO> searchResumes(ResumeSearchRequest request);
    ResumeDetailDTO getResumeDetail(String resumeNo);
    List<ResumeSearchDTO> findDuplicates(String dedupHash);
    String markDuplicate(String resumeNo, String masterResumeNo);
    void updateResumeTags(String resumeNo, List<String> tags);
}