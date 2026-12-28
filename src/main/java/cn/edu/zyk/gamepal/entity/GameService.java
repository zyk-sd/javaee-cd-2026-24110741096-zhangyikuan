package cn.edu.zyk.gamepal.entity;

import java.math.BigDecimal;

public class GameService {
    private Long id;
    private String game;
    private String serviceType;
    private Integer durationMin;
    private BigDecimal price;
    private String description;
    private Integer status;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getGame() { return game; }
    public void setGame(String game) { this.game = game; }
    public String getServiceType() { return serviceType; }
    public void setServiceType(String s) { this.serviceType = s; }
    public Integer getDurationMin() { return durationMin; }
    public void setDurationMin(Integer d) { this.durationMin = d; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal p) { this.price = p; }
    public String getDescription() { return description; }
    public void setDescription(String d) { this.description = d; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
}
