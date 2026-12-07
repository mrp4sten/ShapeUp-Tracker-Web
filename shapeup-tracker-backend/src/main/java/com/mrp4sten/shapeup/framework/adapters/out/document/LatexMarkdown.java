package com.mrp4sten.shapeup.framework.adapters.out.document;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.experimental.UtilityClass;

/**
 * Turns the small part of Markdown the UI supports into LaTeX: # headings, - or * bullets, 1. numbered lists
 * (nested by indentation) and paragraphs. Keep it in step with shared/markdown.ts in the frontend.
 * All text goes through {@link LatexReportRenderer#escape}.
 */
@UtilityClass
class LatexMarkdown {

    private static final Pattern HEADING = Pattern.compile("^\\s*(#{1,6})\\s+(.*)$");
    private static final Pattern ITEM = Pattern.compile("^(\\s*)(?:[-*]|(\\d{1,4})[.)])\\s+(.*)$");
    /** LaTeX refuses lists nested deeper than this; further levels stay on the last one. */
    private static final int MAX_DEPTH = 4;
    private static final String[] COUNTERS = {"enumi", "enumii", "enumiii", "enumiv"};

    static String toLatex(String markdown) {
        var out = new StringBuilder();
        append(out, markdown.lines().toList(), 0, 0);
        return out.toString().strip();
    }

    private static void append(StringBuilder out, List<String> lines, int depth, int orderedDepth) {
        int i = 0;
        while (i < lines.size()) {
            String line = lines.get(i);
            Matcher heading = HEADING.matcher(line);
            Matcher item = ITEM.matcher(line);
            if (heading.matches()) {
                String size = switch (heading.group(1).length()) {
                    case 1 -> "\\large";
                    case 2 -> "\\normalsize";
                    default -> "\\small";
                };
                out.append("{").append(size).append("\\bfseries ")
                        .append(LatexReportRenderer.escape(heading.group(2).strip())).append("\\par}\n\n");
                i++;
            } else if (item.matches()) {
                i = appendList(out, lines, i, depth, orderedDepth);
            } else {
                if (!line.isBlank()) {
                    out.append("{}").append(LatexReportRenderer.escape(line.strip())).append("\n\n");
                }
                i++;
            }
        }
    }

    /** Writes the list that starts at line {@code i} and returns the first line after it. */
    private static int appendList(StringBuilder out, List<String> lines, int i, int depth, int orderedDepth) {
        Matcher first = ITEM.matcher(lines.get(i));
        first.matches();
        int indent = first.group(1).length();
        boolean ordered = first.group(2) != null;
        String environment = ordered ? "enumerate" : "itemize";

        out.append("\\begin{").append(environment).append("}\n");
        if (ordered) {
            out.append("\\setcounter{").append(COUNTERS[orderedDepth]).append("}{")
                    .append(Integer.parseInt(first.group(2)) - 1).append("}\n");
        }
        boolean flatten = depth == MAX_DEPTH - 1;
        while (i < lines.size()) {
            Matcher item = ITEM.matcher(lines.get(i));
            if (!item.matches() || (!flatten && (item.group(1).length() != indent || (item.group(2) != null) != ordered))) {
                break;
            }
            out.append("\\item {}").append(LatexReportRenderer.escape(item.group(3).strip())).append('\n');
            var nested = new ArrayList<String>();
            for (i++; i < lines.size() && (lines.get(i).isBlank() || indentOf(lines.get(i)) > indent); i++) {
                if (flatten && ITEM.matcher(lines.get(i)).matches()) {
                    break;
                }
                nested.add(lines.get(i));
            }
            append(out, nested, depth + 1, ordered ? orderedDepth + 1 : orderedDepth);
        }
        out.append("\\end{").append(environment).append("}\n\n");
        return i;
    }

    private static int indentOf(String line) {
        return line.length() - line.stripLeading().length();
    }
}
