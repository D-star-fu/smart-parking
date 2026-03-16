package com.dstar.smartparking.dto;

public class ParkingExitDTO {

    private Long exitOperatorId;
    private Integer payStatus;
    private String remark;

    public ParkingExitDTO() {
    }

    public Long getExitOperatorId() {
        return exitOperatorId;
    }

    public void setExitOperatorId(Long exitOperatorId) {
        this.exitOperatorId = exitOperatorId;
    }

    public Integer getPayStatus() {
        return payStatus;
    }

    public void setPayStatus(Integer payStatus) {
        this.payStatus = payStatus;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}