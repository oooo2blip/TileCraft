package com.tilecraft.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class PlaceCellRequest {
    
    @NotNull(message = "x坐标不能为空")
    @Min(value = 0, message = "x坐标必须大于等于0")
    @Max(value = 19, message = "x坐标必须小于20")
    private Integer x;
    
    @NotNull(message = "y坐标不能为空")
    @Min(value = 0, message = "y坐标必须大于等于0")
    @Max(value = 19, message = "y坐标必须小于20")
    private Integer y;
    
    @NotNull(message = "格子类型不能为空")
    private String type;
    
    public Integer getX() {
        return x;
    }
    
    public void setX(Integer x) {
        this.x = x;
    }
    
    public Integer getY() {
        return y;
    }
    
    public void setY(Integer y) {
        this.y = y;
    }
    
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
}
