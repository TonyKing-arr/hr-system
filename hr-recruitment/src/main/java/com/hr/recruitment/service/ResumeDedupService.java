package com.hr.recruitment.service;

import java.util.List;
import java.util.Map;

public interface ResumeDedupService {
    List<String> findDuplicatesByResumeNo(String resumeNo);
    Map<String, List<String>> batchDedup(List<String> resumeNos);
    Double calculateSimilarity(String resumeNo1, String resumeNo2);
    void autoMarkDuplicates(Double threshold);
}