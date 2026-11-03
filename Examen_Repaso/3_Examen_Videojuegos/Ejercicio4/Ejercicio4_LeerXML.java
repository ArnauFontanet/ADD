import java.io.File;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

public class Ejercicio4_LeerXML {

    public static void main(String[] args) {
        File archivoXML = new File("tienda.xml");
        if (!archivoXML.exists()) {
            archivoXML = new File("Ejercicio4/tienda.xml");
        }

        if (!archivoXML.exists()) {
            System.out.println("Error: No se ha encontrado el fichero tienda.xml");
            return;
        }

        try {
            // 1. Configurar y parsear el documento XML mediante DOM
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(archivoXML);
            doc.getDocumentElement().normalize();

            // 2. Obtener y mostrar nombre de la tienda y gerente
            String nombreTienda = doc.getElementsByTagName("nombre").item(0).getTextContent();
            String gerente = doc.getElementsByTagName("gerente").item(0).getTextContent();

            System.out.println("=== INFORMACIÓN DE LA TIENDA ===");
            System.out.println("Nombre de la tienda: " + nombreTienda);
            System.out.println("Gerente: " + gerente);

            // 3. Recorrer los videojuegos
            NodeList listaNodos = doc.getElementsByTagName("videojuego");
            System.out.println("\n=== CATÁLOGO DE VIDEOJUEGOS (" + listaNodos.getLength() + " títulos) ===");

            double sumaPrecios = 0.0;
            double maxPrecio = -1.0;
            String videojuegoMasCaro = "";
            int masDe50 = 0;
            int menosDe50 = 0;

            for (int i = 0; i < listaNodos.getLength(); i++) {
                Node nodo = listaNodos.item(i);
                if (nodo.getNodeType() == Node.ELEMENT_NODE) {
                    Element elemento = (Element) nodo;

                    String plataforma = elemento.getAttribute("plataforma");
                    String titulo = elemento.getElementsByTagName("titulo").item(0).getTextContent();
                    double precio = Double.parseDouble(elemento.getElementsByTagName("precio").item(0).getTextContent());

                    System.out.printf("- Título: %-15s | Plataforma: %-8s | Precio: %.2f€%n", titulo, plataforma, precio);

                    // Acumuladores y cálculos
                    sumaPrecios += precio;

                    if (precio > maxPrecio) {
                        maxPrecio = precio;
                        videojuegoMasCaro = titulo;
                    }

                    if (precio > 50.0) {
                        masDe50++;
                    } else if (precio < 50.0) {
                        menosDe50++;
                    }
                }
            }

            // 4. Estadísticas finales
            int totalJuegos = listaNodos.getLength();
            double precioMedio = (totalJuegos > 0) ? (sumaPrecios / totalJuegos) : 0.0;

            System.out.println("\n=== ESTADÍSTICAS DEL CATÁLOGO ===");
            System.out.printf("Precio medio: %.2f€%n", precioMedio);
            System.out.printf("Videojuego más caro: %s (%.2f€)%n", videojuegoMasCaro, maxPrecio);
            System.out.println("Videojuegos con precio superior a 50€: " + masDe50);
            System.out.println("Videojuegos con precio inferior a 50€: " + menosDe50);

        } catch (Exception e) {
            System.out.println("Error al procesar el archivo XML: " + e.getMessage());
        }
    }
}
