package com.hr.training.service;

import com.hr.training.dto.*;
import java.util.List;

public interface TalentReviewService {
    String startTalentReview(TalentReviewStartDTO dto);
    void submitTalentReview(TalentReviewSubmitDTO dto);
    TalentMatrixResultDTO calculateMatrix(String reviewId);
    List<TalentMatrixDTO> getTalentMatrix(String reviewId);
    List<TalentMatrixDTO> getTalentMatrixByOrg(Long orgId, Integer year);
    List<TalentMatrixDTO> getTalentMatrixByPerson(Long personId, Integer year);
}