package com.mrp4sten.shapeup.application.ports.out;

public interface PdfCompilerPort {

    byte[] compile(String latex);
}
