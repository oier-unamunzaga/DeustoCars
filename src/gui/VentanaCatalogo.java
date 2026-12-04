package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import db.GestorDB;
import domain.Usuario;
import domain.Vehiculo;
import domain.Vehiculo.Estado;
import domain.Vehiculo.Marca;
import gui.tablas.RendererCombustible;
import gui.tablas.RendererMarca;


public class VentanaCatalogo extends JFrame {

	private static final long serialVersionUID = 1L;

	private JPanel contentPane;
	
	private JTextField txtBuscar;
	
	private JComboBox<String> cmbMarca;
	private JComboBox<String> cmbCombustible;
	private JComboBox<String> cmbAnyo;
	private JComboBox<String> cmbPrecio;
	private JComboBox<String> cmbKm;
	
	private JTable tablaVehiculos;
	private DefaultTableModel modeloTabla;
	
	private JScrollPane scrollTabla;
	
	private JComboBox<String> cmbOrdenar;
	
	private JLabel lblResultados;

	private JButton btnCrearCuenta;
	private JButton btnIniciarSesion;
	private JButton btnMostrarDetalles;

	// todos los coches / los que se ven en la tabla
	private List<Vehiculo> vehiculos;
	private List<Vehiculo> vehiculosMostrados;

	// null si nadie ha iniciado sesión
	private Usuario usuarioSesion;

	private GestorDB gestorDB;

	public VentanaCatalogo(GestorDB gestorDB) {
		this.gestorDB = gestorDB;
		vehiculos = gestorDB.getVehiculos();
		vehiculosMostrados = new ArrayList<Vehiculo>();

		setTitle("DeustoCars");
		setSize(1280, 720);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		
		contentPane = new JPanel(new BorderLayout(0, 10));
		setContentPane(contentPane);
		contentPane.setBorder(new EmptyBorder(10, 10, 10, 10));
		
		contentPane.add(crearPanelSuperior(), BorderLayout.NORTH);
		contentPane.add(crearPanelTabla(), BorderLayout.CENTER);
		contentPane.add(crearPanelInferior(), BorderLayout.SOUTH);

		ordenar();
		filtrar();
	}

	private JPanel crearPanelSuperior() {
		JPanel panelSuperior = new JPanel(new BorderLayout(0, 10));

		panelSuperior.add(crearPanelBusqueda(), BorderLayout.NORTH);
		panelSuperior.add(crearPanelFiltros(), BorderLayout.CENTER);

		return crearRecuadro(panelSuperior);
	}

	private JPanel crearPanelBusqueda() {
		JPanel panelBusqueda = new JPanel(new BorderLayout(10, 0));

		JLabel lblBuscar = new JLabel("Buscar:");
		lblBuscar.setFont(lblBuscar.getFont().deriveFont(Font.BOLD));
		panelBusqueda.add(lblBuscar, BorderLayout.WEST);

		txtBuscar = new JTextField();
		txtBuscar.setPreferredSize(new Dimension(1030, 40));
		// filtra cada vez que se suelta una tecla
		txtBuscar.addKeyListener(new KeyAdapter() {
			@Override
			public void keyReleased(KeyEvent e) {
				filtrar();
			}
		});
		panelBusqueda.add(txtBuscar, BorderLayout.CENTER);
		panelBusqueda.add(crearPanelSesion(), BorderLayout.EAST);

		return panelBusqueda;
	}

	private JPanel crearPanelSesion() {
		JPanel panelSesion = new JPanel(new GridLayout(1, 2, 10, 0));

		// con sesión iniciada es "Mi perfil"
		btnCrearCuenta = new JButton("Crear cuenta");
		btnCrearCuenta.setPreferredSize(new Dimension(130, 40));
		btnCrearCuenta.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				if (usuarioSesion == null) {
					abrirCrearCuenta();
				} else {
					abrirPerfil();
				}
			}
		});
		panelSesion.add(btnCrearCuenta);

		// con sesión iniciada es "Cerrar sesión"
		btnIniciarSesion = new JButton("Iniciar sesión");
		btnIniciarSesion.setPreferredSize(new Dimension(130, 40));
		btnIniciarSesion.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				if (usuarioSesion == null) {
					abrirIniciarSesion();
				} else {
					cerrarSesion();
				}
			}
		});
		panelSesion.add(btnIniciarSesion);

		return panelSesion;
	}

	private JPanel crearPanelFiltros() {
		// fila 1: títulos, fila 2: combos
		JPanel panelFiltros = new JPanel(new GridLayout(2, 5, 30, 5));

		String[] titulos = {"Marca", "Combustible", "Año desde", "Precio hasta", "Km hasta"};
		for (String titulo : titulos) {
			JLabel lblTitulo = new JLabel(titulo);
			lblTitulo.setFont(lblTitulo.getFont().deriveFont(Font.BOLD));
			panelFiltros.add(lblTitulo);
		}

		cmbMarca = new JComboBox<String>();
		cmbMarca.addItem("Todas");
		for (Marca marca : Marca.values()) {
			cmbMarca.addItem(marca.toString());
		}
		cmbMarca.setPreferredSize(new Dimension(220, 40));
		panelFiltros.add(cmbMarca);

		cmbCombustible = new JComboBox<String>();
		cmbCombustible.addItem("Todos");
		cmbCombustible.addItem("Gasolina");
		cmbCombustible.addItem("Hibrido");
		cmbCombustible.addItem("Electrico");
		cmbCombustible.addItem("Diesel");
		cmbCombustible.setPreferredSize(new Dimension(220, 40));
		panelFiltros.add(cmbCombustible);

		cmbAnyo = new JComboBox<String>();
		cmbAnyo.addItem("Todos");
		cmbAnyo.addItem("2015");
		cmbAnyo.addItem("2018");
		cmbAnyo.addItem("2020");
		cmbAnyo.addItem("2022");
		cmbAnyo.addItem("2024");
		cmbAnyo.setPreferredSize(new Dimension(220, 40));
		panelFiltros.add(cmbAnyo);

		cmbPrecio = new JComboBox<String>();
		cmbPrecio.addItem("Todos");
		cmbPrecio.addItem("10000");
		cmbPrecio.addItem("20000");
		cmbPrecio.addItem("30000");
		cmbPrecio.addItem("50000");
		cmbPrecio.setPreferredSize(new Dimension(220, 40));
		panelFiltros.add(cmbPrecio);

		cmbKm = new JComboBox<String>();
		cmbKm.addItem("Todos");
		cmbKm.addItem("25000");
		cmbKm.addItem("50000");
		cmbKm.addItem("100000");
		cmbKm.addItem("150000");
		cmbKm.setPreferredSize(new Dimension(220, 40));
		panelFiltros.add(cmbKm);

		// el mismo listener para los 5 combos
		ActionListener listenerFiltros = new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				filtrar();
				if (modeloTabla.getRowCount() == 0) {
					JOptionPane.showMessageDialog(null, "No hay vehículos con esos filtros.", "Aviso", JOptionPane.WARNING_MESSAGE);
				}
			}
		};
		cmbMarca.addActionListener(listenerFiltros);
		cmbCombustible.addActionListener(listenerFiltros);
		cmbAnyo.addActionListener(listenerFiltros);
		cmbPrecio.addActionListener(listenerFiltros);
		cmbKm.addActionListener(listenerFiltros);

		return panelFiltros;
	}

	private JPanel crearPanelTabla() {
		JPanel panelTabla = new JPanel(new BorderLayout());

		String[] columnas = {"Marca", "Modelo", "Año", "Precio", "Km", "Combustible"};
		modeloTabla = new DefaultTableModel(columnas, 0) {
			private static final long serialVersionUID = 1L;

			// ninguna celda editable
			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};

		tablaVehiculos = new JTable(modeloTabla);
		tablaVehiculos.setRowHeight(55);
		tablaVehiculos.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));

		tablaVehiculos.getColumnModel().getColumn(0).setPreferredWidth(180);
		tablaVehiculos.getColumnModel().getColumn(1).setPreferredWidth(260);
		tablaVehiculos.getColumnModel().getColumn(2).setPreferredWidth(140);
		tablaVehiculos.getColumnModel().getColumn(3).setPreferredWidth(180);
		tablaVehiculos.getColumnModel().getColumn(4).setPreferredWidth(160);
		tablaVehiculos.getColumnModel().getColumn(5).setPreferredWidth(250);

		// año, precio y km centrados
		DefaultTableCellRenderer centrado = new DefaultTableCellRenderer();
		centrado.setHorizontalAlignment(JLabel.CENTER);
		tablaVehiculos.getColumnModel().getColumn(2).setCellRenderer(centrado);
		tablaVehiculos.getColumnModel().getColumn(3).setCellRenderer(centrado);
		tablaVehiculos.getColumnModel().getColumn(4).setCellRenderer(centrado);

		// ayudado y comprobado con la IA
		// deja 20 px a la izquierda dentro de la celda
		DefaultTableCellRenderer conMargen = new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
				JLabel celda = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
				celda.setBorder(new EmptyBorder(0, 20, 0, 0));
				return celda;
			}
		};
		tablaVehiculos.getColumnModel().getColumn(0).setCellRenderer(new RendererMarca());
		tablaVehiculos.getColumnModel().getColumn(1).setCellRenderer(conMargen);
		tablaVehiculos.getColumnModel().getColumn(5).setCellRenderer(new RendererCombustible());

		// el botón de detalles solo se ve si hay un coche seleccionado
		tablaVehiculos.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
			@Override
			public void valueChanged(ListSelectionEvent e) {
				if (!e.getValueIsAdjusting()) {
					btnMostrarDetalles.setVisible(tablaVehiculos.getSelectedRow() != -1);
				}
			}
		});

		// doble clic: abre el detalle
		tablaVehiculos.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				if (e.getClickCount() == 2) {
					mostrarDetalles();
				}
			}
		});

		scrollTabla = new JScrollPane(tablaVehiculos);
		panelTabla.add(scrollTabla, BorderLayout.CENTER);

		return crearRecuadro(panelTabla);
	}

	private JPanel crearPanelInferior() {
		JPanel panelInferior = new JPanel(new BorderLayout());

		JPanel panelOrdenar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));

		JLabel lblOrdenar = new JLabel("Ordenar por:");
		lblOrdenar.setFont(lblOrdenar.getFont().deriveFont(Font.BOLD));
		panelOrdenar.add(lblOrdenar);

		cmbOrdenar = new JComboBox<String>();
		cmbOrdenar.addItem("Precio");
		cmbOrdenar.addItem("Año");
		cmbOrdenar.addItem("Km");
		cmbOrdenar.setPreferredSize(new Dimension(250, 40));
		cmbOrdenar.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				ordenar();
				filtrar();
			}
		});
		panelOrdenar.add(cmbOrdenar);

		panelInferior.add(panelOrdenar, BorderLayout.WEST);

		JPanel panelAcciones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));

		btnMostrarDetalles = new JButton("Mostrar detalles");
		btnMostrarDetalles.setPreferredSize(new Dimension(160, 40));
		btnMostrarDetalles.setVisible(false);
		btnMostrarDetalles.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				mostrarDetalles();
			}
		});
		panelAcciones.add(btnMostrarDetalles);

		panelInferior.add(panelAcciones, BorderLayout.CENTER);

		lblResultados = new JLabel(modeloTabla.getRowCount() + " resultados");
		panelInferior.add(lblResultados, BorderLayout.EAST);

		return crearRecuadro(panelInferior);
	}

	// vacía la tabla y añade solo los coches en venta que cumplen el buscador y los 5 filtros
	private void filtrar() {
		String texto = txtBuscar.getText().toLowerCase();

		modeloTabla.setRowCount(0);
		vehiculosMostrados.clear();

		for (Vehiculo vehiculo : vehiculos) {
			if (vehiculo.getEstado() == Estado.EN_VENTA && cumpleTexto(vehiculo, texto) && cumpleFiltros(vehiculo)) {
				Object[] fila = {vehiculo.getMarca(), vehiculo.getModelo(), vehiculo.getAnio(), vehiculo.getPrecio(), vehiculo.getKm(), vehiculo.getTipo()};
				modeloTabla.addRow(fila);
				vehiculosMostrados.add(vehiculo);
			}
		}

		lblResultados.setText(modeloTabla.getRowCount() + " resultados");
	}

	private boolean cumpleTexto(Vehiculo vehiculo, String texto) {
		String marca = vehiculo.getMarca().toString().toLowerCase();
		String modelo = vehiculo.getModelo().toLowerCase();

		return marca.contains(texto) || modelo.contains(texto);
	}

	private boolean cumpleFiltros(Vehiculo vehiculo) {
		String marca = (String) cmbMarca.getSelectedItem();
		String combustible = (String) cmbCombustible.getSelectedItem();
		String anyo = (String) cmbAnyo.getSelectedItem();
		String precio = (String) cmbPrecio.getSelectedItem();
		String km = (String) cmbKm.getSelectedItem();

		if (!marca.equals("Todas") && !marca.equals(vehiculo.getMarca().toString())) {
			return false;
		}
		// "Electrico" es igual que ELECTRICO
		if (!combustible.equals("Todos") && !combustible.equalsIgnoreCase(vehiculo.getTipo().toString())) {
			return false;
		}
		if (!anyo.equals("Todos") && vehiculo.getAnio() < Integer.parseInt(anyo)) {
			return false;
		}
		if (!precio.equals("Todos") && vehiculo.getPrecio() > Integer.parseInt(precio)) {
			return false;
		}
		if (!km.equals("Todos") && vehiculo.getKm() > Integer.parseInt(km)) {
			return false;
		}
		return true;
	}

	// de menor a mayor según lo elegido en el combo
	private void ordenar() {
		String criterio = (String) cmbOrdenar.getSelectedItem();

		Collections.sort(vehiculos, (v1, v2) -> {
			if (criterio.equals("Precio")) {
				return Double.compare(v1.getPrecio(), v2.getPrecio());
			} else if (criterio.equals("Año")) {
				return Integer.compare(v1.getAnio(), v2.getAnio());
			} else {
				return Integer.compare(v1.getKm(), v2.getKm());
			}
		});
	}

	// la fila de la tabla coincide con la posición en vehiculosMostrados
	private void mostrarDetalles() {
		int fila = tablaVehiculos.getSelectedRow();

		if (fila != -1) {
			Vehiculo vehiculo = vehiculosMostrados.get(fila);
			VentanaCaracteristicas ventana = new VentanaCaracteristicas(vehiculo, null, usuarioSesion, this);
			ventana.setVisible(true);
		}
	}

	// se abren desde un método porque dentro del listener "this" no es la ventana
	private void abrirCrearCuenta() {
		VentanaCrearCuenta ventana = new VentanaCrearCuenta(this, gestorDB);
		ventana.setVisible(true);
	}

	private void abrirIniciarSesion() {
		VentanaIniciarSesion ventana = new VentanaIniciarSesion(this, gestorDB);
		ventana.setVisible(true);
	}

	private void abrirPerfil() {
		VentanaPerfil ventana = new VentanaPerfil(this, usuarioSesion);
		ventana.setVisible(true);
	}

	// la llama VentanaIniciarSesion cuando las credenciales son correctas
	public void iniciarSesion(Usuario usuario) {
		usuarioSesion = usuario;
		btnCrearCuenta.setText("Mi perfil");
		btnIniciarSesion.setText("Cerrar sesión");
	}

	// la llama también VentanaPerfil al cerrar sesión
	public void cerrarSesion() {
		usuarioSesion = null;
		btnCrearCuenta.setText("Crear cuenta");
		btnIniciarSesion.setText("Iniciar sesión");
	}

	// recuadro verde con el contenido separado 10 px del borde
	private JPanel crearRecuadro(JPanel contenido) {
		contenido.setBorder(new EmptyBorder(10, 10, 10, 10));

		JPanel recuadro = new JPanel(new BorderLayout());
		recuadro.setBorder(BorderFactory.createLineBorder(new Color(46, 139, 87), 2));
		recuadro.add(contenido, BorderLayout.CENTER);

		return recuadro;
	}

}
