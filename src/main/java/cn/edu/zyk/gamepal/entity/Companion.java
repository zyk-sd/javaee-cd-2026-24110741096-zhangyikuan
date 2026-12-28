package cn.edu.zyk.gamepal.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Companion {
    private Long id;
    private Long userId;
    private String game;
    private String rankLevel;
    private BigDecimal pricePerRound;
    private BigDecimal rating;
    private Integer orderCount;
    private Integer reviewCount;
    private Integer auditStatus;   // 0待审 1通过 2驳回
    private String intro;
    private LocalDateTime createTime;
    // join sys_user 的展示字段
    private String nickname;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getGame() { return game; }
    public void setGame(String game) { this.game = game; }
    public String getRankLevel() { return rankLevel; }
    public void setRankLevel(String r) { this.rankLevel = r; }
    public BigDecimal getPricePerRound() { return pricePerRound; }
    public void setPricePerRound(BigDecimal p) { this.pricePerRound = p; }
    public BigDecimal getRating() { return rating; }
    public void setRating(BigDecimal r) { this.rating = r; }
    public Integer getOrderCount() { return orderCount; }
    public void setOrderCount(Integer o) { this.orderCount = o; }
    public Integer getReviewCount() { return reviewCount; }
    public void setReviewCount(Integer r) { this.reviewCount = r; }
    public Integer getAuditStatus() { return auditStatus; }
    public void setAuditStatus(Integer a) { this.auditStatus = a; }
    public String getIntro() { return intro; }
    public void setIntro(String intro) { this.intro = intro; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime t) { this.createTime = t; }
    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
}
