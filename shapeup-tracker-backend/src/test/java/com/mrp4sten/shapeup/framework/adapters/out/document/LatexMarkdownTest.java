package com.mrp4sten.shapeup.framework.adapters.out.document;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class LatexMarkdownTest {

    @Test
    void writesHeadingsAndNestedLists() {
        assertEquals("""
                {\\large\\bfseries Flow\\par}

                \\begin{enumerate}
                \\setcounter{enumi}{0}
                \\item {}Pay
                \\begin{itemize}
                \\item {}card
                \\end{itemize}

                \\item {}Confirm
                \\end{enumerate}""", LatexMarkdown.toLatex("# Flow\n1. Pay\n   - card\n2. Confirm"));
    }

    @Test
    void escapesTextInsideMarkdown() {
        String latex = LatexMarkdown.toLatex("# \\input{a}\n- \\input{b}\n\\input{c}");

        assertFalse(latex.contains("\\input{"));
    }

    @Test
    void neverNestsDeeperThanLatexAllows() {
        String latex = LatexMarkdown.toLatex("- a\n - b\n  - c\n   - d\n    - e\n     - f");

        assertEquals(4, latex.split("\\\\begin\\{itemize}", -1).length - 1);
        assertTrue(latex.contains("{}f"));
    }
}
