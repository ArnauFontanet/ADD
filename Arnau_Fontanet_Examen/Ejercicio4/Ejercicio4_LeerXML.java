package Ejercicio4;
import org.w3c.dom.*;
import java.io.File;
import javax.xml.parsers.*;

public class Ejercicio4_LeerXML {
    public static void main(String[] args) {
        File file = new File("./Ejercicio4/colegio.xml");
        try
        {
            DocumentBuilderFactory fabrica = DocumentBuilderFactory.newInstance();
            DocumentBuilder constructor = fabrica.newDocumentBuilder();
            Document doc = constructor.parse(file);
            doc.getDocumentElement().normalize();
            
            NodeList alumnos = doc.getElementsByTagName("alumno");
            
            Node escuela = doc.getElementById("nombre");
            System.out.println("Nom escuela: " + escuela);

            Node director = doc.getElementById("director");
            System.out.println("Director: " + director);
            
            System.out.println("Numero de alumnos: " + alumnos.getLength());
            for(int i = 0; i < alumnos.getLength(); i++)
            {
                Node node = alumnos.item(i);
                Element a = (Element)node;
                System.out.println("Alumne: " + a.getElementsByTagName("nombre").item(0).getTextContent() + " | Curs: " + a.getAttribute("curso")  + " | Nota: " + a.getElementsByTagName("nota").item(0).getTextContent());
            }
        }
        catch(Exception e)
        {
            System.err.println("Error al obrir el fitxer: " + e.getMessage());
        }
    }
}
