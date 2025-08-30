
package bank.services;

import bank.dao.TransactionDAO;
import bank.dao.UserDAO;
import bank.models.User;

import java.sql.SQLException;
import java.util.LinkedList;
import java.util.Queue;

public class BankingService {
    private final UserDAO userDAO=new UserDAO();
    private final TransactionDAO txDAO=new TransactionDAO();
    private final Queue<Runnable> txQueue=new LinkedList<>();

    public User register(String name,String email,String password,double initialBalance) throws SQLException {
        return userDAO.createUser(name,email,password,initialBalance);
    }
    public User login(String email,String password) throws SQLException { return userDAO.findByEmailAndPassword(email,password); }
    public double getBalance(int userId) throws SQLException {
        User u=userDAO.findById(userId);
        if(u==null) throw new SQLException("User not found");
        return u.getBalance();
    }
    public boolean deposit(int userId,double amount) throws SQLException {
        if(amount<=0) return false;
        User u=userDAO.findById(userId); if(u==null) return false;
        boolean ok=userDAO.updateBalance(userId, u.getBalance()+amount);
        if(ok) txDAO.logTransaction(userId,"DEPOSIT",amount,null);
        return ok;
    }
    public boolean withdraw(int userId,double amount) throws SQLException {
        if(amount<=0) return false;
        User u=userDAO.findById(userId); if(u==null||u.getBalance()<amount) return false;
        boolean ok=userDAO.updateBalance(userId, u.getBalance()-amount);
        if(ok) txDAO.logTransaction(userId,"WITHDRAW",amount,null);
        return ok;
    }
    public boolean transfer(int fromId,int toId,double amount) throws SQLException {
        if(amount<=0) return false;
        User from=userDAO.findById(fromId);
        User to=userDAO.findById(toId);
        if(from==null||to==null||from.getBalance()<amount) return false;
        txQueue.add(() -> {
            try {
                userDAO.updateBalance(fromId, from.getBalance()-amount);
                userDAO.updateBalance(toId, to.getBalance()+amount);
                txDAO.logTransaction(fromId,"TRANSFER_OUT",amount,toId);
                txDAO.logTransaction(toId,"TRANSFER_IN",amount,fromId);
            } catch (SQLException e) { throw new RuntimeException(e); }
        });
        processQueue();
        return true;
    }
    private void processQueue(){ while(!txQueue.isEmpty()){ Runnable r=txQueue.poll(); if(r!=null) r.run(); } }
    public boolean changePassword(int userId,String newPwd) throws SQLException { return userDAO.changePassword(userId,newPwd); }
    public boolean deleteAccount(int userId) throws SQLException { return userDAO.deleteUser(userId); }
    public java.util.List<bank.models.Transaction> transactions(int userId) throws SQLException { return txDAO.findByUserId(userId); }
    public java.util.List<bank.models.User> listAllUsers() throws SQLException { return userDAO.listAllUsers(); }
}
