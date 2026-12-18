package br.com.labsys.repository;

import br.com.labsys.database.Database;
import br.com.labsys.model.StatusAmostra;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

public class LaboratorioRepository {
    public List<String[]> pacientes() throws SQLException {
        List<String[]> out=new ArrayList<>();
        try(Connection c=Database.getConnection(); Statement s=c.createStatement();
            ResultSet r=s.executeQuery("SELECT id,nome,cpf,COALESCE(data_nascimento,'') FROM paciente ORDER BY nome")) {
            while(r.next()) out.add(new String[]{r.getString(1),r.getString(2),r.getString(3),r.getString(4)});
        } return out;
    }
    public void cadastrarPaciente(String nome,String cpf,String nascimento) throws SQLException {
        try(Connection c=Database.getConnection(); PreparedStatement p=c.prepareStatement(
            "INSERT INTO paciente(nome,cpf,data_nascimento) VALUES(?,?,?)")) {
            p.setString(1,nome); p.setString(2,cpf); p.setString(3,nascimento); p.executeUpdate();
        }
    }
    public List<String[]> amostras() throws SQLException {
        List<String[]> out=new ArrayList<>();
        String q="SELECT a.id,a.codigo,p.nome,a.tipo,a.status,s.nome,a.data_cadastro FROM amostra a JOIN paciente p ON p.id=a.paciente_id JOIN setor s ON s.id=a.setor_atual_id ORDER BY a.id DESC";
        try(Connection c=Database.getConnection(); Statement st=c.createStatement(); ResultSet r=st.executeQuery(q)) {
            while(r.next()) out.add(new String[]{r.getString(1),r.getString(2),r.getString(3),r.getString(4),r.getString(5),r.getString(6),r.getString(7)});
        } return out;
    }
    public List<String[]> setores() throws SQLException {
        List<String[]> out=new ArrayList<>();
        try(Connection c=Database.getConnection(); Statement st=c.createStatement();
            ResultSet r=st.executeQuery("SELECT id,nome FROM setor WHERE ativo=1 ORDER BY nome")) {
            while(r.next()) out.add(new String[]{r.getString(1),r.getString(2)});
        } return out;
    }
    public void cadastrarAmostra(String codigo,String tipo,String obs,int paciente,int setor,int usuario) throws SQLException {
        String now=LocalDateTime.now().toString();
        try(Connection c=Database.getConnection()) {
            c.setAutoCommit(false);
            try {
                try(PreparedStatement p=c.prepareStatement("INSERT INTO amostra(codigo,tipo,status,data_cadastro,observacao,paciente_id,setor_atual_id,cadastrado_por_id) VALUES(?,?,?, ?,?,?,?,?)")) {
                    p.setString(1,codigo); p.setString(2,tipo); p.setString(3,StatusAmostra.COLETADA.name()); p.setString(4,now);
                    p.setString(5,obs); p.setInt(6,paciente); p.setInt(7,setor); p.setInt(8,usuario); p.executeUpdate();
                }
                int id;
                try(Statement st=c.createStatement(); ResultSet r=st.executeQuery("SELECT last_insert_rowid()")){r.next();id=r.getInt(1);}
                try(PreparedStatement p=c.prepareStatement("INSERT INTO movimentacao(status_anterior,status_novo,data_hora,observacao,amostra_id,setor_origem_id,setor_destino_id,usuario_id) VALUES(NULL,?,?,?,?,NULL,?,?)")) {
                    p.setString(1,StatusAmostra.COLETADA.name()); p.setString(2,now); p.setString(3,"Cadastro inicial da amostra"); p.setInt(4,id); p.setInt(5,setor); p.setInt(6,usuario); p.executeUpdate();
                }
                c.commit();
            } catch(Exception e){c.rollback();throw e;}
        }
    }
    public void tramitar(String codigo,int destino,int usuario,String obs) throws SQLException {
        try(Connection c=Database.getConnection()) {
            c.setAutoCommit(false);
            try {
                int id,origem; String status;
                try(PreparedStatement p=c.prepareStatement("SELECT id,setor_atual_id,status FROM amostra WHERE codigo=?")) {
                    p.setString(1,codigo); try(ResultSet r=p.executeQuery()){if(!r.next())throw new SQLException("Amostra não encontrada."); id=r.getInt(1);origem=r.getInt(2);status=r.getString(3);}
                }
                if(status.equals("DESCARTADA")) throw new SQLException("Amostra descartada não pode ser movimentada.");
                try(PreparedStatement p=c.prepareStatement("UPDATE amostra SET setor_atual_id=? WHERE id=?")){p.setInt(1,destino);p.setInt(2,id);p.executeUpdate();}
                try(PreparedStatement p=c.prepareStatement("INSERT INTO movimentacao(status_anterior,status_novo,data_hora,observacao,amostra_id,setor_origem_id,setor_destino_id,usuario_id) VALUES(?,?,?,?,?,?,?,?)")) {
                    p.setString(1,status);p.setString(2,status);p.setString(3,LocalDateTime.now().toString());p.setString(4,obs);
                    p.setInt(5,id);p.setInt(6,origem);p.setInt(7,destino);p.setInt(8,usuario);p.executeUpdate();
                }
                c.commit();
            }catch(Exception e){c.rollback();throw e;}
        }
    }
    public void atualizarStatus(String codigo,StatusAmostra novo,int usuario,String obs) throws SQLException {
        try(Connection c=Database.getConnection()) {
            c.setAutoCommit(false);
            try {
                int id; String antigo;
                try(PreparedStatement p=c.prepareStatement("SELECT id,status FROM amostra WHERE codigo=?")) {
                    p.setString(1,codigo);try(ResultSet r=p.executeQuery()){if(!r.next())throw new SQLException("Amostra não encontrada.");id=r.getInt(1);antigo=r.getString(2);}
                }
                StatusAmostra atual=StatusAmostra.valueOf(antigo);
                if(atual==StatusAmostra.DESCARTADA) throw new SQLException("Amostra descartada não pode ser alterada.");
                if(!transicaoValida(atual,novo)) throw new SQLException("Transição de status não permitida: "+atual+" → "+novo);
                try(PreparedStatement p=c.prepareStatement("UPDATE amostra SET status=? WHERE id=?")){p.setString(1,novo.name());p.setInt(2,id);p.executeUpdate();}
                try(PreparedStatement p=c.prepareStatement("INSERT INTO movimentacao(status_anterior,status_novo,data_hora,observacao,amostra_id,setor_origem_id,setor_destino_id,usuario_id) VALUES(?,?,?,?,?,(SELECT setor_atual_id FROM amostra WHERE id=?),(SELECT setor_atual_id FROM amostra WHERE id=?),?)")) {
                    p.setString(1,antigo);p.setString(2,novo.name());p.setString(3,LocalDateTime.now().toString());p.setString(4,obs);p.setInt(5,id);p.setInt(6,id);p.setInt(7,id);p.setInt(8,usuario);p.executeUpdate();
                }
                c.commit();
            }catch(Exception e){c.rollback();throw e;}
        }
    }
    private boolean transicaoValida(StatusAmostra a,StatusAmostra n) {
        if(n==StatusAmostra.DESCARTADA) return true;
        if(n==StatusAmostra.RESERVA) return a==StatusAmostra.EM_PROCESSAMENTO || a==StatusAmostra.EM_ANALISE;
        return (a==StatusAmostra.COLETADA && n==StatusAmostra.EM_PROCESSAMENTO) ||
               (a==StatusAmostra.EM_PROCESSAMENTO && n==StatusAmostra.EM_ANALISE) ||
               (a==StatusAmostra.EM_ANALISE && n==StatusAmostra.CONCLUIDA) ||
               (a==StatusAmostra.RESERVA && n==StatusAmostra.EM_ANALISE);
    }
    public void descartar(String codigo,String motivo,int usuario) throws SQLException {
        if(motivo==null || motivo.isBlank()) throw new SQLException("Motivo do descarte é obrigatório.");
        try(Connection c=Database.getConnection()) {
            c.setAutoCommit(false);
            try {
                int id;String status;
                try(PreparedStatement p=c.prepareStatement("SELECT id,status FROM amostra WHERE codigo=?")) {
                    p.setString(1,codigo);try(ResultSet r=p.executeQuery()){if(!r.next())throw new SQLException("Amostra não encontrada.");id=r.getInt(1);status=r.getString(2);}
                }
                if(status.equals("DESCARTADA")) throw new SQLException("Esta amostra já foi descartada.");
                String now=LocalDateTime.now().toString();
                try(PreparedStatement p=c.prepareStatement("INSERT INTO descarte(motivo,data_hora,amostra_id,usuario_id) VALUES(?,?,?,?)")){p.setString(1,motivo);p.setString(2,now);p.setInt(3,id);p.setInt(4,usuario);p.executeUpdate();}
                try(PreparedStatement p=c.prepareStatement("UPDATE amostra SET status='DESCARTADA' WHERE id=?")){p.setInt(1,id);p.executeUpdate();}
                try(PreparedStatement p=c.prepareStatement("INSERT INTO movimentacao(status_anterior,status_novo,data_hora,observacao,amostra_id,setor_origem_id,setor_destino_id,usuario_id) VALUES(?,'DESCARTADA',?,?,?,(SELECT setor_atual_id FROM amostra WHERE id=?),(SELECT setor_atual_id FROM amostra WHERE id=?),?)")) {
                    p.setString(1,status);p.setString(2,now);p.setString(3,"Descarte: "+motivo);p.setInt(4,id);p.setInt(5,id);p.setInt(6,id);p.setInt(7,usuario);p.executeUpdate();
                }
                c.commit();
            }catch(Exception e){c.rollback();throw e;}
        }
    }
    public String rastrear(String chave) throws SQLException {
        StringBuilder b=new StringBuilder();
        String q="SELECT a.codigo,a.tipo,a.status,a.data_cadastro,p.nome,s.nome FROM amostra a JOIN paciente p ON p.id=a.paciente_id JOIN setor s ON s.id=a.setor_atual_id WHERE a.codigo=? OR p.cpf=? ORDER BY a.id DESC";
        try(Connection c=Database.getConnection();PreparedStatement p=c.prepareStatement(q)){
            p.setString(1,chave);p.setString(2,chave);
            try(ResultSet r=p.executeQuery()){
                while(r.next()){
                    b.append("AMOSTRA ").append(r.getString(1)).append("\nPaciente: ").append(r.getString(5))
                     .append("\nTipo: ").append(r.getString(2)).append("\nStatus: ").append(r.getString(3))
                     .append("\nSetor atual: ").append(r.getString(6)).append("\nCadastro: ").append(r.getString(4)).append("\n\nHISTÓRICO\n");
                    try(PreparedStatement h=c.prepareStatement("SELECT m.data_hora,m.status_anterior,m.status_novo,m.observacao,u.nome,COALESCE(o.nome,'-'),COALESCE(d.nome,'-') FROM movimentacao m JOIN usuario u ON u.id=m.usuario_id LEFT JOIN setor o ON o.id=m.setor_origem_id LEFT JOIN setor d ON d.id=m.setor_destino_id WHERE m.amostra_id=(SELECT id FROM amostra WHERE codigo=?) ORDER BY m.id")) {
                        h.setString(1,r.getString(1));try(ResultSet x=h.executeQuery()){while(x.next()) b.append(x.getString(1)).append(" | ").append(x.getString(2)).append(" → ").append(x.getString(3)).append(" | ").append(x.getString(5)).append(" | ").append(x.getString(6)).append(" → ").append(x.getString(7)).append("\n").append(x.getString(4)).append("\n");}
                    }
                }
            }
        }
        return b.length()==0?"Nenhuma amostra encontrada para o código/CPF informado.":b.toString();
    }
    public int contar(String tabela) throws SQLException {
        try(Connection c=Database.getConnection();Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT COUNT(*) FROM "+tabela)){return r.next()?r.getInt(1):0;}
    }
}
