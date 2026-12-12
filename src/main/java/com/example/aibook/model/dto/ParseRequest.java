package com.example.aibook.model.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

public class ParseRequest {

    @NotBlank(message = "消息不能为空")
    @Size(min = 1, max = 200, message = "消息长度需在 1~200 字之间")
    private String text;

    public ParseRequest() {
    }

    public ParseRequest(String text) {
        this.text = text;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }
}