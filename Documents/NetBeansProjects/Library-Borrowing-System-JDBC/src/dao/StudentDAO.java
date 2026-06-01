package dao;

import config.DBConnection;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;



/**
 *
 * @author raghad
 */
public class StudentDAO {
    
    public List<Integer> getAllStudentsids(){
        List<Integer> ids = new ArrayList<>();
        try {
            Connection con = DBConnection.getInstance().getConnection();
            String sql ="SELECT student_id FROM students";
            Statement stat = con.createStatement();
            ResultSet rs = stat.executeQuery(sql);
            while(rs.next()){
                Integer student_id =rs.getInt("student_id");
                ids.add(student_id);
            }
        } catch (SQLException ex) {
            System.getLogger(BookDAO.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return ids;
    }
    
}