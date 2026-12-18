package br.com.labsys.repository;

import br.com.labsys.database.Database;
import br.com.labsys.model.*;
import java.sql.*;

public class UsuarioRepository {
    public Usuario autenticar(String login, String senha) throws SQLException {
        String sql = "SELECT id,nome,login,perfil FROM usuario WHERE login=? AND senha=?";
        try (Connection c=Database.getConnection(); PreparedStatement p=c.prepareStatement(sql)) {
            p.setString(1,login); p.setString(2,senha);
            try(ResultSet r=p.executeQuery()) {
                if(r.next()) return new Usuario(r.getInt("id"),r.getString("nome"),r.getString("login"),
                        PerfilUsuario.valueOf(r.getString("perfil")));
            }
        }
        return null;
    }
}
