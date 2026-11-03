import java.io.File;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

public class Ejercicio4_LeerXML {

    public static void main(String[] args) {
        File file = new File("reserva.xml");
        if (!file.exists()) {
            File alternativo = new File("Ejercicio4/reserva.xml");
            if (alternativo.exists()) {
                file = alternativo;
            } else {
                System.out.println("No se encontró el fichero: " + file.getPath());
                return;
            }
        }

        try {
            // 1. Inicializar el parser DOM
            DocumentBuilderFactory fabrica = DocumentBuilderFactory.newInstance();
            DocumentBuilder constructor = fabrica.newDocumentBuilder();
            Document doc = constructor.parse(file);
            doc.getDocumentElement().normalize();

            // 2. Obtener información general de la reserva
            Element raiz = doc.getDocumentElement();
            String nombreReserva = "";
            String responsable = "";

            NodeList hijosRaiz = raiz.getChildNodes();
            for (int i = 0; i < hijosRaiz.getLength(); i++) {
                Node n = hijosRaiz.item(i);
                if (n.getNodeType() == Node.ELEMENT_NODE) {
                    if (n.getNodeName().equals("nombre")) {
                        nombreReserva = n.getTextContent();
                    } else if (n.getNodeName().equals("responsable")) {
                        responsable = n.getTextContent();
                    }
                }
            }

            System.out.println("=== INFORMACIÓN DE LA RESERVA ===");
            System.out.println("Nombre de la Reserva: " + nombreReserva);
            System.out.println("Responsable: " + responsable);

            // 3. Listar cada animal con su zona y peso
            NodeList listaAnimales = doc.getElementsByTagName("animal");
            int totalAnimales = listaAnimales.getLength();

            System.out.println("\n=== LISTADO DE ANIMALES (" + totalAnimales + ") ===");
            double sumaPesos = 0;
            double pesoMaximo = -1;
            String animalMasPesado = "";
            int masDe100 = 0;
            int menosDe100 = 0;

            for (int i = 0; i < totalAnimales; i++) {
                Element animal = (Element) listaAnimales.item(i);
                String zona = animal.getAttribute("zona");
                String nombreAnimal = animal.getElementsByTagName("nombre").item(0).getTextContent();
                double peso = Double.parseDouble(animal.getElementsByTagName("peso").item(0).getTextContent());

                System.out.println(" - " + nombreAnimal + " | Zona: " + zona + " | Peso: " + peso + " kg");

                // Acumular peso
                sumaPesos += peso;

                // Animal más pesado
                if (peso > pesoMaximo) {
                    pesoMaximo = peso;
                    animalMasPesado = nombreAnimal;
                }

                // Conteo según peso
                if (peso > 100.0) {
                    masDe100++;
                } else {
                    menosDe100++;
                }
            }

            // 4. Mostrar estadísticas
            double pesoMedio = (totalAnimales > 0) ? (sumaPesos / totalAnimales) : 0;

            System.out.println("\n=== ESTADÍSTICAS ===");
            System.out.printf("Peso medio: %.2f kg\n", pesoMedio);
            System.out.println("Animal más pesado: " + animalMasPesado + " con " + pesoMaximo + " kg");
            System.out.println("Animales que pesan más de 100 kg: " + masDe100);
            System.out.println("Animales que pesan 100 kg o menos: " + menosDe100);

        } catch (Exception e) {
            System.out.println("Error al procesar el archivo XML: " + e.getMessage());
        }
    }
}
