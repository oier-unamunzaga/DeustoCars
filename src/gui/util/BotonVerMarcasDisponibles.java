package gui.util;

import java.awt.Window;
import java.util.function.Consumer;
import javax.swing.JButton;
import javax.swing.SwingUtilities;
import domain.Vehiculo.Marca;

public class BotonVerMarcasDisponibles extends JButton {
	private static final long serialVersionUID = 1L;
	public BotonVerMarcasDisponibles() { 
		this(null);
	} 
	//Le ponemos nombre al boton con el super y hacemos que cuando lo pulses se cree la ventana del carrusel. 
	public BotonVerMarcasDisponibles(Consumer<Marca> alSeleccionarMarca) {
		super("Ver marcas disponibles"); 
		// Cambios realizados con IA
		addActionListener(e -> { 
			Window padre = SwingUtilities.getWindowAncestor(this);
			CarruselMarcasVehiculosDisponibles carrusel = new CarruselMarcasVehiculosDisponibles(padre, alSeleccionarMarca);
			carrusel.setVisible(true);
		}); 
	} 
}