package com.hr.person.service;

import com.hr.common.exception.BusinessException;

/**
 * 入职状态机
 *
 * 状态流转：INFO_COLLECT → BG_CHECK → APPROVAL → ACCOUNT_SETUP → EQUIPMENT → ONBOARDED
 */
public class OnboardingStateMachine {

    public enum OnboardingState {
        INFO_COLLECT("信息采集"),
        BG_CHECK("背景调查"),
        APPROVAL("审批中"),
        ACCOUNT_SETUP("账号开通"),
        EQUIPMENT("设备领取"),
        ONBOARDED("已入职"),
        CANCELLED("已取消");

        private final String description;

        OnboardingState(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 获取初始状态
     */
    public static OnboardingState getInitialState() {
        return OnboardingState.INFO_COLLECT;
    }

    /**
     * 获取下一步状态
     */
    public static OnboardingState getNextState(OnboardingState current) {
        return switch (current) {
            case INFO_COLLECT -> OnboardingState.BG_CHECK;
            case BG_CHECK -> OnboardingState.APPROVAL;
            case APPROVAL -> OnboardingState.ACCOUNT_SETUP;
            case ACCOUNT_SETUP -> OnboardingState.EQUIPMENT;
            case EQUIPMENT -> OnboardingState.ONBOARDED;
            default -> throw new BusinessException("当前状态无法继续流转: " + current);
        };
    }

    /**
     * 是否允许取消
     */
    public static boolean canCancel(OnboardingState state) {
        return state != OnboardingState.ONBOARDED && state != OnboardingState.CANCELLED;
    }

    /**
     * 是否终态
     */
    public static boolean isFinalState(OnboardingState state) {
        return state == OnboardingState.ONBOARDED || state == OnboardingState.CANCELLED;
    }
}