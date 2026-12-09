package gui.util;

import java.awt.Window;

import javax.swing.JButton;
import javax.swing.SwingUtilities;

public class BotonVerMarcasDisponibles extends JButton {

	private static final long serialVersionUID = 1L;
	//Le ponemos nombre al boton con el super y hacemos que cuando lo pulses se cree la ventana del carrusel
	public BotonVerMarcasDisponibles() {
		super("Ver marcas disponibles");
		addActionListener(e -> {
		    // Cambios realizados con IA
		    Window padre = SwingUtilities.getWindowAncestor(this);
		    CarruselMarcasVehiculosDisponibles carrusel =
		            new CarruselMarcasVehiculosDisponibles(padre);
		    carrusel.setVisible(true);
		});
	}
}
