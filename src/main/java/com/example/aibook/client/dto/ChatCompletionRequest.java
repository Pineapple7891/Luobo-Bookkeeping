package com.example.aibook.client.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class ChatCompletionRequest {

    private String model;
    private List<Message> messages;
    private List<Tool> tools;
    private ToolChoice toolChoice;
    private double temperature;

    public ChatCompletionRequest() {
    }

    public ChatCompletionRequest(String model, List<Message> messages, List<Tool> tools,
                                 ToolChoice toolChoice, double temperature) {
        this.model = model;
        this.messages = messages;
        this.tools = tools;
        this.toolChoice = toolChoice;
        this.temperature = temperature;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public List<Message> getMessages() {
        return messages;
    }

    public void setMessages(List<Message> messages) {
        this.messages = messages;
    }

    public List<Tool> getTools() {
        return tools;
    }

    public void setTools(List<Tool> tools) {
        this.tools = tools;
    }

    @JsonProperty("tool_choice")
    public ToolChoice getToolChoice() {
        return toolChoice;
    }

    @JsonProperty("tool_choice")
    public void setToolChoice(ToolChoice toolChoice) {
        this.toolChoice = toolChoice;
    }

    public double getTemperature() {
        return temperature;
    }

    public void setTemperature(double temperature) {
        this.temperature = temperature;
    }

    public static class Message {

        private String role;
        private String content;

        public Message() {
        }

        public Message(String role, String content) {
            this.role = role;
            this.content = content;
        }

        public String getRole() {
            return role;
        }

        public void setRole(String role) {
            this.role = role;
        }

        public String getContent() {
            return content;
        }

        public void setContent(String content) {
            this.content = content;
        }
    }

    public static class Tool {

        private String type;
        private Function function;

        public Tool() {
        }

        public Tool(String type, Function function) {
            this.type = type;
            this.function = function;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public Function getFunction() {
            return function;
        }

        public void setFunction(Function function) {
            this.function = function;
        }
    }

    public static class Function {

        private String name;
        private String description;
        private Object parameters;

        public Function() {
        }

        public Function(String name, String description, Object parameters) {
            this.name = name;
            this.description = description;
            this.parameters = parameters;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public Object getParameters() {
            return parameters;
        }

        public void setParameters(Object parameters) {
            this.parameters = parameters;
        }
    }

    public static class ToolChoice {

        private String type;
        private FunctionRef function;

        public ToolChoice() {
        }

        public ToolChoice(String type, FunctionRef function) {
            this.type = type;
            this.function = function;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public FunctionRef getFunction() {
            return function;
        }

        public void setFunction(FunctionRef function) {
            this.function = function;
        }
    }

    public static class FunctionRef {

        private String name;

        public FunctionRef() {
        }

        public FunctionRef(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }
}