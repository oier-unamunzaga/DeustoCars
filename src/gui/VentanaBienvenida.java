package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import db.GestorDB;

public class VentanaBienvenida extends JFrame {

	private static final long serialVersionUID = 1L;

	//Declaración de componentes
	private JLabel lblLogo, lblTitulo, lblFrase;
	private JButton btnIniciarSesion, btnCrearCuenta, btnEntrar;

	//Declaración de paneles
	private JPanel pPrincipal, pNorte, pCentro, pSur, pBotones;

	private GestorDB gestorDB;
	private VentanaCatalogo ventanaCatalogo;

	public VentanaBienvenida(GestorDB gestorDB) {
		this.gestorDB = gestorDB;
		// se crea ya, pero no se muestra hasta que el usuario entra
		ventanaCatalogo = new VentanaCatalogo(gestorDB);

		//Propiedades de la ventana
		setTitle("DeustoCars");
		setSize(900, 600);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setResizable(false);

		//Creación de paneles
		pPrincipal = new JPanel(new BorderLayout(0, 10));
		pPrincipal.setBackground(Color.WHITE);
		pPrincipal.setBorder(new EmptyBorder(30, 20, 25, 20));
		setContentPane(pPrincipal);

		pNorte = new JPanel();
		pNorte.setBackground(Color.WHITE);
		pCentro = new JPanel(new GridLayout(2, 1));
		pCentro.setBackground(Color.WHITE);
		pSur = new JPanel();
		pSur.setBackground(Color.WHITE);
		pBotones = new JPanel(new GridLayout(3, 1, 0, 12));
		pBotones.setBackground(Color.WHITE);

		pPrincipal.add(pNorte, BorderLayout.NORTH);
		pPrincipal.add(pCentro, BorderLayout.CENTER);
		pPrincipal.add(pSur, BorderLayout.SOUTH);
		// dentro de un FlowLayout para que los botones no se estiren
		pSur.add(pBotones);

		//Creación de componentes
		lblLogo = new JLabel(cargarImagen("resources/images/logo_bienvenida.png", 410, 145));
		pNorte.add(lblLogo);

		lblTitulo = new JLabel("Bienvenido a DeustoCars");
		lblTitulo.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 30));
		lblTitulo.setForeground(new Color(8, 40, 85));
		lblTitulo.setHorizontalAlignment(JLabel.CENTER);
		lblTitulo.setVerticalAlignment(JLabel.BOTTOM);
		pCentro.add(lblTitulo);

		lblFrase = new JLabel("Encuentra tu próximo coche de segunda mano");
		lblFrase.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 16));
		lblFrase.setForeground(new Color(45, 50, 45));
		lblFrase.setHorizontalAlignment(JLabel.CENTER);
		lblFrase.setVerticalAlignment(JLabel.TOP);
		lblFrase.setBorder(new EmptyBorder(6, 0, 0, 0));
		pCentro.add(lblFrase);

		Color azul = new Color(3, 80, 180);

		btnIniciarSesion = crearBoton("Iniciar sesión", azul, Color.WHITE);
		btnCrearCuenta = crearBoton("Crear cuenta", Color.WHITE, azul);
		btnCrearCuenta.setBorder(BorderFactory.createLineBorder(azul, 2));
		btnEntrar = crearBoton("Entrar sin cuenta", Color.WHITE, azul);
		pBotones.add(btnIniciarSesion);
		pBotones.add(btnCrearCuenta);
		pBotones.add(btnEntrar);

		//Programación de los listeners
		btnIniciarSesion.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				abrirIniciarSesion();
			}
		});

		btnCrearCuenta.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				abrirCrearCuenta();
			}
		});

		btnEntrar.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				abrirCatalogo();
			}
		});
	}

	private JButton crearBoton(String texto, Color fondo, Color letra) {
		JButton boton = new JButton(texto);
		boton.setPreferredSize(new Dimension(320, 48));
		boton.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
		boton.setBackground(fondo);
		boton.setForeground(letra);
		boton.setBorder(new EmptyBorder(0, 0, 0, 0));

		return boton;
	}

	private ImageIcon cargarImagen(String ruta, int ancho, int alto) {
		ImageIcon icono = new ImageIcon(ruta);
		Image imagen = icono.getImage().getScaledInstance(ancho, alto, Image.SCALE_SMOOTH);

		return new ImageIcon(imagen);
	}

	private void abrirIniciarSesion() {
		VentanaIniciarSesion ventana = new VentanaIniciarSesion(ventanaCatalogo, gestorDB);
		// es modal: no sigue hasta que se cierra
		ventana.setVisible(true);

		if (ventanaCatalogo.haySesion()) {
			abrirCatalogo();
		}
	}

	private void abrirCrearCuenta() {
		VentanaCrearCuenta ventana = new VentanaCrearCuenta(ventanaCatalogo, gestorDB);
		ventana.setVisible(true);

		if (ventanaCatalogo.haySesion()) {
			abrirCatalogo();
		}
	}

	private void abrirCatalogo() {
		ventanaCatalogo.setVisible(true);
		// ayudado y comprobado con la IA
		dispose();
	}

}
