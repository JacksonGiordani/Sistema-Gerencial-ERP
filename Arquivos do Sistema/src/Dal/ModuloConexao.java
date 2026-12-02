/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Dal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 *  
 * @author lucas
 */
public class ModuloConexao {

    public static Connection conector() {

        Connection conexao = null;

        try {

            conexao = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/mydb",
                "root",
                ""
            );

            return conexao;

        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }
}


