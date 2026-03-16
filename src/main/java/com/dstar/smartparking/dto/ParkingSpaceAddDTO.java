package com.dstar.smartparking.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class ParkingSpaceAddDTO {

    @NotNull(message = "区域ID不能为空")
    private Long areaId;

    @NotBlank(message = "车位编号不能为空")
    private String spaceCode;

    @NotNull(message = "车位类型不能为空")
    private Integer spaceType;

    @NotNull(message = "车位状态不能为空")
    private Integer spaceStatus;

    @NotNull(message = "锁定状态不能为空")
    private Integer lockStatus;

    @NotNull(message = "距离等级不能为空")
    @Min(value = 1, message = "距离等级最小为1")
    private Integer distanceLevel;

    @NotNull(message = "推荐权重不能为空")
    private Integer recommendWeight;

    private String floorNo;

    @NotNull(message = "启用状态不能为空")
    private Integer status;

    private String remark;

    public Long getAreaId() {
        return areaId;
    }

    public void setAreaId(Long areaId) {
        this.areaId = areaId;
    }

    public String getSpaceCode() {
        return spaceCode;
    }

    public void setSpaceCode(String spaceCode) {
        this.spaceCode = spaceCode;
    }

    public Integer getSpaceType() {
        return spaceType;
    }

    public void setSpaceType(Integer spaceType) {
        this.spaceType = spaceType;
    }

    public Integer getSpaceStatus() {
        return spaceStatus;
    }

    public void setSpaceStatus(Integer spaceStatus) {
        this.spaceStatus = spaceStatus;
    }

    public Integer getLockStatus() {
        return lockStatus;
    }

    public void setLockStatus(Integer lockStatus) {
        this.lockStatus = lockStatus;
    }

    public Integer getDistanceLevel() {
        return distanceLevel;
    }

    public void setDistanceLevel(Integer distanceLevel) {
        this.distanceLevel = distanceLevel;
    }

    public Integer getRecommendWeight() {
        return recommendWeight;
    }

    public void setRecommendWeight(Integer recommendWeight) {
        this.recommendWeight = recommendWeight;
    }

    public String getFloorNo() {
        return floorNo;
    }

    public void setFloorNo(String floorNo) {
        this.floorNo = floorNo;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}