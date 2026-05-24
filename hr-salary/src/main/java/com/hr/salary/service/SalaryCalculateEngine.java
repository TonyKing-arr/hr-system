package com.hr.salary.service;

import com.hr.salary.dto.*;
import com.hr.salary.entity.SalaryResult;

import java.util.List;

/**
 * 核心薪资计算引擎
 */
public interface SalaryCalculateEngine {

    /**
     * 薪资试算预览
     */
    SalaryPreviewDTO preview(SalaryCalcRequestDTO request);

    /**
     * 执行薪资计算
     */
    List<SalaryResult> calculate(SalaryCalcRequestDTO request);

    /**
     * 查询人员薪资结果
     */
    List<SalaryResult> getPersonResults(Long personId, String period);

    /**
     * 查询期间薪资结果
     */
    List<SalaryResult> getPeriodResults(String period);

    /**
     * 审批薪资结果
     */
    void approveResults(ApprovalRequestDTO request);

    /**
     * 薪资发放
     */
    void processPayment(PaymentRequestDTO request);

    /**
     * 获取薪资项目列表
     */
    Object getSalaryItems(String tenantId);

    /**
     * 获取薪资组列表
     */
    Object getSalaryGroups(String tenantId);

    /**
     * 获取社保记录
     */
    Object getSocialRecords(Long personId);

    /**
     * 获取个税记录
     */
    Object getTaxRecords(Long personId, Integer year);
}