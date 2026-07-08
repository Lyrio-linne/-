package model;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 收入记录实体类
 */
public class Income {
    private int id;
    private int userId;
    private int typeId;
    private String typeName; // 用于显示
    private BigDecimal amount;
    private Date incomeDate;
    private String description;
    private Date createTime;
    
    public Income() {}
    
    public Income(int userId, int typeId, BigDecimal amount, Date incomeDate, String description) {
        this.userId = userId;
        this.typeId = typeId;
        this.amount = amount;
        this.incomeDate = incomeDate;
        this.description = description;
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public int getUserId() {
        return userId;
    }
    
    public void setUserId(int userId) {
        this.userId = userId;
    }
    
    public int getTypeId() {
        return typeId;
    }
    
    public void setTypeId(int typeId) {
        this.typeId = typeId;
    }
    
    public String getTypeName() {
        return typeName;
    }
    
    public void setTypeName(String typeName) {
        this.typeName = typeName;
    }
    
    public BigDecimal getAmount() {
        return amount;
    }
    
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
    
    public Date getIncomeDate() {
        return incomeDate;
    }
    
    public void setIncomeDate(Date incomeDate) {
        this.incomeDate = incomeDate;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public Date getCreateTime() {
        return createTime;
    }
    
    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
}
