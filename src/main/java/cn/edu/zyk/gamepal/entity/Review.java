package cn.edu.zyk.gamepal.entity;

import java.time.LocalDateTime;

public class Review {
    private Long id;
    private Long orderId;
    private Long userId;
    private Long companionId;
    private Integer score;
    private String content;
    private String tags;
    private Integer anonymous;
    private String reply;
    private LocalDateTime replyTime;
    private LocalDateTime createTime;

    // JOIN 字段
    private String userNickname;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long o) { this.orderId = o; }
    public Long getUserId() { return userId; }
    public void setUserId(Long u) { this.userId = u; }
    public Long getCompanionId() { return companionId; }
    public void setCompanionId(Long c) { this.companionId = c; }
    public Integer getScore() { return score; }
    public void setScore(Integer s) { this.score = s; }
    public String getContent() { return content; }
    public void setContent(String c) { this.content = c; }
    public String getTags() { return tags; }
    public void setTags(String t) { this.tags = t; }
    public Integer getAnonymous() { return anonymous; }
    public void setAnonymous(Integer a) { this.anonymous = a; }
    public String getReply() { return reply; }
    public void setReply(String r) { this.reply = r; }
    public LocalDateTime getReplyTime() { return replyTime; }
    public void setReplyTime(LocalDateTime t) { this.replyTime = t; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime t) { this.createTime = t; }
    public String getUserNickname() { return userNickname; }
    public void setUserNickname(String n) { this.userNickname = n; }
}
