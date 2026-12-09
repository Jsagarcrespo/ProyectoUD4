package org.example;

import com.mongodb.MongoException;
import javax.swing.SwingUtilities;
import javax.swing.JOptionPane;

// Punto de entrada: arranca la aplicación y abre la ventana principal de Swing.
public class App {

    // Este método se ejecuta al arrancar. invokeLater hace que Swing cree la interfaz en su hilo de eventos.
    public static void main(String[] args) {

        // Swing tiene un hilo de eventos (EDT) para manejar ventanas y botones.
        SwingUtilities.invokeLater(new Runnable() {

            @Override
            public void run() {

                try {

                    VentanaPrincipal ventana = new VentanaPrincipal();
                    ventana.setVisible(true);

                } catch (MongoException e) {
                    JOptionPane.showMessageDialog(null, "No se puede conectar con MongoDB. Comprueba que Docker está iniciado", "Error", JOptionPane.ERROR_MESSAGE);
                } catch (Exception e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(null, "Error al iniciar la aplicación: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                } catch (LinkageError e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(null,
                            "Falta una dependencia o no se ha compilado correctamente la interfaz gráfica. Consulta la consola.",
                            "Error de arranque", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }
}