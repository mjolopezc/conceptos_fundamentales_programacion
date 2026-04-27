package com.sales;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Clase principal del proyecto. Lee los archivos de vendedores, productos y ventas presentes en la carpeta
 * del proyecto y genera los archivos de reporte solicitados.
 * <p>
 * Entradas esperadas en el directorio de ejecución:
 * </p>
 * <ul>
 * <li>salesmen_info.txt</li>
 * <li>products_info.txt</li>
 * <li>Archivos de ventas por vendedor con sufijo "_sales" y extensión ".txt"</li>
 * </ul>
 * <p>
 * Salidas generadas:
 * </p>
 * <ul>
 * <li>salesmen_report.csv</li>
 * <li>products_report.csv</li>
 * </ul>
 */
public class main {

    private static final String SALESMEN_INFO_FILE = "salesmen_info.txt";
    private static final String PRODUCTS_INFO_FILE = "products_info.txt";
    private static final String SALESMEN_REPORT_FILE = "salesmen_report.csv";
    private static final String PRODUCTS_REPORT_FILE = "products_report.csv";

    /**
     * Ejecuta la generación de reportes. No solicita información al usuario.
     *
     * @param args Argumentos de línea de comandos (no se utilizan).
     */
    public static void main(String[] args) {
        System.out.println("Iniciando el procesamiento de archivos de ventas...");
        try {
            Path workingDirectory = Paths.get(System.getProperty("user.dir"));

            Map<Integer, Product> products = readProductsFile(workingDirectory.resolve(PRODUCTS_INFO_FILE));
            Map<SalesmanKey, Salesman> salesmen = readSalesmenInfoFile(workingDirectory.resolve(SALESMEN_INFO_FILE));

            Aggregation aggregation = processSalesFiles(workingDirectory, products, salesmen);

            writeSalesmenReport(
                workingDirectory.resolve(SALESMEN_REPORT_FILE),
                aggregation.revenueBySalesman,
                salesmen
            );
            writeProductsReport(
                workingDirectory.resolve(PRODUCTS_REPORT_FILE),
                aggregation.quantityByProduct,
                products
            );

            System.out.println("Finalizacion exitosa. Archivos generados: " + SALESMEN_REPORT_FILE + ", " + PRODUCTS_REPORT_FILE);
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static Map<Integer, Product> readProductsFile(Path productsFile) throws IOException {
        if (!Files.exists(productsFile)) {
            throw new IllegalArgumentException("No se encontro el archivo de productos: " + productsFile.getFileName());
        }

        Map<Integer, Product> productsById = new HashMap<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(productsFile.toFile()))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }

                String[] parts = splitAndValidate(line, 3, productsFile, lineNumber);
                int id = parsePositiveInt(parts[0], "IDProducto", productsFile, lineNumber);
                String name = parts[1].trim();
                long unitPrice = parsePositiveLong(parts[2], "PrecioPorUnidad", productsFile, lineNumber);
                if (name.isEmpty()) {
                    throw new IllegalArgumentException(errorPrefix(productsFile, lineNumber) + "NombreProducto vacio");
                }
                if (productsById.containsKey(id)) {
                    throw new IllegalArgumentException(errorPrefix(productsFile, lineNumber) + "IDProducto duplicado: " + id);
                }
                productsById.put(id, new Product(id, name, unitPrice));
            }
        }

        if (productsById.isEmpty()) {
            throw new IllegalArgumentException("El archivo de productos esta vacio: " + productsFile.getFileName());
        }
        return productsById;
    }

    private static Map<SalesmanKey, Salesman> readSalesmenInfoFile(Path salesmenFile) throws IOException {
        if (!Files.exists(salesmenFile)) {
            throw new IllegalArgumentException("No se encontro el archivo de vendedores: " + salesmenFile.getFileName());
        }

        Map<SalesmanKey, Salesman> salesmenByKey = new HashMap<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(salesmenFile.toFile()))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }

                String[] parts = splitAndValidate(line, 4, salesmenFile, lineNumber);
                String documentType = parts[0].trim();
                long documentNumber = parsePositiveLong(parts[1], "NumeroDocumento", salesmenFile, lineNumber);
                String names = parts[2].trim();
                String lastNames = parts[3].trim();

                if (documentType.isEmpty()) {
                    throw new IllegalArgumentException(errorPrefix(salesmenFile, lineNumber) + "TipoDocumento vacio");
                }
                if (names.isEmpty() || lastNames.isEmpty()) {
                    throw new IllegalArgumentException(errorPrefix(salesmenFile, lineNumber) + "Nombre o apellido vacio");
                }

                Salesman salesman = new Salesman(documentType, documentNumber, names, lastNames);
                SalesmanKey key = new SalesmanKey(salesman.documentType, salesman.documentNumber);
                if (salesmenByKey.containsKey(key)) {
                    throw new IllegalArgumentException(errorPrefix(salesmenFile, lineNumber) + "Vendedor duplicado: " + documentType + ";" + documentNumber);
                }
                salesmenByKey.put(key, salesman);
            }
        }

        if (salesmenByKey.isEmpty()) {
            throw new IllegalArgumentException("El archivo de vendedores esta vacio: " + salesmenFile.getFileName());
        }
        return salesmenByKey;
    }

    private static Aggregation processSalesFiles(Path workingDirectory, Map<Integer, Product> products, Map<SalesmanKey, Salesman> salesmen) throws IOException {
        Aggregation aggregation = new Aggregation();
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(workingDirectory)) {
            boolean anySalesFileFound = false;
            for (Path file : stream) {
                if (!Files.isRegularFile(file)) {
                    continue;
                }

                String fileName = file.getFileName().toString();
                if (!isSalesFile(fileName)) {
                    continue;
                }

                anySalesFileFound = true;
                processSingleSalesFile(file, products, salesmen, aggregation);
            }

            if (!anySalesFileFound) {
                throw new IllegalArgumentException("No se encontraron archivos de ventas en la carpeta: " + workingDirectory.toAbsolutePath());
            }
        }

        return aggregation;
    }

    private static void processSingleSalesFile(Path salesFile, Map<Integer, Product> products, Map<SalesmanKey, Salesman> salesmen, Aggregation aggregation) throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(salesFile.toFile()))) {
            String header = reader.readLine();
            if (header == null) {
                throw new IllegalArgumentException("Archivo de ventas vacio: " + salesFile.getFileName());
            }

            String[] headerParts = splitAndValidate(header.trim(), 2, salesFile, 1);
            String documentType = headerParts[0].trim();
            long documentNumber = parsePositiveLong(headerParts[1], "NumeroDocumentoVendedor", salesFile, 1);
            SalesmanKey salesmanKey = new SalesmanKey(documentType, documentNumber);

            if (!salesmen.containsKey(salesmanKey)) {
                throw new IllegalArgumentException(errorPrefix(salesFile, 1) + "Vendedor no existe en " + SALESMEN_INFO_FILE + ": " + documentType + ";" + documentNumber);
            }

            String line;
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }

                String[] parts = splitAndValidate(line, 2, salesFile, lineNumber);
                int productId = parsePositiveInt(parts[0], "IDProducto", salesFile, lineNumber);
                int quantity = parsePositiveInt(parts[1], "CantidadVendida", salesFile, lineNumber);
                Product product = products.get(productId);
                if (product == null) {
                    throw new IllegalArgumentException(errorPrefix(salesFile, lineNumber) + "IDProducto no existe en " + PRODUCTS_INFO_FILE + ": " + productId);
                }

                long revenue = (long) quantity * product.unitPrice;

                Long currentRevenue = aggregation.revenueBySalesman.get(salesmanKey);
                aggregation.revenueBySalesman.put(salesmanKey, (currentRevenue == null ? 0L : currentRevenue) + revenue);

                Integer currentQty = aggregation.quantityByProduct.get(productId);
                aggregation.quantityByProduct.put(productId, (currentQty == null ? 0 : currentQty) + quantity);
            }
        }
    }

    private static void writeSalesmenReport(Path outputFile, Map<SalesmanKey, Long> revenueBySalesman, Map<SalesmanKey, Salesman> salesmen) throws IOException {
        List<SalesmanRevenue> rows = new ArrayList<>();
        for (Map.Entry<SalesmanKey, Salesman> entry : salesmen.entrySet()) {
            SalesmanKey key = entry.getKey();
            Salesman salesman = entry.getValue();
            long revenue = revenueBySalesman.containsKey(key) ? revenueBySalesman.get(key) : 0L;
            rows.add(new SalesmanRevenue(salesman, revenue));
        }

        Collections.sort(rows, new Comparator<SalesmanRevenue>() {
            @Override
            public int compare(SalesmanRevenue a, SalesmanRevenue b) {
                int byRevenue = Long.compare(b.revenue, a.revenue);
                if (byRevenue != 0) {
                    return byRevenue;
                }
                int byLastNames = a.salesman.lastNames.compareToIgnoreCase(b.salesman.lastNames);
                if (byLastNames != 0) {
                    return byLastNames;
                }
                return a.salesman.names.compareToIgnoreCase(b.salesman.names);
            }
        });

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputFile.toFile()))) {
            for (SalesmanRevenue row : rows) {
                writer.write(row.revenue + ";" + row.salesman.names + ";" + row.salesman.lastNames + ";" + row.salesman.documentType + ";" + row.salesman.documentNumber);
                writer.newLine();
            }
        }
    }

    private static void writeProductsReport(Path outputFile, Map<Integer, Integer> quantityByProduct, Map<Integer, Product> products) throws IOException {
        List<ProductSold> rows = new ArrayList<>();
        for (Map.Entry<Integer, Product> entry : products.entrySet()) {
            int productId = entry.getKey();
            Product product = entry.getValue();
            int quantity = quantityByProduct.containsKey(productId) ? quantityByProduct.get(productId) : 0;
            rows.add(new ProductSold(product, quantity));
        }

        Collections.sort(rows, new Comparator<ProductSold>() {
            @Override
            public int compare(ProductSold a, ProductSold b) {
                int byQty = Integer.compare(b.quantitySold, a.quantitySold);
                if (byQty != 0) {
                    return byQty;
                }
                return a.product.name.compareToIgnoreCase(b.product.name);
            }
        });

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputFile.toFile()))) {
            for (ProductSold row : rows) {
                writer.write(row.quantitySold + ";" + row.product.name + ";" + row.product.unitPrice);
                writer.newLine();
            }
        }
    }

    private static boolean isSalesFile(String fileName) {
        String lower = fileName.toLowerCase();
        if (!lower.endsWith(".txt")) {
            return false;
        }
        if (lower.equals(SALESMEN_INFO_FILE) || lower.equals(PRODUCTS_INFO_FILE)) {
            return false;
        }
        return lower.contains("_sales");
    }

    private static String[] splitAndValidate(String line, int expectedFields, Path file, int lineNumber) {
        String[] rawParts = line.split(";");
        List<String> parts = new ArrayList<>();
        for (String raw : rawParts) {
            String trimmed = raw.trim();
            if (!trimmed.isEmpty()) {
                parts.add(trimmed);
            }
        }

        if (parts.size() != expectedFields) {
            throw new IllegalArgumentException(errorPrefix(file, lineNumber) + "Formato invalido. Se esperaban " + expectedFields + " campos, se encontraron " + parts.size());
        }
        return parts.toArray(new String[0]);
    }

    private static int parsePositiveInt(String value, String fieldName, Path file, int lineNumber) {
        try {
            int parsed = Integer.parseInt(value.trim());
            if (parsed <= 0) {
                throw new IllegalArgumentException(errorPrefix(file, lineNumber) + fieldName + " debe ser mayor que 0");
            }
            return parsed;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(errorPrefix(file, lineNumber) + fieldName + " no es un entero valido: " + value);
        }
    }

    private static long parsePositiveLong(String value, String fieldName, Path file, int lineNumber) {
        try {
            long parsed = Long.parseLong(value.trim());
            if (parsed <= 0L) {
                throw new IllegalArgumentException(errorPrefix(file, lineNumber) + fieldName + " debe ser mayor que 0");
            }
            return parsed;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(errorPrefix(file, lineNumber) + fieldName + " no es un numero valido: " + value);
        }
    }

    private static String errorPrefix(Path file, int lineNumber) {
        return file.getFileName() + ":" + lineNumber + " - ";
    }

    private static final class Product {
        private final int id;
        private final String name;
        private final long unitPrice;

        private Product(int id, String name, long unitPrice) {
            this.id = id;
            this.name = name;
            this.unitPrice = unitPrice;
        }
    }

    private static final class Salesman {
        private final String documentType;
        private final long documentNumber;
        private final String names;
        private final String lastNames;

        private Salesman(String documentType, long documentNumber, String names, String lastNames) {
            this.documentType = documentType;
            this.documentNumber = documentNumber;
            this.names = names;
            this.lastNames = lastNames;
        }
    }

    private static final class SalesmanKey {
        private final String documentType;
        private final long documentNumber;

        private SalesmanKey(String documentType, long documentNumber) {
            this.documentType = documentType;
            this.documentNumber = documentNumber;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            if (obj == null || getClass() != obj.getClass()) {
                return false;
            }
            SalesmanKey other = (SalesmanKey) obj;
            if (documentNumber != other.documentNumber) {
                return false;
            }
            return documentType.equals(other.documentType);
        }

        @Override
        public int hashCode() {
            int result = documentType.hashCode();
            result = 31 * result + (int) (documentNumber ^ (documentNumber >>> 32));
            return result;
        }
    }

    private static final class Aggregation {
        private final Map<SalesmanKey, Long> revenueBySalesman = new HashMap<>();
        private final Map<Integer, Integer> quantityByProduct = new HashMap<>();
    }

    private static final class SalesmanRevenue {
        private final Salesman salesman;
        private final long revenue;

        private SalesmanRevenue(Salesman salesman, long revenue) {
            this.salesman = salesman;
            this.revenue = revenue;
        }
    }

    private static final class ProductSold {
        private final Product product;
        private final int quantitySold;

        private ProductSold(Product product, int quantitySold) {
            this.product = product;
            this.quantitySold = quantitySold;
        }
    }
}

