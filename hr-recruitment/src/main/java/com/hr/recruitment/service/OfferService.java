package com.hr.recruitment.service;

import com.hr.recruitment.dto.*;

import java.util.List;

public interface OfferService {
    String createOffer(OfferCreateDTO dto);
    void approveOffer(String offerNo, String approvalResult, String comment);
    void sendOffer(String offerNo);
    OfferDetailDTO getOfferDetail(String offerNo);
    void acceptOffer(String offerNo, OfferAcceptDTO dto);
    void rejectOffer(String offerNo, String reason);
    String triggerOnboarding(String offerNo);
}