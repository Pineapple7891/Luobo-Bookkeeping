package com.example.aibook.service;

import com.example.aibook.model.vo.AiDraftVO;

public interface AiParseService {

    AiDraftVO parse(String text, Long userId);
}