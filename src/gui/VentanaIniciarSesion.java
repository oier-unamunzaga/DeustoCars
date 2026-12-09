package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.Image;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.JOptionPane;

import db.GestorDB;

public class VentanaIniciarSesion extends JDialog {
	
	private static final long serialVersionUID = 1L;
	
	private JPanel contentPane = new JPanel(new BorderLayout(0, 4));
	private VentanaCatalogo ventanaCatalogo;
	private GestorDB gestorDB;

	public VentanaIniciarSesion() {
		this(null, GestorDB.obtenerInstancia());
	}
	
	public VentanaIniciarSesion(VentanaCatalogo ventanaCatalogo, GestorDB gestorDB) {
		super(ventanaCatalogo, "Iniciar sesión", true);
		this.ventanaCatalogo = ventanaCatalogo;
		this.gestorDB = gestorDB;

		//Configuración de la ventana
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setSize(540, 330);
        setResizable(false);
        setTitle("Iniciar Sesion");
        setContentPane(contentPane);

        try {
            setIconImage(ImageIO.read(new File("resources/images/iconoApp.jpg")));
        } catch (IOException e) {
            // TODO: handle exception
            System.out.println("Error al cargar el logo.");
            e.printStackTrace();
        }
        
        //Configuración del panel del logo
        JPanel pLogo = new JPanel();
        pLogo.setBackground(Color.WHITE);
        ImageIcon iconoO = new ImageIcon("resources/images/logo.png");
        Image imagenEscalada = iconoO.getImage().getScaledInstance(180, 90, Image.SCALE_SMOOTH);
        JLabel lbLogo = new JLabel(new ImageIcon(imagenEscalada));
        pLogo.add(lbLogo);
        contentPane.add(pLogo, BorderLayout.NORTH);

        //IA utilizada para que me explique como funciona el GridBadLayout
        JPanel pCentral = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 0, 5, 0);
        
        //Panel correo
        JPanel pCorreo = new JPanel(new GridLayout(2, 1, 0, 5));
        JLabel lbUsuario = new JLabel("Usuario: ", JLabel.LEFT);
        pCorreo.add(lbUsuario);
        JTextField tfUsuario = new JTextField();
        pCorreo.add(tfUsuario);
        
        //Panel contraseña
        JPanel pContraseña = new JPanel(new GridLayout(2, 1, 0, 5));
        JLabel lbContraseña = new JLabel("Contraseña: ", JLabel.LEFT);
        pContraseña.add(lbContraseña);
        JPanel pCampoContraseña = new JPanel(new BorderLayout(5, 0));
        JPasswordField tfContraseña = new JPasswordField();
        //Le asigno ese simbolo al PasswordField para que la contraseña no sea visible
        tfContraseña.setEchoChar('•');
        JButton bMostrarContraseña = new JButton("Mostrar");
        pCampoContraseña.add(tfContraseña, BorderLayout.CENTER);
        pCampoContraseña.add(bMostrarContraseña, BorderLayout.EAST);
        pContraseña.add(pCampoContraseña);

        //Botón para mostrar u ocultar la contraseña
        bMostrarContraseña.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				if (tfContraseña.getEchoChar() == 0) {
					tfContraseña.setEchoChar('•');
					bMostrarContraseña.setText("Mostrar");
				} else {
					//Esto sirve para mostrar el caracter que hay tal cual
					tfContraseña.setEchoChar((char) 0);
					bMostrarContraseña.setText("Ocultar");
				}
			}
		});
        
        //Panel botones
        JPanel pBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        JButton bIniciarSesion = new JButton("Iniciar sesión");
        pBotones.add(bIniciarSesion);
        JButton bCancelar = new JButton("Cancelar");
        pBotones.add(bCancelar);
        
        //Panel crear cuenta
        JPanel pCrearCuenta = new JPanel(new GridLayout(2, 1, 0, 5));
        JLabel lbCrearCuenta = new JLabel("¿No tienes cuenta? ", JLabel.LEFT);
        pCrearCuenta.add(lbCrearCuenta);
        JButton bCrearCuenta = new JButton("Crear cuenta");
        pCrearCuenta.add(bCrearCuenta);
        
        //IA utilizada para que me explique como funciona el GridBadLayout
        gbc.gridy = 0;
        pCentral.add(pCorreo, gbc);
        gbc.gridy = 1;
        pCentral.add(pContraseña, gbc);
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 2, 0);
        pCentral.add(pBotones, gbc);
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 0, 0);
        pCentral.add(pCrearCuenta, gbc);
        contentPane.add(pCentral, BorderLayout.CENTER);

        bIniciarSesion.addActionListener(e -> {
            if (gestorDB.comprobarCredenciales(tfUsuario.getText(),
                    new String(tfContraseña.getPassword()))) {
                ventanaCatalogo.iniciarSesion(gestorDB.obtenerUsuario(tfUsuario.getText()));
                dispose();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Usuario o contraseña incorrectos");
            }
        });
        
        //ActionListener Crear cuenta
        bCrearCuenta.addActionListener(new ActionListener() {
			
			@Override
			public void actionPerformed(ActionEvent e) {
				dispose();
				VentanaCrearCuenta ventana = new VentanaCrearCuenta(ventanaCatalogo, gestorDB);
				ventana.setVisible(true);
			}
		});
        
        //ActionListener Cancelar
        bCancelar.addActionListener(new ActionListener() {
			
			@Override
			public void actionPerformed(ActionEvent e) {
				dispose();
			}
		});
        
		setLocationRelativeTo(ventanaCatalogo);
	}

	public static void main(String[] args) {
		VentanaIniciarSesion ventana = new VentanaIniciarSesion(null, GestorDB.obtenerInstancia());
        ventana.setVisible(true);
	}
}
