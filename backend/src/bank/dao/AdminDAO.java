
package bank.dao;

import bank.DBConnection;
import java.sql.*;

public class AdminDAO {
    public boolean validate(String username,String password) throws SQLException {
        String sql="SELECT id FROM admins WHERE username=? AND password=?";
        try(Connection con=DBConnection.getConnection();
            PreparedStatement ps=con.prepareStatement(sql)){
            ps.setString(1,username); ps.setString(2,password);
            try(ResultSet rs=ps.executeQuery()){
                return rs.next();
            }
        }
    }

    public boolean resetUserPassword(int userId,String newPwd) throws SQLException {
        String sql="UPDATE users SET password=? WHERE id=?";
        try(Connection con=DBConnection.getConnection();
            PreparedStatement ps=con.prepareStatement(sql)){
            ps.setString(1,newPwd); ps.setInt(2,userId);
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
}
