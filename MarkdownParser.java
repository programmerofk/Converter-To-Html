import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MarkdownParser {

  private static class ParseContext {
    boolean inCodeBlock = false;
    String inListType = "";
    boolean inBlockquote = false;
    boolean inParagraph = false;
  }

  public String parse(List<String> lines) {
    StringBuilder html = new StringBuilder();
    ParseContext ctx = new ParseContext();

    for (String line : lines) {
      if (ctx.inCodeBlock) {
        if (line.trim().startsWith("```")) {
          html.append("</code></pre>\n");
          ctx.inCodeBlock = false;
        } else {
          html.append(escapeHtml(line)).append("\n");
        }
        continue;
      }

      if (line.trim().startsWith("```")) {
        closeAllBlocks(html, ctx);
        html.append("<pre><code>");
        ctx.inCodeBlock = true;
        continue;
      }

      if (line.trim().isEmpty()) {
        closeAllBlocks(html, ctx);
        continue;
      }

      if (line.matches("^#{1,6} .*")) {
        closeAllBlocks(html, ctx);
        int level = 0;
        while (line.charAt(level) == '#') {
          level++;
        }
        String content = parseInline(line.substring(level).trim());
        html.append("<h").append(level).append(">").append(content).append("</h").append(level).append(">\n");
        continue;
      }

      if (line.trim().equals("---")) {
        closeAllBlocks(html, ctx);
        html.append("<hr>\n");
        continue;
      }

      if (line.trim().startsWith(">")) {
        closeParagraphAndList(html, ctx);
        if (!ctx.inBlockquote) {
          html.append("<blockquote>\n");
          ctx.inBlockquote = true;
        }
        String content = line.substring(line.indexOf(">") + 1).trim();
        html.append("<p>").append(parseInline(content)).append("</p>\n");
        continue;
      }

      if (line.trim().matches("^[-*]\\s+.*")) {
        closeParagraphAndBlockquote(html, ctx);
        if (!ctx.inListType.equals("ul")) {
          closeList(html, ctx);
          html.append("<ul>\n");
          ctx.inListType = "ul";
        }
        String content = line.trim().substring(1).trim();
        html.append("  <li>").append(parseInline(content)).append("</li>\n");
        continue;
      }

      if (line.trim().matches("^\\d+\\.\\s+.*")) {
        closeParagraphAndBlockquote(html, ctx);
        if (!ctx.inListType.equals("ol")) {
          closeList(html, ctx);
          html.append("<ol>\n");
          ctx.inListType = "ol";
        }
        int dotIndex = line.indexOf(".");
        String content = line.substring(dotIndex + 1).trim();
        html.append("  <li>").append(parseInline(content)).append("</li>\n");
        continue;
      }

      closeListAndBlockquote(html, ctx);
      if (!ctx.inParagraph) {
        html.append("<p>");
        ctx.inParagraph = true;
      } else {
        html.append(" ");
      }
      html.append(parseInline(line.trim()));
    }

    if (ctx.inCodeBlock) {
      html.append("</code></pre>\n");
    }
    closeAllBlocks(html, ctx);
    return html.toString();
  }

  private String parseInline(String text) {
    List<String> codeSnippets = new ArrayList<>();
    Pattern codePattern = Pattern.compile("`([^`]+)`");
    Matcher matcher = codePattern.matcher(text);
    StringBuffer sb = new StringBuffer();

    while (matcher.find()) {
      codeSnippets.add(matcher.group(1));
      matcher.appendReplacement(sb, "@@CODE" + (codeSnippets.size() - 1) + "@@");
    }
    matcher.appendTail(sb);
    String protectedText = sb.toString();

    protectedText = escapeHtml(protectedText);

    protectedText = protectedText
        .replace("\\*", "@@ESCSTAR@@")
        .replace("\\_", "@@ESCUNDER@@");

    protectedText = protectedText.replaceAll("\\[(.*?)\\]\\((.*?)\\)", "<a href=\"$2\">$1</a>");
    protectedText = protectedText.replaceAll("(\\*\\*|__)(.+?)\\1", "<strong>$2</strong>");
    protectedText = protectedText.replaceAll("(\\*|_)(.+?)\\1", "<em>$2</em>");

    protectedText = protectedText
        .replace("@@ESCSTAR@@", "*")
        .replace("@@ESCUNDER@@", "_");

    for (int i = 0; i < codeSnippets.size(); i++) {
      String snippet = escapeHtml(codeSnippets.get(i));
      protectedText = protectedText.replace("@@CODE" + i + "@@", "<code>" + snippet + "</code>");
    }

    return protectedText;
  }

  private String escapeHtml(String text) {
    return text.replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;");
  }

  private void closeAllBlocks(StringBuilder html, ParseContext ctx) {
    closeParagraph(html, ctx);
    closeList(html, ctx);
    closeBlockquote(html, ctx);
  }

  private void closeParagraph(StringBuilder html, ParseContext ctx) {
    if (ctx.inParagraph) {
      html.append("</p>\n");
      ctx.inParagraph = false;
    }
  }

  private void closeList(StringBuilder html, ParseContext ctx) {
    if (ctx.inListType.equals("ul")) {
      html.append("</ul>\n");
    } else if (ctx.inListType.equals("ol")) {
      html.append("</ol>\n");
    }
    ctx.inListType = "";
  }

  private void closeBlockquote(StringBuilder html, ParseContext ctx) {
    if (ctx.inBlockquote) {
      html.append("</blockquote>\n");
      ctx.inBlockquote = false;
    }
  }

  private void closeParagraphAndList(StringBuilder html, ParseContext ctx) {
    closeParagraph(html, ctx);
    closeList(html, ctx);
  }

  private void closeParagraphAndBlockquote(StringBuilder html, ParseContext ctx) {
    closeParagraph(html, ctx);
    closeBlockquote(html, ctx);
  }

  private void closeListAndBlockquote(StringBuilder html, ParseContext ctx) {
    closeList(html, ctx);
    closeBlockquote(html, ctx);
  }
}