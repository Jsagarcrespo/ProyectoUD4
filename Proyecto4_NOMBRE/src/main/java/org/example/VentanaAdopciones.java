package org.example;

import com.mongodb.client.MongoDatabase;
import com.mongodb.MongoException;
import org.bson.Document;
import org.example.dao.AdopcionDao;
import org.example.dao.AdoptanteDao;
import org.example.dao.AnimalDao;
import org.example.modelos.Adopcion;
import org.example.modelos.Adoptante;
import org.example.modelos.Animal;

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
import java.util.Calendar;
import java.util.Date;
import java.util.List;

// Interfaz gráfica para gestionar solicitudes, resoluciones, datos asociados y seguimientos.
public class VentanaAdopciones extends JFrame {

    private JPanel panelPrincipal;
    private JTextField idField;
    private JTextField idAnimalField;
    private JTextField dniAdoptanteField;
    private JTextField fechaSolicitudField;
    private JTextField fechaResolucionField;
    private JTextArea observacionesField;
    private JComboBox<String> estadoComboBox;

    private JButton anadirButton;
    private JButton modificarButton;
    private JButton eliminarButton;
    private JButton limpiarButton;
    private JButton buscarButton;
    private JButton listarButton;
    private JButton asociadosButton;
    private JButton seguimientoButton;
    private JButton registroButton;
    private JButton cerrarButton;

    private JComboBox<String> criterioComboBox;
    private JTextField buscarField;
    private JTextField hastaField;

    private JTextArea lista;
    // Guarda los registros en el mismo orden que el listado.
    private List<Adopcion> registrosMostrados = new ArrayList<>();
    private String criterioActivo;
    private String valorActivo;
    private String hastaActivo;
    private boolean primeraActivacion = true;
    private boolean actualizando = false;

    private AdopcionDao adopcionDao;
    private AnimalDao animalDao;
    private AdoptanteDao adoptanteDao;

    private SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy");

    // CONSTRUCTOR
    // Constructor: prepara la ventana, configura los campos y conecta cada botón con su método.
    public VentanaAdopciones(MongoDatabase db) {

        adopcionDao = new AdopcionDao(db);
        animalDao = new AnimalDao(db);
        adoptanteDao = new AdoptanteDao(db);

        setTitle("Gestión de adopciones");
        setContentPane(panelPrincipal);
        setSize(850, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // Desactiva las fechas flexibles: por ejemplo, 31/02 no se convierte en una fecha de marzo.
        formato.setLenient(false);

        // Estados de una adopción.
        estadoComboBox.addItem("pendiente");
        estadoComboBox.addItem("aprobada");
        estadoComboBox.addItem("rechazada");

        // Criterios de búsqueda.
        criterioComboBox.addItem("ID");
        criterioComboBox.addItem("Animal");
        criterioComboBox.addItem("Adoptante");
        criterioComboBox.addItem("Estado");
        criterioComboBox.addItem("Fecha");

        lista.setEditable(false);
        lista.setLineWrap(false);

        listar();

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowActivated(WindowEvent e) {
                if (primeraActivacion) {
                    primeraActivacion = false;
                } else if (e.getOppositeWindow() == null || e.getOppositeWindow().getOwner() != VentanaAdopciones.this) {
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

        asociadosButton.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {

                consultarAsociados();
            }
        });

        seguimientoButton.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {

                verSeguimiento();
            }
        });

        registroButton.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {

                anadirSeguimiento();
            }
        });

        cerrarButton.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {

                dispose();
            }
        });

        // Al pulsar una línea del listado, cargamos el registro.
        lista.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                seleccionarAdopcion(e);
            }
        });
    }

    // MOSTRAR ADOPCIONES EN EL LISTADO
    // Guarda los objetos en el mismo orden del listado y escribe una línea de texto por adopción.
    private void mostrarAdopciones(List<Adopcion> adopciones) {

        // La posición de cada objeto en esta lista coincide con la línea que ve el usuario.
        registrosMostrados = new ArrayList<>(adopciones);
        // Borra los resultados anteriores antes de escribir los nuevos.
        lista.setText("");

        for (Adopcion adopcion : adopciones) {

            String fechaSolicitud = "";
            String fechaResolucion = "Sin resolver";

            if (adopcion.getFechaSolicitud() != null) {

                fechaSolicitud = formato.format(adopcion.getFechaSolicitud());
            }

            if (adopcion.getFechaResolucion() != null) {

                fechaResolucion = formato.format(adopcion.getFechaResolucion());
            }

            String texto = "ID: " + adopcion.getId() + " | Animal: " + adopcion.getIdAnimal()
                    + " | Adoptante: " + adopcion.getDniAdoptante()
                    + " | Solicitud: " + fechaSolicitud + " | Resolución: " + fechaResolucion
                    + " | Estado: " + adopcion.getEstado() + " | Observaciones: " + mostrarTexto(adopcion.getObservaciones());

            // Un registro ocupa una sola línea, aunque tenga saltos de línea.
            lista.append(texto.replace('\r', ' ').replace('\n', ' ') + "\n");
        }
        lista.setCaretPosition(0);
    }

    // LISTAR TODAS LAS ADOPCIONES
    // Quita el filtro activo, limpia la edición y vuelve a mostrar todos los registros.
    private void listar() {
        criterioActivo = null;
        limpiar();
        try {
            mostrarAdopciones(adopcionDao.listar());
            setTitle("Gestión de adopciones");
        } catch (Exception e) {
            mostrarAdopciones(new ArrayList<>());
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
                mostrarAdopciones(adopcionDao.listar());
            } else {
                mostrarAdopciones(consultar(criterioActivo, valorActivo, hastaActivo));
            }
            setTitle("Gestión de adopciones");
            // Si el registro seleccionado ha sido eliminado, no conservar su ID.
            if (!idField.isEditable() && adopcionDao.find(Integer.parseInt(idField.getText().trim())) == null) {
                limpiar();
                setTitle("Gestión de adopciones - El registro seleccionado ya no existe");
            }
        } catch (Exception e) {
            mostrarAdopciones(new ArrayList<>());
            // Sin popup automático: evita un bucle de ventanas al recuperar el foco.
            setTitle("Gestión de adopciones - Error al actualizar el listado");
        } finally {
            // Libera la marca incluso cuando ha ocurrido un error, gracias a finally.
            actualizando = false;
        }
    }

    // CONVERTIR UN TEXTO EN UNA FECHA
    // Comprueba el formato dd/MM/yyyy y convierte el texto en un objeto Date.
    private Date leerFecha(String texto) throws ParseException {

        if (!texto.matches("\\d{2}/\\d{2}/\\d{4}")) {

            throw new IllegalArgumentException("Introduce la fecha en formato dd/MM/yyyy");
        }

        return formato.parse(texto);
    }

    // RECOGER LOS DATOS DE LA VENTANA
    // Lee los campos de la ventana, convierte los números y las fechas, y construye un objeto. El DAO llama después a validar().
    private Adopcion recogerDatos() throws ParseException {
        int id = Integer.parseInt(idField.getText().trim());
        int idAnimal = Integer.parseInt(idAnimalField.getText().trim());
        Date fechaSolicitud = leerFecha(fechaSolicitudField.getText().trim());
        Date fechaResolucion = null;
        if (!fechaResolucionField.getText().trim().isEmpty()) {
            fechaResolucion = leerFecha(fechaResolucionField.getText().trim());
        }
        return new Adopcion(id, idAnimal, dniAdoptanteField.getText().trim().toUpperCase(),
                fechaSolicitud, fechaResolucion, (String) estadoComboBox.getSelectedItem(),
                observacionesField.getText().trim());
    }

    // AÑADIR ADOPCIÓN
    // Recoge los campos, llama a create() y actualiza el listado si se ha guardado correctamente.
    private void anadir() {

        try {

            Adopcion adopcion = recogerDatos();

            adopcionDao.create(adopcion);

            JOptionPane.showMessageDialog(this, "Adopción añadida correctamente");

            listar();

        } catch (Exception e) {

            mostrarError(e);
        }
    }

    // MODIFICAR ADOPCIÓN
    // Recoge los campos y llama a update(). Si tiene éxito vuelve a cargar el listado.
    private void modificar() {

        try {

            Adopcion adopcion = recogerDatos();

            adopcionDao.update(adopcion);

            JOptionPane.showMessageDialog(this, "Adopción modificada correctamente");

            listar();

        } catch (Exception e) {

            mostrarError(e);
        }
    }

    // ELIMINAR ADOPCIÓN
    // Identifica el registro, pide confirmación y llama al DAO para eliminarlo.
    private void eliminar() {

        try {

            Adopcion adopcion = obtenerAdopcion();

            int respuesta = JOptionPane.showConfirmDialog(this, "¿Quieres eliminar la adopción " + adopcion.getId() + "?\nAnimal: " + adopcion.getIdAnimal() + " | Adoptante: " + adopcion.getDniAdoptante() + "\nSe eliminará también su seguimiento. Si está aprobada, el animal volverá a estar disponible.", "Confirmar eliminación", JOptionPane.YES_NO_OPTION);

            // Solo realiza el borrado si el usuario ha confirmado la pregunta.
            if (respuesta == JOptionPane.YES_OPTION) {

                adopcionDao.delete(adopcion.getId());

                JOptionPane.showMessageDialog(this, "Adopción eliminada correctamente");

                listar();
            }

        } catch (Exception e) {

            mostrarError(e);
        }
    }

    // BUSCAR ADOPCIONES
    // Lee el criterio y el texto, ejecuta la consulta y muestra el resultado en el listado.
    private void buscar() {
        limpiar();
        try {
            String criterio = (String) criterioComboBox.getSelectedItem();
            String valor = buscarField.getText().trim();
            if (valor.isEmpty()) {
                throw new IllegalArgumentException("Introduce un valor para buscar");
            }
            String hasta = hastaField.getText().trim();
            List<Adopcion> resultado = consultar(criterio, valor, hasta);
            criterioActivo = criterio;
            valorActivo = valor;
            hastaActivo = hasta;
            mostrarAdopciones(resultado);
            setTitle("Gestión de adopciones");
            if (resultado.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No se han encontrado adopciones");
            }
        } catch (Exception e) {
            criterioActivo = null;
            mostrarAdopciones(new ArrayList<>());
            mostrarError(e);
        }
    }

    // El switch elige el método del DAO según el criterio seleccionado y devuelve sus resultados.
    private List<Adopcion> consultar(String criterio, String valor, String hastaTexto) throws ParseException {
        List<Adopcion> adopciones = new ArrayList<>();

        // Ejecuta solo el caso que corresponde al criterio elegido en el desplegable.
        switch (criterio) {

            case "ID":

                Adopcion adopcion = adopcionDao.find(leerId(valor));

                if (adopcion != null) {

                    adopciones.add(adopcion);
                }

                break;

            case "Animal":

                adopciones = adopcionDao.buscarPorAnimal(leerId(valor));

                break;

            case "Adoptante":

                adopciones = adopcionDao.buscarPorAdoptante(valor.toUpperCase());

                break;

            case "Estado":

                adopciones = adopcionDao.buscarPorEstado(valor.toLowerCase());

                break;

            case "Fecha":

                Date desde = leerFecha(valor);

                Date hasta = leerFecha(hastaTexto);

                if (hasta.before(desde)) {

                    throw new IllegalArgumentException("El intervalo de fechas no es válido");
                }

                // Incluimos todo el último día.
                Calendar calendario = Calendar.getInstance();

                calendario.setTime(hasta);
                calendario.add(Calendar.DATE, 1);
                // Resta un milisegundo al inicio del día siguiente para incluir todo el último día.
                calendario.add(Calendar.MILLISECOND, -1);

                adopciones = adopcionDao.buscarPorFecha(desde, calendario.getTime());

                break;
        }
        return adopciones;
    }

    // Convierte el texto a entero y comprueba que es positivo.
    private int leerId(String valor) {
        int id = Integer.parseInt(valor);
        if (id <= 0) {
            throw new IllegalArgumentException("El identificador debe ser positivo");
        }
        return id;
    }

    // SELECCIONAR ADOPCIÓN DEL LISTADO
    // Calcula la línea pulsada, obtiene su ID y recupera la adopción actualizada para rellenar los campos.
    private void seleccionarAdopcion(MouseEvent e) {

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

            if (fila >= 0 && fila < registrosMostrados.size()) {

                int id = registrosMostrados.get(fila).getId();

                Adopcion adopcion = adopcionDao.find(id);

                if (adopcion != null) {

                    // Resalta la línea seleccionada para que el usuario vea qué registro está editando.
                    lista.select(lista.getLineStartOffset(fila),
                            lista.getLineEndOffset(fila));

                    idField.setText(String.valueOf(adopcion.getId()));

                    idAnimalField.setText(String.valueOf(adopcion.getIdAnimal()));

                    dniAdoptanteField.setText(adopcion.getDniAdoptante());

                    estadoComboBox.setSelectedItem(adopcion.getEstado());

                    observacionesField.setText(adopcion.getObservaciones());

                    if (adopcion.getFechaSolicitud() != null) {

                        fechaSolicitudField.setText(formato.format(adopcion.getFechaSolicitud()));

                    } else {

                        fechaSolicitudField.setText("");
                    }

                    if (adopcion.getFechaResolucion() != null) {

                        fechaResolucionField.setText(formato.format(adopcion.getFechaResolucion()));

                    } else {

                        fechaResolucionField.setText("");
                    }

                    idField.setEditable(false);
                } else {
                    limpiar();
                    actualizarListado();
                    JOptionPane.showMessageDialog(this, "El registro seleccionado ya no existe");
                }
            }

        } catch (Exception ex) {

            mostrarError(ex);
        }
    }

    // OBTENER UNA ADOPCIÓN EXISTENTE
    // Busca el ID introducido en la ventana y comprueba que pertenece a una adopción existente.
    private Adopcion obtenerAdopcion() {

        int id = Integer.parseInt(idField.getText().trim());

        Adopcion adopcion = adopcionDao.find(id);

        if (adopcion == null) {

            throw new IllegalArgumentException("La adopción no existe");
        }

        return adopcion;
    }

    // CONSULTAR EL ANIMAL Y ADOPTANTE ASOCIADOS
    // Usa el ID del animal y el DNI del adoptante guardados en la adopción para recuperar sus datos completos.
    private void consultarAsociados() {
        try {
            Adopcion adopcion = obtenerAdopcion();
            Animal animal = animalDao.find(adopcion.getIdAnimal());
            Adoptante adoptante = adoptanteDao.find(adopcion.getDniAdoptante());
            String texto = "ADOPCIÓN Nº " + adopcion.getId() + "\nEstado: " + adopcion.getEstado()
                    + "\nSolicitud: " + mostrarFecha(adopcion.getFechaSolicitud())
                    + "\nResolución: " + mostrarFecha(adopcion.getFechaResolucion())
                    + "\nObservaciones: " + mostrarTexto(adopcion.getObservaciones()) + "\n\nDATOS DEL ANIMAL\n";
            if (animal == null) {
                texto += "No se encuentra el animal ID " + adopcion.getIdAnimal() + "\n";
            } else {
                texto += "ID: " + animal.getId() + "\nNombre: " + animal.getNombre()
                        + "\nEspecie: " + animal.getEspecie() + "\nRaza: " + animal.getRaza()
                        + "\nEdad: " + animal.getEdad() + "\nSexo: " + animal.getSexo()
                        + "\nDescripción: " + mostrarTexto(animal.getDescripcion())
                        + "\nFecha de ingreso: " + mostrarFecha(animal.getFechaIngreso())
                        + "\nEstado: " + animal.getEstado() + "\nRegistros médicos: " + animal.getHistorialMedico().size() + "\n";
            }
            texto += "\nDATOS DEL ADOPTANTE\n";
            if (adoptante == null) {
                texto += "No se encuentra el adoptante " + adopcion.getDniAdoptante();
            } else {
                texto += "DNI: " + adoptante.getDni() + "\nNombre: " + adoptante.getNombre()
                        + "\nApellidos: " + adoptante.getApellidos() + "\nTeléfono: " + adoptante.getTelefono()
                        + "\nDirección: " + adoptante.getDireccion() + "\nEmail: " + adoptante.getEmail()
                        + "\nFecha de registro: " + mostrarFecha(adoptante.getFechaRegistro())
                        + "\nPreferencias: " + adoptante.getPreferencias();
            }
            mostrarInformacion("Datos asociados", texto);
        } catch (Exception e) {
            mostrarError(e);
        }
    }

    // AÑADIR UN REGISTRO DE SEGUIMIENTO
    // Pide la descripción al usuario, crea un documento con la fecha actual y lo envía al DAO.
    private void anadirSeguimiento() {

        try {

            Adopcion adopcion = obtenerAdopcion();

            if (!adopcion.getEstado().equals("aprobada")) {

                throw new IllegalArgumentException("La adopción debe estar aprobada");
            }

            String descripcion = JOptionPane.showInputDialog(this, "Introduce el seguimiento");

            // Si el usuario cancela el cuadro de diálogo, devuelve null y se interrumpe esta operación.
            if (descripcion == null) {

                return;
            }

            if (descripcion.trim().isEmpty()) {

                throw new IllegalArgumentException("Introduce una descripción");
            }

            // Documento embebido en el array seguimiento.
            Document registro = new Document("fecha", new Date()).append("descripcion", descripcion.trim());

            adopcionDao.anadirSeguimiento(adopcion.getId(), registro);

            JOptionPane.showMessageDialog(this, "Seguimiento añadido correctamente");

        } catch (Exception e) {

            mostrarError(e);
        }
    }

    // CONSULTAR EL SEGUIMIENTO
    // Recupera la adopción y muestra los documentos de seguimiento como texto legible.
    private void verSeguimiento() {
        try {
            Adopcion adopcion = obtenerAdopcion();
            List<Document> seguimiento = adopcion.getSeguimiento();
            // StringBuilder permite ir añadiendo texto con append() sin crear un String nuevo en cada vuelta.
            StringBuilder texto = new StringBuilder("Adopción nº " + adopcion.getId() + "\nEstado: " + adopcion.getEstado()
                    + "\nAnimal: " + adopcion.getIdAnimal() + "\nAdoptante: " + adopcion.getDniAdoptante()
                    + "\nTotal de registros: " + seguimiento.size() + "\n\n");
            if (seguimiento.isEmpty()) {
                texto.append("No hay registros de seguimiento");
            }
            int numero = 1;
            for (Document registro : seguimiento) {
                texto.append("Seguimiento ").append(numero++).append("\n");
                if (registro != null) {
                    Object fecha = registro.get("fecha");
                    if (fecha instanceof Date) {
                        texto.append("Fecha: ").append(formato.format((Date) fecha)).append("\n");
                    } else {
                        texto.append("Fecha: Sin fecha válida\n");
                    }
                    for (String campo : registro.keySet()) {
                        if (!campo.equals("fecha")) {
                            texto.append(campo.equals("descripcion") ? "Descripción" : campo);
                            texto.append(": ").append(registro.get(campo)).append("\n");
                        }
                    }
                } else {
                    texto.append("Registro sin información\n");
                }
                texto.append("--------------------\n");
            }
            mostrarInformacion("Seguimiento de la adopción", texto.toString());
        } catch (Exception e) {
            mostrarError(e);
        }
    }

    // LIMPIAR LOS CAMPOS
    // Vacía los campos de edición, desbloquea el identificador y reinicia las selecciones del formulario cuando corresponde.
    private void limpiar() {

        lista.select(0, 0);

        idField.setEditable(true);

        idField.setText("");
        idAnimalField.setText("");
        dniAdoptanteField.setText("");
        fechaSolicitudField.setText("");
        fechaResolucionField.setText("");
        observacionesField.setText("");

        estadoComboBox.setSelectedIndex(0);
    }

    // Formatea una fecha; si es null devuelve un texto en vez de provocar un error.
    private String mostrarFecha(Date fecha) {
        if (fecha == null) {
            return "Sin fecha";
        }
        return formato.format(fecha);
    }

    // Sustituye los textos vacíos o nulos por Sin información.
    private String mostrarTexto(String texto) {
        if (texto == null || texto.isBlank()) {
            return "Sin información";
        }
        return texto;
    }

    // Abre un JOptionPane con un JTextArea de solo lectura y barras de desplazamiento.
    private void mostrarInformacion(String titulo, String texto) {
        // Crea el cuadro de texto del popup; el JScrollPane permite desplazarse cuando el texto es largo.
        JTextArea area = new JTextArea(texto, 20, 55);
        // El usuario puede consultar el texto, pero no editarlo.
        area.setEditable(false);
        // Ajusta las líneas largas al ancho del cuadro de texto.
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        // Sitúa el cursor al principio para que el popup comience mostrando las primeras líneas.
        area.setCaretPosition(0);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), titulo, JOptionPane.INFORMATION_MESSAGE);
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
        panelPrincipal.setLayout(new com.intellij.uiDesigner.core.GridLayoutManager(17, 4, new Insets(12, 12, 12, 12), -1, -1));
        final JLabel label1 = new JLabel();
        label1.setText("GESTIÓN DE ADOPCIONES");
        panelPrincipal.add(label1, new com.intellij.uiDesigner.core.GridConstraints(0, 0, 1, 4, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label2 = new JLabel();
        label2.setText("ID adopción");
        panelPrincipal.add(label2, new com.intellij.uiDesigner.core.GridConstraints(1, 0, 1, 2, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label3 = new JLabel();
        label3.setText("ID animal");
        panelPrincipal.add(label3, new com.intellij.uiDesigner.core.GridConstraints(1, 2, 1, 2, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        idField = new JTextField();
        panelPrincipal.add(idField, new com.intellij.uiDesigner.core.GridConstraints(2, 0, 1, 2, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        idAnimalField = new JTextField();
        panelPrincipal.add(idAnimalField, new com.intellij.uiDesigner.core.GridConstraints(2, 2, 1, 2, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label4 = new JLabel();
        label4.setText("DNI adoptante");
        panelPrincipal.add(label4, new com.intellij.uiDesigner.core.GridConstraints(3, 0, 1, 2, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label5 = new JLabel();
        label5.setText("Estado");
        panelPrincipal.add(label5, new com.intellij.uiDesigner.core.GridConstraints(3, 2, 1, 2, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        dniAdoptanteField = new JTextField();
        panelPrincipal.add(dniAdoptanteField, new com.intellij.uiDesigner.core.GridConstraints(4, 0, 1, 2, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        estadoComboBox = new JComboBox();
        panelPrincipal.add(estadoComboBox, new com.intellij.uiDesigner.core.GridConstraints(4, 2, 1, 2, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label6 = new JLabel();
        label6.setText("Fecha solicitud (dd/MM/yyyy)");
        panelPrincipal.add(label6, new com.intellij.uiDesigner.core.GridConstraints(5, 0, 1, 2, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label7 = new JLabel();
        label7.setText("Fecha resolución (dd/MM/yyyy)");
        panelPrincipal.add(label7, new com.intellij.uiDesigner.core.GridConstraints(5, 2, 1, 2, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        fechaSolicitudField = new JTextField();
        panelPrincipal.add(fechaSolicitudField, new com.intellij.uiDesigner.core.GridConstraints(6, 0, 1, 2, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        fechaResolucionField = new JTextField();
        panelPrincipal.add(fechaResolucionField, new com.intellij.uiDesigner.core.GridConstraints(6, 2, 1, 2, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label8 = new JLabel();
        label8.setText("Observaciones");
        panelPrincipal.add(label8, new com.intellij.uiDesigner.core.GridConstraints(7, 0, 1, 4, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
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
        label9.setText("Buscar (fecha inicial si buscas por fecha)");
        panelPrincipal.add(label9, new com.intellij.uiDesigner.core.GridConstraints(10, 0, 1, 4, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        criterioComboBox = new JComboBox();
        panelPrincipal.add(criterioComboBox, new com.intellij.uiDesigner.core.GridConstraints(11, 0, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        buscarField = new JTextField();
        panelPrincipal.add(buscarField, new com.intellij.uiDesigner.core.GridConstraints(11, 1, 1, 2, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        buscarButton = new JButton();
        buscarButton.setText("Buscar");
        panelPrincipal.add(buscarButton, new com.intellij.uiDesigner.core.GridConstraints(11, 3, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label10 = new JLabel();
        label10.setText("Fecha hasta (dd/MM/yyyy)");
        panelPrincipal.add(label10, new com.intellij.uiDesigner.core.GridConstraints(12, 0, 1, 2, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        hastaField = new JTextField();
        panelPrincipal.add(hastaField, new com.intellij.uiDesigner.core.GridConstraints(12, 2, 1, 2, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        asociadosButton = new JButton();
        asociadosButton.setText("Ver animal y adoptante");
        panelPrincipal.add(asociadosButton, new com.intellij.uiDesigner.core.GridConstraints(13, 0, 1, 2, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        seguimientoButton = new JButton();
        seguimientoButton.setText("Ver seguimiento");
        panelPrincipal.add(seguimientoButton, new com.intellij.uiDesigner.core.GridConstraints(13, 2, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        registroButton = new JButton();
        registroButton.setText("Añadir seguimiento");
        panelPrincipal.add(registroButton, new com.intellij.uiDesigner.core.GridConstraints(13, 3, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label11 = new JLabel();
        label11.setText("Listado de adopciones (pulsa una línea para seleccionar)");
        panelPrincipal.add(label11, new com.intellij.uiDesigner.core.GridConstraints(14, 0, 1, 4, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JScrollPane scrollPane1 = new JScrollPane();
        panelPrincipal.add(scrollPane1, new com.intellij.uiDesigner.core.GridConstraints(15, 0, 1, 4, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_CENTER, com.intellij.uiDesigner.core.GridConstraints.FILL_BOTH, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, null, null, null, 0, false));
        lista = new JTextArea();
        scrollPane1.setViewportView(lista);
        listarButton = new JButton();
        listarButton.setText("Mostrar todos");
        panelPrincipal.add(listarButton, new com.intellij.uiDesigner.core.GridConstraints(16, 0, 1, 2, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        cerrarButton = new JButton();
        cerrarButton.setText("Cerrar");
        panelPrincipal.add(cerrarButton, new com.intellij.uiDesigner.core.GridConstraints(16, 2, 1, 2, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JScrollPane scrollPane2 = new JScrollPane();
        panelPrincipal.add(scrollPane2, new com.intellij.uiDesigner.core.GridConstraints(8, 0, 1, 4, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_CENTER, com.intellij.uiDesigner.core.GridConstraints.FILL_BOTH, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, null, null, null, 0, false));
        observacionesField = new JTextArea();
        observacionesField.setText("");
        scrollPane2.setViewportView(observacionesField);
    }

    /**
     * @noinspection ALL
     */
    public JComponent $$$getRootComponent$$$() {
        return panelPrincipal;
    }
}