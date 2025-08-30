
package bank;

import bank.models.Transaction;
import bank.models.User;
import bank.services.AdminService;
import bank.services.BankingService;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner sc=new Scanner(System.in);
    private static final BankingService banking=new BankingService();
    private static final AdminService adminService=new AdminService();

    public static void main(String[] args){
        System.out.println("=== Online Banking System ===");
        while(true){
            System.out.println("\n1) User Login");
            System.out.println("2) User Register");
            System.out.println("3) Admin Login");
            System.out.println("0) Exit");
            System.out.print("Choose: ");
            String c=sc.nextLine().trim();
            switch(c){
                case "1": userLogin(); break;
                case "2": userRegister(); break;
                case "3": adminLogin(); break;
                case "0": System.out.println("Goodbye!"); return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    private static void userRegister(){
        try{
            System.out.print("Name: "); String name=sc.nextLine();
            System.out.print("Email: "); String email=sc.nextLine();
            System.out.print("Password: "); String pwd=sc.nextLine();
            System.out.print("Initial Deposit: "); double bal=Double.parseDouble(sc.nextLine());
            User u=banking.register(name,email,pwd,bal);
            System.out.println(u!=null? "Registered: "+u : "Registration failed");
        }catch(Exception e){ System.out.println("Error: "+e.getMessage()); }
    }

    private static void userLogin(){
        try{
            System.out.print("Email: "); String email=sc.nextLine();
            System.out.print("Password: "); String pwd=sc.nextLine();
            User u=banking.login(email,pwd);
            if(u==null){ System.out.println("Invalid credentials."); return; }
            System.out.println("Welcome, "+u.getName()+" (ID="+u.getId()+")");
            userMenu(u);
        }catch(SQLException e){ System.out.println("DB Error: "+e.getMessage()); }
    }

    private static void userMenu(User u){
        while(true){
            System.out.println("\n--- User Menu ---");
            System.out.println("1) Balance");
            System.out.println("2) Deposit");
            System.out.println("3) Withdraw");
            System.out.println("4) Transfer");
            System.out.println("5) Transactions");
            System.out.println("6) Change Password");
            System.out.println("7) Delete Account");
            System.out.println("0) Logout");
            System.out.print("Choose: ");
            String c=sc.nextLine().trim();
            try{
                switch(c){
                    case "1":
                        System.out.println("Balance: "+banking.getBalance(u.getId()));
                        break;
                    case "2":
                        System.out.print("Amount: ");
                        double dep=Double.parseDouble(sc.nextLine());
                        System.out.println(banking.deposit(u.getId(),dep)? "Deposited." : "Failed.");
                        break;
                    case "3":
                        System.out.print("Amount: ");
                        double wd=Double.parseDouble(sc.nextLine());
                        System.out.println(banking.withdraw(u.getId(),wd)? "Withdrawn." : "Failed.");
                        break;
                    case "4":
                        System.out.print("To User ID: ");
                        int toId=Integer.parseInt(sc.nextLine());
                        System.out.print("Amount: ");
                        double amt=Double.parseDouble(sc.nextLine());
                        System.out.println(banking.transfer(u.getId(),toId,amt)? "Transferred." : "Failed.");
                        break;
                    case "5":
                        List<Transaction> txs=banking.transactions(u.getId());
                        System.out.println("Recent Transactions:");
                        for(Transaction t: txs){
                            System.out.printf("#%d | %s | %.2f | related=%s | %s%n",
                                t.getId(), t.getType(), t.getAmount(), t.getRelatedUserId(), t.getCreatedAt());
                        }
                        break;
                    case "6":
                        System.out.print("New Password: ");
                        String np=sc.nextLine();
                        System.out.println(banking.changePassword(u.getId(),np)? "Changed." : "Failed.");
                        break;
                    case "7":
                        System.out.print("Confirm delete (yes/no): ");
                        if("yes".equalsIgnoreCase(sc.nextLine())){
                            if(banking.deleteAccount(u.getId())){ System.out.println("Deleted. Bye!"); return; }
                            else System.out.println("Failed.");
                        }
                        break;
                    case "0":
                        return;
                    default:
                        System.out.println("Invalid choice.");
                }
            }catch(Exception e){ System.out.println("Error: "+e.getMessage()); }
        }
    }

    private static void adminLogin(){
        try{
            System.out.print("Username: "); String u=sc.nextLine();
            System.out.print("Password: "); String p=sc.nextLine();
            if(!adminService.login(u,p)){ System.out.println("Invalid admin credentials."); return; }
            System.out.println("Admin login successful.");
            adminMenu();
        }catch(SQLException e){ System.out.println("DB Error: "+e.getMessage()); }
    }

    private static void adminMenu(){
        while(true){
            System.out.println("\n--- Admin Menu ---");
            System.out.println("1) View All Users");
            System.out.println("2) View All Transactions");
            System.out.println("3) Reset User Password");
            System.out.println("4) Delete User");
            System.out.println("0) Logout");
            System.out.print("Choose: ");
            String c=sc.nextLine().trim();
            try{
                switch(c){
                    case "1":
                        for(User u: adminService.allUsers()){ System.out.println(u); }
                        break;
                    case "2":
                        for(Transaction t: adminService.allTransactions()){
                            System.out.printf("#%d | user=%d | %s | %.2f | related=%s | %s%n",
                                t.getId(), t.getUserId(), t.getType(), t.getAmount(),
                                t.getRelatedUserId(), t.getCreatedAt());
                        }
                        break;
                    case "3":
                        System.out.print("User ID: "); int uid=Integer.parseInt(sc.nextLine());
                        System.out.print("New Password: "); String np=sc.nextLine();
                        System.out.println(adminService.resetPassword(uid,np)? "Reset." : "Failed.");
                        break;
                    case "4":
                        System.out.print("User ID: "); int del=Integer.parseInt(sc.nextLine());
                        System.out.println(adminService.deleteUser(del)? "Deleted." : "Failed.");
                        break;
                    case "0":
                        return;
                    default:
                        System.out.println("Invalid choice.");
                }
            }catch(Exception e){ System.out.println("Error: "+e.getMessage()); }
        }
    }
}
