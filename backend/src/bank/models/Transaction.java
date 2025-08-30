
package bank.models;

import java.sql.Timestamp;

public class Transaction {
    private int id;
    private int userId;
    private String type;
    private double amount;
    private Integer relatedUserId;
    private Timestamp createdAt;

    public Transaction(){}
    public Transaction(int id,int userId,String type,double amount,Integer relatedUserId,Timestamp createdAt){
        this.id=id; this.userId=userId; this.type=type; this.amount=amount; this.relatedUserId=relatedUserId; this.createdAt=createdAt;
    }

    public int getId(){ return id; }
    public void setId(int id){ this.id=id; }
    public int getUserId(){ return userId; }
    public void setUserId(int userId){ this.userId=userId; }
    public String getType(){ return type; }
    public void setType(String type){ this.type=type; }
    public double getAmount(){ return amount; }
    public void setAmount(double amount){ this.amount=amount; }
    public Integer getRelatedUserId(){ return relatedUserId; }
    public void setRelatedUserId(Integer relatedUserId){ this.relatedUserId=relatedUserId; }
    public Timestamp getCreatedAt(){ return createdAt; }
    public void setCreatedAt(Timestamp createdAt){ this.createdAt=createdAt; }
}
