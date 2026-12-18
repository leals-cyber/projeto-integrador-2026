package br.com.labsys.database;

import java.sql.*;

public final class Database {
    private static final String URL = "jdbc:sqlite:labsys.db";
    private Database() {}

    public static Connection getConnection() throws SQLException {
        Connection c = DriverManager.getConnection(URL);
        try (Statement st = c.createStatement()) { st.execute("PRAGMA foreign_keys = ON"); }
        return c;
    }

    public static void initialize() throws SQLException {
        try (Connection c = getConnection(); Statement s = c.createStatement()) {
            s.executeUpdate("CREATE TABLE IF NOT EXISTS paciente (id INTEGER PRIMARY KEY AUTOINCREMENT, nome TEXT NOT NULL, cpf TEXT NOT NULL UNIQUE, data_nascimento TEXT)");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS usuario (id INTEGER PRIMARY KEY AUTOINCREMENT, nome TEXT NOT NULL, login TEXT NOT NULL UNIQUE, senha TEXT NOT NULL, perfil TEXT NOT NULL)");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS setor (id INTEGER PRIMARY KEY AUTOINCREMENT, nome TEXT NOT NULL UNIQUE, descricao TEXT, ativo INTEGER NOT NULL DEFAULT 1)");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS amostra (id INTEGER PRIMARY KEY AUTOINCREMENT, codigo TEXT NOT NULL UNIQUE, tipo TEXT NOT NULL, status TEXT NOT NULL, data_cadastro TEXT NOT NULL, observacao TEXT, paciente_id INTEGER NOT NULL, setor_atual_id INTEGER NOT NULL, cadastrado_por_id INTEGER NOT NULL, FOREIGN KEY(paciente_id) REFERENCES paciente(id), FOREIGN KEY(setor_atual_id) REFERENCES setor(id), FOREIGN KEY(cadastrado_por_id) REFERENCES usuario(id))");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS movimentacao (id INTEGER PRIMARY KEY AUTOINCREMENT, status_anterior TEXT, status_novo TEXT NOT NULL, data_hora TEXT NOT NULL, observacao TEXT, amostra_id INTEGER NOT NULL, setor_origem_id INTEGER, setor_destino_id INTEGER, usuario_id INTEGER NOT NULL, FOREIGN KEY(amostra_id) REFERENCES amostra(id), FOREIGN KEY(setor_origem_id) REFERENCES setor(id), FOREIGN KEY(setor_destino_id) REFERENCES setor(id), FOREIGN KEY(usuario_id) REFERENCES usuario(id))");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS descarte (id INTEGER PRIMARY KEY AUTOINCREMENT, motivo TEXT NOT NULL, data_hora TEXT NOT NULL, amostra_id INTEGER NOT NULL UNIQUE, usuario_id INTEGER NOT NULL, FOREIGN KEY(amostra_id) REFERENCES amostra(id), FOREIGN KEY(usuario_id) REFERENCES usuario(id))");
            s.executeUpdate("INSERT OR IGNORE INTO usuario(nome,login,senha,perfil) VALUES('Administrador','admin','admin123','FARMACEUTICO_BIOMEDICO')");
            s.executeUpdate("INSERT OR IGNORE INTO setor(nome,descricao) VALUES('Recepção','Entrada e triagem'),('Processamento','Preparação da amostra'),('Análise','Setor de análise'),('Reserva','Armazenamento temporário')");
        }
    }
}
