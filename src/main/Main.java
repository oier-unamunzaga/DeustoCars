package main;

import db.GestorDB;
import domain.Solicitud;
import domain.Solicitud.EstadoSolicitud;
import domain.Usuario;
import domain.Vehiculo;
import domain.Vehiculo.Estado;
import domain.Vehiculo.Marca;
import domain.Vehiculo.Tipo;
import gui.VentanaBienvenida;

import java.util.ArrayList;
import java.util.List;

public class Main {

	public static void main(String[] args) {
		GestorDB gestorDB = new GestorDB();
		GestorDB.establecerInstancia(gestorDB);
		gestorDB.crearBBDD();

		// Solo se insertan una vez para no duplicar los datos en cada ejecucion.
		if (!gestorDB.existeUsuario("prueba.usuario.01")) {
			guardarDatosPrueba(gestorDB);
			probarFuncionesGestor(gestorDB);
		}

		VentanaBienvenida ventana = new VentanaBienvenida(gestorDB);
		ventana.setVisible(true);
	}

	//Datos de prueba generados con IA
	private static void guardarDatosPrueba(GestorDB gestorDB) {
		List<Usuario> usuarios = new ArrayList<>();
		Marca[] marcas = Marca.values();
		Tipo[] tipos = Tipo.values();

		// Se crean 10 usuarios con entre 0 y 10 vehiculos cada uno.
		for (int i = 0; i < 10; i++) {
			String numero = String.format("%02d", i + 1);
			Usuario usuario = new Usuario(
					"Usuario" + numero,
					"Prueba",
					20 + i,
					"prueba.usuario." + numero,
					"usuario" + numero + "@deustocars.es",
					"Prueba2026A!");
			gestorDB.guardarUsuario(usuario);
			usuarios.add(usuario);

			int cantidadVehiculos = (i == 9) ? 10 : i;
			for (int j = 0; j < cantidadVehiculos; j++) {
				int numeroCoche = (i * 10) + j;
				Vehiculo vehiculo = new Vehiculo(
						marcas[numeroCoche % marcas.length],
						"Modelo " + numeroCoche,
						2018 + (j % 8),
						12000 + (numeroCoche * 750),
						(j == 0 && i % 3 == 0) ? Estado.VENDIDO : Estado.EN_VENTA,
						tipos[j % tipos.length],
						String.format("%04dAAA", numeroCoche),
						10000 + (numeroCoche * 2500),
						usuario);
				gestorDB.guardarVehiculo(vehiculo);
			}
		}
	}

	private static void probarFuncionesGestor(GestorDB gestorDB) {
		Usuario comprador = gestorDB.obtenerUsuario("prueba.usuario.01");
		Usuario vendedor = gestorDB.obtenerUsuario("prueba.usuario.02");

		if (comprador == null || vendedor == null) {
			return;
		}

		System.out.println("[PRUEBAS] Usuario existe: "
				+ gestorDB.existeUsuario(comprador.getUsername()));
		System.out.println("[PRUEBAS] Credenciales correctas: "
				+ gestorDB.comprobarCredenciales(comprador.getUsername(), "Prueba2026A!"));

		List<Vehiculo> vehiculosVendedor = gestorDB.obtenerVehiculosPorUsuario(vendedor.getId());
		if (vehiculosVendedor.isEmpty()) {
			return;
		}

		Vehiculo vehiculo = vehiculosVendedor.get(0);
		System.out.println("[PRUEBAS] Matricula existe: "
				+ gestorDB.existeMatricula(vehiculo.getMatricula()));
		System.out.println("[PRUEBAS] Vehiculos totales: " + gestorDB.getVehiculos().size());

		gestorDB.anadirFavorito(comprador, vehiculo);
		gestorDB.obtenerFavoritos(comprador);
		gestorDB.quitarFavorito(comprador, vehiculo);

		Solicitud solicitud = new Solicitud(
				vehiculo,
				comprador,
				"09/12/2026",
				EstadoSolicitud.PENDIENTE);
		gestorDB.guardarSolicitud(solicitud);
		gestorDB.obtenerSolicitudesRealizadas(comprador);
		gestorDB.obtenerSolicitudesRecibidas(vendedor);
		solicitud.setEstado(EstadoSolicitud.ACEPTADA);
		gestorDB.actualizarEstadoSolicitud(solicitud);
		gestorDB.rechazarSolicitudesPendientes(vehiculo);
	}

}
