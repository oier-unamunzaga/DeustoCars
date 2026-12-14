package gui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import db.GestorDB;
import domain.Usuario;

public class VentanaEditarDatos extends JDialog {
	private static final long serialVersionUID = 1L; 

	//Paneles
	private JPanel panelDatos, panelBotones;

	//Componentes
	private JLabel lblNuevoUsuario, lblCorreo;
	private JTextField txtNuevoUsuario, txtCorreo;
	private JButton btnGuardar, btnCancelar;

	public VentanaEditarDatos(JDialog padre, Usuario usuario, GestorDB gestorDB, JLabel lblUsuario) {
		super(padre, "Editar datos", true); //true: modal, el perfil se queda bloqueado

		//Propiedades de la ventana
		setBounds(350, 250, 400, 180);
		setLocationRelativeTo(padre);
		setResizable(false);
		//No ponemos EXIT_ON_CLOSE: si no, al cerrar esta ventana se cerraría toda la aplicación.
		setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

		//Creación de paneles
		panelDatos = new JPanel(new GridLayout(2, 2, 5, 5));
		panelBotones = new JPanel(); //FlowLayout por defecto
		add(panelDatos, BorderLayout.CENTER);
		add(panelBotones, BorderLayout.SOUTH);

		//Creación de componentes
		lblNuevoUsuario = new JLabel("Nombre de usuario:");
		txtNuevoUsuario = new JTextField(usuario.getUsername(), 20); //Empieza con los datos actuales
		lblCorreo = new JLabel("Correo electrónico:");
		txtCorreo = new JTextField(usuario.getEmail(), 20);
		btnGuardar = new JButton("Guardar");
		btnCancelar = new JButton("Cancelar");

		panelDatos.add(lblNuevoUsuario);
		panelDatos.add(txtNuevoUsuario);
		panelDatos.add(lblCorreo);
		panelDatos.add(txtCorreo);
		panelBotones.add(btnGuardar);
		panelBotones.add(btnCancelar);

		//Listeners
		btnGuardar.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				String nombre = txtNuevoUsuario.getText();
				String correo = txtCorreo.getText();
				//validar los datos y mostrar mensajes de error comprensibles
				if (nombre.equals("") || correo.equals("")) {
					JOptionPane.showMessageDialog(null, "Rellena todos los campos");
				} else if (nombre.contains(" ")) {
					JOptionPane.showMessageDialog(null, "El nombre de usuario no puede tener espacios");
				} else if (!correo.contains("@") || !correo.contains(".")) {
					JOptionPane.showMessageDialog(null, "El correo no es válido (debe tener @ y un punto)");
				} else if (!nombre.equals(usuario.getUsername()) && gestorDB.existeUsuario(nombre)) {
					JOptionPane.showMessageDialog(null, "Ese nombre de usuario ya lo está usando otra persona");
				} else {
					usuario.setUsername(nombre);
					usuario.setEmail(correo);
					if (gestorDB.actualizarDatosUsuario(usuario)) { //Lo guardamos en la BBDD
						lblUsuario.setText("Sesión iniciada como: " + nombre); //Actualizamos la etiqueta de la VentanaPerfil
						JOptionPane.showMessageDialog(null, "Datos guardados correctamente");
						dispose(); 
					} else {
						JOptionPane.showMessageDialog(null, "No se han podido guardar los datos");
					}
				}
			}
		});

		btnCancelar.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				dispose(); 
			}
		});

		//Al pulsar ENTER en el campo del correo se guarda, igual que al pulsar el botón Guardar
		txtCorreo.addKeyListener(new KeyListener() {

			@Override
			public void keyTyped(KeyEvent e) {
			}

			@Override
			public void keyReleased(KeyEvent e) {
			}

			@Override
			public void keyPressed(KeyEvent e) {
				if (e.getKeyCode() == KeyEvent.VK_ENTER) {
					btnGuardar.doClick();
				}
			}
		});

	}

}