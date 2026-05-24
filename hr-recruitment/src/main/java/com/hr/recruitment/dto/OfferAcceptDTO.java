package com.hr.recruitment.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class OfferAcceptDTO {
    private String offerNo;
    private LocalDate confirmedJoinDate;
    private String remark;
}