import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

public class TransactionHandling{
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/bankdb";
        String user = "root";
        String pass = "1234";

        Scanner sc = new Scanner(System.in);
        System.out.print("Enter Sender ID : ");
        int senderId = sc.nextInt();
        System.out.print("Enter Receiver ID : ");
        int receiverId = sc.nextInt();
        System.out.print("Enter Amount for Transaction : ");
        double amount = sc.nextDouble();

        if(senderId == receiverId) System.out.println("Transaction Failed...! Sender and Receiver cannot be same!");

        try(Connection con = DriverManager.getConnection(url,user,pass)) {
            con.setAutoCommit(false);

            try {
                PreparedStatement checkSender = con.prepareStatement("SELECT * FROM accounts where id = ?");
                checkSender.setInt(1,senderId);
                ResultSet rsSender = checkSender.executeQuery();

                if(!rsSender.next()){
                    System.out.println("Sender Account not found...!");
                    con.rollback();
                    return;
                }

                double senderBalance = rsSender.getDouble("balance");
                if(senderBalance < amount){
                    System.out.println("Transaction Failed...! Insufficient Balance...!");
                    con.rollback();
                    return;
                }

                PreparedStatement checkReceiver = con.prepareStatement("SELECT id FROM accounts WHERE id=?");
                checkReceiver.setInt(1, receiverId);
                ResultSet rsReceiver = checkReceiver.executeQuery();

                if(!rsReceiver.next()){
                    System.out.println("Receiver Account not found...!");
                    con.rollback();
                    return;
                }
                
                PreparedStatement debit = con.prepareStatement("UPDATE accounts SET balance = balance - ? where id= ?");
                debit.setDouble(1, amount);
                debit.setInt(2,senderId);
                debit.executeUpdate();

                PreparedStatement credit = con.prepareStatement("UPDATE accounts SET balance = balance + ? where id= ?");
                credit.setDouble(1, amount);
                credit.setInt(2,receiverId);
                credit.executeUpdate();

                con.commit();
                System.out.println("Transaction Successful: " +
                        amount + " transferred from Account " + senderId +
                        " to Account " + receiverId);
            } catch (Exception e) {
                e.printStackTrace();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
