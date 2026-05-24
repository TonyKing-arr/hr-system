package com.hr.recruitment.service.impl;

import com.hr.recruitment.dto.ResumeParseResultDTO;
import com.hr.recruitment.service.ResumeParserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class ResumeParserServiceImpl implements ResumeParserService {

    @Override
    public ResumeParseResultDTO parseResume(String filePath) {
        log.info("简历解析: filePath={}", filePath);
        ResumeParseResultDTO result = new ResumeParseResultDTO();
        result.setSourceFile(filePath);
        result.setParseStatus("PENDING");
        return result;
    }

    @Override
    public ResumeParseResultDTO parseResumeContent(String content) {
        log.info("简历内容解析: contentLength={}", content != null ? content.length() : 0);
        ResumeParseResultDTO result = new ResumeParseResultDTO();
        result.setParseStatus("PENDING");
        return result;
    }
}