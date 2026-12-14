package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

import db.GestorDB;
import domain.Solicitud;
import domain.Solicitud.EstadoSolicitud;
import domain.Usuario;
import domain.Vehiculo;


//IAG (herramienta: Claude)
//ADAPTADO (generado con IA a partir de mi boceto y de versiones anteriores que hice yo. La versión final, con la integración del JDialog, la hizo la IA sobre mi código)
public class VentanaPerfil extends JDialog{
	private static final long serialVersionUID = 1L; //Evita el warning de clase serializable
	
	//Paneles
	private JPanel panelNorte, panelUsuario, panelDatosUsuario, panelCentro, panelCabecera, panelTitulo, panelEditar, panelSecciones, panelTabla, panelAcciones;
	
	// Componentes
	private JLabel lblLogo,lblSesion, lblUsuario, lblMiPerfil, lblSubtitulo, lblSeccion, lblNota;
	private JButton btnCerrarSesion, btnEditarDatos;
	private JButton btnMisAnuncios, btnFavoritos, btnMisSolicitudes, btnSolicitudesRecibidas;
	private JButton btnAccion1, btnAccion2;
	
	//Tabla
	private DefaultTableModel modeloTabla;
	private JTable tabla;
	private JScrollPane scrollTabla;
	
	//Datos
	private List<Vehiculo> lFavoritos;
	private List<Solicitud> lMisSolicitudes, lSolicitudesRecibidas;
	private String seccion;
	private Usuario usuario; 
	private GestorDB gestorDB;
	private VentanaCatalogo ventanaCatalogo; //Ventana desde la que se abre el perfil
	private int filaSeleccionada; //Fila de la tabla en la que ha hecho click el usuario (-1 si no hay ninguna)
	
	public VentanaPerfil(VentanaCatalogo ventanaCatalogo, Usuario u) {
		super(ventanaCatalogo, "DeustoCars - Mi Perfil", true); //true: modal, el catálogo se queda bloqueado
		this.ventanaCatalogo = ventanaCatalogo;
		usuario = u;
		gestorDB = new GestorDB();
		
		//Cargamos de la BBDD los datos del usuario
		lFavoritos = gestorDB.obtenerFavoritos(usuario);
		lMisSolicitudes = gestorDB.obtenerSolicitudesRealizadas(usuario);
		lSolicitudesRecibidas = gestorDB.obtenerSolicitudesRecibidas(usuario);
		
		//Propiedades de la ventana
		setBounds(200, 100, 900, 600);
		setLocationRelativeTo(ventanaCatalogo);
		setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
		setResizable(false);
		
		//Creacion de paneles
		panelNorte = new JPanel(new BorderLayout());
		panelUsuario = new JPanel(); 
		panelCentro = new JPanel(new BorderLayout());
		panelCabecera = new JPanel(new GridLayout(3, 1));
		panelTitulo = new JPanel(new BorderLayout());
		panelEditar = new JPanel(); 
		panelSecciones = new JPanel(); 
		panelTabla = new JPanel(new BorderLayout());
		panelTabla.setBorder(BorderFactory.createLineBorder(Color.GRAY, 2));
		panelAcciones = new JPanel(); 
		
		//Colocar los paneles
		add(panelNorte, BorderLayout.NORTH);
		add(panelCentro, BorderLayout.CENTER);
		panelCentro.add(panelCabecera, BorderLayout.NORTH);
		panelCentro.add(panelTabla, BorderLayout.CENTER);
		panelCabecera.add(panelTitulo);
		
		
		//Creacion de componentes
		
		//panelNorte: barra azul con el logo a la izquierda y el usuario a la derecha
		
		panelNorte.setBackground(Color.BLUE);
		panelNorte.setBorder(BorderFactory.createLineBorder(Color.BLUE, 10));
		panelUsuario.setBackground(Color.BLUE);
		
		lblLogo = new JLabel("DeustoCars");
		lblLogo.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 28));
		lblLogo.setForeground(Color.WHITE);
		
		panelDatosUsuario = new JPanel(new GridLayout(2, 1));
		panelDatosUsuario.setBackground(Color.BLUE);
		lblSesion = new JLabel("Sesion iniciada como: ");
		lblSesion.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
		lblSesion.setForeground(Color.CYAN);
		lblUsuario = new JLabel(usuario.getUsername());
		lblUsuario.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
		lblUsuario.setForeground(Color.WHITE);
		panelDatosUsuario.add(lblSesion);
		panelDatosUsuario.add(lblUsuario);
		
		btnCerrarSesion = new JButton("Cerrar Sesion");
		Color fondoOriginalCS = btnCerrarSesion.getBackground();
		Color letraOriginalCS = btnCerrarSesion.getForeground();
		
		panelUsuario.add(panelDatosUsuario);
		panelUsuario.add(btnCerrarSesion);
		panelNorte.add(lblLogo, BorderLayout.WEST);
		panelNorte.add(panelUsuario, BorderLayout.EAST);
				
		//panelCabecera fila 1: "Mi perfil" y botón Editar datos
		lblMiPerfil = new JLabel("Mi perfil");
		lblMiPerfil.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
		btnEditarDatos = new JButton("Editar datos");
		Color fondoOriginalED = btnEditarDatos.getBackground();
		Color letraOriginalED = btnEditarDatos.getForeground();
		panelEditar.add(btnEditarDatos);
		panelTitulo.add(lblMiPerfil, BorderLayout.WEST);
		panelTitulo.add(panelEditar, BorderLayout.EAST);

		//panelCabecera fila 2: subtítulo
		lblSubtitulo = new JLabel("Gestiona tus anuncios, favoritos y solicitudes");
		panelCabecera.add(lblSubtitulo);

		//panelCabecera fila 3: botones de sección
		btnMisAnuncios = new JButton("Mis anuncios");
		btnFavoritos = new JButton("Mis favoritos");
		btnMisSolicitudes = new JButton("Mis solicitudes");
		btnSolicitudesRecibidas = new JButton("Solicitudes recibidas");
		panelSecciones.add(btnMisAnuncios);
		panelSecciones.add(btnFavoritos);
		panelSecciones.add(btnMisSolicitudes);
		panelSecciones.add(btnSolicitudesRecibidas);
		panelCabecera.add(panelSecciones);

		//panelTabla: título de la sección, tabla y botones de acción
		lblSeccion = new JLabel("Mis favoritos");
		lblSeccion.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
		lblSeccion.setOpaque(true);
		lblSeccion.setBackground(new Color(200, 220, 255));

		modeloTabla = new ModeloFavoritos(lFavoritos);
		tabla = new JTable(modeloTabla);
		scrollTabla = new JScrollPane(tabla);
		tabla.setRowHeight(30);
		tabla.getTableHeader().setReorderingAllowed(false);
		seccion = "FAVORITOS";
		filaSeleccionada = -1; //Al principio no hay ninguna fila seleccionada

		btnAccion1 = new JButton("Ver detalle");
		btnAccion2 = new JButton("Quitar de favoritos");
		panelAcciones.add(btnAccion1);
		panelAcciones.add(btnAccion2);

		panelTabla.add(lblSeccion, BorderLayout.NORTH);
		panelTabla.add(scrollTabla, BorderLayout.CENTER);
		panelTabla.add(panelAcciones, BorderLayout.SOUTH);

		//Nota al pie de la ventana
		lblNota = new JLabel("Desde \"Mis anuncios\" se accede a la Ventana 3 para crear, editar o eliminar vehículos.");
		add(lblNota, BorderLayout.SOUTH);
		
		//Renderer
		
		//Pinta la columna del estado según su valor
		tabla.setDefaultRenderer(Object.class, new TableCellRenderer() {

			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
					boolean hasFocus, int row, int column) {
				JLabel l = new JLabel();
				if (value != null) { 
					l.setText(value.toString());
				}
				l.setOpaque(true);
				if (isSelected) { 
					l.setBackground(Color.LIGHT_GRAY);
				} else {
					l.setBackground(Color.WHITE);
				}
				if (Vehiculo.Estado.EN_VENTA.equals(value)) {
					l.setText("En venta");
					l.setForeground(Color.GREEN);
				} else if (Vehiculo.Estado.VENDIDO.equals(value)) {
					l.setText("Vendido");
					l.setForeground(Color.RED);
				} else if (EstadoSolicitud.ACEPTADA.equals(value)) {
					l.setText("Aceptada");
					l.setForeground(Color.GREEN);
				} else if (EstadoSolicitud.RECHADADA.equals(value)) {
					l.setText("Rechazada");
					l.setForeground(Color.RED);
				} else if (EstadoSolicitud.PENDIENTE.equals(value)) {
					l.setText("Pendiente");
					l.setForeground(Color.ORANGE);
				}
				return l;
			}
		});
		
		//Listeners

		//Al hacer click en la tabla guardamos la fila pulsada
		tabla.addMouseListener(new MouseListener() {

			@Override
			public void mouseReleased(MouseEvent e) {
			}

			@Override
			public void mousePressed(MouseEvent e) {
			}

			@Override
			public void mouseExited(MouseEvent e) {
			}

			@Override
			public void mouseEntered(MouseEvent e) {
			}

			@Override
			public void mouseClicked(MouseEvent e) {
				Point p = e.getPoint(); //Coordenadas (x, y) en las que se ha hecho click
				filaSeleccionada = tabla.rowAtPoint(p); //Fila que hay en ese punto (-1 si no hay ninguna)
			}
		});
		
		btnCerrarSesion.addMouseListener(new MouseListener() {
			
			@Override
			public void mouseReleased(MouseEvent e) {
				// TODO Auto-generated method stub
				
			}
			
			@Override
			public void mousePressed(MouseEvent e) {
				// TODO Auto-generated method stub
				
			}
			
			@Override
			public void mouseExited(MouseEvent e) {
				btnCerrarSesion.setBackground(fondoOriginalCS);
				btnCerrarSesion.setForeground(letraOriginalCS);
			}
			
			@Override
			public void mouseEntered(MouseEvent e) {
				btnCerrarSesion.setBackground(Color.RED);
				btnCerrarSesion.setForeground(Color.WHITE);
				
			}
			
			@Override
			public void mouseClicked(MouseEvent e) {
				// TODO Auto-generated method stub
				
			}
		});
		
		btnEditarDatos.addMouseListener(new MouseListener() {
			
			@Override
			public void mouseReleased(MouseEvent e) {
				// TODO Auto-generated method stub
				
			}
			
			@Override
			public void mousePressed(MouseEvent e) {
				// TODO Auto-generated method stub
				
			}
			
			@Override
			public void mouseExited(MouseEvent e) {
				btnEditarDatos.setBackground(fondoOriginalED);
				btnEditarDatos.setForeground(letraOriginalED);
			}
			
			@Override
			public void mouseEntered(MouseEvent e) {
				btnEditarDatos.setBackground(Color.BLUE);
				btnEditarDatos.setForeground(Color.WHITE);
				
			}
			
			@Override
			public void mouseClicked(MouseEvent e) {
				// TODO Auto-generated method stub
				
			}
		});

		btnMisAnuncios.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				//Abrimos la Ventana 3 de Oier (Publicar y gestionar anuncios)
				abrirMisAnuncios();
			}
		});

		btnFavoritos.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				lFavoritos = gestorDB.obtenerFavoritos(usuario); //Recargamos de la BBDD
				modeloTabla = new ModeloFavoritos(lFavoritos);
				tabla.setModel(modeloTabla);
				lblSeccion.setText("Mis favoritos");
				btnAccion1.setText("Ver detalle");
				btnAccion2.setText("Quitar de favoritos");
				btnAccion2.setVisible(true);
				seccion = "FAVORITOS";
				filaSeleccionada = -1;
			}
		});

		btnMisSolicitudes.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				lMisSolicitudes = gestorDB.obtenerSolicitudesRealizadas(usuario); //Recargamos de la BBDD
				modeloTabla = new ModeloSolicitudes(lMisSolicitudes);
				tabla.setModel(modeloTabla);
				lblSeccion.setText("Mis solicitudes");
				btnAccion1.setText("Ver detalle");
				btnAccion2.setVisible(false);
				seccion = "MIS_SOLICITUDES";
				filaSeleccionada = -1;
			}
		});

		btnSolicitudesRecibidas.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				lSolicitudesRecibidas = gestorDB.obtenerSolicitudesRecibidas(usuario); //Recargamos de la BBDD
				modeloTabla = new ModeloSolicitudes(lSolicitudesRecibidas);
				tabla.setModel(modeloTabla);
				lblSeccion.setText("Solicitudes recibidas");
				btnAccion1.setText("Aceptar");
				btnAccion2.setText("Rechazar");
				btnAccion2.setVisible(true);
				seccion = "RECIBIDAS";
				filaSeleccionada = -1;
			}
		});

		//Botón de acción 1: Ver detalle (favoritos y mis solicitudes) o Aceptar (recibidas)
		btnAccion1.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				if (filaSeleccionada == -1) {
					JOptionPane.showMessageDialog(null, "Selecciona primero una fila de la tabla");
				} else if (seccion.equals("FAVORITOS")) {
					Vehiculo v = lFavoritos.get(filaSeleccionada);
					JOptionPane.showMessageDialog(null, "Marca: " + v.getMarca() + "\nModelo: " + v.getModelo()
							+ "\nAño: " + v.getAnio() + "\nPrecio: " + v.getPrecio() + " €" + "\nKm: " + v.getKm()
							+ "\nTipo: " + v.getTipo() + "\nMatrícula: " + v.getMatricula() + "\nEstado: " + v.getEstado());
				} else if (seccion.equals("MIS_SOLICITUDES")) {
					Solicitud s = lMisSolicitudes.get(filaSeleccionada);
					Vehiculo v = s.getVehiculo();
					JOptionPane.showMessageDialog(null, "Marca: " + v.getMarca() + "\nModelo: " + v.getModelo()
							+ "\nAño: " + v.getAnio() + "\nPrecio: " + v.getPrecio() + " €" + "\nKm: " + v.getKm()
							+ "\nTipo: " + v.getTipo() + "\nMatrícula: " + v.getMatricula() + "\nVendedor: " + v.getUsuario().getUsername()
							+ "\n\nFecha de la solicitud: " + s.getFecha() + "\nEstado de la solicitud: " + s.getEstado());
				} else if (seccion.equals("RECIBIDAS")) {
					//Aceptar la solicitud
					Solicitud s = lSolicitudesRecibidas.get(filaSeleccionada);
					if (!s.getEstado().equals(EstadoSolicitud.PENDIENTE)) {
						JOptionPane.showMessageDialog(null, "Esta solicitud ya está " + s.getEstado());
					} else {
						s.setEstado(EstadoSolicitud.ACEPTADA);
						gestorDB.actualizarEstadoSolicitud(s);
						s.getVehiculo().setEstado(Vehiculo.Estado.VENDIDO); //el anuncio pasa a vendido
						gestorDB.actualizarVehiculo(s.getVehiculo());
						gestorDB.rechazarSolicitudesPendientes(s.getVehiculo()); //Las demás de ese coche se rechazan
						btnSolicitudesRecibidas.doClick(); //Volvemos a cargar la tabla desde la BBDD
						JOptionPane.showMessageDialog(null, "Solicitud aceptada. El vehículo ha pasado a Vendido");
					}
				}
			}
		});

		//Botón de acción 2: Quitar de favoritos (favoritos) o Rechazar (recibidas)
		btnAccion2.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				if (filaSeleccionada == -1) {
					JOptionPane.showMessageDialog(null, "Selecciona primero una fila de la tabla");
				} else if (seccion.equals("FAVORITOS")) {
					Vehiculo v = lFavoritos.get(filaSeleccionada);
					if (gestorDB.quitarFavorito(usuario, v)) { //se borra de la BBDD
						btnFavoritos.doClick(); //Volvemos a cargar la tabla desde la BBDD
						JOptionPane.showMessageDialog(null, v.getMarca() + " " + v.getModelo() + " quitado de favoritos");
					} else {
						JOptionPane.showMessageDialog(null, "No se ha podido quitar de favoritos");
					}
				} else if (seccion.equals("RECIBIDAS")) {
					//Rechazar la solicitud
					Solicitud s = lSolicitudesRecibidas.get(filaSeleccionada);
					if (!s.getEstado().equals(EstadoSolicitud.PENDIENTE)) {
						JOptionPane.showMessageDialog(null, "Esta solicitud ya está " + s.getEstado());
					} else {
						s.setEstado(EstadoSolicitud.RECHADADA);
						gestorDB.actualizarEstadoSolicitud(s);
						btnSolicitudesRecibidas.doClick(); //Volvemos a cargar la tabla desde la BBDD
						JOptionPane.showMessageDialog(null, "Solicitud rechazada");
					}
				}
			}
		});

		btnEditarDatos.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				//Abre la ventana para editar los datos
				abrirEditarDatos();
			}
		});

		btnCerrarSesion.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				//Cerramos la sesion y volvemos al catalogo
				JOptionPane.showMessageDialog(null, "Has cerrado sesión");
				if (ventanaCatalogo != null) {
					ventanaCatalogo.cerrarSesion();
				}
				dispose(); //Cerramos esta ventana
			}
		});
		
	}
	
	//Dentro de un actionPerformed, this es el listener y no la ventana.
	//Por eso las ventanas se abren desde estos métodos, donde this sí es la VentanaPerfil.
	private void abrirMisAnuncios() {
		VentanaPublicacionYGestionAnuncios ventana = new VentanaPublicacionYGestionAnuncios(this, usuario);
		ventana.setVisible(true);
	}
	
	private void abrirEditarDatos() {
		VentanaEditarDatos ventana = new VentanaEditarDatos(this, usuario, gestorDB, lblUsuario);
		ventana.setVisible(true);
	}
	
	public static void main(String[] args) {
		//Datos de prueba en la BBDD, esto me los ha dado la IA
		GestorDB gestorDB = new GestorDB();
		gestorDB.crearBBDD();

		if (!gestorDB.existeUsuario("pablo.hierro")) {
			Usuario pablo = new Usuario("Pablo", "Hierro", 20, "pablo.hierro", "pablo.hierro@opendeusto.es", "Pablo2026!");
			Usuario ana = new Usuario("Ana", "García", 22, "ana_g", "ana.garcia@gmail.com", "Ana2026!");
			Usuario mikel = new Usuario("Mikel", "Etxebarria", 25, "mikel", "mikel.etxe@gmail.com", "Mikel2026!");
			gestorDB.guardarUsuario(pablo);
			gestorDB.guardarUsuario(ana);
			gestorDB.guardarUsuario(mikel);

			Vehiculo v1 = new Vehiculo(Vehiculo.Marca.TOYOTA, "Corolla", 2019, 18500, Vehiculo.Estado.EN_VENTA, Vehiculo.Tipo.HIBRIDO, "1234ABC", 60000, pablo);
			Vehiculo v2 = new Vehiculo(Vehiculo.Marca.SEAT, "Ibiza", 2015, 9900, Vehiculo.Estado.VENDIDO, Vehiculo.Tipo.GASOLINA, "5678DEF", 120000, ana);
			Vehiculo v3 = new Vehiculo(Vehiculo.Marca.TESLA, "Model 3", 2021, 32000, Vehiculo.Estado.EN_VENTA, Vehiculo.Tipo.ELECTRICO, "9012GHI", 40000, mikel);
			gestorDB.guardarVehiculo(v1);
			gestorDB.guardarVehiculo(v2);
			gestorDB.guardarVehiculo(v3);

			gestorDB.anadirFavorito(pablo, v2);
			gestorDB.anadirFavorito(pablo, v3);

			gestorDB.guardarSolicitud(new Solicitud(v3, pablo, "18/11/2026", EstadoSolicitud.PENDIENTE)); 
			gestorDB.guardarSolicitud(new Solicitud(v1, ana, "17/11/2026", EstadoSolicitud.PENDIENTE));   
			gestorDB.guardarSolicitud(new Solicitud(v1, mikel, "15/11/2026", EstadoSolicitud.PENDIENTE));
		}

		//Abrimos la ventana con el usuario guardado en la BBDD
		Usuario pablo = gestorDB.obtenerUsuario("pablo.hierro");
		if (pablo == null) {
			JOptionPane.showMessageDialog(null, "No se ha podido cargar el usuario de la base de datos");
		} else {
			new VentanaPerfil(null, pablo).setVisible(true);
		}
	}
}