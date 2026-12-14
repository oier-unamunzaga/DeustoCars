package gui;

import db.GestorDB;
import domain.Solicitud;
import domain.Solicitud.EstadoSolicitud;
import domain.Usuario;
import domain.Vehiculo;
import domain.Vehiculo.Estado;
import domain.Vehiculo.Marca;
import domain.Vehiculo.Tipo;
import gui.tablas.RendererMarca;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class VentanaCaracteristicas extends JDialog {

	private static final long serialVersionUID = 1L;
	protected final Vehiculo vehiculo;
    protected final Map<String, Object> detallesExtra;
    protected final Usuario usuarioSesion;
    protected final JFrame ventanaCatalogo;
    private final GestorDB gestorDB = new GestorDB();
    private boolean esFavorito = false;

    protected JPanel panelCentral;
    private JLabel lblImagenPrincipal;
    private JLabel[] lblMiniaturas;
    private JButton btnFavoritos;
    private JButton btnSolicitarCompra;
    private JPanel panelListaSimilares;

    public VentanaCaracteristicas(Vehiculo vehiculo, Map<String, Object> detallesExtra,
                                  Usuario usuarioSesion, JFrame ventanaCatalogo) {
        super(ventanaCatalogo, "Detalles del vehículo", true);
        this.vehiculo = vehiculo;
        this.detallesExtra = (detallesExtra != null) ? detallesExtra : new HashMap<>();
        this.usuarioSesion = usuarioSesion;
        this.ventanaCatalogo = ventanaCatalogo;

        setSize(1060, 730);
        setMinimumSize(new Dimension(920, 640));
        setLocationRelativeTo(ventanaCatalogo);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        ((JPanel) getContentPane()).setBorder(new EmptyBorder(10, 15, 15, 15));

        JPanel panelNavegacion = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnVolver = new JButton("← Volver al catálogo");
        btnVolver.addActionListener(e -> dispose());
        panelNavegacion.add(btnVolver);
        add(panelNavegacion, BorderLayout.NORTH);

        panelCentral = new JPanel(new GridLayout(1, 2, 20, 0));
        add(panelCentral, BorderLayout.CENTER);

        panelCentral.add(crearPanelIzquierdo());

        panelCentral.add(crearPanelInformacion());

        add(crearPanelSimilares(), BorderLayout.SOUTH);
    }

    private JPanel crearPanelIzquierdo() {
        JPanel panelIzquierdo = new JPanel();
        panelIzquierdo.setLayout(new BoxLayout(panelIzquierdo, BoxLayout.Y_AXIS));

        JPanel panelGaleria = new JPanel(new BorderLayout(5, 5));
        panelGaleria.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        lblImagenPrincipal = new JLabel("Cargando imagen...", SwingConstants.CENTER);
        lblImagenPrincipal.setPreferredSize(new Dimension(450, 260));
        panelGaleria.add(lblImagenPrincipal, BorderLayout.CENTER);

        JPanel panelMiniaturas = new JPanel(new GridLayout(1, 5, 5, 5));
        lblMiniaturas = new JLabel[5];
        for (int i = 0; i < 5; i++) {
            final int idx = i;
            lblMiniaturas[i] = new JLabel("Foto " + (i + 1), SwingConstants.CENTER);
            lblMiniaturas[i].setPreferredSize(new Dimension(80, 55));
            lblMiniaturas[i].setBorder(BorderFactory.createLineBorder(Color.GRAY));
            lblMiniaturas[i].setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            lblMiniaturas[i].addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    mostrarFotoGrande(idx);
                }
            });
            panelMiniaturas.add(lblMiniaturas[i]);
        }
        panelGaleria.add(panelMiniaturas, BorderLayout.SOUTH);
        panelIzquierdo.add(panelGaleria);
        panelIzquierdo.add(Box.createVerticalStrut(10));

        JPanel panelEstado = new JPanel(new FlowLayout(FlowLayout.CENTER));
        Estado estadoActual = (vehiculo.getEstado() != null) ? vehiculo.getEstado() : Estado.EN_VENTA;
        boolean enVenta = (estadoActual == Estado.EN_VENTA);
        JLabel lblEstado = new JLabel("Estado del vehículo: " + (enVenta ? "En venta" : "Vendido"));
        lblEstado.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblEstado.setForeground(enVenta ? new Color(0, 128, 0) : Color.RED);
        panelEstado.add(lblEstado);
        panelIzquierdo.add(panelEstado);

        JPanel panelAcciones = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        btnFavoritos = new JButton("Añadir a favoritos");
        btnSolicitarCompra = new JButton("Solicitud de compra");
        btnSolicitarCompra.setEnabled(enVenta); 

        if (!enVenta) {
            btnSolicitarCompra.setToolTipText("Este vehículo ya figura como Vendido.");
        }

        if (usuarioSesion != null) {
            for (Vehiculo fav : gestorDB.obtenerFavoritos(usuarioSesion)) {
                if (fav.getId() == vehiculo.getId()) {
                    esFavorito = true;
                    btnFavoritos.setText("Quitar de favoritos");
                    break;
                }
            }
            actualizarEstadoBotonSolicitud();
        }

        btnFavoritos.addActionListener(e -> {
            if (usuarioSesion == null) {
                JOptionPane.showMessageDialog(this, "Debes iniciar sesión para añadir favoritos.", "Sesión requerida", JOptionPane.WARNING_MESSAGE);
                return;
            }
            JOptionPane.showMessageDialog(this, "Vehículo añadido a favoritos.", "Favoritos", JOptionPane.INFORMATION_MESSAGE);
            if (esFavorito) {
                if (gestorDB.quitarFavorito(usuarioSesion, vehiculo)) {
                    esFavorito = false;
                    btnFavoritos.setText("Añadir a favoritos");
                    JOptionPane.showMessageDialog(this, "Vehículo eliminado de favoritos.", "Favoritos", JOptionPane.INFORMATION_MESSAGE);
                }
            } else {
                if (gestorDB.anadirFavorito(usuarioSesion, vehiculo)) {
                    esFavorito = true;
                    btnFavoritos.setText("Quitar de favoritos");
                    JOptionPane.showMessageDialog(this, "Vehículo añadido a favoritos.", "Favoritos", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });

        btnSolicitarCompra.addActionListener(e -> {
            if (usuarioSesion == null) {
                JOptionPane.showMessageDialog(this, "Debes iniciar sesión para solicitar la compra.", "Sesión requerida", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (vehiculo.getEstado() == Vehiculo.Estado.VENDIDO) {
                JOptionPane.showMessageDialog(this, "Este vehículo ya está vendido y no admite solicitudes.", "No disponible", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (vehiculo.getUsuario() != null && vehiculo.getUsuario().getId() == usuarioSesion.getId()) {
                JOptionPane.showMessageDialog(this, "No puedes solicitar la compra de tu propio vehículo.", "Operación no permitida", JOptionPane.WARNING_MESSAGE);
                return;
            }
            new SolicitudCompra(this, vehiculo, usuarioSesion).setVisible(true);
            actualizarEstadoBotonSolicitud();
        });

        JButton btnFotos = new JButton("Cargar fotos");
        btnFotos.setToolTipText("Importar hasta cinco fotografías desde el ordenador al proyecto");
        btnFotos.addActionListener(e -> seleccionarFotografias());
        panelAcciones.add(btnFotos);
        panelAcciones.add(btnFavoritos);
        panelAcciones.add(btnSolicitarCompra);
        panelIzquierdo.add(panelAcciones);

        cargarMiniaturasAsync();
        return panelIzquierdo;
    }

    private void actualizarEstadoBotonSolicitud() {
        if (usuarioSesion == null || vehiculo.getEstado() == Estado.VENDIDO) {
            return;
        }
        if (vehiculo.getUsuario() != null && vehiculo.getUsuario().getId() == usuarioSesion.getId()) {
            btnSolicitarCompra.setEnabled(false);
            btnSolicitarCompra.setToolTipText("Este vehículo pertenece a tu cuenta.");
            return;
        }
        for (Solicitud s : gestorDB.obtenerSolicitudesRealizadas(usuarioSesion)) {
            if (s.getVehiculo() != null && s.getVehiculo().getId() == vehiculo.getId()
                    && s.getEstado() == EstadoSolicitud.PENDIENTE) {
                btnSolicitarCompra.setEnabled(false);
                btnSolicitarCompra.setText("Solicitud pendiente");
                btnSolicitarCompra.setToolTipText("Ya tienes una solicitud pendiente para este vehículo.");
                return;
            }
        }
    }

    private void seleccionarFotografias() {
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Selecciona hasta cinco fotografías del vehículo");
        selector.setMultiSelectionEnabled(true);
        selector.setFileFilter(new FileNameExtensionFilter("Imágenes (JPG, PNG, WEBP, GIF)",
                "jpg", "jpeg", "png", "webp", "gif"));
        if (selector.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File[] archivos = selector.getSelectedFiles();
        if (archivos.length == 0 || archivos.length > 5) {
            JOptionPane.showMessageDialog(this, "Selecciona entre una y cinco fotografías.",
                    "Número de fotos", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            vehiculo.importarImagenes(java.util.Arrays.asList(archivos));
            cargarMiniaturasAsync();
            pintarTarjetasSimilares(obtenerSimilaresDB());
            JOptionPane.showMessageDialog(this, "Fotografías guardadas en: "
                    + vehiculo.getCarpetaImagenes().getPath());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "No se pudieron guardar las fotos: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargarMiniaturasAsync() {
        final List<String> rutas = vehiculo.getImagenes();
        new SwingWorker<ImageIcon[], Void>() {
            @Override
            protected ImageIcon[] doInBackground() {
                ImageIcon[] iconos = new ImageIcon[5];
                for (int i = 0; i < 5 && i < rutas.size(); i++) {
                    iconos[i] = iconoEscalado(rutas.get(i), 110, 65);
                }
                return iconos;
            }

            @Override
            protected void done() {
                try {
                    ImageIcon[] iconos = get();
                    for (int i = 0; i < iconos.length; i++) {
                        lblMiniaturas[i].setIcon(iconos[i]);
                        lblMiniaturas[i].setText(iconos[i] == null ? "Foto " + (i + 1) : "");
                    }
                    mostrarFotoGrande(0);
                } catch (Exception ex) {
                    lblImagenPrincipal.setText("No se pudo cargar la imagen");
                }
            }
        }.execute();
    }

    private static ImageIcon iconoEscalado(String ruta, int ancho, int alto) {
        if (ruta == null || !new File(ruta).isFile()) return null;
        ImageIcon original = new ImageIcon(ruta);
        int w = original.getIconWidth(), h = original.getIconHeight();
        if (w <= 0 || h <= 0) return null;
        double escala = Math.min((double) ancho / w, (double) alto / h);
        int nuevoAncho = Math.max(1, (int) Math.round(w * escala));
        int nuevoAlto = Math.max(1, (int) Math.round(h * escala));
        return new ImageIcon(original.getImage().getScaledInstance(nuevoAncho, nuevoAlto, Image.SCALE_SMOOTH));
    }

    private void mostrarFotoGrande(int indice) {
        List<String> rutas = vehiculo.getImagenes();
        ImageIcon icono = indice >= 0 && indice < rutas.size()
                ? iconoEscalado(rutas.get(indice), 540, 330) : null;
        lblImagenPrincipal.setIcon(icono);
        lblImagenPrincipal.setText(icono != null ? "" : "Sin fotografía. Pulsa 'Cargar fotos'.");
    }

    private JPanel crearPanelInformacion() {
        JPanel panelInformacion = new JPanel(new GridLayout(5, 1, 5, 8));

        JPanel panelMarcaModelo = new JPanel(new GridLayout(1, 2, 10, 0));
        panelMarcaModelo.add(crearPanelMarca(vehiculo.getMarca()));
        panelMarcaModelo.add(crearCampoSoloLectura("Modelo", vehiculo.getModelo()));
        panelInformacion.add(panelMarcaModelo);

        JPanel panelPrecio = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelPrecio.setBorder(BorderFactory.createTitledBorder("Precio al contado / financiado"));
        JLabel lblPrecio = new JLabel(String.format("%,.2f €", vehiculo.getPrecio()));
        lblPrecio.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblPrecio.setForeground(new Color(0, 102, 51));
        panelPrecio.add(lblPrecio);
        panelInformacion.add(panelPrecio);

        JPanel panelDatosTecnicos = new JPanel(new GridLayout(2, 2, 8, 5));
        int km = vehiculo.getKm();
        if (km <= 0 && detallesExtra.get("kilometraje") instanceof Number) {
            km = ((Number) detallesExtra.get("kilometraje")).intValue();
        }
        String combustible = textoTipo(vehiculo.getTipo());
        if (combustible == null) {
            combustible = textoExtra("combustible", "No especificado");
        }
        String ubicacion = textoExtra("ubicacion", "Bilbao, Bizkaia");

        panelDatosTecnicos.add(new JLabel(String.format("Kilómetros: %,d km", km)));
        panelDatosTecnicos.add(new JLabel("Combustible: " + combustible));
        panelDatosTecnicos.add(new JLabel("Ubicación: " + ubicacion));
        panelDatosTecnicos.add(new JLabel("Año: " + vehiculo.getAnio()));
        panelInformacion.add(panelDatosTecnicos);

        JPanel panelDescripcion = new JPanel(new BorderLayout(5, 5));
        panelDescripcion.add(new JLabel("Descripción y equipamiento adicional:"), BorderLayout.NORTH);
        JTextArea txtDescripcion = new JTextArea(
                textoExtra("descripcion", "Sin descripción adicional.")
        );
        txtDescripcion.setEditable(false);
        txtDescripcion.setLineWrap(true);
        txtDescripcion.setWrapStyleWord(true);
        panelDescripcion.add(new JScrollPane(txtDescripcion), BorderLayout.CENTER);
        panelInformacion.add(panelDescripcion);

        JPanel panelGarantia = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelGarantia.add(new JLabel("Garantía DeustoCars incluida · Revisión certificada"));
        panelInformacion.add(panelGarantia);

        return panelInformacion;
    }

    private JPanel crearPanelMarca(Marca marca) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Marca"));

        JLabel lblLogo = new JLabel("", SwingConstants.CENTER);
        lblLogo.setOpaque(false);

        if (marca != null) {
            try {
                JTable tablaAux = new JTable();
                tablaAux.setRowHeight(55);
                RendererMarca renderer = new RendererMarca();
                Component comp = renderer.getTableCellRendererComponent(tablaAux, marca, false, false, 0, 0);

                if (comp instanceof JLabel) {
                    Icon icono = ((JLabel) comp).getIcon();
                    if (icono != null) {
                        if (icono instanceof ImageIcon && icono.getIconHeight() > 55) {
                            Image img = ((ImageIcon) icono).getImage().getScaledInstance(-1, 48, Image.SCALE_SMOOTH);
                            lblLogo.setIcon(new ImageIcon(img));
                        } else {
                            lblLogo.setIcon(icono);
                        }
                        lblLogo.setToolTipText(marca.getNombre());
                    } else {
                        lblLogo.setText(marca.getNombre());
                    }
                } else if (comp != null) {
                    if (comp instanceof JComponent) {
                        ((JComponent) comp).setOpaque(false);
                    }
                    panel.add(comp, BorderLayout.CENTER);
                    return panel;
                }
            } catch (Exception e) {
                lblLogo.setText(marca.getNombre());
            }
        }

        panel.add(lblLogo, BorderLayout.CENTER);
        return panel;
    }

    private String textoExtra(String clave, String porDefecto) {
        Object valor = detallesExtra.get(clave);
        return (valor instanceof String) ? (String) valor : porDefecto;
    }

    private String textoTipo(Tipo tipo) {
        if (tipo == null) {
            return null;
        }
        switch (tipo) {
            case ELECTRICO: return "Eléctrico";
            case HIBRIDO:   return "Híbrido";
            case GASOLINA:  return "Gasolina";
            case DIESEL:    return "Diésel";
            default:        return tipo.toString();
        }
    }

    private JPanel crearCampoSoloLectura(String titulo, String valor) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(titulo));
        JTextField txt = new JTextField(valor);
        txt.setEditable(false);
        txt.setBackground(Color.WHITE);
        panel.add(txt, BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelSimilares() {
        JPanel panelSeccionSimilares = new JPanel(new BorderLayout(5, 5));
        panelSeccionSimilares.setBorder(new EmptyBorder(10, 0, 0, 0));
        JLabel lblTitulo = new JLabel("Vehículos Similares:");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 14));
        panelSeccionSimilares.add(lblTitulo, BorderLayout.NORTH);

        panelListaSimilares = new JPanel(new GridLayout(1, 4, 10, 0));
        panelListaSimilares.setPreferredSize(new Dimension(0, 115));
        panelSeccionSimilares.add(panelListaSimilares, BorderLayout.CENTER);

        pintarTarjetasSimilares(Collections.emptyList());
        pintarTarjetasSimilares(obtenerSimilaresDB());
        return panelSeccionSimilares;
    }

    private List<Vehiculo> obtenerSimilaresDB() {
        List<Vehiculo> similares = new ArrayList<>();
        for (Vehiculo v : gestorDB.getVehiculos()) {
            if (v.getId() != vehiculo.getId() && v.getEstado() == Estado.EN_VENTA) {
                if (v.getMarca() == vehiculo.getMarca() || v.getTipo() == vehiculo.getTipo()) {
                    similares.add(v);
                }
            }
            if (similares.size() == 4) {
                break;
            }
        }
        return similares;
    }

    public void pintarTarjetasSimilares(List<Vehiculo> similares) {
        panelListaSimilares.removeAll();
        for (int i = 0; i < 4; i++) {
            JPanel tarjeta = new JPanel(new BorderLayout(5, 5));
            tarjeta.setBorder(BorderFactory.createLineBorder(Color.GRAY));

            if (similares != null && i < similares.size()) {
                Vehiculo sim = similares.get(i);
                JLabel lblNombre = new JLabel(sim.getMarca() + " " + sim.getModelo(), SwingConstants.CENTER);
                lblNombre.setFont(new Font("SansSerif", Font.BOLD, 12));

                tarjeta.add(lblNombre, BorderLayout.NORTH);
                JLabel fotoSimilar = new JLabel("Sin fotografía", SwingConstants.CENTER);
                List<String> rutasSimilares = sim.getImagenes();
                if (!rutasSimilares.isEmpty()) {
                    ImageIcon icono = iconoEscalado(rutasSimilares.get(0), 180, 95);
                    if (icono != null) {
                        fotoSimilar.setText("");
                        fotoSimilar.setIcon(icono);
                    }
                }
                tarjeta.add(fotoSimilar, BorderLayout.CENTER);
                tarjeta.add(new JLabel(sim.getAnio() + " · " + String.format("%,.0f €", sim.getPrecio()), SwingConstants.CENTER), BorderLayout.SOUTH);
                tarjeta.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

                tarjeta.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        dispose();
                        new VentanaCaracteristicas(sim, null, usuarioSesion, ventanaCatalogo).setVisible(true);
                    }
                });
            } else {
                tarjeta.add(new JLabel("Sin sugerencia", SwingConstants.CENTER), BorderLayout.CENTER);
            }
            panelListaSimilares.add(tarjeta);
        }
        panelListaSimilares.revalidate();
        panelListaSimilares.repaint();
    }
}