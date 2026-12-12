package com.example.aibook.model.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

public class CategoryRequest {

    @NotBlank(message = "分类名称不能为空")
    @Size(max = 20, message = "分类名称最多 20 个字")
    private String name;

    @NotBlank(message = "分类类型不能为空")
    @Pattern(regexp = "expense|income", message = "分类类型不合法")
    private String type;

    private Long parentId;

    @Size(max = 8, message = "图标最多 8 个字符")
    private String icon;

    @Size(max = 20, message = "颜色最多 20 个字符")
    private String color;

    private Integer sortOrder;

    public CategoryRequest() {
    }

    public CategoryRequest(String name, String type, Long parentId, String icon,
                           String color, Integer sortOrder) {
        this.name = name;
        this.type = type;
        this.parentId = parentId;
        this.icon = icon;
        this.color = color;
        this.sortOrder = sortOrder;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }
}