package main;

import db.GestorDB;
import domain.Usuario;
import domain.Vehiculo;
import domain.Vehiculo.Estado;
import domain.Vehiculo.Marca;
import domain.Vehiculo.Tipo;
import gui.VentanaCatalogo;

public class mainCatalogo {

	public static void main(String[] args) {
		GestorDB gestorDB = new GestorDB();
		gestorDB.crearBBDD();

		// solo la primera vez, para tener coches que enseñar
		if (gestorDB.getVehiculos().isEmpty()) {
			guardarDatosPrueba(gestorDB);
		}

		VentanaCatalogo ventana = new VentanaCatalogo(gestorDB);
		ventana.setVisible(true);
	}

	private static void guardarDatosPrueba(GestorDB gestorDB) {
		Usuario usuario = new Usuario("Prueba", "Catalogo", 20, "prueba.catalogo", "prueba@gmail.com", "Prueba2026");
		gestorDB.guardarUsuario(usuario);

		gestorDB.guardarVehiculo(new Vehiculo(Marca.TESLA, "Model 3", 2024, 41000, Estado.EN_VENTA, Tipo.ELECTRICO, "1234ABC", 30000, usuario));
		gestorDB.guardarVehiculo(new Vehiculo(Marca.TOYOTA, "Corolla Hybrid", 2022, 24500, Estado.EN_VENTA, Tipo.HIBRIDO, "1254ABC", 3000, usuario));
		gestorDB.guardarVehiculo(new Vehiculo(Marca.VOLKSWAGEN, "Golf", 2021, 19900, Estado.EN_VENTA, Tipo.GASOLINA, "9012GHI", 20000, usuario));
		gestorDB.guardarVehiculo(new Vehiculo(Marca.BMW, "320i", 2020, 27800, Estado.EN_VENTA, Tipo.GASOLINA, "3456JKL", 12000, usuario));
		gestorDB.guardarVehiculo(new Vehiculo(Marca.HYUNDAI, "Kona EV", 2023, 29950, Estado.EN_VENTA, Tipo.HIBRIDO, "7890MNO", 21000, usuario));
	}

}
