package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JOptionPane;
import javax.swing.JTextField;

import db.GestorDB;
import domain.Usuario;

public class VentanaCrearCuenta extends JDialog {

    private static final long serialVersionUID = 1L;

    // MODIFICACIÓN: se reduce la separación entre el logo y el contenido.
    private JPanel contentPane = new JPanel(new BorderLayout(0, 3));
    private VentanaCatalogo ventanaCatalogo;
    private GestorDB gestorDB;

    public VentanaCrearCuenta() {
        this(null, GestorDB.obtenerInstancia());
    }

    public VentanaCrearCuenta(VentanaCatalogo ventanaCatalogo, GestorDB gestorDB) {
		super(ventanaCatalogo, "Registrarse", true);
		this.ventanaCatalogo = ventanaCatalogo;
		this.gestorDB = gestorDB;

        //Configuración de la ventana
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        // MODIFICACIÓN: se adapta la altura de la ventana al contenido real.
        setSize(540, 380);
        // setLocationRelativeTo(La ventana principal);
        setResizable(false);
        setTitle("Registrarse");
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

        //Panel Nombre y Apellido
        JPanel nYa = new JPanel(new GridLayout(1, 2, 20, 0));

        //Panel nombre
        JPanel pNombre = new JPanel(new GridLayout(2, 1, 0, 5));
        JLabel lbNombre = new JLabel("Nombre:", JLabel.LEFT);
        pNombre.add(lbNombre);
        JTextField tfNombre = new JTextField();
        pNombre.add(tfNombre);

        //Panel apellido
        JPanel pApellido = new JPanel(new GridLayout(2, 1, 0, 5));
        JLabel lbApellido = new JLabel("Apellido:", JLabel.LEFT);
        pApellido.add(lbApellido);
        JTextField tfApellido = new JTextField();
        pApellido.add(tfApellido);

        nYa.add(pNombre);
        nYa.add(pApellido);

        //Panel usuario y edad
        JPanel uYEdad = new JPanel(new GridLayout(1, 2, 20, 0));
        JPanel pUsuario = new JPanel(new GridLayout(2, 1, 0, 5));
        pUsuario.add(new JLabel("Usuario:", JLabel.LEFT));
        JTextField tfUsuario = new JTextField();
        pUsuario.add(tfUsuario);
        JPanel pEdad = new JPanel(new GridLayout(2, 1, 0, 5));
        pEdad.add(new JLabel("Edad:", JLabel.LEFT));
        JTextField tfEdad = new JTextField();
        pEdad.add(tfEdad);
        uYEdad.add(pUsuario);
        uYEdad.add(pEdad);

        //Panel correo
        JPanel pCorreo = new JPanel(new GridLayout(2, 1, 0, 5));
        JLabel lbCorreo = new JLabel("Correo electrónico:", JLabel.LEFT);
        pCorreo.add(lbCorreo);
        JTextField tfCorreo = new JTextField();
        pCorreo.add(tfCorreo);

        //Panel contraseña
        JPanel pContraseña = new JPanel(new GridLayout(2, 1, 0, 5));
        JLabel lbContraseña = new JLabel("Contraseña (mínimo 8 dígitos):", JLabel.LEFT);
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
        JButton bRegistro = new JButton("Confirmar registro");
        pBotones.add(bRegistro);
        JButton bCancelar = new JButton("Cancelar");
        pBotones.add(bCancelar);

        //Panel iniciar sesión
        JPanel pIniciarSesion = new JPanel(new GridLayout(2, 1, 0, 5));
        JLabel lbIniciarSesion = new JLabel("¿Ya tienes una cuenta?", JLabel.LEFT);
        pIniciarSesion.add(lbIniciarSesion);
        JButton bIniciarSesion = new JButton("Iniciar sesión");
        pIniciarSesion.add(bIniciarSesion);

        //IA utilizada para que me explique como funciona el GridBadLayout
        gbc.gridy = 0;
        pCentral.add(nYa, gbc);
        gbc.gridy = 1;
        pCentral.add(uYEdad, gbc);
        gbc.gridy = 2;
        pCentral.add(pCorreo, gbc);
        gbc.gridy = 3;
        pCentral.add(pContraseña, gbc);
        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 2, 0);
        pCentral.add(pBotones, gbc);
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 0, 0);
        pCentral.add(pIniciarSesion, gbc); 

        contentPane.add(pCentral, BorderLayout.CENTER);

        bRegistro.addActionListener(e -> {
            try {
                String usuario = tfUsuario.getText().trim();
                int edad = Integer.parseInt(tfEdad.getText().trim());
                String contraseña = new String(tfContraseña.getPassword());

                if (gestorDB.existeUsuario(usuario)) {
                    JOptionPane.showMessageDialog(this,
                            "Ese usuario ya existe.");
                    return;
                }

                String errores = Usuario.obtenerErroresContrasena(contraseña);
                if (!errores.isEmpty()) {
                    JOptionPane.showMessageDialog(this,
                            "La contraseña debe:\n" + errores);
                    return;
                }

                Usuario nuevoUsuario = new Usuario(tfNombre.getText(),
                        tfApellido.getText(), edad, usuario,
                        tfCorreo.getText(), contraseña);
                gestorDB.guardarUsuario(nuevoUsuario);
                if (ventanaCatalogo != null) {
                    ventanaCatalogo.iniciarSesion(nuevoUsuario);
                }
                dispose();
            } catch (NumberFormatException excepcion) {
                JOptionPane.showMessageDialog(this,
                        "La edad debe ser un número entero.");
            }
        });
        
        //ActionListener Iniciar sesion
        bIniciarSesion.addActionListener(new ActionListener() {
			
			@Override
			public void actionPerformed(ActionEvent e) {
				dispose();
				VentanaIniciarSesion ventana = new VentanaIniciarSesion(ventanaCatalogo, gestorDB);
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
        VentanaCrearCuenta ventana = new VentanaCrearCuenta(null, GestorDB.obtenerInstancia());
        ventana.setVisible(true);
    }
}
