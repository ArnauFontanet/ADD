package Ejercicio4;
import java.io.*;
import javax.xml.parsers.*;
import org.w3c.dom.*;

public class Ejercicio4_LecturaXML {

    public static void main(String[] args) {
        try {
            File file = new File("./Ejercicio4/tienda.xml");
            if (!file.exists()) {
                file = new File("./Ejercicio4/tienda.xml");
            }

            if (!file.exists()) {
                System.out.println("No se ha encontrado el fichero tienda.xml");
                return;
            }

            DocumentBuilderFactory fabrica = DocumentBuilderFactory.newInstance();
            DocumentBuilder constructor = fabrica.newDocumentBuilder();
            Document doc = constructor.parse(file);
            doc.getDocumentElement().normalize();

            Element raiz = doc.getDocumentElement();
            String nombreTienda = raiz.getElementsByTagName("nombre").item(0).getTextContent();
            String encargado = raiz.getElementsByTagName("encargado").item(0).getTextContent();

            System.out.println("Tienda: " + nombreTienda);
            System.out.println("Encargado: " + encargado);
            System.out.println("\n--- Lista de Productos ---");

            NodeList llista = doc.getElementsByTagName("producto");
            double sumaPrecios = 0.0;
            int totalProductos = llista.getLength();
            String productoBarato = "";
            double masBarato = 1999999999;
            int mas50 = 0;

            for (int i = 0; i < llista.getLength(); i++) {
                Node node = llista.item(i);
                if (node.getNodeType() == Node.ELEMENT_NODE) {
                    Element e = (Element) node;

                    String nombre = e.getElementsByTagName("nombre").item(0).getTextContent();
                    double precio = Double.parseDouble(e.getElementsByTagName("precio").item(0).getTextContent());

                    System.out.println("Producto: " + nombre + " | Precio: " + precio);

                    sumaPrecios += precio;
                    
                    if(precio >= 50){
                        mas50 ++;
                    }

                    if (precio < masBarato) {
                        masBarato = precio;
                        productoBarato = nombre;
                    }
                }
            }

            double media = (totalProductos > 0) ? (sumaPrecios / totalProductos) : 0.0;

            System.out.println("\n--- Estadísticas ---");
            System.out.printf("Precio media: %.2f\n", media);
            System.out.println("Producto mas barato: " + productoBarato + " (Precio: " + masBarato + ")");
            System.out.println("Productos mas caros de 50 euros: " + mas50);
            

        } catch (Exception e) {
            System.out.println("Error al procesar el archivo XML: " + e.getMessage());
        }
    }
}
