package domain;

public class Usuario {
	    private int id;
	    private String nombreCompleto;
	    private String username;
	    private String email;
	    private String contrasena;

	    public Usuario(String nombre, String apellido, int edad,String nomUsuario, String email,String contrasena) {
	        this.id = id;
	        this.nombreCompleto = nombreCompleto;
	        this.username = username;
	        this.email = email;
	        this.contrasena= contrasena;
	    }

	    public int getId() { 
	    	return id; 
	    }
	    public String getNombreCompleto() { 
	    	return nombreCompleto; 
	    }
	    public String getUsername() { 
	    	return username; 
	    }
	    public String getEmail() { 
	    	return email; 
	    }

		public String getContrasena() {
			return contrasena;
		}
	}
