import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class Main {
  public static void main(String[] args) {
    MarkdownParser parser = new MarkdownParser();

    convertFile("input_1.md", "output_1.html", parser);

    for (int i = 1; i <= 10; i++) {
      String inputFile = "test_" + i + ".md";
      String outputFile = "test_" + i + "_output.html";
      convertFile(inputFile, outputFile, parser);
    }
  }

  private static void convertFile(String inputFile, String outputFile, MarkdownParser parser) {
    try {
      Path inputPath = Paths.get(inputFile);

      if (!Files.exists(inputPath)) {
        System.out.println("Файл не найден, пропускаем: " + inputFile);
        return;
      }

      List<String> lines = Files.readAllLines(inputPath, StandardCharsets.UTF_8);
      String bodyHtml = parser.parse(lines);

      String fullHtml = "<!DOCTYPE html>\n" +
          "<html>\n" +
          "<head><meta charset=\"UTF-8\"><title>Converted Document</title></head>\n" +
          "<body>\n" +
          bodyHtml +
          "</body>\n" +
          "</html>";

      Path outputPath = Paths.get(outputFile);
      Files.write(outputPath, fullHtml.getBytes(StandardCharsets.UTF_8));

      System.out.println("Успех! Файл создан: " + outputFile);

    } catch (IOException e) {
      System.err.println("Ошибка при обработке " + inputFile + ": " + e.getMessage());
    }
  }
}