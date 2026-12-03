package com.copiloto.perfil.cv;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.encryption.InvalidPasswordException;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Extrae el texto de un CV en PDF.
 *
 * Se usa @Component para poder inyectarlo en los servicios y
 * sustituirlo por uno falso en los tests. También permitiría cambiar su
 * implementación más adelante (por ejemplo, añadir OCR para CV escaneados)
 * sin tocar a quien lo usa.
 */
@Component
class ExtractorTextoPdf {

    private static final int MAX_PAGES = 10; // Número máximo de páginas a procesar
    private static final int MAX_CHARACTERS = 50000; // Número máximo de caracteres a extraer

    /**
     * Recibe el contenido del PDF como byte[] y no como MultipartFile para no
     * depender de la capa web: el extractor solo sabe leer PDFs, no peticiones HTTP.
     * Así se puede usar desde cualquier sitio y probar fácilmente con los bytes de
     * un fichero de disco. La conversión MultipartFile → byte[] la hace el controlador.
     */
    String extractTextFromPdf(byte[] pdf) {

        if (pdf == null || pdf.length == 0) {
            throw new CvNotValidException("El PDF está vacío");
        }

        if (!isPdf(pdf)){
            throw new CvNotValidException("El archivo no es un PDF");
        }

        // Usamos un try-with-resources para asegurarnos de que el documento se cierra correctamente después de su uso (try con paréntesis)
        // Cargamos el PDF en un objeto PDDocument con la clase Loader de PDFBox
        try (PDDocument doc = Loader.loadPDF(pdf)) {
            if (doc.getNumberOfPages() > MAX_PAGES) {
                throw new CvNotValidException("El PDF tiene más de " + MAX_PAGES + " páginas");
            }

            // Extraemos el texto del PDF utilizando PDFTextStripper
            PDFTextStripper extractor = new PDFTextStripper();
            // Configuramos el extractor para que devuelva el texto en el orden en que aparece en el PDF
            extractor.setSortByPosition(true);
            String texto = limpiar(extractor.getText(doc));

            // Mas adelante podemos cambiarlo por un OCR si queremos soportar PDFs escaneados
            if (texto.isBlank()){
                throw new CvNotValidException("No se ha encontrado texto en el PDF. Si es un PDF escaneado, por favor sube un PDF con texto seleccionable.");
            }

            return texto.length() > MAX_CHARACTERS ? texto.substring(0, MAX_CHARACTERS) : texto;

        } catch (InvalidPasswordException e) {
            throw new CvNotValidException("El PDF está protegido con contraseña");
        } catch (IOException e) {
            throw new CvNotValidException("No se ha podido leer el PDF");
        }
    }

    private boolean isPdf(byte[] contenido) {
        // Comprobamos que el archivo tenga al menos 5 bytes.
        // Necesitamos esos 5 bytes para poder leer su firma.
        return contenido.length >= 5
                // Convertimos los primeros 5 bytes a texto utilizando ASCII
                // y comprobamos si coinciden con la firma característica de un PDF.
                && new String(contenido, 0, 5, StandardCharsets.US_ASCII).equals("%PDF-");
    }

    private String limpiar(String texto) {
        return texto
                // Eliminamos los caracteres de retorno de carro (\r).
                .replace("\r", "")
                // Sustituimos varios espacios o tabulaciones consecutivos
                // por un único espacio.
                .replaceAll("[ \\t]+", " ")
                // Reducimos tres o más saltos de línea consecutivos
                // a solamente dos, manteniendo la separación entre párrafos.
                .replaceAll("\\n{3,}", "\n\n")
                // Eliminamos los espacios en blanco del principio y del final.
                .strip();
    }
}
