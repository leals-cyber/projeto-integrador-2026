package br.com.labsys.view;

import br.com.labsys.model.Usuario;
import br.com.labsys.repository.UsuarioRepository;
import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private final JTextField login=new JTextField("admin",18);
    private final JPasswordField senha=new JPasswordField(18);
    public LoginFrame(){
        setTitle("LABSYS | Acesso");setSize(430,360);setLocationRelativeTo(null);setDefaultCloseOperation(EXIT_ON_CLOSE);setResizable(false);
        JPanel base=new JPanel(new BorderLayout());base.setBackground(new Color(245,247,246));base.setBorder(BorderFactory.createEmptyBorder(28,38,28,38));
        JLabel logo=new JLabel("<html><div style='text-align:center'><span style='font-size:25px;color:#0F3D38'><b>LABSYS</b></span><br><span style='color:#5F6F6C'>Controle de amostras do laboratório</span></div></html>",SwingConstants.CENTER);
        base.add(logo,BorderLayout.NORTH);
        JPanel form=new JPanel(new GridLayout(5,1,7,7));form.setOpaque(false);form.setBorder(BorderFactory.createEmptyBorder(22,5,10,5));
        form.add(new JLabel("Login"));form.add(login);form.add(new JLabel("Senha"));form.add(senha);
        JButton entrar=new JButton("Entrar");entrar.setBackground(new Color(15,118,110));entrar.setForeground(Color.WHITE);entrar.addActionListener(e->autenticar());form.add(entrar);
        base.add(form,BorderLayout.CENTER);setContentPane(base);getRootPane().setDefaultButton(entrar);
    }
    private void autenticar(){
        try{
            Usuario u=new UsuarioRepository().autenticar(login.getText().trim(),new String(senha.getPassword()));
            if(u==null){JOptionPane.showMessageDialog(this,"Login ou senha inválidos.");return;}
            new MainFrame(u).setVisible(true);dispose();
        }catch(Exception e){JOptionPane.showMessageDialog(this,e.getMessage(),"Erro",JOptionPane.ERROR_MESSAGE);}
    }
}
