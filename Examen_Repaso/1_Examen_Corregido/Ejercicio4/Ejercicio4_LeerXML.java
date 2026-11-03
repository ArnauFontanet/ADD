import java.io.File;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

public class Ejercicio4_LeerXML {

    public static void main(String[] args) {
        try {
            File file = new File("colegio.xml");
            if (!file.exists()) {
                file = new File("Ejercicio4/colegio.xml");
            }

            if (!file.exists()) {
                System.out.println("No se ha encontrado el fichero colegio.xml");
                return;
            }

            DocumentBuilderFactory fabrica = DocumentBuilderFactory.newInstance();
            DocumentBuilder constructor = fabrica.newDocumentBuilder();
            Document doc = constructor.parse(file);
            doc.getDocumentElement().normalize();

            // 1. Mostrar el nombre del colegio y el director
            Element raiz = doc.getDocumentElement();
            String nombreColegio = raiz.getElementsByTagName("nombre").item(0).getTextContent();
            String directorColegio = raiz.getElementsByTagName("director").item(0).getTextContent();

            System.out.println("Colegio: " + nombreColegio);
            System.out.println("Director: " + directorColegio);
            System.out.println("\n--- Lista de Alumnos ---");

            // 2. Listar cada alumno con su curso y nota
            NodeList llista = doc.getElementsByTagName("alumno");
            double sumaNotas = 0.0;
            int totalAlumnos = llista.getLength();
            int aprobados = 0;
            int suspensos = 0;
            String mejorAlumno = "";
            double mejorNota = -1.0;

            for (int i = 0; i < llista.getLength(); i++) {
                Node node = llista.item(i);
                if (node.getNodeType() == Node.ELEMENT_NODE) {
                    Element e = (Element) node;

                    String curso = e.getAttribute("curso");
                    String nombre = e.getElementsByTagName("nombre").item(0).getTextContent();
                    double nota = Double.parseDouble(e.getElementsByTagName("nota").item(0).getTextContent());

                    System.out.println("Alumno: " + nombre + " | Curso: " + curso + " | Nota: " + nota);

                    sumaNotas += nota;
                    if (nota >= 5.0) {
                        aprobados++;
                    } else {
                        suspensos++;
                    }

                    if (nota > mejorNota) {
                        mejorNota = nota;
                        mejorAlumno = nombre;
                    }
                }
            }

            // 3. Mostrar nota media, mejor alumno, aprobados y suspensos
            double media = (totalAlumnos > 0) ? (sumaNotas / totalAlumnos) : 0.0;

            System.out.println("\n--- Estadísticas ---");
            System.out.printf("Nota media: %.2f\n", media);
            System.out.println("Mejor alumno: " + mejorAlumno + " (Nota: " + mejorNota + ")");
            System.out.println("Aprobados (>= 5): " + aprobados);
            System.out.println("Suspensos (< 5): " + suspensos);

        } catch (Exception e) {
            System.out.println("Error al procesar el archivo XML: " + e.getMessage());
        }
    }
}
