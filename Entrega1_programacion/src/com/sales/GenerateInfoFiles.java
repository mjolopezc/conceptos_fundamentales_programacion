package com.sales;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Random;

/**
 * Clase encargada de generar los archivos planos con datos pseudoaleatorios
 * que servirán como entrada para el programa principal de reporte de ventas.
 * Cumple con los requisitos de la Entrega 1 - Semana 3.
 */
public class GenerateInfoFiles {

    // Arreglos de datos estáticos para la generación pseudoaleatoria de información
    private static final String[] NOMBRES = {
        "Juan", "Maria", "Carlos", "Ana", "Luis", "Laura", "Pedro", "Sofia", "Diego", "Valeria",
        "Andres", "Camila", "Fernando", "Diana", "Jorge", "Valentina", "Ricardo", "Isabella", "Manuel", "Daniela"
    };
    
    private static final String[] APELLIDOS = {
        "Gomez", "Rodriguez", "Perez", "Fernandez", "Garcia", "Martinez", "Lopez", "Gonzalez", "Hernandez", "Sanchez",
        "Ramirez", "Torres", "Ruiz", "Suarez", "Castro", "Diaz", "Vargas", "Morales", "Herrera", "Medina"
    };
    
    private static final String[] PRODUCTOS = {
        "Laptop", "Mouse", "Teclado", "Monitor", "Audifonos", "Impresora", "Camara", "Microfono", "Tablet", "Celular",
        "Cargador", "Cable HDMI", "Disco Duro", "Memoria USB", "Router"
    };
    
    private static final String[] TIPOS_DOCUMENTO = {"CC", "TI", "CE"};
    private static final Random RANDOM = new Random();

    /**
     * Método principal que coordina la generación de todos los archivos de prueba.
     * No requiere interacción del usuario.
     * 
     * @param args Argumentos de línea de comandos (no se utilizan).
     */
    public static void main(String[] args) {
        System.out.println("Iniciando la generacion de archivos de prueba...");
        try {
            int salesmanCount = 10;
            int productsCount = 15;
            
            // 1. Generar archivo de información de vendedores
            createSalesManInfoFile(salesmanCount);
            
            // 2. Generar archivo de información de productos
            createProductsFile(productsCount);
            
            // 3. Generar archivos de ventas para cada vendedor
            // Para mantener la coherencia con el archivo de vendedores, usamos la misma lógica de generación de IDs
            for (int i = 1; i <= salesmanCount; i++) {
                long id = 1000000000L + i;
                String name = NOMBRES[RANDOM.nextInt(NOMBRES.length)];
                int randomSalesCount = RANDOM.nextInt(15) + 1; // Entre 1 y 15 ventas por vendedor
                createSalesMenFile(randomSalesCount, name, id);
            }
            
            System.out.println("Generacion de archivos finalizada exitosamente.");
        } catch (Exception e) {
            System.err.println("Error al generar los archivos: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Crea un archivo pseudoaleatorio de ventas de un vendedor con el nombre y el id dados.
     * El formato del archivo contiene el tipo y número de documento en la primera línea,
     * y el ID del producto y la cantidad vendida en las líneas siguientes.
     * 
     * @param randomSalesCount Cantidad de ventas (líneas) a generar en el archivo.
     * @param name             Nombre del vendedor (usado en el nombre del archivo).
     * @param id               Número de documento del vendedor.
     * @throws IOException     Si ocurre un error durante la escritura del archivo.
     */
    public static void createSalesMenFile(int randomSalesCount, String name, long id) throws IOException {
        String fileName = name + "_" + id + "_sales.txt";
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            // Primera línea: TipoDocumentoVendedor;NúmeroDocumentoVendedor
            String tipoDoc = TIPOS_DOCUMENTO[RANDOM.nextInt(TIPOS_DOCUMENTO.length)];
            writer.write(tipoDoc + ";" + id);
            writer.newLine();
            
            // Siguientes líneas: IDProducto;CantidadProductoVendido;
            for (int i = 0; i < randomSalesCount; i++) {
                int idProducto = RANDOM.nextInt(PRODUCTOS.length) + 1; // ID de producto coherente con la cantidad generada
                int cantidad = RANDOM.nextInt(10) + 1; // Cantidad vendida entre 1 y 10
                writer.write(idProducto + ";" + cantidad + ";");
                writer.newLine();
            }
        }
    }

    /**
     * Crea un archivo con información pseudoaleatoria de productos.
     * El formato de cada línea es: IDProducto;NombreProducto;PrecioPorUnidad
     * 
     * @param productsCount Cantidad de productos a generar en el archivo.
     * @throws IOException  Si ocurre un error durante la escritura del archivo.
     */
    public static void createProductsFile(int productsCount) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("products_info.txt"))) {
            for (int i = 1; i <= productsCount; i++) {
                String nombreProducto = PRODUCTOS[RANDOM.nextInt(PRODUCTOS.length)] + " " + i;
                double precio = 10000 + RANDOM.nextDouble() * 90000; // Precio base entre 10000 y 100000
                writer.write(i + ";" + nombreProducto + ";" + Math.round(precio));
                writer.newLine();
            }
        }
    }

    /**
     * Crea un archivo con información de vendedores.
     * La información se genera de manera pseudoaleatoria y coherente.
     * El formato de cada línea es: TipoDocumento;NúmeroDocumento;NombresVendedor;ApellidosVendedor
     * 
     * @param salesmanCount Cantidad de vendedores a generar en el archivo.
     * @throws IOException  Si ocurre un error durante la escritura del archivo.
     */
    public static void createSalesManInfoFile(int salesmanCount) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("salesmen_info.txt"))) {
            for (int i = 1; i <= salesmanCount; i++) {
                String tipoDoc = TIPOS_DOCUMENTO[RANDOM.nextInt(TIPOS_DOCUMENTO.length)];
                long numeroDoc = 1000000000L + i;
                String nombres = NOMBRES[RANDOM.nextInt(NOMBRES.length)];
                String apellidos = APELLIDOS[RANDOM.nextInt(APELLIDOS.length)];
                
                writer.write(tipoDoc + ";" + numeroDoc + ";" + nombres + ";" + apellidos);
                writer.newLine();
            }
        }
    }
}
