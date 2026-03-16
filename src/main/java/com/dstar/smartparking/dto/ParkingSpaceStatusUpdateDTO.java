package com.dstar.smartparking.dto;

public class ParkingSpaceStatusUpdateDTO {

    private Integer spaceStatus;
    private Integer lockStatus;

    public ParkingSpaceStatusUpdateDTO() {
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
}