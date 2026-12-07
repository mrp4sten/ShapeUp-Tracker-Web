package com.mrp4sten.shapeup.framework.adapters.out.document;

import com.mrp4sten.shapeup.application.ports.out.PdfCompilerPort;
import com.mrp4sten.shapeup.domain.exception.PdfGenerationException;
import jakarta.enterprise.context.ApplicationScoped;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

/** Compiles LaTeX with a local XeLaTeX installation (included in the backend Docker image). */
@ApplicationScoped
public class XelatexPdfCompiler implements PdfCompilerPort {

    private static final Logger LOG = Logger.getLogger(XelatexPdfCompiler.class);
    private static final long TIMEOUT_SECONDS = 60;

    private final String command;

    public XelatexPdfCompiler(@ConfigProperty(name = "export.latex.command", defaultValue = "xelatex") String command) {
        this.command = command;
    }

    @Override
    public byte[] compile(String latex) {
        try {
            Path directory = Files.createTempDirectory("export");
            try {
                Files.writeString(directory.resolve("report.tex"), latex, StandardCharsets.UTF_8);
                // The second pass fills in the table of contents
                run(directory);
                run(directory);
                return Files.readAllBytes(directory.resolve("report.pdf"));
            } finally {
                delete(directory);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private void run(Path directory) throws IOException {
        var builder = new ProcessBuilder(command, "-interaction=nonstopmode", "-halt-on-error", "-no-shell-escape", "report.tex")
                .directory(directory.toFile())
                .redirectErrorStream(true)
                .redirectOutput(directory.resolve("output.txt").toFile());
        // TeX may only read and write inside its own tree and the working directory
        builder.environment().put("openin_any", "p");
        builder.environment().put("openout_any", "p");

        Process process;
        try {
            process = builder.start();
        } catch (IOException e) {
            LOG.warnf("Cannot start %s: %s", command, e.getMessage());
            throw new PdfGenerationException(
                    "PDF export needs XeLaTeX on the server. Download the LaTeX file instead.");
        }
        try {
            if (!process.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                process.destroyForcibly();
                throw new PdfGenerationException("PDF generation took too long");
            }
        } catch (InterruptedException e) {
            process.destroyForcibly();
            Thread.currentThread().interrupt();
            throw new PdfGenerationException("PDF generation was interrupted");
        }
        if (process.exitValue() != 0) {
            LOG.errorf("LaTeX failed:%n%s", Files.readString(directory.resolve("output.txt"), StandardCharsets.ISO_8859_1));
            throw new PdfGenerationException("The PDF could not be generated. Download the LaTeX file instead.");
        }
    }

    private static void delete(Path directory) throws IOException {
        try (Stream<Path> files = Files.walk(directory)) {
            for (Path file : files.sorted(Comparator.reverseOrder()).toList()) {
                Files.delete(file);
            }
        }
    }
}
