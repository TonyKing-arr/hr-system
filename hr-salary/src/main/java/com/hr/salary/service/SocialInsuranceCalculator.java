package com.hr.salary.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 社保公积金计算器
 */
@Slf4j
@Component
public class SocialInsuranceCalculator {

    // 社保比例配置（可从配置中心动态获取）
    private static final BigDecimal PENSION_COMPANY_RATE = new BigDecimal("0.16");
    private static final BigDecimal PENSION_PERSONAL_RATE = new BigDecimal("0.08");
    private static final BigDecimal MEDICAL_COMPANY_RATE = new BigDecimal("0.08");
    private static final BigDecimal MEDICAL_PERSONAL_RATE = new BigDecimal("0.02");
    private static final BigDecimal UNEMPLOYMENT_COMPANY_RATE = new BigDecimal("0.005");
    private static final BigDecimal UNEMPLOYMENT_PERSONAL_RATE = new BigDecimal("0.005");
    private static final BigDecimal INJURY_RATE = new BigDecimal("0.005");
    private static final BigDecimal MATERNITY_RATE = new BigDecimal("0.008");

    private static final BigDecimal MIN_BASE = new BigDecimal("3500");
    private static final BigDecimal MAX_BASE = new BigDecimal("25000");
    private static final BigDecimal FUND_RATE = new BigDecimal("0.12");

    /**
     * 计算个人社保
     */
    public BigDecimal calculate(Long personId, BigDecimal grossPay) {
        BigDecimal base = getInsuranceBase(grossPay);
        BigDecimal pension = base.multiply(PENSION_PERSONAL_RATE);
        BigDecimal medical = base.multiply(MEDICAL_PERSONAL_RATE);
        BigDecimal unemployment = base.multiply(UNEMPLOYMENT_PERSONAL_RATE);

        BigDecimal total = pension.add(medical).add(unemployment)
                .setScale(2, RoundingMode.HALF_UP);

        log.debug("社保计算: personId={}, base={}, total={}", personId, base, total);
        return total;
    }

    /**
     * 计算个人公积金
     */
    public BigDecimal calculateFund(Long personId, BigDecimal grossPay) {
        BigDecimal base = getInsuranceBase(grossPay);
        BigDecimal fund = base.multiply(FUND_RATE).setScale(2, RoundingMode.HALF_UP);
        log.debug("公积金计算: personId={}, base={}, fund={}", personId, base, fund);
        return fund;
    }

    /**
     * 计算公司社保总成本
     */
    public BigDecimal calculateCompanyCost(Long personId, BigDecimal grossPay) {
        BigDecimal base = getInsuranceBase(grossPay);
        BigDecimal pension = base.multiply(PENSION_COMPANY_RATE);
        BigDecimal medical = base.multiply(MEDICAL_COMPANY_RATE);
        BigDecimal unemployment = base.multiply(UNEMPLOYMENT_COMPANY_RATE);
        BigDecimal injury = base.multiply(INJURY_RATE);
        BigDecimal maternity = base.multiply(MATERNITY_RATE);
        BigDecimal fund = base.multiply(FUND_RATE);

        return pension.add(medical).add(unemployment)
                .add(injury).add(maternity).add(fund)
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * 获取社保基数（上下限封顶）
     */
    private BigDecimal getInsuranceBase(BigDecimal grossPay) {
        if (grossPay.compareTo(MIN_BASE) < 0) {
            return MIN_BASE;
        }
        if (grossPay.compareTo(MAX_BASE) > 0) {
            return MAX_BASE;
        }
        return grossPay;
    }
}