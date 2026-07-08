package model;

import java.util.Date;

/**
 * 支出类型实体类
 */
public class ExpenseType {
    private int id;
    private int userId;
    private String typeName;
    private String description;
    private Date createTime;
    
    public ExpenseType() {}
    
    public ExpenseType(int userId, String typeName, String description) {
        this.userId = userId;
        this.typeName = typeName;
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
    
    public String getTypeName() {
        return typeName;
    }
    
    public void setTypeName(String typeName) {
        this.typeName = typeName;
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
    
    @Override
    public String toString() {
        return typeName;
    }
}
