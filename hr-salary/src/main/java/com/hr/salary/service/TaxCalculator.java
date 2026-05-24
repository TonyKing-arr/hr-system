package com.hr.salary.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 个税计算器 - 累计预扣法
 */
@Slf4j
@Component
public class TaxCalculator {

    private static final BigDecimal THRESHOLD = new BigDecimal("5000");
    private static final BigDecimal BASE_DEDUCTION = new BigDecimal("60000");

    /**
     * 累计预扣法计算个税
     *
     * @param personId 人员ID
     * @param taxableIncome 本次应纳税所得额
     * @param period 薪资期间 YYYY-MM
     * @return 本次应纳税额
     */
    public BigDecimal calculate(Long personId, BigDecimal taxableIncome, String period) {
        // 获取累计数据（简化实现，实际应从 tax_cumulative_records 查询）
        BigDecimal cumulativeIncome = taxableIncome; // 简化
        BigDecimal cumulativeDeduction = THRESHOLD; // 每月基本减除费用

        BigDecimal cumulativeTaxable = cumulativeIncome.subtract(cumulativeDeduction);

        if (cumulativeTaxable.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }

        // 累计预扣税率表
        BigDecimal tax = calculateTaxByBracket(cumulativeTaxable);
        log.info("个税计算: personId={}, taxableIncome={}, tax={}", personId, taxableIncome, tax);
        return tax;
    }

    /**
     * 按超额累进税率计算
     */
    private BigDecimal calculateTaxByBracket(BigDecimal taxableIncome) {
        // 个人所得税税率表（综合所得适用）
        if (taxableIncome.compareTo(new BigDecimal("36000")) <= 0) {
            return taxableIncome.multiply(new BigDecimal("0.03")).setScale(2, RoundingMode.HALF_UP);
        } else if (taxableIncome.compareTo(new BigDecimal("144000")) <= 0) {
            return taxableIncome.multiply(new BigDecimal("0.10"))
                    .subtract(new BigDecimal("2520")).setScale(2, RoundingMode.HALF_UP);
        } else if (taxableIncome.compareTo(new BigDecimal("300000")) <= 0) {
            return taxableIncome.multiply(new BigDecimal("0.20"))
                    .subtract(new BigDecimal("16920")).setScale(2, RoundingMode.HALF_UP);
        } else if (taxableIncome.compareTo(new BigDecimal("420000")) <= 0) {
            return taxableIncome.multiply(new BigDecimal("0.25"))
                    .subtract(new BigDecimal("31920")).setScale(2, RoundingMode.HALF_UP);
        } else if (taxableIncome.compareTo(new BigDecimal("660000")) <= 0) {
            return taxableIncome.multiply(new BigDecimal("0.30"))
                    .subtract(new BigDecimal("52920")).setScale(2, RoundingMode.HALF_UP);
        } else if (taxableIncome.compareTo(new BigDecimal("960000")) <= 0) {
            return taxableIncome.multiply(new BigDecimal("0.35"))
                    .subtract(new BigDecimal("85920")).setScale(2, RoundingMode.HALF_UP);
        } else {
            return taxableIncome.multiply(new BigDecimal("0.45"))
                    .subtract(new BigDecimal("181920")).setScale(2, RoundingMode.HALF_UP);
        }
    }

    /**
     * 计算年终奖个税（单独计税）
     */
    public BigDecimal calculateYearEndBonus(BigDecimal bonus) {
        BigDecimal monthlyBonus = bonus.divide(new BigDecimal("12"), 2, RoundingMode.HALF_UP);
        BigDecimal rate;
        BigDecimal quickDeduction;

        if (monthlyBonus.compareTo(new BigDecimal("3000")) <= 0) {
            rate = new BigDecimal("0.03");
            quickDeduction = BigDecimal.ZERO;
        } else if (monthlyBonus.compareTo(new BigDecimal("12000")) <= 0) {
            rate = new BigDecimal("0.10");
            quickDeduction = new BigDecimal("210");
        } else if (monthlyBonus.compareTo(new BigDecimal("25000")) <= 0) {
            rate = new BigDecimal("0.20");
            quickDeduction = new BigDecimal("1410");
        } else if (monthlyBonus.compareTo(new BigDecimal("35000")) <= 0) {
            rate = new BigDecimal("0.25");
            quickDeduction = new BigDecimal("2660");
        } else if (monthlyBonus.compareTo(new BigDecimal("55000")) <= 0) {
            rate = new BigDecimal("0.30");
            quickDeduction = new BigDecimal("4410");
        } else if (monthlyBonus.compareTo(new BigDecimal("80000")) <= 0) {
            rate = new BigDecimal("0.35");
            quickDeduction = new BigDecimal("7160");
        } else {
            rate = new BigDecimal("0.45");
            quickDeduction = new BigDecimal("15160");
        }

        return bonus.multiply(rate).subtract(quickDeduction).setScale(2, RoundingMode.HALF_UP);
    }
}