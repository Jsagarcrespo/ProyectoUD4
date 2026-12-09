package org.example;

import com.mongodb.client.MongoDatabase;
import com.mongodb.MongoException;
import org.example.dao.AdoptanteDao;
import org.example.dao.AdopcionDao;
import org.example.dao.AnimalDao;
import org.example.modelos.Animal;
import org.example.modelos.Adoptante;
import org.example.modelos.Adopcion;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.text.SimpleDateFormat;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import java.util.Calendar;

// Interfaz gráfica para gestionar adoptantes, preferencias y el histórico de sus adopciones.
public class VentanaAdoptantes extends JFrame {

    private JPanel panelPrincipal;
    private JTextField dniField;
    private JTextField nombreField;
    private JTextField apellidosField;
    private JTextField telefonoField;
    private JTextField direccionField;
    private JTextField emailField;
    private JTextField fechaRegistroField;

    private JButton anadirButton;
    private JButton modificarButton;
    private JButton eliminarButton;
    private JButton limpiarButton;
    private JButton listarButton;
    private JButton buscarButton;
    private JButton anadirPreferenciaButton;
    private JButton eliminarPreferenciaButton;
    private JButton adopcionesButton;
    private JButton cerrarButton;

    private JComboBox<String> criterioComboBox;
    private JTextField buscarField;
    private JTextArea lista;

    private AdoptanteDao adoptanteDao;
    private AdopcionDao adopcionDao;
    private AnimalDao animalDao;
    // Guarda los registros en el mismo orden que el listado.
    private List<Adoptante> registrosMostrados = new ArrayList<>();
    private String criterioActivo;
    private String valorActivo;
    private boolean primeraActivacion = true;
    private boolean actualizando = false;

    private SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy");

    // CONSTRUCTOR
    // Constructor: prepara la ventana, configura los campos y conecta cada botón con su método.
    public VentanaAdoptantes(MongoDatabase db) {

        adoptanteDao = new AdoptanteDao(db);
        adopcionDao = new AdopcionDao(db);
        animalDao = new AnimalDao(db);

        setTitle("Gestión de adoptantes");
        setContentPane(panelPrincipal);
        setSize(850, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // Desactiva las fechas flexibles: por ejemplo, 31/02 no se convierte en una fecha de marzo.
        formato.setLenient(false);

        // Criterios de búsqueda disponibles.
        criterioComboBox.addItem("DNI");
        criterioComboBox.addItem("Nombre");
        criterioComboBox.addItem("Apellidos");
        criterioComboBox.addItem("Preferencia");

        lista.setEditable(false);
        lista.setLineWrap(false);

        listar();

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowActivated(WindowEvent e) {
                if (primeraActivacion) {
                    primeraActivacion = false;
                } else if (e.getOppositeWindow() == null || e.getOppositeWindow().getOwner() != VentanaAdoptantes.this) {
                    actualizarListado();
                }
            }
        });

        anadirButton.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {

                anadir();
            }
        });

        modificarButton.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {

                modificar();
            }
        });

        eliminarButton.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {

                eliminar();
            }
        });

        limpiarButton.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {

                limpiar();
            }
        });

        listarButton.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {

                listar();
            }
        });

        buscarButton.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {

                buscar();
            }
        });

        anadirPreferenciaButton.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {

                anadirPreferencia();
            }
        });

        eliminarPreferenciaButton.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {

                eliminarPreferencia();
            }
        });

        adopcionesButton.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {

                consultarAdopciones();
            }
        });

        cerrarButton.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {

                dispose();
            }
        });

        // Cargamos los datos al seleccionar un adoptante.
        // Al pulsar una línea del listado, cargamos el registro.
        lista.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                seleccionarAdoptante(e);
            }
        });
    }

    // MOSTRAR ADOPTANTES EN EL LISTADO
    // Guarda los objetos en el mismo orden del listado y escribe una línea de texto por adoptante.
    private void mostrarAdoptantes(List<Adoptante> adoptantes) {

        // La posición de cada objeto en esta lista coincide con la línea que ve el usuario.
        registrosMostrados = new ArrayList<>(adoptantes);
        // Borra los resultados anteriores antes de escribir los nuevos.
        lista.setText("");

        for (Adoptante adoptante : adoptantes) {

            String fecha = "";

            if (adoptante.getFechaRegistro() != null) {

                fecha = formato.format(adoptante.getFechaRegistro());
            }

            String texto = "DNI: " + adoptante.getDni() + " | Nombre: " + adoptante.getNombre() + " " + adoptante.getApellidos() + " | Teléfono: " + adoptante.getTelefono() + " | Dirección: " + adoptante.getDireccion() + " | Email: " + adoptante.getEmail() + " | Registro: " + fecha + " | Preferencias: " + adoptante.getPreferencias();

            // Un registro ocupa una sola línea, aunque tenga saltos de línea.
            lista.append(texto.replace('\r', ' ').replace('\n', ' ') + "\n");
        }
        lista.setCaretPosition(0);
    }

    // LISTAR TODOS LOS ADOPTANTES
    // Quita el filtro activo, limpia la edición y vuelve a mostrar todos los registros.
    private void listar() {
        criterioActivo = null;
        limpiar();
        try {
            mostrarAdoptantes(adoptanteDao.listar());
            setTitle("Gestión de adoptantes");
        } catch (Exception e) {
            mostrarAdoptantes(new ArrayList<>());
            mostrarError(e);
        }
    }

    // Refrescar al regresar desde otra ventana, sin borrar datos que se estén editando.
    // Al recuperar el foco repite la última consulta sin borrar los datos que se están editando. Evita refrescos repetidos.
    private void actualizarListado() {
        if (actualizando) {
            return;
        }
        // Activa una marca para evitar iniciar otro refresco mientras este está en marcha.
        actualizando = true;
        try {
            if (criterioActivo == null) {
                mostrarAdoptantes(adoptanteDao.listar());
            } else {
                mostrarAdoptantes(consultar(criterioActivo, valorActivo));
            }
            setTitle("Gestión de adoptantes");
            // Si el registro seleccionado ha sido eliminado, no conservar su ID.
            if (!dniField.isEditable() && adoptanteDao.find(dniField.getText().trim()) == null) {
                limpiar();
                setTitle("Gestión de adoptantes - El registro seleccionado ya no existe");
            }
        } catch (Exception e) {
            mostrarAdoptantes(new ArrayList<>());
            // Sin popup automático: evita un bucle de ventanas al recuperar el foco.
            setTitle("Gestión de adoptantes - Error al actualizar el listado");
        } finally {
            // Libera la marca incluso cuando ha ocurrido un error, gracias a finally.
            actualizando = false;
        }
    }

    // RECOGER LOS DATOS DE LA VENTANA
    // Lee los campos de la ventana, convierte los números y las fechas, y construye un objeto. El DAO llama después a validar().
    private Adoptante recogerDatos() throws ParseException {
        String fecha = fechaRegistroField.getText().trim();
        if (!fecha.matches("\\d{2}/\\d{2}/\\d{4}")) {
            throw new IllegalArgumentException("Introduce la fecha de registro en formato dd/MM/yyyy");
        }
        return new Adoptante(dniField.getText().trim().toUpperCase(), nombreField.getText().trim(), apellidosField.getText().trim(), telefonoField.getText().trim(), direccionField.getText().trim(), emailField.getText().trim(), formato.parse(fecha));
    }

    // AÑADIR ADOPTANTE
    // Recoge los campos, llama a create() y actualiza el listado si se ha guardado correctamente.
    private void anadir() {

        try {

            Adoptante adoptante = recogerDatos();

            adoptanteDao.create(adoptante);

            JOptionPane.showMessageDialog(this, "Adoptante añadido correctamente");

            listar();

        } catch (Exception e) {

            mostrarError(e);
        }
    }

    // MODIFICAR ADOPTANTE
    // Recoge los campos y llama a update(). Si tiene éxito vuelve a cargar el listado.
    private void modificar() {

        try {

            Adoptante adoptante = recogerDatos();

            adoptanteDao.update(adoptante);

            JOptionPane.showMessageDialog(this, "Adoptante modificado correctamente");

            listar();

        } catch (Exception e) {

            mostrarError(e);
        }
    }

    // ELIMINAR ADOPTANTE
    // Identifica el registro, pide confirmación y llama al DAO para eliminarlo.
    private void eliminar() {

        try {

            Adoptante adoptante = obtenerAdoptante();

            int respuesta = JOptionPane.showConfirmDialog(this, "¿Quieres eliminar a " + adoptante.getNombre() + " " + adoptante.getApellidos() + " (" + adoptante.getDni() + ")?\nSe eliminarán también sus preferencias.", "Confirmar eliminación", JOptionPane.YES_NO_OPTION);

            // Solo realiza el borrado si el usuario ha confirmado la pregunta.
            if (respuesta == JOptionPane.YES_OPTION) {

                adoptanteDao.delete(adoptante.getDni());

                JOptionPane.showMessageDialog(this, "Adoptante eliminado correctamente");

                listar();
            }

        } catch (Exception e) {

            mostrarError(e);
        }
    }

    // BUSCAR ADOPTANTES
    // Lee el criterio y el texto, ejecuta la consulta y muestra el resultado en el listado.
    private void buscar() {
        limpiar();
        try {
            String criterio = (String) criterioComboBox.getSelectedItem();
            String valor = buscarField.getText().trim();
            if (valor.isEmpty()) {
                throw new IllegalArgumentException("Introduce un valor para buscar");
            }
            List<Adoptante> resultado = consultar(criterio, valor);
            criterioActivo = criterio;
            valorActivo = valor;
            mostrarAdoptantes(resultado);
            setTitle("Gestión de adoptantes");
            if (resultado.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No se han encontrado adoptantes");
            }
        } catch (Exception e) {
            criterioActivo = null;
            mostrarAdoptantes(new ArrayList<>());
            mostrarError(e);
        }
    }

    // El switch elige el método del DAO según el criterio seleccionado y devuelve sus resultados.
    private List<Adoptante> consultar(String criterio, String valor) {
        List<Adoptante> adoptantes = new ArrayList<>();

        // Ejecuta solo el caso que corresponde al criterio elegido en el desplegable.
        switch (criterio) {

            case "DNI":

                Adoptante adoptante = adoptanteDao.find(valor.toUpperCase());

                if (adoptante != null) {

                    adoptantes.add(adoptante);
                }

                break;

            case "Nombre":

                adoptantes = adoptanteDao.buscarPorNombre(valor);

                break;

            case "Apellidos":

                adoptantes = adoptanteDao.buscarPorApellidos(valor);

                break;

            case "Preferencia":

                adoptantes = adoptanteDao.buscarPorPreferencia(valor);

                break;
        }
        return adoptantes;
    }

    // SELECCIONAR ADOPTANTE DEL LISTADO
    // Calcula la línea pulsada, obtiene su DNI y recupera el adoptante actualizado para rellenar los campos.
    private void seleccionarAdoptante(MouseEvent e) {

        try {

            // Si pulsamos debajo de los registros, no seleccionamos ninguno.
            int altoLinea = lista.getFontMetrics(lista.getFont()).getHeight();
            int y = e.getY() - lista.getInsets().top;

            if (y < 0 || y >= altoLinea * registrosMostrados.size()) {
                return;
            }

            // Convierte el punto del ratón en una posición dentro del texto.
            int posicion = lista.viewToModel2D(e.getPoint());
            // Obtiene el número de línea a partir de esa posición; la primera línea es la 0.
            int fila = lista.getLineOfOffset(posicion);

            if (fila < 0 || fila >= registrosMostrados.size()) {
                return;
            }

            String dni = registrosMostrados.get(fila).getDni();

            Adoptante adoptante = adoptanteDao.find(dni);

            // Si el registro fue eliminado desde otra ventana, no rellenamos sus campos.
            if (adoptante == null) {
                limpiar();
                actualizarListado();
                JOptionPane.showMessageDialog(this, "El registro seleccionado ya no existe");
                return;
            }

            // Resalta la línea seleccionada para que el usuario vea qué registro está editando.
            lista.select(lista.getLineStartOffset(fila), lista.getLineEndOffset(fila));

            dniField.setText(adoptante.getDni());
            nombreField.setText(adoptante.getNombre());
            apellidosField.setText(adoptante.getApellidos());
            telefonoField.setText(adoptante.getTelefono());
            direccionField.setText(adoptante.getDireccion());
            emailField.setText(adoptante.getEmail());

            if (adoptante.getFechaRegistro() != null) {

                fechaRegistroField.setText(formato.format(adoptante.getFechaRegistro()));

            } else {

                fechaRegistroField.setText("");
            }

            // El DNI es el identificador del documento.
            dniField.setEditable(false);

        } catch (Exception ex) {

            mostrarError(ex);
        }
    }

    // OBTENER EL ADOPTANTE INDICADO
    // Busca el DNI introducido en la ventana y comprueba que pertenece a un adoptante existente.
    private Adoptante obtenerAdoptante() {

        String dni = dniField.getText().trim().toUpperCase();

        Adoptante adoptante = adoptanteDao.find(dni);

        if (adoptante == null) {

            throw new IllegalArgumentException("Selecciona un adoptante existente");
        }

        return adoptante;
    }

    // AÑADIR PREFERENCIA
    // Pide una preferencia, comprueba que no esté vacía ni repetida y la añade mediante el DAO.
    private void anadirPreferencia() {

        try {

            Adoptante adoptante = obtenerAdoptante();

            String preferencia = JOptionPane.showInputDialog(this, "Introduce una preferencia");

            // Si el usuario cancela el cuadro de diálogo, devuelve null y se interrumpe esta operación.
            if (preferencia == null) {

                return;
            }

            preferencia = preferencia.trim();

            if (preferencia.isEmpty()) {

                throw new IllegalArgumentException("La preferencia está vacía");
            }

            for (String existente : adoptante.getPreferencias()) {
                if (preferencia.equalsIgnoreCase(existente)) {
                    throw new IllegalArgumentException("La preferencia ya existe");
                }
            }
            adoptanteDao.anadirPreferencia(adoptante.getDni(), preferencia);

            JOptionPane.showMessageDialog(this, "Preferencia añadida correctamente");

            listar();

        } catch (Exception e) {

            mostrarError(e);
        }
    }

    // ELIMINAR PREFERENCIA
    // Muestra un desplegable con las preferencias existentes y elimina únicamente la que se elija.
    private void eliminarPreferencia() {

        try {

            Adoptante adoptante = obtenerAdoptante();

            List<String> preferencias = adoptante.getPreferencias();

            if (preferencias == null || preferencias.isEmpty()) {

                JOptionPane.showMessageDialog(this, "No hay preferencias registradas");

                return;
            }

            // Mostramos las preferencias disponibles para eliminar.
            String preferencia = (String) JOptionPane.showInputDialog(this, "Selecciona la preferencia", "Eliminar preferencia", JOptionPane.QUESTION_MESSAGE, null, preferencias.toArray(), preferencias.get(0));

            if (preferencia != null) {

                adoptanteDao.eliminarPreferencia(adoptante.getDni(), preferencia);

                JOptionPane.showMessageDialog(this, "Preferencia eliminada correctamente");

                listar();
            }

        } catch (Exception e) {

            mostrarError(e);
        }
    }

    // CONSULTAR SOLICITUDES Y ADOPCIONES
    // Pide dos fechas y muestra las solicitudes o resoluciones del adoptante dentro del intervalo.
    private void consultarAdopciones() {

        try {

            Adoptante adoptante = obtenerAdoptante();

            String inicio = JOptionPane.showInputDialog(this, "Introduce fecha inicial (dd/MM/yyyy)");

            // Si el usuario cancela el cuadro de diálogo, devuelve null y se interrumpe esta operación.
            if (inicio == null) {
                return;
            }

            String fin = JOptionPane.showInputDialog(this, "Introduce fecha final (dd/MM/yyyy)");

            // Si el usuario cancela el cuadro de diálogo, devuelve null y se interrumpe esta operación.
            if (fin == null) {
                return;
            }

            if (!inicio.matches("\\d{2}/\\d{2}/\\d{4}") || !fin.matches("\\d{2}/\\d{2}/\\d{4}")) {

                throw new IllegalArgumentException("Formato de fecha incorrecto");
            }

            Date desde = formato.parse(inicio);
            Date hasta = formato.parse(fin);

            if (desde.after(hasta)) {

                throw new IllegalArgumentException("Intervalo incorrecto");
            }

        // INCLUIR TODO EL ULTIMO DIA
            Calendar calendario = Calendar.getInstance();

            calendario.setTime(hasta);
            calendario.add(Calendar.DATE, 1);
            // Resta un milisegundo al inicio del día siguiente para incluir todo el último día.
            calendario.add(Calendar.MILLISECOND, -1);

            hasta = calendario.getTime();

            //En AdopcionDao.java se realiza la búsqueda en MongoDB utilizando estos operadores:
            List<Adopcion> adopciones = adopcionDao.buscarPorAdoptanteYFecha(adoptante.getDni(), desde, hasta);

            if (adopciones.isEmpty()) {

                JOptionPane.showMessageDialog(this, "No hay solicitudes ni resoluciones de " + adoptante.getNombre() + " entre " + inicio + " y " + fin);

                return;
            }

            // StringBuilder permite ir añadiendo texto con append() sin crear un String nuevo en cada vuelta.
            StringBuilder texto = new StringBuilder();
            texto.append("Adoptante: ").append(adoptante.getNombre()).append(" ").append(adoptante.getApellidos()).append("\n");
            texto.append("DNI: ").append(adoptante.getDni()).append("\n");
            texto.append("Periodo: ").append(inicio).append(" - ").append(fin).append("\n");
            texto.append("Solicitudes o resoluciones en el periodo: ").append(adopciones.size()).append("\n\n");
            for (Adopcion adopcion : adopciones) {

                texto.append("ID adopción: ").append(adopcion.getId()).append("\n");

                Animal animal = animalDao.find(adopcion.getIdAnimal());
                String nombreAnimal = "No encontrado";
                if (animal != null) {
                    nombreAnimal = animal.getNombre();
                }
                texto.append("Animal: " + nombreAnimal + " (ID " + adopcion.getIdAnimal() + ")\n");

                texto.append("Estado: ").append(adopcion.getEstado()).append("\n");

                if (adopcion.getFechaSolicitud() != null) {

                    texto.append("Fecha solicitud: ").append(formato.format(adopcion.getFechaSolicitud())).append("\n");
                }

                String resolucion = "Sin resolver";
                if (adopcion.getFechaResolucion() != null) {
                    resolucion = formato.format(adopcion.getFechaResolucion());
                }
                texto.append("Fecha resolución: " + resolucion + "\n");

                String observaciones = adopcion.getObservaciones();
                if (observaciones == null || observaciones.isBlank()) {
                    observaciones = "Sin información";
                }
                texto.append("Observaciones: ").append(observaciones).append("\n");

                texto.append("--------------------\n");
            }

            // Crea el cuadro de texto del popup; el JScrollPane permite desplazarse cuando el texto es largo.
            JTextArea area = new JTextArea(texto.toString(), 20, 55);
            // El usuario puede consultar el texto, pero no editarlo.
            area.setEditable(false);
            // Ajusta las líneas largas al ancho del cuadro de texto.
            area.setLineWrap(true);
            area.setWrapStyleWord(true);
            // Sitúa el cursor al principio para que el popup comience mostrando las primeras líneas.
            area.setCaretPosition(0);
            JOptionPane.showMessageDialog(this, new JScrollPane(area), "Solicitudes y adopciones", JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception e) {

            mostrarError(e);
        }
    }

    // LIMPIAR LOS CAMPOS
    // Vacía los campos de edición, desbloquea el identificador y reinicia las selecciones del formulario cuando corresponde.
    private void limpiar() {

        lista.select(0, 0);

        dniField.setEditable(true);

        dniField.setText("");
        nombreField.setText("");
        apellidosField.setText("");
        telefonoField.setText("");
        direccionField.setText("");
        emailField.setText("");
        fechaRegistroField.setText("");
    }

    // MOSTRAR ERRORES
    // Traduce algunos errores frecuentes a mensajes sencillos y muestra el resto con su mensaje.
    private void mostrarError(Exception e) {
        String mensaje = e.getMessage();
        if (e instanceof NumberFormatException) {
            mensaje = "Introduce un número entero válido";
        } else if (e instanceof ParseException) {
            mensaje = "Introduce una fecha válida (dd/MM/yyyy)";
        } else if (e instanceof MongoException) {
            mensaje = "Error al acceder a MongoDB. Comprueba la conexión";
        }
        if (mensaje == null) {
            mensaje = "Se ha producido un error";
        }
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }


    {
// GUI initializer generated by IntelliJ IDEA GUI Designer
// >>> IMPORTANT!! <<<
// DO NOT EDIT OR ADD ANY CODE HERE!
        $$$setupUI$$$();
    }

    /**
     * Method generated by IntelliJ IDEA GUI Designer
     * >>> IMPORTANT!! <<<
     * DO NOT edit this method OR call it in your code!
     *
     * @noinspection ALL
     */
    private void $$$setupUI$$$() {
        panelPrincipal = new JPanel();
        panelPrincipal.setLayout(new com.intellij.uiDesigner.core.GridLayoutManager(16, 4, new Insets(12, 12, 12, 12), -1, -1));
        final JLabel label1 = new JLabel();
        label1.setText("GESTIÓN DE ADOPTANTES");
        panelPrincipal.add(label1, new com.intellij.uiDesigner.core.GridConstraints(0, 0, 1, 4, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label2 = new JLabel();
        label2.setText("DNI/NIE");
        panelPrincipal.add(label2, new com.intellij.uiDesigner.core.GridConstraints(1, 0, 1, 2, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label3 = new JLabel();
        label3.setText("Nombre");
        panelPrincipal.add(label3, new com.intellij.uiDesigner.core.GridConstraints(1, 2, 1, 2, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        dniField = new JTextField();
        panelPrincipal.add(dniField, new com.intellij.uiDesigner.core.GridConstraints(2, 0, 1, 2, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        nombreField = new JTextField();
        panelPrincipal.add(nombreField, new com.intellij.uiDesigner.core.GridConstraints(2, 2, 1, 2, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label4 = new JLabel();
        label4.setText("Apellidos");
        panelPrincipal.add(label4, new com.intellij.uiDesigner.core.GridConstraints(3, 0, 1, 2, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label5 = new JLabel();
        label5.setText("Teléfono");
        panelPrincipal.add(label5, new com.intellij.uiDesigner.core.GridConstraints(3, 2, 1, 2, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        apellidosField = new JTextField();
        panelPrincipal.add(apellidosField, new com.intellij.uiDesigner.core.GridConstraints(4, 0, 1, 2, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        telefonoField = new JTextField();
        panelPrincipal.add(telefonoField, new com.intellij.uiDesigner.core.GridConstraints(4, 2, 1, 2, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label6 = new JLabel();
        label6.setText("Dirección");
        panelPrincipal.add(label6, new com.intellij.uiDesigner.core.GridConstraints(5, 0, 1, 2, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label7 = new JLabel();
        label7.setText("Email");
        panelPrincipal.add(label7, new com.intellij.uiDesigner.core.GridConstraints(5, 2, 1, 2, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        direccionField = new JTextField();
        panelPrincipal.add(direccionField, new com.intellij.uiDesigner.core.GridConstraints(6, 0, 1, 2, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        emailField = new JTextField();
        panelPrincipal.add(emailField, new com.intellij.uiDesigner.core.GridConstraints(6, 2, 1, 2, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label8 = new JLabel();
        label8.setText("Fecha registro (dd/MM/yyyy)");
        panelPrincipal.add(label8, new com.intellij.uiDesigner.core.GridConstraints(7, 0, 1, 4, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        fechaRegistroField = new JTextField();
        panelPrincipal.add(fechaRegistroField, new com.intellij.uiDesigner.core.GridConstraints(8, 0, 1, 4, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        anadirButton = new JButton();
        anadirButton.setText("Añadir");
        panelPrincipal.add(anadirButton, new com.intellij.uiDesigner.core.GridConstraints(9, 0, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        modificarButton = new JButton();
        modificarButton.setText("Modificar");
        panelPrincipal.add(modificarButton, new com.intellij.uiDesigner.core.GridConstraints(9, 1, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        eliminarButton = new JButton();
        eliminarButton.setText("Eliminar");
        panelPrincipal.add(eliminarButton, new com.intellij.uiDesigner.core.GridConstraints(9, 2, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        limpiarButton = new JButton();
        limpiarButton.setText("Limpiar");
        panelPrincipal.add(limpiarButton, new com.intellij.uiDesigner.core.GridConstraints(9, 3, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label9 = new JLabel();
        label9.setText("Buscar");
        panelPrincipal.add(label9, new com.intellij.uiDesigner.core.GridConstraints(10, 0, 1, 4, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        criterioComboBox = new JComboBox();
        panelPrincipal.add(criterioComboBox, new com.intellij.uiDesigner.core.GridConstraints(11, 0, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        buscarField = new JTextField();
        panelPrincipal.add(buscarField, new com.intellij.uiDesigner.core.GridConstraints(11, 1, 1, 2, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        buscarButton = new JButton();
        buscarButton.setText("Buscar");
        panelPrincipal.add(buscarButton, new com.intellij.uiDesigner.core.GridConstraints(11, 3, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        anadirPreferenciaButton = new JButton();
        anadirPreferenciaButton.setText("Añadir preferencia");
        panelPrincipal.add(anadirPreferenciaButton, new com.intellij.uiDesigner.core.GridConstraints(12, 0, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        eliminarPreferenciaButton = new JButton();
        eliminarPreferenciaButton.setText("Eliminar preferencia");
        panelPrincipal.add(eliminarPreferenciaButton, new com.intellij.uiDesigner.core.GridConstraints(12, 1, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        adopcionesButton = new JButton();
        adopcionesButton.setText("Ver adopciones");
        panelPrincipal.add(adopcionesButton, new com.intellij.uiDesigner.core.GridConstraints(12, 2, 1, 2, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label10 = new JLabel();
        label10.setText("Listado de adoptantes (pulsa una línea para seleccionar)");
        panelPrincipal.add(label10, new com.intellij.uiDesigner.core.GridConstraints(13, 0, 1, 4, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JScrollPane scrollPane1 = new JScrollPane();
        panelPrincipal.add(scrollPane1, new com.intellij.uiDesigner.core.GridConstraints(14, 0, 1, 4, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_CENTER, com.intellij.uiDesigner.core.GridConstraints.FILL_BOTH, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, null, null, null, 0, false));
        lista = new JTextArea();
        lista.setText("");
        scrollPane1.setViewportView(lista);
        listarButton = new JButton();
        listarButton.setText("Mostrar todos");
        panelPrincipal.add(listarButton, new com.intellij.uiDesigner.core.GridConstraints(15, 0, 1, 2, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        cerrarButton = new JButton();
        cerrarButton.setText("Cerrar");
        panelPrincipal.add(cerrarButton, new com.intellij.uiDesigner.core.GridConstraints(15, 2, 1, 2, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
    }

    /**
     * @noinspection ALL
     */
    public JComponent $$$getRootComponent$$$() {
        return panelPrincipal;
    }
}