
package bank.services;

import bank.dao.AdminDAO;
import bank.dao.TransactionDAO;
import bank.dao.UserDAO;
import bank.models.Transaction;
import bank.models.User;

import java.sql.SQLException;
import java.util.List;

public class AdminService {
    private final AdminDAO adminDAO=new AdminDAO();
    private final UserDAO userDAO=new UserDAO();
    private final TransactionDAO txDAO=new TransactionDAO();

    public boolean login(String username,String password) throws SQLException { return adminDAO.validate(username,password); }
    public List<User> allUsers() throws SQLException { return userDAO.listAllUsers(); }
    public List<Transaction> allTransactions() throws SQLException { return txDAO.listAll(); }
    public boolean resetPassword(int userId,String newPwd) throws SQLException { return adminDAO.resetUserPassword(userId,newPwd); }
    public boolean deleteUser(int userId) throws SQLException { return adminDAO.deleteUser(userId); }
}
