package br.com.labsys;

import br.com.labsys.database.Database;
import br.com.labsys.view.LoginFrame;
import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.*;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                FlatLightLaf.setGlobalExtraDefaults(java.util.Map.of("@accentColor","#0F766E"));
                FlatLightLaf.setup();
                UIManager.put("Component.arc", 6);
                UIManager.put("Button.arc", 6);
                UIManager.put("TextComponent.arc", 6);
                Database.initialize();
                new LoginFrame().setVisible(true);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "Não foi possível iniciar o LABSYS:\n" + e.getMessage(),
                        "Erro de inicialização", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
