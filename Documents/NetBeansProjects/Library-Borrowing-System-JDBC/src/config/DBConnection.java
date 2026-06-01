package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author raghad
 */
public class DBConnection {
    // تعديل السبلنج هنا ليكون صحيحاً ومتناسقاً
    private static DBConnection instance; 
    private static final String URL = "jdbc:mysql://localhost:3306/library_db";
    private static final String USER = "root";
    private static final String PASSWORD = "";
    private Connection conn;
    
    private DBConnection(){
        try {
            // تحميل تعريف الدريفير الخاص بـ MySQL
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ex) {
            // تصحيح طريقة طباعة الخطأ باستخدام الـ Logger الصحيح لحزم الجافا
            Logger.getLogger(DBConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    public static synchronized DBConnection getInstance(){
        if(instance == null) {
            instance = new DBConnection();
        }
        return instance;
    }
    
    public synchronized Connection getConnection() throws SQLException {
        if(conn == null || conn.isClosed()){
            conn = DriverManager.getConnection(URL, USER, PASSWORD);
        }
        return conn;
    }
    
    public synchronized void closeConnection() throws SQLException{
        if(conn != null){
            if(!conn.isClosed()){
                conn.close();
            }
        }
    }
}