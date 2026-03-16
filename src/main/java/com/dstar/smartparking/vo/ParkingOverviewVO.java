package com.dstar.smartparking.vo;

public class ParkingOverviewVO {

    private Long totalCount;
    private Long availableCount;
    private Long occupiedCount;
    private Long lockedCount;
    private Long recommendableCount;

    public ParkingOverviewVO() {
    }

    public Long getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(Long totalCount) {
        this.totalCount = totalCount;
    }

    public Long getAvailableCount() {
        return availableCount;
    }

    public void setAvailableCount(Long availableCount) {
        this.availableCount = availableCount;
    }

    public Long getOccupiedCount() {
        return occupiedCount;
    }

    public void setOccupiedCount(Long occupiedCount) {
        this.occupiedCount = occupiedCount;
    }

    public Long getLockedCount() {
        return lockedCount;
    }

    public void setLockedCount(Long lockedCount) {
        this.lockedCount = lockedCount;
    }

    public Long getRecommendableCount() {
        return recommendableCount;
    }

    public void setRecommendableCount(Long recommendableCount) {
        this.recommendableCount = recommendableCount;
    }
}