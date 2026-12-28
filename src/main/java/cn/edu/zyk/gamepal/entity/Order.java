package cn.edu.zyk.gamepal.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Order {
    public static class Status {
        public static final Order PENDING = null; // 占位符（Java 不允许空 enum 引用时的默认）
    }

    public static final int PENDING  = 0; // 待接单
    public static final int ACCEPTED = 1; // 已接单
    public static final int PLAYING  = 2; // 进行中
    public static final int FINISHED = 3; // 已完成
    public static final int CANCELLED = 4;// 已取消
    public static final int AFTERSALE = 5;// 售后

    private Long id;
    private String orderNo;
    private Long userId;
    private Long companionId;
    private Long serviceId;
    private BigDecimal amount;
    private BigDecimal platformFee;
    private LocalDateTime startTime;
    private Integer durationMin;
    private Integer status;
    private String remark;
    private LocalDateTime finishTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    // JOIN 字段
    private String companionNickname;
    private String serviceType;
    private String game;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getOrderNo() { return orderNo; }
    public void setOrderNo(String o) { this.orderNo = o; }
    public Long getUserId() { return userId; }
    public void setUserId(Long u) { this.userId = u; }
    public Long getCompanionId() { return companionId; }
    public void setCompanionId(Long c) { this.companionId = c; }
    public Long getServiceId() { return serviceId; }
    public void setServiceId(Long s) { this.serviceId = s; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal a) { this.amount = a; }
    public BigDecimal getPlatformFee() { return platformFee; }
    public void setPlatformFee(BigDecimal p) { this.platformFee = p; }
    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime t) { this.startTime = t; }
    public Integer getDurationMin() { return durationMin; }
    public void setDurationMin(Integer d) { this.durationMin = d; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer s) { this.status = s; }
    public String getRemark() { return remark; }
    public void setRemark(String r) { this.remark = r; }
    public LocalDateTime getFinishTime() { return finishTime; }
    public void setFinishTime(LocalDateTime t) { this.finishTime = t; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime t) { this.createTime = t; }
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime t) { this.updateTime = t; }

    public String getCompanionNickname() { return companionNickname; }
    public void setCompanionNickname(String n) { this.companionNickname = n; }
    public String getServiceType() { return serviceType; }
    public void setServiceType(String s) { this.serviceType = s; }
    public String getGame() { return game; }
    public void setGame(String g) { this.game = g; }
}
