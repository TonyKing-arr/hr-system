package com.hr.performance.service;

import com.hr.performance.dto.ForceDistributionResult;
import java.util.List;

public interface ForceDistributionService {
    ForceDistributionResult calculateDistribution(String planNo, String distributionRule);
    void applyDistribution(String calibrationNo, ForceDistributionResult result);
    List<String> validateDistribution(String planNo, ForceDistributionResult result);
}