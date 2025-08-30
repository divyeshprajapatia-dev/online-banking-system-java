
package bank.dao;

import bank.DBConnection;
import bank.models.Transaction;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {
    public void logTransaction(int userId,String type,double amount,Integer relatedUserId) throws SQLException {
        String sql="INSERT INTO transactions(user_id,type,amount,related_user_id) VALUES(?,?,?,?)";
        try(Connection con=DBConnection.getConnection();
            PreparedStatement ps=con.prepareStatement(sql)){
            ps.setInt(1,userId);
            ps.setString(2,type);
            ps.setDouble(3,amount);
            if(relatedUserId==null) ps.setNull(4,Types.INTEGER);
            else ps.setInt(4,relatedUserId);
            ps.executeUpdate();
        }
    }

    public List<Transaction> findByUserId(int userId) throws SQLException {
        List<Transaction> list=new ArrayList<>();
        String sql="SELECT * FROM transactions WHERE user_id=? ORDER BY created_at DESC";
        try(Connection con=DBConnection.getConnection();
            PreparedStatement ps=con.prepareStatement(sql)){
            ps.setInt(1,userId);
            try(ResultSet rs=ps.executeQuery()){
                while(rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public List<Transaction> listAll() throws SQLException {
        List<Transaction> list=new ArrayList<>();
        String sql="SELECT * FROM transactions ORDER BY created_at DESC";
        try(Connection con=DBConnection.getConnection();
            PreparedStatement ps=con.prepareStatement(sql);
            ResultSet rs=ps.executeQuery()){
            while(rs.next()) list.add(map(rs));
        }
        return list;
    }

    private Transaction map(ResultSet rs) throws SQLException {
        return new Transaction(
            rs.getInt("id"),
            rs.getInt("user_id"),
            rs.getString("type"),
            rs.getDouble("amount"),
            (Integer) rs.getObject("related_user_id"),
            rs.getTimestamp("created_at")
        );
    }
}
