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

    /**
     * Información mínima de un vendedor para generación de archivos.
     */
    private static final class SalesmanInfo {
        private final String documentType;
        private final long documentNumber;
        private final String names;
        private final String lastNames;

        private SalesmanInfo(String documentType, long documentNumber, String names, String lastNames) {
            this.documentType = documentType;
            this.documentNumber = documentNumber;
            this.names = names;
            this.lastNames = lastNames;
        }
    }

    /**
     * Información mínima de un producto para generación de archivos.
     */
    private static final class ProductInfo {
        private final int id;
        private final String name;
        private final long unitPrice;

        private ProductInfo(int id, String name, long unitPrice) {
            this.id = id;
            this.name = name;
            this.unitPrice = unitPrice;
        }
    }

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
    private static SalesmanInfo[] lastGeneratedSalesmen = new SalesmanInfo[0];
    private static ProductInfo[] lastGeneratedProducts = new ProductInfo[0];
    private static int maxProductId = 0;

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

            createSalesManInfoFile(salesmanCount);
            createProductsFile(productsCount);

            for (SalesmanInfo salesman : lastGeneratedSalesmen) {
                int randomSalesCount = RANDOM.nextInt(15) + 1;
                createSalesMenFile(randomSalesCount, salesman.names, salesman.documentNumber);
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
            SalesmanInfo salesman = findGeneratedSalesmanByDocument(id);
            String tipoDoc = salesman == null ? TIPOS_DOCUMENTO[0] : salesman.documentType;
            writer.write(tipoDoc + ";" + id);
            writer.newLine();

            for (int i = 0; i < randomSalesCount; i++) {
                int idProducto = RANDOM.nextInt(Math.max(1, maxProductId)) + 1;
                int cantidad = RANDOM.nextInt(10) + 1;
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
        if (productsCount <= 0) {
            throw new IllegalArgumentException("productsCount debe ser mayor que 0");
        }
        lastGeneratedProducts = new ProductInfo[productsCount];
        maxProductId = productsCount;
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("products_info.txt"))) {
            for (int i = 1; i <= productsCount; i++) {
                String nombreProducto = PRODUCTOS[RANDOM.nextInt(PRODUCTOS.length)] + " " + i;
                long precio = 10000 + (long) Math.round(RANDOM.nextDouble() * 90000);
                lastGeneratedProducts[i - 1] = new ProductInfo(i, nombreProducto, precio);
                writer.write(i + ";" + nombreProducto + ";" + precio);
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
        if (salesmanCount <= 0) {
            throw new IllegalArgumentException("salesmanCount debe ser mayor que 0");
        }
        lastGeneratedSalesmen = new SalesmanInfo[salesmanCount];
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("salesmen_info.txt"))) {
            for (int i = 1; i <= salesmanCount; i++) {
                String tipoDoc = TIPOS_DOCUMENTO[RANDOM.nextInt(TIPOS_DOCUMENTO.length)];
                long numeroDoc = 1000000000L + i;
                String nombres = NOMBRES[RANDOM.nextInt(NOMBRES.length)];
                String apellidos = APELLIDOS[RANDOM.nextInt(APELLIDOS.length)];
                lastGeneratedSalesmen[i - 1] = new SalesmanInfo(tipoDoc, numeroDoc, nombres, apellidos);
                writer.write(tipoDoc + ";" + numeroDoc + ";" + nombres + ";" + apellidos);
                writer.newLine();
            }
        }
    }

    private static SalesmanInfo findGeneratedSalesmanByDocument(long documentNumber) {
        for (SalesmanInfo salesman : lastGeneratedSalesmen) {
            if (salesman.documentNumber == documentNumber) {
                return salesman;
            }
        }
        return null;
    }
}
