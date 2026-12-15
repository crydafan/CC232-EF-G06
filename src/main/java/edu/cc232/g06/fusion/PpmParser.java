package edu.cc232.g06.fusion;

import java.io.BufferedInputStream;
import java.io.FileInputStream;
import java.io.IOException;

class PpmParser implements AutoCloseable {
    private final BufferedInputStream stream;

    public PpmParser(String path) throws IOException {
        stream = new BufferedInputStream(new FileInputStream(path));
        checkMagic();
    }

    private void checkMagic() throws IOException {
        int b0 = stream.read();
        int b1 = stream.read();
        if (b0 != 'P' || b1 != '3') {
            throw new IOException("Cabecera PPM inválida: se esperaba P3");
        }
        int sep = stream.read();
        if (sep != -1 && !isWhitespace(sep) && sep != '#') {
            throw new IOException("Cabecera PPM inválida: separador faltante tras P3");
        }
        if (sep == '#') {
            skipComment();
        }
    }

    private boolean isWhitespace(int c) {
        return c == ' ' || c == '\t' || c == '\n' || c == '\r';
    }

    private void skipComment() throws IOException {
        int c = stream.read();
        while (c != -1 && c != '\n' && c != '\r') {
            c = stream.read();
        }
    }

    public int nextInt() throws IOException {
        int c = stream.read();
        while (c != -1) {
            if (isWhitespace(c)) {
                c = stream.read();
            } else if (c == '#') {
                skipComment();
                c = stream.read();
            } else {
                break;
            }
        }
        if (c == -1) {
            throw new IOException("Fin de archivo inesperado al leer entero PPM");
        }
        if (c == '-') {
            throw new IOException("Valor negativo no permitido en PPM P3");
        }
        if (c < '0' || c > '9') {
            throw new IOException("Token inválido en PPM P3: '" + (char) c + "'");
        }
        long result = 0;
        while (c >= '0' && c <= '9') {
            result = result * 10 + (c - '0');
            if (result > Integer.MAX_VALUE) {
                throw new IOException("Entero fuera de rango en PPM P3");
            }
            c = stream.read();
        }
        if (c == '#') {
            skipComment();
        } else if (c != -1 && !isWhitespace(c)) {
            throw new IOException("Carácter inválido tras entero PPM: '" + (char) c + "'");
        }
        return (int) result;
    }

    @Override
    public void close() throws IOException {
        stream.close();
    }
}
