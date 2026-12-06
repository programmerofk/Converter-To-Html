# Markdown-to-HTML Converter (Java)

## 📌 Overview

This project is a custom **Markdown-to-HTML Converter** built entirely from scratch in Java. It reads a standard Markdown file (`.md`) and parses both block-level elements (headings, lists, code blocks) and inline formatting (bold, italic, links) into clean, valid HTML5.

The goal of this project was to demonstrate practical experience in string manipulation, algorithm design, and state management without relying on external parsing libraries.

## 🔗 Project Links

- **Video Demonstration:** [Video Link Here](https://rutube.ru/video/private/a940ffb3f312279702b02324f17ab7b9/?p=VSa-9DxnMqc9El0lgMb73Q)
- **Presentation (Slides):** [Slides Link Here](https://docs.google.com/presentation/d/1viSDPp1S2VZ1cD_9QZuXGq5fEY4miAzxvnCEnBs-INI/edit?slide=id.p8#slide=id.p8)

## ✨ Key Features

- **Block-Level Parsing:** Headers (`#` to `######`), Unordered/Ordered Lists, Blockquotes, Code Blocks, Horizontal Rules (`---`), and Paragraphs.
- **Inline-Level Parsing:** Bold (`**` or `__`), Italic (`*` or `_`), Inline Code, and Links (`[text](url)`).
- **Security & Escaping:** Automatically converts raw HTML characters (`<, >, &`) into HTML entities to prevent browser rendering issues and XSS injection.
- **Edge Case Handling:** Gracefully handles unclosed markers (e.g., `**bold` without closing asterisks) and broken links by leaving them as plain text rather than crashing.

## 🏗️ Architecture & Design Challenges

The project follows a modular structure with two main classes: `Main.java` (I/O operations) and `MarkdownParser.java` (Parsing logic).

### 1. State Machine for Block Parsing

To handle overlapping HTML tags safely, I implemented a custom `ParseContext` class. It acts as a **State Machine** that tracks whether the parser is currently inside a code block, a list, a blockquote, or a paragraph. This ensures tags are opened and closed in the correct order.

### 2. Placeholder Tokenization for Inline Parsing

The biggest challenge was parsing inline elements without breaking code blocks. For example, if a string has inline code with formatting symbols inside, a standard Regex would accidentally convert the asterisks into HTML tags.

- **Solution:** I implemented a masking technique. First, the parser extracts all inline code snippets and replaces them with safe placeholders (e.g., `@@CODE0@@`). Then, Regex is applied for links, bold, and italic. Finally, the code snippets are restored and wrapped in `<code>` tags.

### 3. Efficient Memory Management

Instead of using standard String concatenation (which creates immutable objects in the heap), I utilized `StringBuilder` to efficiently append HTML elements, achieving O(1) amortized time complexity per append.

## 🧪 Testing

The project includes **10 comprehensive test cases** (`test_1.md` to `test_10.md`) saved in separate input and output files. They cover:

1. Basic formatting (headers, bold, italic).
2. Lists switching (ul to ol).
3. Code blocks protecting Markdown symbols.
4. Blockquotes and paragraphs.
5. HTML character escaping (`<`, `>`, `&`).
6. Unclosed bold markers and broken links.
7. Escaped characters.
8. Formatting inside list items.
9. Empty lines handling.
10. Inline code containing Markdown symbols.

## 🚀 How to Run

1. Ensure you have **Java 8+** installed.
2. Clone this repository.
3. Navigate to the project directory.
4. Compile the Java files:
   ```bash
   javac Main.java MarkdownParser.java
   ```
5. Run the program:
   ```bash
   java Main
   ```
6. The program will automatically parse `input_1.md` and loop through all 10 test files, generating the respective `.html` output files in the same directory.

## 📸 Screenshots

_(Add screenshots here later)_

- **Console Output:** Shows successful conversion of all files.
- **Browser Rendering:** Shows the generated HTML file opened in a browser.

---

_Developed as part of the Java String Processing project assignment._
