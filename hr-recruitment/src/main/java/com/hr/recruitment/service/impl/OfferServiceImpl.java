package com.hr.recruitment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hr.common.exception.BusinessException;
import com.hr.recruitment.dto.*;
import com.hr.recruitment.entity.Offer;
import com.hr.recruitment.mapper.OfferMapper;
import com.hr.recruitment.service.OfferService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Slf4j
@Service
@RequiredArgsConstructor
public class OfferServiceImpl implements OfferService {

    private final OfferMapper offerMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String createOffer(OfferCreateDTO dto) {
        Offer offer = new Offer();
        BeanUtils.copyProperties(dto, offer);
        offer.setOfferNo("OF" + System.currentTimeMillis());
        offer.setStatus("DRAFT");
        offer.setExpireDate(LocalDate.now().plusDays(7));
        offerMapper.insert(offer);
        log.info("创建Offer: offerNo={}, candidate={}", offer.getOfferNo(), dto.getCandidateName());
        return offer.getOfferNo();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveOffer(String offerNo, String approvalResult) {
        Offer offer = getByNo(offerNo);
        offer.setApprovalStatus(approvalResult);
        offer.setStatus("APPROVED".equals(approvalResult) ? "PENDING_SEND" : "REJECTED");
        offerMapper.updateById(offer);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendOffer(String offerNo) {
        Offer offer = getByNo(offerNo);
        offer.setStatus("SENT");
        offerMapper.updateById(offer);
        log.info("Offer已发送: offerNo={}", offerNo);
    }

    @Override
    public OfferDTO getOfferDetail(String offerNo) {
        Offer offer = getByNo(offerNo);
        OfferDTO dto = new OfferDTO();
        BeanUtils.copyProperties(offer, dto);
        return dto;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void acceptOffer(String offerNo) {
        Offer offer = getByNo(offerNo);
        offer.setStatus("ACCEPTED");
        offerMapper.updateById(offer);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rejectOffer(String offerNo, String reason) {
        Offer offer = getByNo(offerNo);
        offer.setStatus("REJECTED");
        offerMapper.updateById(offer);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void triggerOnboarding(String offerNo) {
        Offer offer = getByNo(offerNo);
        if (!"ACCEPTED".equals(offer.getStatus())) {
            throw new BusinessException("仅已接受的Offer可触发入职");
        }
        offer.setStatus("ONBOARDING");
        offerMapper.updateById(offer);
        log.info("触发入职流程: offerNo={}, candidate={}", offerNo, offer.getCandidateName());
    }

    private Offer getByNo(String offerNo) {
        Offer offer = offerMapper.selectOne(
                new LambdaQueryWrapper<Offer>().eq(Offer::getOfferNo, offerNo));
        if (offer == null) throw new BusinessException("Offer不存在: " + offerNo);
        return offer;
    }
}