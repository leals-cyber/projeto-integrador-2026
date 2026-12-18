package br.com.labsys.view;

import br.com.labsys.model.*;
import br.com.labsys.service.LaboratorioService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class MainFrame extends JFrame {
    private final Usuario usuario;
    private final LaboratorioService service=new LaboratorioService();
    private final JPanel content=new JPanel(new BorderLayout(12,12));
    private final Color navy=new Color(15,61,56), blue=new Color(15,118,110), bg=new Color(245,247,246);
    public MainFrame(Usuario usuario){
        this.usuario=usuario;setTitle("LABSYS | Gestão Laboratorial");setSize(1180,760);setMinimumSize(new Dimension(980,650));
        setLocationRelativeTo(null);setDefaultCloseOperation(EXIT_ON_CLOSE);getContentPane().setBackground(bg);
        JPanel shell=new JPanel(new BorderLayout());shell.add(menu(),BorderLayout.WEST);content.setBackground(bg);content.setBorder(BorderFactory.createEmptyBorder(24,26,24,26));shell.add(content,BorderLayout.CENTER);setContentPane(shell);dashboard();
    }
    private JPanel menu(){
        JPanel p=new JPanel();p.setPreferredSize(new Dimension(225,0));p.setBackground(navy);p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));p.setBorder(BorderFactory.createEmptyBorder(22,14,18,14));
        JLabel brand=new JLabel("<html><span style='font-size:24px;color:white'><b>LABSYS</b></span><br><span style='color:#A7C7C1'>Gestão laboratorial</span></html>");
        brand.setBorder(BorderFactory.createEmptyBorder(0,8,30,0));p.add(brand);
        addMenu(p,"Início",this::dashboard);
        addMenu(p,"Pacientes",this::pacientes);
        addMenu(p,"Amostras",this::amostras);
        addMenu(p,"Tramitação setorial",this::tramitar);
        addMenu(p,"Atualizar status",this::atualizar);
        addMenu(p,"Rastreabilidade",this::rastreabilidade);
        addMenu(p,"Descartes",this::descarte);
        p.add(Box.createVerticalGlue());
        JLabel who=new JLabel("<html><span style='color:white'>"+usuario.nome()+"</span><br><span style='color:#A7C7C1'>"+usuario.perfil()+"</span></html>");
        who.setBorder(BorderFactory.createEmptyBorder(12,8,15,0));p.add(who);
        addMenu(p,"Sair",()->{dispose();new LoginFrame().setVisible(true);});return p;
    }
    private void addMenu(JPanel p,String text,Runnable action){
        JButton b=new JButton(text);b.setAlignmentX(Component.LEFT_ALIGNMENT);b.setMaximumSize(new Dimension(205,42));b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setForeground(Color.WHITE);b.setBackground(navy);b.setBorder(BorderFactory.createEmptyBorder(8,12,8,8));b.setFocusPainted(false);b.addActionListener(e->{for(Component x:p.getComponents())if(x instanceof JButton)x.setBackground(navy);b.setBackground(blue);action.run();});if(text.equals("Início"))b.setBackground(blue);p.add(b);p.add(Box.createVerticalStrut(5));
    }
    private void page(String title,String subtitle,JComponent body){
        content.removeAll();JPanel head=new JPanel(new BorderLayout());head.setOpaque(false);
        JLabel t=new JLabel("<html><span style='font-size:23px;color:#0F3D38'><b>"+title+"</b></span><br><span style='color:#5F6F6C'>"+subtitle+"</span></html>");
        head.add(t,BorderLayout.WEST);content.add(head,BorderLayout.NORTH);content.add(body,BorderLayout.CENTER);content.revalidate();content.repaint();
    }
    private JPanel panel(){JPanel p=new JPanel();p.setBackground(Color.WHITE);p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(225,232,240)),BorderFactory.createEmptyBorder(18,18,18,18)));return p;}
    private JButton button(String s,Runnable r){JButton b=new JButton(s);b.setBackground(blue);b.setForeground(Color.WHITE);b.addActionListener(e->r.run());return b;}
    private void dashboard(){
        try{
            JPanel body=new JPanel(new BorderLayout(12,12));body.setOpaque(false);
            JPanel cards=new JPanel(new GridLayout(1,4,12,12));cards.setOpaque(false);
            cards.add(metric("Pacientes",service.contar("paciente")));
            cards.add(metric("Amostras",service.contar("amostra")));
            cards.add(metric("Movimentações",service.contar("movimentacao")));
            cards.add(metric("Descartes",service.contar("descarte")));
            JPanel lista=panel();lista.setLayout(new BorderLayout(8,8));lista.add(new JLabel("Amostras cadastradas, da mais recente para a mais antiga"),BorderLayout.NORTH);
            lista.add(new JScrollPane(table(new String[]{"ID","Código","Paciente","Material","Status","Setor","Cadastro"},service.amostras())),BorderLayout.CENTER);
            body.add(cards,BorderLayout.NORTH);body.add(lista,BorderLayout.CENTER);page("Início","Situação atual do laboratório",body);
        }catch(Exception e){erro(e);}
    }
    private JPanel metric(String name,int value){JPanel p=panel();p.setLayout(new BorderLayout());JLabel n=new JLabel(name);n.setForeground(new Color(95,111,108));JLabel v=new JLabel(String.valueOf(value));v.setFont(v.getFont().deriveFont(Font.BOLD,28f));v.setForeground(navy);p.add(n,BorderLayout.NORTH);p.add(v,BorderLayout.CENTER);return p;}
    private JComboBox<String> codigos() throws SQLException{
        JComboBox<String> c=new JComboBox<>();for(String[] a:service.amostras())c.addItem(a[1]);c.setEditable(true);c.setSelectedItem("");return c;
    }
    private String codigo(JComboBox<String> c){return String.valueOf(c.getEditor().getItem()).trim();}
    private JTable table(String[] cols,List<String[]> data){
        DefaultTableModel m=new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
        for(String[] row:data)m.addRow(row);JTable t=new JTable(m);t.setRowHeight(30);t.setFillsViewportHeight(true);t.setSelectionBackground(new Color(220,235,249));return t;
    }
    private void pacientes(){
        try{
            JPanel body=panel();body.setLayout(new BorderLayout(10,10));JTable t=table(new String[]{"ID","Nome","CPF","Nascimento"},service.pacientes());
            body.add(new JScrollPane(t),BorderLayout.CENTER);body.add(button("Novo paciente",this::novoPaciente),BorderLayout.NORTH);page("Pacientes","Cadastro e consulta de pacientes",body);
        }catch(Exception e){erro(e);}
    }
    private void novoPaciente(){
        JTextField nome=new JTextField(),cpf=new JTextField(),nasc=new JTextField();
        Object[] f={"Nome completo",nome,"CPF (somente números)",cpf,"Nascimento (AAAA-MM-DD)",nasc};
        if(JOptionPane.showConfirmDialog(this,f,"Cadastrar paciente",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION){
            try{service.cadastrarPaciente(nome.getText(),cpf.getText(),nasc.getText());ok("Paciente cadastrado.");pacientes();}catch(Exception e){erro(e);}
        }
    }
    private void amostras(){
        try{
            JPanel body=panel();body.setLayout(new BorderLayout(10,10));
            JTable t=table(new String[]{"ID","Código","Paciente","Material","Status","Setor","Cadastro"},service.amostras());
            body.add(new JScrollPane(t),BorderLayout.CENTER);body.add(button("Cadastrar amostra",this::novaAmostra),BorderLayout.NORTH);page("Amostras","Identificação e acompanhamento de materiais",body);
        }catch(Exception e){erro(e);}
    }
    private void novaAmostra(){
        try{
            List<String[]> ps=service.pacientes(),ss=service.setores();
            if(ps.isEmpty()||ss.isEmpty()){ok("Cadastre pelo menos um paciente e tenha um setor ativo.");return;}
            JComboBox<String> paciente=new JComboBox<>(),setor=new JComboBox<>();
            for(String[] x:ps)paciente.addItem(x[0]+" - "+x[1]+" ("+x[2]+")");
            for(String[] x:ss)setor.addItem(x[0]+" - "+x[1]);
            JTextField tipo=new JTextField(),obs=new JTextField();
            Object[] f={"Paciente",paciente,"Tipo de material",tipo,"Setor inicial",setor,"Observação",obs};
            if(JOptionPane.showConfirmDialog(this,f,"Nova amostra",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION){
                int pid=Integer.parseInt(((String)paciente.getSelectedItem()).split(" - ")[0]);
                int sid=Integer.parseInt(((String)setor.getSelectedItem()).split(" - ")[0]);
                String code=service.cadastrarAmostra(tipo.getText(),obs.getText(),pid,sid,usuario.id());
                ok("Amostra cadastrada! Código de rastreio: "+code);amostras();
            }
        }catch(Exception e){erro(e);}
    }
    private void tramitar(){
        try{
            List<String[]> ss=service.setores();JComboBox<String> destino=new JComboBox<>();
            for(String[] s:ss)destino.addItem(s[0]+" - "+s[1]);
            JComboBox<String> cod=codigos();JTextField obs=new JTextField();
            JPanel f=new JPanel(new GridLayout(0,1,5,5));f.add(new JLabel("Código da amostra"));f.add(cod);f.add(new JLabel("Setor de destino"));f.add(destino);f.add(new JLabel("Observação"));f.add(obs);
            page("Tramitação setorial","Transferência entre setores com registro de auditoria",formPanel(f,button("Registrar tramitação",()->{
                try{int sid=Integer.parseInt(((String)destino.getSelectedItem()).split(" - ")[0]);service.tramitar(codigo(cod),sid,usuario.id(),obs.getText());ok("Tramitação registrada.");}catch(Exception e){erro(e);}
            })));
        }catch(Exception e){erro(e);}
    }
    private JPanel formPanel(JComponent form,JButton action){JPanel p=panel();p.setLayout(new BorderLayout(12,12));p.add(form,BorderLayout.NORTH);p.add(action,BorderLayout.SOUTH);return p;}
    private void atualizar(){
        JComboBox<String> cod;try{cod=codigos();}catch(Exception e){erro(e);return;}JTextField obs=new JTextField();JComboBox<StatusAmostra> status=new JComboBox<>(StatusAmostra.values());
        JPanel f=new JPanel(new GridLayout(0,1,5,5));f.add(new JLabel("Código da amostra"));f.add(cod);f.add(new JLabel("Novo status"));f.add(status);f.add(new JLabel("Observação"));f.add(obs);
        page("Atualizar status","A aplicação valida a transição conforme a regra RN02",formPanel(f,button("Atualizar status",()->{
            try{service.atualizar(codigo(cod),(StatusAmostra)status.getSelectedItem(),usuario.id(),obs.getText());ok("Status atualizado.");}catch(Exception e){erro(e);}
        })));
    }
    private void rastreabilidade(){
        JTextField chave=new JTextField();JTextArea result=new JTextArea();result.setEditable(false);result.setFont(new Font(Font.MONOSPACED,Font.PLAIN,13));
        JPanel form=new JPanel(new BorderLayout(8,8));form.setOpaque(false);form.add(new JLabel("Código da amostra ou CPF do paciente:"),BorderLayout.NORTH);
        JPanel line=new JPanel(new BorderLayout(8,8));line.add(chave,BorderLayout.CENTER);line.add(button("Pesquisar",()->{try{result.setText(service.rastrear(chave.getText().trim()));}catch(Exception e){erro(e);}}),BorderLayout.EAST);form.add(line,BorderLayout.CENTER);
        chave.addActionListener(e->{try{result.setText(service.rastrear(chave.getText().trim()));}catch(Exception x){erro(x);}});
        JPanel body=panel();body.setLayout(new BorderLayout(12,12));body.add(form,BorderLayout.NORTH);body.add(new JScrollPane(result),BorderLayout.CENTER);page("Rastreabilidade","Histórico completo e auditável da amostra",body);
    }
    private void descarte(){
        JComboBox<String> cod;try{cod=codigos();}catch(Exception e){erro(e);return;}JTextArea motivo=new JTextArea(4,25);
        JPanel f=new JPanel(new GridLayout(0,1,5,5));f.add(new JLabel("Código da amostra"));f.add(cod);f.add(new JLabel("Motivo obrigatório"));f.add(new JScrollPane(motivo));
        page("Registro de descarte","Operação restrita e registrada no histórico",formPanel(f,button("Registrar descarte",()->{
            if(JOptionPane.showConfirmDialog(this,"Confirma o descarte desta amostra?","Confirmar",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;
            try{service.descartar(codigo(cod),motivo.getText(),usuario.id());ok("Descarte registrado e amostra bloqueada.");}catch(Exception e){erro(e);}
        })));
    }
    private void ok(String s){JOptionPane.showMessageDialog(this,s,"LABSYS",JOptionPane.INFORMATION_MESSAGE);}
    private void erro(Exception e){String m=String.valueOf(e.getMessage());if(m.contains("paciente.cpf"))m="Já existe um paciente com esse CPF.";JOptionPane.showMessageDialog(this,m,"Não foi possível concluir",JOptionPane.ERROR_MESSAGE);}
}
