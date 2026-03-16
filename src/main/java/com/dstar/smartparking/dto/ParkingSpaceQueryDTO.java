package com.dstar.smartparking.dto;

public class ParkingSpaceQueryDTO {

    private Integer pageNum = 1;
    private Integer pageSize = 10;

    private Long areaId;
    private String spaceCode;
    private Integer spaceType;
    private Integer spaceStatus;
    private Integer lockStatus;
    private Integer distanceLevel;
    private String floorNo;

    public ParkingSpaceQueryDTO() {
    }

    public Integer getPageNum() {
        return pageNum == null || pageNum < 1 ? 1 : pageNum;
    }

    public void setPageNum(Integer pageNum) {
        this.pageNum = pageNum;
    }

    public Integer getPageSize() {
        return pageSize == null || pageSize < 1 ? 10 : pageSize;
    }

    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }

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

    public String getFloorNo() {
        return floorNo;
    }

    public void setFloorNo(String floorNo) {
        this.floorNo = floorNo;
    }
}