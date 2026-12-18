package br.com.labsys.service;

import br.com.labsys.model.*;
import br.com.labsys.repository.LaboratorioRepository;
import java.sql.SQLException;
import java.util.*;

public class LaboratorioService {
    private final LaboratorioRepository repo=new LaboratorioRepository();
    public List<String[]> pacientes() throws SQLException{return repo.pacientes();}
    public List<String[]> amostras() throws SQLException{return repo.amostras();}
    public List<String[]> setores() throws SQLException{return repo.setores();}
    public int contar(String t) throws SQLException{return repo.contar(t);}
    public void cadastrarPaciente(String n,String cpf,String nasc)throws SQLException{
        if(n==null||n.isBlank()||cpf==null||cpf.isBlank())throw new SQLException("Nome e CPF são obrigatórios.");
        String digits=cpf.replaceAll("\\D","");
        if(digits.length()!=11)throw new SQLException("CPF deve conter 11 números.");
        repo.cadastrarPaciente(n.trim(),digits,nasc);
    }
    public String cadastrarAmostra(String tipo,String obs,int paciente,int setor,int usuario)throws SQLException{
        if(tipo==null||tipo.isBlank())throw new SQLException("Informe o tipo de material.");
        String codigo="LAB-"+UUID.randomUUID().toString().substring(0,8).toUpperCase();
        repo.cadastrarAmostra(codigo,tipo.trim(),obs,paciente,setor,usuario);return codigo;
    }
    public void tramitar(String cod,int setor,int usuario,String obs)throws SQLException{repo.tramitar(cod,setor,usuario,obs);}
    public void atualizar(String cod,StatusAmostra status,int usuario,String obs)throws SQLException{repo.atualizarStatus(cod,status,usuario,obs);}
    public void descartar(String cod,String motivo,int usuario)throws SQLException{repo.descartar(cod,motivo,usuario);}
    public String rastrear(String chave)throws SQLException{return repo.rastrear(chave);}
}
