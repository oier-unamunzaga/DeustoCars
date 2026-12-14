package domain;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Vehiculo {
	
	private int id;
    private Marca marca;
    private String modelo;
    private int anio;
    private double precio;
    private Estado estado; //En venta o Vendido
    private Tipo tipo; //Electrico, Hibrido o Gasolina
    private String matricula;
    private int km;
    private Usuario usuario; //Dueño del coche
    
    //Marcas de coche que se pueden vender
    public enum Marca {
    	TOYOTA("Toyota", "resources/images/marcas/toyota.png"),
    	BMW("BMW", "resources/images/marcas/bmw.png"),
    	AUDI("Audi", "resources/images/marcas/audi.png"),
    	RENAULT("Renault", "resources/images/marcas/renault.png"),
    	VOLKSWAGEN("Volkswagen", "resources/images/marcas/volkswagen.png"),
    	HYUNDAI("Hyundai", "resources/images/marcas/hyundai.png"),
    	SEAT("SEAT", "resources/images/marcas/seat.png"),
    	DACIA("Dacia", "resources/images/marcas/dacia.png"),
    	KIA("Kia", "resources/images/marcas/kia.png"),
    	PEUGEOT("Peugeot", "resources/images/marcas/peugeot.png"),
    	MERCEDES_BENZ("Mercedes-Benz", "resources/images/marcas/mercedes.png"),
    	SKODA("Škoda", "resources/images/marcas/skoda.png"),
    	NISSAN("Nissan", "resources/images/marcas/nissan.png"),
    	CITROEN("Citroën", "resources/images/marcas/citroen.png"),
    	FORD("Ford", "resources/images/marcas/ford.png"),
    	CUPRA("CUPRA", "resources/images/marcas/cupra.png"),
    	OPEL("Opel", "resources/images/marcas/opel.png"),
    	BYD("BYD", "resources/images/marcas/byd.png"),
    	MAZDA("Mazda", "resources/images/marcas/mazda.png"),
    	MASERATI("Maserati", "resources/images/marcas/maserati.png"),
    	PORSCHE("Porsche", "resources/images/marcas/porsche.png"),
    	TESLA("Tesla", "resources/images/marcas/tesla.png"),
    	FERRARI("Ferrari", "resources/images/marcas/ferrari.png");

        private final String nombre;
        private final String rutaImagen;

        Marca(String nombre, String rutaImagen) {
            this.nombre = nombre;
            this.rutaImagen = rutaImagen;
        }

        public String getNombre() {
            return nombre;
        }

        public String getRutaImagen() {
            return rutaImagen;
        }

        @Override
        public String toString() {
            return nombre;
        }
    }
    
    //Estado del vehiculo
    public enum Estado {
    	EN_VENTA, VENDIDO
    }
    
    //Tipo de combustible
    public enum Tipo {
    	ELECTRICO, GASOLINA, HIBRIDO, DIESEL
    }
    
    public Vehiculo(Marca marca, String modelo, int anio, double precio, Estado estado, Tipo tipo, String matricula, int km, Usuario usuario) {
        this.marca = marca;
        this.modelo = modelo;
        this.anio = anio;
        this.precio = precio;
        this.estado = estado;
        this.tipo = tipo;
        this.matricula = matricula;
        this.km = km;
        this.usuario = usuario;
    }

    // Constructor compatible con el código anterior de Prueba.java.
    public Vehiculo(Marca marca, String modelo, int anio, double precio, Estado estado, Usuario usuario) {
        this(marca, modelo, anio, precio, estado, null, null, 0, usuario);
    }

    public Marca getMarca() {
        return marca;
    }

    public void setMarca(Marca marca) {
        this.marca = marca;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public int getAnio() {
        return anio;
    }

    public void setAnio(int anio) {
        this.anio = anio;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public Estado getEstado() {
        return estado;
    }

    public void setEstado(Estado estado) {
        this.estado = estado;
    }

	public Tipo getTipo() {
		return tipo;
	}

	public void setTipo(Tipo tipo) {
		this.tipo = tipo;
	}

	public String getMatricula() {
		return matricula;
	}

	public void setMatricula(String matricula) {
		this.matricula = matricula;
	}

	public int getKm() {
		return km;
	}

	public void setKm(int km) {
		this.km = km;
	}

	public Usuario getUsuario() {
		return usuario;
	}

	public void setUsuario(Usuario usuario) {
		this.usuario = usuario;
	}

	public List<String> getImagenes() {
        List<String> imagenes = new ArrayList<>();
        File carpeta = getCarpetaImagenes();
        String[] extensiones = {"jpg", "jpeg", "png", "webp", "gif"};
        for (int i = 1; i <= 5; i++) {
            for (String extension : extensiones) {
                File foto = new File(carpeta, "foto" + i + "." + extension);
                if (foto.isFile()) {
                    imagenes.add(foto.getPath());
                    break;
                }
            }
        }
        return imagenes;
    }

    public File getCarpetaImagenes() {
        String marcaNormalizada = marca == null ? "sin_marca" : marca.name().toLowerCase(Locale.ROOT);
        String modeloNormalizado = modelo == null ? "sin_modelo"
                : modelo.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_").replaceAll("^_|_$", "");
        String clave = marcaNormalizada + "_" + modeloNormalizado;
        return new File("resources/images/vehiculos", clave);
    }

    /** Importa hasta cinco fotos desde el ordenador a resources/images/vehiculos. */
    public void importarImagenes(List<File> archivos) throws IOException {
        if (archivos == null || archivos.isEmpty()) return;
        if (archivos.size() > 5) throw new IOException("Se permiten como máximo cinco fotografías.");
        File carpeta = getCarpetaImagenes();
        Files.createDirectories(carpeta.toPath());
        String[] extensiones = {"jpg", "jpeg", "png", "webp", "gif"};
        for (int i = 0; i < archivos.size(); i++) {
            File origen = archivos.get(i);
            String nombre = origen.getName().toLowerCase(Locale.ROOT);
            String extension = nombre.substring(nombre.lastIndexOf('.') + 1);
            boolean valida = false;
            for (String ext : extensiones) if (ext.equals(extension)) valida = true;
            if (!valida || !origen.isFile()) {
                throw new IOException("Archivo de imagen no válido: " + origen.getName());
            }
        }
        // Primero limpiar imágenes anteriores, sin modificar la base de datos.
        for (int i = 1; i <= 5; i++) {
            for (String ext : extensiones) {
                Files.deleteIfExists(new File(carpeta, "foto" + i + "." + ext).toPath());
            }
        }
        for (int i = 0; i < archivos.size(); i++) {
            File origen = archivos.get(i);
            String nombre = origen.getName().toLowerCase(Locale.ROOT);
            String extension = nombre.substring(nombre.lastIndexOf('.') + 1);
            Path destino = new File(carpeta, "foto" + (i + 1) + "." + extension).toPath();
            Files.copy(origen.toPath(), destino, StandardCopyOption.REPLACE_EXISTING);
        }
    }

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}
	
	
    
}