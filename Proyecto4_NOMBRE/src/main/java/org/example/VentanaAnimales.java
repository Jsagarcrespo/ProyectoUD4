package org.example;

import com.mongodb.client.MongoDatabase;
import com.mongodb.MongoException;
import org.bson.Document;
import org.example.dao.AnimalDao;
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
import java.util.Date;
import java.util.List;

// Interfaz gráfica para gestionar animales, buscar registros y consultar o ampliar su historial médico.
public class VentanaAnimales extends JFrame {

    private JPanel panelPrincipal;
    private JTextField idField;
    private JTextField nombreField;
    private JTextField especieField;
    private JTextField razaField;
    private JTextField edadField;
    private JComboBox<String> sexoComboBox;
    private JTextArea descripcionField;
    private JTextField fechaIngresoField;
    private JComboBox<String> estadoComboBox;

    private JButton anadirButton;
    private JButton modificarButton;
    private JButton eliminarButton;
    private JButton limpiarButton;
    private JButton buscarButton;
    private JButton listarButton;
    private JButton historialButton;
    private JButton registroButton;
    private JButton cerrarButton;

    private JComboBox<String> criterioComboBox;
    private JTextField buscarField;
    private JTextArea lista;

    private AnimalDao animalDao;
    // Guarda los registros en el mismo orden que el listado.
    private List<Animal> registrosMostrados = new ArrayList<>();
    private String criterioActivo;
    private String valorActivo;
    private boolean primeraActivacion = true;
    private boolean actualizando = false;

    private SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy");

    // CONSTRUCTOR
    // Constructor: prepara la ventana, configura los campos y conecta cada botón con su método.
    public VentanaAnimales(MongoDatabase db) {

        animalDao = new AnimalDao(db);

        setTitle("Gestión de animales");
        setContentPane(panelPrincipal);
        setSize(850, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // Desactiva las fechas flexibles: por ejemplo, 31/02 no se convierte en una fecha de marzo.
        formato.setLenient(false);

        // Sexo del animal.
        sexoComboBox.addItem("Macho");
        sexoComboBox.addItem("Hembra");

        // Posibles estados de los animales.
        estadoComboBox.addItem("disponible");
        estadoComboBox.addItem("reservado");
        estadoComboBox.addItem("adoptado");
        estadoComboBox.addItem("en tratamiento");

        // Criterios de búsqueda.
        criterioComboBox.addItem("ID");
        criterioComboBox.addItem("Nombre");
        criterioComboBox.addItem("Especie");
        criterioComboBox.addItem("Raza");
        criterioComboBox.addItem("Edad");
        criterioComboBox.addItem("Estado");

        lista.setEditable(false);
        lista.setLineWrap(false);

        listar();

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowActivated(WindowEvent e) {
                if (primeraActivacion) {
                    primeraActivacion = false;
                } else if (e.getOppositeWindow() == null || e.getOppositeWindow().getOwner() != VentanaAnimales.this) {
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

        buscarButton.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {

                buscar();
            }
        });

        listarButton.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {

                listar();
            }
        });

        historialButton.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {

                verHistorial();
            }
        });

        registroButton.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {

                anadirRegistroMedico();
            }
        });

        cerrarButton.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {

                dispose();
            }
        });

        // Al seleccionar una línea cargamos los datos del animal.
        // Al pulsar una línea del listado, cargamos el registro.
        lista.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                seleccionarAnimal(e);
            }
        });
    }

    // MOSTRAR LOS ANIMALES EN EL LISTADO
    // Guarda los objetos en el mismo orden del listado y escribe una línea de texto por animal.
    private void mostrarAnimales(List<Animal> animales) {

        // Eliminamos los resultados anteriores.
        // La posición de cada objeto en esta lista coincide con la línea que ve el usuario.
        registrosMostrados = new ArrayList<>(animales);
        // Borra los resultados anteriores antes de escribir los nuevos.
        lista.setText("");

        for (Animal animal : animales) {

            String fecha = "";

            if (animal.getFechaIngreso() != null) {

                fecha = formato.format(animal.getFechaIngreso());
            }

            String texto = "ID: " + animal.getId() + " | Nombre: " + animal.getNombre() + " | Especie: " + animal.getEspecie() + " | Raza: " + animal.getRaza() + " | Edad: " + animal.getEdad() + " | Sexo: " + animal.getSexo() + " | Descripción: " + animal.getDescripcion() + " | Ingreso: " + fecha + " | Estado: " + animal.getEstado();

            // Un registro ocupa una sola línea, aunque tenga saltos de línea.
            lista.append(texto.replace('\r', ' ').replace('\n', ' ') + "\n");
        }
        lista.setCaretPosition(0);
    }

    // LISTAR TODOS LOS ANIMALES
    // Quita el filtro activo, limpia la edición y vuelve a mostrar todos los registros.
    private void listar() {
        criterioActivo = null;
        limpiar();
        try {
            mostrarAnimales(animalDao.listar());
            setTitle("Gestión de animales");
        } catch (Exception e) {
            mostrarAnimales(new ArrayList<>());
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
                mostrarAnimales(animalDao.listar());
            } else {
                mostrarAnimales(consultar(criterioActivo, valorActivo));
            }
            setTitle("Gestión de animales");
            // Si el registro seleccionado ha sido eliminado, no conservar su ID.
            if (!idField.isEditable() && animalDao.find(Integer.parseInt(idField.getText().trim())) == null) {
                limpiar();
                setTitle("Gestión de animales - El registro seleccionado ya no existe");
            }
        } catch (Exception e) {
            mostrarAnimales(new ArrayList<>());
            // Sin popup automático: evita un bucle de ventanas al recuperar el foco.
            setTitle("Gestión de animales - Error al actualizar el listado");
        } finally {
            // Libera la marca incluso cuando ha ocurrido un error, gracias a finally.
            actualizando = false;
        }
    }

    // RECOGER LOS DATOS INTRODUCIDOS
    // Lee los campos de la ventana, convierte los números y las fechas, y construye un objeto. El DAO llama después a validar().
    private Animal recogerDatos() throws ParseException {
        int id = Integer.parseInt(idField.getText().trim());
        int edad = Integer.parseInt(edadField.getText().trim());
        String fechaTexto = fechaIngresoField.getText().trim();
        if (!fechaTexto.matches("\\d{2}/\\d{2}/\\d{4}")) {
            throw new IllegalArgumentException("Introduce la fecha de ingreso en formato dd/MM/yyyy");
        }
        Date fechaIngreso = formato.parse(fechaTexto);
        // getSelectedItem devuelve la opción elegida del JComboBox. Se convierte a String y se comprueba que no sea null.
        String sexo = (String) sexoComboBox.getSelectedItem();
        if (sexo == null) {
            throw new IllegalArgumentException("Selecciona el sexo del animal");
        }
        return new Animal(id, nombreField.getText().trim(), especieField.getText().trim(), razaField.getText().trim(), edad, sexo, descripcionField.getText().trim(), fechaIngreso, (String) estadoComboBox.getSelectedItem());
    }

    // AÑADIR ANIMAL
    // Recoge los campos, llama a create() y actualiza el listado si se ha guardado correctamente.
    private void anadir() {

        try {

            Animal animal = recogerDatos();

            animalDao.create(animal);

            JOptionPane.showMessageDialog(this, "Animal añadido correctamente");

            listar();

        } catch (Exception e) {

            mostrarError(e);
        }
    }

    // MODIFICAR ANIMAL
    // Recoge los campos y llama a update(). Si tiene éxito vuelve a cargar el listado.
    private void modificar() {

        try {

            Animal animal = recogerDatos();

            animalDao.update(animal);

            JOptionPane.showMessageDialog(this, "Animal modificado correctamente");

            listar();

        } catch (Exception e) {

            mostrarError(e);
        }
    }

    // ELIMINAR ANIMAL
    // Identifica el registro, pide confirmación y llama al DAO para eliminarlo.
    private void eliminar() {

        try {

            int id = Integer.parseInt(idField.getText().trim());

            Animal animal = animalDao.find(id);
            if (animal == null) {
                throw new IllegalArgumentException("El animal no existe");
            }

            int respuesta = JOptionPane.showConfirmDialog(this, "¿Quieres eliminar el animal " + animal.getNombre() + " (ID " + id + ")?\nSe eliminará también su historial médico.", "Confirmar eliminación", JOptionPane.YES_NO_OPTION);

            // Solo realiza el borrado si el usuario ha confirmado la pregunta.
            if (respuesta == JOptionPane.YES_OPTION) {

                animalDao.delete(id);

                JOptionPane.showMessageDialog(this, "Animal eliminado correctamente");

                listar();
            }

        } catch (Exception e) {

            mostrarError(e);
        }
    }

    // BUSCAR ANIMALES
    // Lee el criterio y el texto, ejecuta la consulta y muestra el resultado en el listado.
    private void buscar() {
        limpiar();
        try {
            String criterio = (String) criterioComboBox.getSelectedItem();
            String valor = buscarField.getText().trim();
            if (valor.isEmpty()) {
                throw new IllegalArgumentException("Introduce un valor para buscar");
            }
            List<Animal> resultado = consultar(criterio, valor);
            criterioActivo = criterio;
            valorActivo = valor;
            mostrarAnimales(resultado);
            setTitle("Gestión de animales");
            if (resultado.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No se han encontrado animales");
            }
        } catch (Exception e) {
            criterioActivo = null;
            mostrarAnimales(new ArrayList<>());
            mostrarError(e);
        }
    }

    // El switch elige el método del DAO según el criterio seleccionado y devuelve sus resultados.
    private List<Animal> consultar(String criterio, String valor) {
        List<Animal> animales = new ArrayList<>();

        // Ejecuta solo el caso que corresponde al criterio elegido en el desplegable.
        switch (criterio) {

            case "ID":

                Animal animal = animalDao.find(leerId(valor));

                if (animal != null) {

                    animales.add(animal);
                }

                break;

            case "Nombre":

                animales = animalDao.buscarPorNombre(valor);
                break;

            case "Especie":

                animales = animalDao.buscarPorEspecie(valor);
                break;

            case "Raza":

                animales = animalDao.buscarPorRaza(valor);
                break;

            case "Edad":

                animales = animalDao.buscarPorEdad(leerEdad(valor));
                break;

            case "Estado":

                animales = animalDao.buscarPorEstado(valor.toLowerCase());
                break;
        }
        return animales;
    }

    // Convierte el texto a entero y comprueba que es positivo.
    private int leerId(String valor) {
        int id = Integer.parseInt(valor);
        if (id <= 0) {
            throw new IllegalArgumentException("El identificador debe ser positivo");
        }
        return id;
    }

    // Convierte el texto a entero y no permite edades negativas.
    private int leerEdad(String valor) {
        int edad = Integer.parseInt(valor);
        if (edad < 0) {
            throw new IllegalArgumentException("La edad no puede ser negativa");
        }
        return edad;
    }

    // SELECCIONAR ANIMAL DEL LISTADO
    // Calcula la línea pulsada, obtiene su ID y recupera el animal actualizado para rellenar los campos.
    private void seleccionarAnimal(MouseEvent e) {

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

            int id = registrosMostrados.get(fila).getId();

            Animal animal = animalDao.find(id);

            // Si el registro fue eliminado desde otra ventana, no rellenamos sus campos.
            if (animal == null) {
                limpiar();
                actualizarListado();
                JOptionPane.showMessageDialog(this, "El registro seleccionado ya no existe");
                return;
            }

            // Resalta la línea seleccionada para que el usuario vea qué registro está editando.
            lista.select(lista.getLineStartOffset(fila), lista.getLineEndOffset(fila));

            idField.setText(String.valueOf(animal.getId()));
            nombreField.setText(animal.getNombre());
            especieField.setText(animal.getEspecie());
            razaField.setText(animal.getRaza());
            edadField.setText(String.valueOf(animal.getEdad()));
            // Compatibilidad con los valores anteriores de MongoDB.
            String sexo = animal.getSexo();
            if ("Masculino".equalsIgnoreCase(sexo) || "Macho".equalsIgnoreCase(sexo)) {
                sexoComboBox.setSelectedItem("Masculino");
            } else if ("Femenino".equalsIgnoreCase(sexo) || "Hembra".equalsIgnoreCase(sexo)) {
                sexoComboBox.setSelectedItem("Femenino");
            } else {
                // El índice -1 significa que el desplegable no tiene ninguna opción seleccionada.
                sexoComboBox.setSelectedIndex(-1);
            }
            descripcionField.setText(animal.getDescripcion());

            if (animal.getFechaIngreso() != null) {

                fechaIngresoField.setText(formato.format(animal.getFechaIngreso()));

            } else {

                fechaIngresoField.setText("");
            }

            estadoComboBox.setSelectedItem(animal.getEstado());

            // El identificador no se puede modificar.
            idField.setEditable(false);

        } catch (Exception ex) {

            mostrarError(ex);
        }
    }

    // CONSULTAR HISTORIAL MÉDICO
    // Recupera el animal y recorre su historial médico para mostrar cada fecha y descripción de forma legible.
    private void verHistorial() {
        try {
            //Cuando seleccionas un animal y pulsas Ver historial, el programa recupera el animal de MongoDB y obtiene su lista de registros:
            int id = leerId(idField.getText().trim());
            Animal animal = animalDao.find(id);
            if (animal == null) {
                throw new IllegalArgumentException("El animal no existe");
            }
            List<Document> historial = animal.getHistorialMedico();
            // StringBuilder permite ir añadiendo texto con append() sin crear un String nuevo en cada vuelta.
            StringBuilder texto = new StringBuilder("Animal: " + animal.getNombre() + " (ID " + id + ")\n");
            texto.append("Total de registros: ").append(historial.size()).append("\n\n");
            if (historial.isEmpty()) {
                texto.append("No hay registros médicos");
            }
            int numero = 1;
            //Después recorre los registros con un bucle for, prepara el texto y lo muestra mediante un JTextArea dentro de un JOptionPane.
            for (Document registro : historial) {
                texto.append("Registro médico ").append(numero++).append("\n");
                if (registro != null) {
                    Object fecha = registro.get("fecha");
                    if (fecha instanceof Date) {
                        texto.append("Fecha: ").append(formato.format((Date) fecha)).append("\n");
                    } else {
                        texto.append("Fecha: Sin fecha válida\n");
                    }
                    for (String campo : registro.keySet()) {
                        if (!campo.equals("fecha")) {
                            // Mostramos también otros campos que pueda tener el documento.
                            String nombreCampo = campo;
                            if (campo.equals("descripcion")) {
                                nombreCampo = "Descripción";
                            }
                            texto.append(nombreCampo + ": " + registro.get(campo) + "\n");
                        }
                    }
                } else {
                    texto.append("Registro sin información\n");
                }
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
            JOptionPane.showMessageDialog(this, new JScrollPane(area), "Historial médico", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            mostrarError(e);
        }
    }

    // AÑADIR REGISTRO MÉDICO
    // Pide la descripción al usuario, crea un documento con la fecha actual y lo añade al historial mediante el DAO.
    private void anadirRegistroMedico() {

        try {

            int id = Integer.parseInt(idField.getText().trim());

            String descripcion = JOptionPane.showInputDialog(this, "Introduce el registro médico");

            // Si el usuario cancela el cuadro de diálogo, devuelve null y se interrumpe esta operación.
            if (descripcion == null) {

                return;
            }

            if (descripcion.trim().isEmpty()) {

                throw new IllegalArgumentException("El registro médico está vacío");
            }

            // Creamos un documento que se guardará
            // dentro del array historialMedico.
            //Luego en animalDAO se usa $push y se añade un nuevo elemento al array sin eliminar los registros anteriores
            Document registro = new Document("fecha", new Date()).append("descripcion", descripcion.trim());

            animalDao.anadirRegistroMedico(id, registro);

            JOptionPane.showMessageDialog(this, "Registro médico añadido correctamente");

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
        nombreField.setText("");
        especieField.setText("");
        razaField.setText("");
        edadField.setText("");
        // El índice -1 significa que el desplegable no tiene ninguna opción seleccionada.
        sexoComboBox.setSelectedIndex(-1);
        descripcionField.setText("");
        fechaIngresoField.setText("");
        estadoComboBox.setSelectedIndex(0);
    }

    // MOSTRAR LOS ERRORES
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
        panelPrincipal.setLayout(new com.intellij.uiDesigner.core.GridLayoutManager(18, 4, new Insets(12, 12, 12, 12), -1, -1));
        final JLabel label1 = new JLabel();
        label1.setText("GESTIÓN DE ANIMALES");
        panelPrincipal.add(label1, new com.intellij.uiDesigner.core.GridConstraints(0, 0, 1, 4, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label2 = new JLabel();
        label2.setText("ID");
        panelPrincipal.add(label2, new com.intellij.uiDesigner.core.GridConstraints(1, 0, 1, 2, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label3 = new JLabel();
        label3.setText("Nombre");
        panelPrincipal.add(label3, new com.intellij.uiDesigner.core.GridConstraints(1, 2, 1, 2, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        idField = new JTextField();
        panelPrincipal.add(idField, new com.intellij.uiDesigner.core.GridConstraints(2, 0, 1, 2, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        nombreField = new JTextField();
        panelPrincipal.add(nombreField, new com.intellij.uiDesigner.core.GridConstraints(2, 2, 1, 2, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label4 = new JLabel();
        label4.setText("Especie");
        panelPrincipal.add(label4, new com.intellij.uiDesigner.core.GridConstraints(3, 0, 1, 2, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label5 = new JLabel();
        label5.setText("Raza");
        panelPrincipal.add(label5, new com.intellij.uiDesigner.core.GridConstraints(3, 2, 1, 2, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        especieField = new JTextField();
        panelPrincipal.add(especieField, new com.intellij.uiDesigner.core.GridConstraints(4, 0, 1, 2, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        razaField = new JTextField();
        panelPrincipal.add(razaField, new com.intellij.uiDesigner.core.GridConstraints(4, 2, 1, 2, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label6 = new JLabel();
        label6.setText("Edad");
        panelPrincipal.add(label6, new com.intellij.uiDesigner.core.GridConstraints(5, 0, 1, 2, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label7 = new JLabel();
        label7.setText("Sexo");
        panelPrincipal.add(label7, new com.intellij.uiDesigner.core.GridConstraints(5, 2, 1, 2, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        edadField = new JTextField();
        panelPrincipal.add(edadField, new com.intellij.uiDesigner.core.GridConstraints(6, 0, 1, 2, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        sexoComboBox = new JComboBox();
        panelPrincipal.add(sexoComboBox, new com.intellij.uiDesigner.core.GridConstraints(6, 2, 1, 2, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label8 = new JLabel();
        label8.setText("Fecha ingreso (dd/MM/yyyy)");
        panelPrincipal.add(label8, new com.intellij.uiDesigner.core.GridConstraints(7, 0, 1, 2, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label9 = new JLabel();
        label9.setText("Estado");
        panelPrincipal.add(label9, new com.intellij.uiDesigner.core.GridConstraints(7, 2, 1, 2, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        fechaIngresoField = new JTextField();
        panelPrincipal.add(fechaIngresoField, new com.intellij.uiDesigner.core.GridConstraints(8, 0, 1, 2, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        estadoComboBox = new JComboBox();
        panelPrincipal.add(estadoComboBox, new com.intellij.uiDesigner.core.GridConstraints(8, 2, 1, 2, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label10 = new JLabel();
        label10.setText("Descripción");
        panelPrincipal.add(label10, new com.intellij.uiDesigner.core.GridConstraints(9, 0, 1, 4, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        anadirButton = new JButton();
        anadirButton.setText("Añadir");
        panelPrincipal.add(anadirButton, new com.intellij.uiDesigner.core.GridConstraints(11, 0, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        modificarButton = new JButton();
        modificarButton.setText("Modificar");
        panelPrincipal.add(modificarButton, new com.intellij.uiDesigner.core.GridConstraints(11, 1, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        eliminarButton = new JButton();
        eliminarButton.setText("Eliminar");
        panelPrincipal.add(eliminarButton, new com.intellij.uiDesigner.core.GridConstraints(11, 2, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        limpiarButton = new JButton();
        limpiarButton.setText("Limpiar");
        panelPrincipal.add(limpiarButton, new com.intellij.uiDesigner.core.GridConstraints(11, 3, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label11 = new JLabel();
        label11.setText("Buscar");
        panelPrincipal.add(label11, new com.intellij.uiDesigner.core.GridConstraints(12, 0, 1, 4, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        criterioComboBox = new JComboBox();
        panelPrincipal.add(criterioComboBox, new com.intellij.uiDesigner.core.GridConstraints(13, 0, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        buscarField = new JTextField();
        panelPrincipal.add(buscarField, new com.intellij.uiDesigner.core.GridConstraints(13, 1, 1, 2, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        buscarButton = new JButton();
        buscarButton.setText("Buscar");
        panelPrincipal.add(buscarButton, new com.intellij.uiDesigner.core.GridConstraints(13, 3, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        historialButton = new JButton();
        historialButton.setText("Ver historial");
        panelPrincipal.add(historialButton, new com.intellij.uiDesigner.core.GridConstraints(14, 0, 1, 2, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        registroButton = new JButton();
        registroButton.setText("Añadir registro médico");
        panelPrincipal.add(registroButton, new com.intellij.uiDesigner.core.GridConstraints(14, 2, 1, 2, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label12 = new JLabel();
        label12.setText("Listado de animales (pulsa una línea para seleccionar)");
        panelPrincipal.add(label12, new com.intellij.uiDesigner.core.GridConstraints(15, 0, 1, 4, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JScrollPane scrollPane1 = new JScrollPane();
        panelPrincipal.add(scrollPane1, new com.intellij.uiDesigner.core.GridConstraints(16, 0, 1, 4, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_CENTER, com.intellij.uiDesigner.core.GridConstraints.FILL_BOTH, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, null, null, null, 0, false));
        lista = new JTextArea();
        scrollPane1.setViewportView(lista);
        listarButton = new JButton();
        listarButton.setText("Mostrar todos");
        panelPrincipal.add(listarButton, new com.intellij.uiDesigner.core.GridConstraints(17, 0, 1, 2, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        cerrarButton = new JButton();
        cerrarButton.setText("Cerrar");
        panelPrincipal.add(cerrarButton, new com.intellij.uiDesigner.core.GridConstraints(17, 2, 1, 2, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JScrollPane scrollPane2 = new JScrollPane();
        panelPrincipal.add(scrollPane2, new com.intellij.uiDesigner.core.GridConstraints(10, 0, 1, 4, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_CENTER, com.intellij.uiDesigner.core.GridConstraints.FILL_BOTH, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, null, null, null, 0, false));
        descripcionField = new JTextArea();
        scrollPane2.setViewportView(descripcionField);
    }

    /**
     * @noinspection ALL
     */
    public JComponent $$$getRootComponent$$$() {
        return panelPrincipal;
    }
}