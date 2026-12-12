package com.example.aibook.controller;

import com.example.aibook.common.Result;
import com.example.aibook.model.dto.AiSettingsRequest;
import com.example.aibook.model.dto.ParseRequest;
import com.example.aibook.model.vo.AiDraftVO;
import com.example.aibook.model.vo.AiSettingsVO;
import com.example.aibook.security.AuthContext;
import com.example.aibook.service.AiParseService;
import com.example.aibook.service.AppSettingService;
import javax.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class AiController {

    private final AiParseService aiParseService;
    private final AppSettingService appSettingService;

    public AiController(AiParseService aiParseService, AppSettingService appSettingService) {
        this.aiParseService = aiParseService;
        this.appSettingService = appSettingService;
    }

    @PostMapping("/ai/parse")
    public Result<AiDraftVO> parse(@Valid @RequestBody ParseRequest request) {
        return Result.ok(aiParseService.parse(request.getText(), AuthContext.currentUserId()));
    }

    @GetMapping("/settings/ai")
    public Result<AiSettingsVO> getAiSettings() {
        return Result.ok(appSettingService.getAiSettings(AuthContext.currentUserId()));
    }

    @PutMapping("/settings/ai")
    public Result<AiSettingsVO> updateAiSettings(@Valid @RequestBody AiSettingsRequest request) {
        Long userId = AuthContext.currentUserId();
        appSettingService.updateAiSettings(userId, request);
        return Result.ok(appSettingService.getAiSettings(userId));
    }
}