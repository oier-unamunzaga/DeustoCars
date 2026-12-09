package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import domain.Solicitud;
import domain.Solicitud.EstadoSolicitud;
import domain.Usuario;
import domain.Vehiculo;
import domain.Vehiculo.Estado;
import domain.Vehiculo.Marca;
import domain.Vehiculo.Tipo;

public class GestorDB {

	//Base de datos SQLite que se guardará dentro de resources/db.
	private static final String BBDD = "resources/db/deustocars.db";
	protected static final String CONNECTION_STRING = "jdbc:sqlite:" + BBDD;
	private static GestorDB instancia;

	// Instancia compartida creada desde mainCatalogo para que las ventanas
	// utilicen la misma configuracion de la base de datos.
	public static void establecerInstancia(GestorDB gestorDB) {
		instancia = gestorDB;
	}

	public static GestorDB obtenerInstancia() {
		if (instancia == null) {
			instancia = new GestorDB();
		}
		return instancia;
	}

	//METODOS PRINCIPALES DE LA  BBDD
	public void crearBBDD() {
		String sqlUsuario = "CREATE TABLE IF NOT EXISTS USUARIO ("
				+ "ID INTEGER PRIMARY KEY AUTOINCREMENT, "
				+ "NOMBRE TEXT NOT NULL, "
				+ "APELLIDO TEXT NOT NULL, "
				+ "EDAD INTEGER NOT NULL, "
				+ "USERNAME TEXT NOT NULL UNIQUE, "
				+ "EMAIL TEXT NOT NULL, "
				+ "CONTRASEÑA TEXT NOT NULL)";
		
		String sqlVehiculo = "CREATE TABLE IF NOT EXISTS VEHICULO ("
				+ "ID INTEGER PRIMARY KEY AUTOINCREMENT, "
				+ "MARCA TEXT NOT NULL, "
				+ "MODELO TEXT NOT NULL, "
				+ "ANIO INTEGER NOT NULL, "
				+ "PRECIO DOUBLE NOT NULL, "
				+ "ESTADO TEXT NOT NULL, "
				+ "TIPO TEXT NOT NULL, "
				+ "MATRICULA TEXT UNIQUE, "
				+ "KM INTEGER, "
				+ "ID_USUARIO INTEGER NOT NULL, "
				+ "FOREIGN KEY (ID_USUARIO) REFERENCES USUARIO(ID))";
		
		String sqlSolicitud = "CREATE TABLE IF NOT EXISTS SOLICITUD ("
				+ "ID INTEGER PRIMARY KEY AUTOINCREMENT, "
				+ "ID_VEHICULO INTEGER NOT NULL, "
				+ "ID_USUARIO INTEGER NOT NULL, "
				+ "FECHA TEXT NOT NULL, "
				+ "ESTADO TEXT NOT NULL, "
				+ "FOREIGN KEY (ID_VEHICULO) REFERENCES VEHICULO(ID), "
				+ "FOREIGN KEY (ID_USUARIO) REFERENCES USUARIO(ID))";
		
		//IAG (herramienta: Claude)
		//ADAPTADO: tabla FAVORITO generada con Claude con la misma forma que las demás tablas
		String sqlFavorito = "CREATE TABLE IF NOT EXISTS FAVORITO ("
				+ "ID_USUARIO INTEGER NOT NULL, "
				+ "ID_VEHICULO INTEGER NOT NULL, "
				+ "PRIMARY KEY (ID_USUARIO, ID_VEHICULO), "
				+ "FOREIGN KEY (ID_USUARIO) REFERENCES USUARIO(ID), "
				+ "FOREIGN KEY (ID_VEHICULO) REFERENCES VEHICULO(ID))";
		
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				PreparedStatement pstmtUsuario = con.prepareStatement(sqlUsuario);
				PreparedStatement pstmtVehiculo = con.prepareStatement(sqlVehiculo);
				PreparedStatement pstmtSolicitud = con.prepareStatement(sqlSolicitud);
				PreparedStatement pstmtFavorito = con.prepareStatement(sqlFavorito)) {
			pstmtUsuario.executeUpdate();
			pstmtVehiculo.executeUpdate();
			pstmtSolicitud.executeUpdate();
			pstmtFavorito.executeUpdate();
			System.out.println("[DB] Se ha creado correctamente la tabla USUARIO");
			System.out.println("[DB] Se ha creado correctamente la tabla VEHICULO");
			System.out.println("[DB] Se ha creado correctamente la tabla SOLICITUD");
			System.out.println("[DB] Se ha creado correctamente la tabla FAVORITO");
			System.out.println("[DB] Se ha creado correctamente la BBDD");
		} catch (SQLException e) {
			// TODO: handle exception
			System.err.format("[DB] Error al crear las tablas: %s\n", e.getMessage());
		}
		
	}
	
	public void borrarBBDD() {
		String sqlUsuario = "DROP TABLE IF EXISTS USUARIO";
		String sqlVehiculo = "DROP TABLE IF EXISTS VEHICULO";
		String sqlSolicitud = "DROP TABLE IF EXISTS SOLICITUD";
		String sqlFavorito = "DROP TABLE IF EXISTS FAVORITO";
		
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				PreparedStatement pstmtUsuario = con.prepareStatement(sqlUsuario);
				PreparedStatement pstmtVehiculo = con.prepareStatement(sqlVehiculo);
				PreparedStatement pstmtSolicitud = con.prepareStatement(sqlSolicitud);
				PreparedStatement pstmtFavorito = con.prepareStatement(sqlFavorito)) {
			
			pstmtFavorito.executeUpdate();
			System.out.println("[DB] Se ha borrado correctamente la tabla FAVORITO");
			pstmtUsuario.executeUpdate();
			System.out.println("[DB] Se ha borrado correctamente la tabla USUARIO");
			pstmtVehiculo.executeUpdate();
			System.out.println("[DB] Se ha borrado correctamente la tabla VEHICULO");
			pstmtSolicitud.executeUpdate();
			System.out.println("[DB] Se ha borrado correctamente la tabla SOLICITUD");
			
			System.out.println("[DB] Se ha borrado correctamente la BBDD");
			
		} catch (SQLException e) {
			// TODO: handle exception
			System.err.format("[DB] Error al borrar las tablas: %s\n", e.getMessage());
		}
		
	}
	
	//METODOS DE LOS VEHICULOS
		//Al crear un anuncio
	public boolean guardarVehiculo(Vehiculo v) {
		String sql = "INSERT INTO VEHICULO (MARCA, MODELO, ANIO, PRECIO, ESTADO, TIPO, MATRICULA, KM, ID_USUARIO) "
				+ "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
		
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				PreparedStatement pstmt = con.prepareStatement(sql)) {
			pstmt.setString(1, v.getMarca().name());
			pstmt.setString(2, v.getModelo());
			pstmt.setInt(3, v.getAnio());
			pstmt.setDouble(4, v.getPrecio());
			pstmt.setString(5, v.getEstado().name());
			pstmt.setString(6, v.getTipo().name());
			pstmt.setString(7, v.getMatricula());
			pstmt.setInt(8, v.getKm());
			pstmt.setInt(9, v.getUsuario().getId());
			
			if (pstmt.executeUpdate() != 1) {
				System.err.println("[VEHICULO] No se ha insertado correctamente el vehiculo");
				return false;
			} else {
				//Le añadimos el valor del ID al vehiculo una vez añadido a la BBDD
				//ya que al ser autoincremental se tiene que crear desde la BBDD
				//para eso tenemos que hacer un SELECT del ultimo ID generado por la BBDD
				String sqlID = "SELECT last_insert_rowid()";
				try (PreparedStatement pstmtID = con.prepareStatement(sqlID)) {
					ResultSet resultado = pstmtID.executeQuery();
					if (resultado.next()) {
						int idGenerado = resultado.getInt(1);
						v.setId(idGenerado);
						System.out.println("[VEHICULO] ID añadido correctamente al objeto vehiculo");
						System.out.format("[VEHICULO] Se ha insertado correctamente el vehiculo con ID: %d\n", v.getId());
					}
				} catch (SQLException e) {
					// TODO: handle exception
					System.err.format("[VEHICULO] Error al insertar el ID: %s\n", e.getMessage());
					return false;
				}
			}
			return true;
			
		} catch (SQLException e) {
			// TODO: handle exception
			System.err.format("[VEHICULO] Error al insertar el vehiculo: %s\n", e.getMessage());
			return false;
		}
	}
		//Al crear un anuncio
	public boolean existeMatricula(String matricula) {
		String sql = "SELECT COUNT(*) FROM VEHICULO WHERE MATRICULA = ?";
		
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				PreparedStatement pstmt = con.prepareStatement(sql)) {
			
			pstmt.setString(1, matricula);
			
			ResultSet rs = pstmt.executeQuery();
			
			return rs.next() && rs.getInt(1) > 0;
		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
			return false;
		}
	}
		//Al vender un vehiculo o al editar algun dato del anuncio
	public void actualizarVehiculo(Vehiculo v) {
		String sql = "UPDATE VEHICULO SET PRECIO = ?, ESTADO = ?, ID_USUARIO = ? WHERE ID = ?";

	    try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
	         PreparedStatement pstmt = con.prepareStatement(sql)) {

	    	//Actualizamos los valores que pueden cambiar
	        pstmt.setDouble(1, v.getPrecio());
	        pstmt.setString(2, v.getEstado().name());
	        pstmt.setInt(3, v.getUsuario().getId());
	        //Pasandole el ID correspondiente
	        pstmt.setInt(4, v.getId());

	        if (pstmt.executeUpdate() == 1) {
	        	System.out.println("[VEHICULO] Se ha actualizado correctamente el vehiculo con ID: " + v.getId());
	        } else {
	        	System.out.println("[VEHICULO] No se ha encontrado el vehiculo con ID: " + v.getId());
	        }

	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	}
		//Obtiene solamente los vehiculos publicados por un usuario.
	public List<Vehiculo> obtenerVehiculosPorUsuario(int idUsuario) {
		List<Vehiculo> vehiculos = new ArrayList<Vehiculo>();
		String sql = "SELECT * FROM VEHICULO WHERE ID_USUARIO = ?";

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				PreparedStatement pstmt = con.prepareStatement(sql)) {
			pstmt.setInt(1, idUsuario);
			ResultSet rs = pstmt.executeQuery();

			while (rs.next()) {
				Usuario usuario = obtenerUsuarioPorId(rs.getInt("ID_USUARIO"));
				Vehiculo v = new Vehiculo(Marca.valueOf(rs.getString("MARCA")),
						rs.getString("MODELO"),
						rs.getInt("ANIO"),
						rs.getDouble("PRECIO"),
						Estado.valueOf(rs.getString("ESTADO")),
						Tipo.valueOf(rs.getString("TIPO")),
						rs.getString("MATRICULA"),
						rs.getInt("KM"),
						usuario);
				v.setId(rs.getInt("ID"));
				vehiculos.add(v);
			}
		} catch (SQLException e) {
			System.err.format("[VEHICULO] Error al obtener los vehiculos del usuario: %s\n", e.getMessage());
		}
		return vehiculos;
	}
		// Elimina un vehiculo utilizando su ID.
	public boolean eliminarVehiculo(Vehiculo v) {
		String sqlFavoritos = "DELETE FROM FAVORITO WHERE ID_VEHICULO = ?";
		String sqlSolicitudes = "DELETE FROM SOLICITUD WHERE ID_VEHICULO = ?";
		String sqlVehiculo = "DELETE FROM VEHICULO WHERE ID = ?";

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				PreparedStatement pstmtFavoritos = con.prepareStatement(sqlFavoritos);
				PreparedStatement pstmtSolicitudes = con.prepareStatement(sqlSolicitudes);
				PreparedStatement pstmtVehiculo = con.prepareStatement(sqlVehiculo)) {
			con.setAutoCommit(false);

			pstmtFavoritos.setInt(1, v.getId());
			pstmtFavoritos.executeUpdate();
			pstmtSolicitudes.setInt(1, v.getId());
			pstmtSolicitudes.executeUpdate();
			pstmtVehiculo.setInt(1, v.getId());
			boolean eliminado = pstmtVehiculo.executeUpdate() == 1;

			if (eliminado) {
				con.commit();
				System.out.println("[VEHICULO] Se ha eliminado correctamente el vehiculo con ID: " + v.getId());
			} else {
				con.rollback();
				System.out.println("[VEHICULO] No se ha encontrado el vehiculo con ID: " + v.getId());
			}
			return eliminado;
		} catch (SQLException e) {
			System.err.println("[VEHICULO] Error al eliminar el vehiculo: " + e.getMessage());
			return false;
		}
	}

		//Al abrir el catalogo
	public List<Vehiculo> getVehiculos() {
		List<Vehiculo> vehiculos = new ArrayList<Vehiculo>();
		String sql = "SELECT * FROM VEHICULO";

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				PreparedStatement pstmt = con.prepareStatement(sql)) {
			ResultSet rs = pstmt.executeQuery();

			while (rs.next()) {
				//El dueño se recupera a partir de su ID
				Usuario usuario = getUsuarioById(rs.getInt("ID_USUARIO"));

				Vehiculo v = new Vehiculo(Marca.valueOf(rs.getString("MARCA")),
						rs.getString("MODELO"),
						rs.getInt("ANIO"),
						rs.getDouble("PRECIO"),
						Estado.valueOf(rs.getString("ESTADO")),
						Tipo.valueOf(rs.getString("TIPO")),
						rs.getString("MATRICULA"),
						rs.getInt("KM"),
						usuario);
				v.setId(rs.getInt("ID"));
				vehiculos.add(v);
			}

			rs.close();
		} catch (SQLException e) {
			System.err.format("[VEHICULO] Error al recuperar los vehiculos: %s\n", e.getMessage());
		}

		return vehiculos;
	}

	//METODOS DE LOS USUARIOS
		//Al crear cuenta
	public void guardarUsuario(Usuario u) {
		String sql = "INSERT INTO USUARIO (NOMBRE, APELLIDO, EDAD, USERNAME, EMAIL, CONTRASEÑA) "
				+ "VALUES (?, ?, ?, ?, ?, ?)";
		
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				PreparedStatement pstmt = con.prepareStatement(sql)) {
			pstmt.setString(1, u.getNombre());
			pstmt.setString(2, u.getApellido());
			pstmt.setInt(3, u.getEdad());
			pstmt.setString(4, u.getUsername());
			pstmt.setString(5, u.getEmail());
			pstmt.setString(6, u.getContraseña());
			
			if (pstmt.executeUpdate() != 1) {
				System.err.println("[USUARIO] No se ha insertado correctamente el usuario");
			} else {
				String sqlID = "SELECT last_insert_rowid()";
				try (PreparedStatement pstmtID = con.prepareStatement(sqlID)) {
					ResultSet rs = pstmtID.executeQuery();
					if (rs.next()) {
						int idGenerado = rs.getInt(1);
						u.setId(idGenerado);
						System.out.println("[USUARIO] ID añadido correctamente al objeto usuario");
						System.out.format("[USUARIO] Se ha insertado correctamente el usuario con ID: %d\n", u.getId());
					}
				} catch (SQLException e) {
					// TODO: handle exception
					System.err.format("[USUARIO] Error al insertar el ID: %s\n", e.getMessage());
				}
			}
			
		} catch (SQLException e) {
			// TODO: handle exception
			System.err.format("[USUARIO] Error al insertar el usuario: %s\n", e.getMessage());
		}
	}
		//Al crear cuenta
	public boolean existeUsuario(String username) {
		String sql = "SELECT COUNT(*) FROM USUARIO WHERE USERNAME = ?";
		
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				PreparedStatement pstmt = con.prepareStatement(sql)) {
			pstmt.setString(1, username);
			
			ResultSet rs = pstmt.executeQuery();
			
			return rs.next() && rs.getInt(1) > 0; //Si hay otro devuelve true si no lo hay false
			
		} catch (SQLException e) {
			// TODO: handle exception
			e.printStackTrace();
			return false;
		}
	}
		//Al iniciar sesion
	public boolean comprobarCredenciales(String usuario, String contraseña) {
	    String sql = "SELECT ID FROM USUARIO "
	               + "WHERE USERNAME = ? AND CONTRASEÑA = ?";

	    try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
	         PreparedStatement pstmt = con.prepareStatement(sql)) {

	        pstmt.setString(1, usuario);
	        pstmt.setString(2, contraseña);

	        try (ResultSet rs = pstmt.executeQuery()) {
	            return rs.next(); //Si existe usuario devuelve true si no false
	        }

	    } catch (SQLException e) {
	        System.err.println("[USUARIO] Error al comprobar credenciales: " + e.getMessage());
	        return false;
	    }
	}
	
	//FAVORITOS
	public boolean anadirFavorito(Usuario u, Vehiculo v) {
		String sql = "INSERT INTO FAVORITO (ID_USUARIO, ID_VEHICULO) VALUES (?, ?)";

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				PreparedStatement pstmt = con.prepareStatement(sql)) {
			pstmt.setInt(1, u.getId());
			pstmt.setInt(2, v.getId());
			pstmt.executeUpdate();
			return true;
		} catch (SQLException e) {
			System.err.println("[FAVORITO] Error al añadir el favorito: " + e.getMessage());
			return false;
		}
	}

	public boolean quitarFavorito(Usuario u, Vehiculo v) {
		String sql = "DELETE FROM FAVORITO WHERE ID_USUARIO = ? AND ID_VEHICULO = ?";

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				PreparedStatement pstmt = con.prepareStatement(sql)) {
			pstmt.setInt(1, u.getId());
			pstmt.setInt(2, v.getId());
			pstmt.executeUpdate();
			return true;
		} catch (SQLException e) {
			System.err.println("[FAVORITO] Error al quitar el favorito: " + e.getMessage());
			return false;
		}
	}

	public List<Vehiculo> obtenerFavoritos(Usuario u) {
		List<Vehiculo> lFavoritos = new ArrayList<>();
		String sql = "SELECT ID_VEHICULO FROM FAVORITO WHERE ID_USUARIO = ?";

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				PreparedStatement pstmt = con.prepareStatement(sql)) {
			pstmt.setInt(1, u.getId());
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				//Por cada id de vehículo favorito, cargamos el vehículo completo
				Vehiculo v = obtenerVehiculo(rs.getInt("ID_VEHICULO"));
				if (v != null) {
					lFavoritos.add(v);
				}
			}
		} catch (SQLException e) {
			System.err.println("[FAVORITO] Error al obtener los favoritos: " + e.getMessage());
		}
		return lFavoritos;
	}

	//SOLICITUDES
	public boolean guardarSolicitud(Solicitud s) {
		String sql = "INSERT INTO SOLICITUD (ID_VEHICULO, ID_USUARIO, FECHA, ESTADO) VALUES (?, ?, ?, ?)";

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				PreparedStatement pstmt = con.prepareStatement(sql)) {
			pstmt.setInt(1, s.getVehiculo().getId());
			pstmt.setInt(2, s.getComprador().getId());
			pstmt.setString(3, s.getFecha());
			pstmt.setString(4, s.getEstado().name()); //El enum se guarda como texto
			pstmt.executeUpdate();
			return true;
		} catch (SQLException e) {
			System.err.println("[SOLICITUD] Error al guardar la solicitud: " + e.getMessage());
			return false;
		}
	}

	//Mis solicitudes
	public List<Solicitud> obtenerSolicitudesRealizadas(Usuario comprador) {
		String sql = "SELECT ID, ID_VEHICULO, ID_USUARIO, FECHA, ESTADO FROM SOLICITUD WHERE ID_USUARIO = ?";
		return obtenerSolicitudes(sql, comprador.getId());
	}

	//Solicitudes recibidas
	public List<Solicitud> obtenerSolicitudesRecibidas(Usuario vendedor) {
		String sql = "SELECT ID, ID_VEHICULO, ID_USUARIO, FECHA, ESTADO FROM SOLICITUD "
				+ "WHERE ID_VEHICULO IN (SELECT ID FROM VEHICULO WHERE ID_USUARIO = ?)";
		return obtenerSolicitudes(sql, vendedor.getId());
	}

	//Ejecuta la consulta de solicitudes 
	private List<Solicitud> obtenerSolicitudes(String sql, int idUsuario) {
		List<Solicitud> lSolicitudes = new ArrayList<>();

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				PreparedStatement pstmt = con.prepareStatement(sql)) {
			pstmt.setInt(1, idUsuario);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Vehiculo v = obtenerVehiculo(rs.getInt("ID_VEHICULO"));
				Usuario comprador = obtenerUsuarioPorId(rs.getInt("ID_USUARIO"));
				EstadoSolicitud estado = EstadoSolicitud.valueOf(rs.getString("ESTADO")); //Texto -> enum
				Solicitud s = new Solicitud(v, comprador, rs.getString("FECHA"), estado);
				s.setId(rs.getInt("ID"));
				lSolicitudes.add(s);
			}
		} catch (SQLException e) {
			System.err.println("[SOLICITUD] Error al obtener las solicitudes: " + e.getMessage());
		}
		return lSolicitudes;
	}

	public boolean actualizarEstadoSolicitud(Solicitud s) {
		String sql = "UPDATE SOLICITUD SET ESTADO = ? WHERE ID = ?";

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				PreparedStatement pstmt = con.prepareStatement(sql)) {
			pstmt.setString(1, s.getEstado().name());
			pstmt.setInt(2, s.getId());
			pstmt.executeUpdate();
			return true;
		} catch (SQLException e) {
			System.err.println("[SOLICITUD] Error al actualizar la solicitud: " + e.getMessage());
			return false;
		}
	}

	//Al vender un coche, el resto de solicitudes pendientes de ese coche se rechazan
	public void rechazarSolicitudesPendientes(Vehiculo v) {
		String sql = "UPDATE SOLICITUD SET ESTADO = ? WHERE ID_VEHICULO = ? AND ESTADO = ?";

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				PreparedStatement pstmt = con.prepareStatement(sql)) {
			pstmt.setString(1, EstadoSolicitud.RECHADADA.name());
			pstmt.setInt(2, v.getId());
			pstmt.setString(3, EstadoSolicitud.PENDIENTE.name());
			pstmt.executeUpdate();
		} catch (SQLException e) {
			System.err.println("[SOLICITUD] Error al rechazar las solicitudes: " + e.getMessage());
		}
	}

	//VEHICULOS Y USUARIOS
	public Vehiculo obtenerVehiculo(int id) {
		String sql = "SELECT ID, MARCA, MODELO, ANIO, PRECIO, ESTADO, TIPO, MATRICULA, KM, ID_USUARIO FROM VEHICULO WHERE ID = ?";

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				PreparedStatement pstmt = con.prepareStatement(sql)) {
			pstmt.setInt(1, id);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				Usuario duenio = obtenerUsuarioPorId(rs.getInt("ID_USUARIO"));
				Vehiculo v = new Vehiculo(Marca.valueOf(rs.getString("MARCA")), rs.getString("MODELO"),
						rs.getInt("ANIO"), rs.getDouble("PRECIO"), Estado.valueOf(rs.getString("ESTADO")),
						Tipo.valueOf(rs.getString("TIPO")), rs.getString("MATRICULA"), rs.getInt("KM"), duenio);
				v.setId(rs.getInt("ID"));
				return v;
			}
		} catch (SQLException e) {
			System.err.println("[VEHICULO] Error al obtener el vehículo: " + e.getMessage());
		}
		return null; 
	}

	public Usuario obtenerUsuarioPorId(int id) {
		String sql = "SELECT ID, NOMBRE, APELLIDO, EDAD, USERNAME, EMAIL, CONTRASEÑA FROM USUARIO WHERE ID = ?";

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				PreparedStatement pstmt = con.prepareStatement(sql)) {
			pstmt.setInt(1, id);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				Usuario u = new Usuario(rs.getString("NOMBRE"), rs.getString("APELLIDO"), rs.getInt("EDAD"),
						rs.getString("USERNAME"), rs.getString("EMAIL"), rs.getString("CONTRASEÑA"));
				u.setId(rs.getInt("ID"));
				return u;
			}
		} catch (SQLException e) {
			System.err.println("[USUARIO] Error al obtener el usuario: " + e.getMessage());
		}
		return null;
	}

	public Usuario obtenerUsuario(String username) {
		String sql = "SELECT ID FROM USUARIO WHERE USERNAME = ?";

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				PreparedStatement pstmt = con.prepareStatement(sql)) {
			pstmt.setString(1, username);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				return obtenerUsuarioPorId(rs.getInt("ID"));
			}
		} catch (SQLException e) {
			System.err.println("[USUARIO] Error al obtener el usuario: " + e.getMessage());
		}
		return null;
	}

	//Editar datos
	public boolean actualizarDatosUsuario(Usuario u) {
		String sql = "UPDATE USUARIO SET USERNAME = ?, EMAIL = ? WHERE ID = ?";

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				PreparedStatement pstmt = con.prepareStatement(sql)) {
			pstmt.setString(1, u.getUsername());
			pstmt.setString(2, u.getEmail());
			pstmt.setInt(3, u.getId());
			pstmt.executeUpdate();
			return true;
		} catch (SQLException e) {
			System.err.println("[USUARIO] Error al actualizar el usuario: " + e.getMessage());
			return false;
		}
		}

	public Usuario getUsuarioById(int id) {
		return obtenerUsuarioPorId(id);
	}

	public static void main(String[] args) {
		//Al conectar por primera vez, SQLite crea el archivo de la base de datos.
		GestorDB gestorDB = new GestorDB();
		gestorDB.crearBBDD();
		Usuario u1 = new Usuario("Oier", "Unamunzaga", 20, "Oier.Unamunzaga", "oier.unamunzaga@gmail.com", "Oier2006");
		gestorDB.guardarUsuario(u1);
		Usuario u2 = new Usuario("Adrian", "Camara", 20, "Adrian.Camara", "Adrian.Camara@gmail.com", "Adrian");
		gestorDB.guardarUsuario(u2);
		Vehiculo v1 = new Vehiculo(Marca.BMW, "X6", 2022, 65000, Estado.EN_VENTA, Tipo.HIBRIDO, "1111AAA", 42000, u2);
		Vehiculo v2 = new Vehiculo(Marca.MASERATI, "Grecale", 2018, 90000, Estado.EN_VENTA, Tipo.HIBRIDO, "2222BBB", 67000, u1);
		Vehiculo v3 = new Vehiculo(Marca.MAZDA, "3", 2025, 20000, Estado.EN_VENTA, Tipo.GASOLINA, "3333CCC", 11000, u1);
		gestorDB.guardarVehiculo(v1);
		gestorDB.guardarVehiculo(v2);
		gestorDB.guardarVehiculo(v3);
	}

}
