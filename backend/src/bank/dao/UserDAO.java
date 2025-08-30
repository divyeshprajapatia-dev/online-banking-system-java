
package bank.dao;

import bank.DBConnection;
import bank.models.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {
    public User createUser(String name,String email,String password,double initialBalance) throws SQLException {
        String sql="INSERT INTO users(name,email,password,balance) VALUES(?,?,?,?)";
        try(Connection con=DBConnection.getConnection();
            PreparedStatement ps=con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){
            ps.setString(1,name); ps.setString(2,email); ps.setString(3,password); ps.setDouble(4,initialBalance);
            ps.executeUpdate();
            try(ResultSet rs=ps.getGeneratedKeys()){
                if(rs.next()){
                    int id=rs.getInt(1);
                    return new User(id,name,email,password,initialBalance);
                }
            }
        }
        return null;
    }

    public User findByEmailAndPassword(String email,String password) throws SQLException {
        String sql="SELECT * FROM users WHERE email=? AND password=?";
        try(Connection con=DBConnection.getConnection();
            PreparedStatement ps=con.prepareStatement(sql)){
            ps.setString(1,email); ps.setString(2,password);
            try(ResultSet rs=ps.executeQuery()){
                if(rs.next()) return map(rs);
            }
        }
        return null;
    }

    public User findById(int id) throws SQLException {
        String sql="SELECT * FROM users WHERE id=?";
        try(Connection con=DBConnection.getConnection();
            PreparedStatement ps=con.prepareStatement(sql)){
            ps.setInt(1,id);
            try(ResultSet rs=ps.executeQuery()){
                if(rs.next()) return map(rs);
            }
        }
        return null;
    }

    public boolean updateBalance(int userId,double newBalance) throws SQLException {
        String sql="UPDATE users SET balance=? WHERE id=?";
        try(Connection con=DBConnection.getConnection();
            PreparedStatement ps=con.prepareStatement(sql)){
            ps.setDouble(1,newBalance); ps.setInt(2,userId);
            return ps.executeUpdate()==1;
        }
    }

    public boolean changePassword(int userId,String newPassword) throws SQLException {
        String sql="UPDATE users SET password=? WHERE id=?";
        try(Connection con=DBConnection.getConnection();
            PreparedStatement ps=con.prepareStatement(sql)){
            ps.setString(1,newPassword); ps.setInt(2,userId);
            return ps.executeUpdate()==1;
        }
    }

    public boolean deleteUser(int userId) throws SQLException {
        String sql="DELETE FROM users WHERE id=?";
        try(Connection con=DBConnection.getConnection();
            PreparedStatement ps=con.prepareStatement(sql)){
            ps.setInt(1,userId);
            return ps.executeUpdate()==1;
        }
    }

    public List<User> listAllUsers() throws SQLException {
        List<User> list=new ArrayList<>();
        String sql="SELECT * FROM users ORDER BY id";
        try(Connection con=DBConnection.getConnection();
            PreparedStatement ps=con.prepareStatement(sql);
            ResultSet rs=ps.executeQuery()){
            while(rs.next()) list.add(map(rs));
        }
        return list;
    }

    private User map(ResultSet rs) throws SQLException {
        return new User(
            rs.getInt("id"),
            rs.getString("name"),
            rs.getString("email"),
            rs.getString("password"),
            rs.getDouble("balance")
        );
    }
}
