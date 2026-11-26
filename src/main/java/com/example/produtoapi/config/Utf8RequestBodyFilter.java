package com.example.produtoapi.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;

/**
 * Clientes no Windows (PowerShell, curl no terminal) costumam enviar o corpo
 * em Windows-1252 em vez de UTF-8. Nesse caso, acentos como "ã" chegam como
 * bytes inválidos e o JSON não pode ser lido.
 *
 * Este filtro verifica se o corpo JSON é UTF-8 válido; se não for, converte
 * de Windows-1252 para UTF-8 antes de a requisição chegar ao controller.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class Utf8RequestBodyFilter extends OncePerRequestFilter {

    private static final Charset WINDOWS_1252 = Charset.forName("windows-1252");

    @Override
    protected void doFilterInternal(
        HttpServletRequest request,
        HttpServletResponse response,
        FilterChain filterChain
    ) throws ServletException, IOException {

        String contentType = request.getContentType();

        // Só age em JSON sem charset declarado (se o cliente declarou, respeitamos)
        if (contentType == null
            || !contentType.toLowerCase().contains("json")
            || contentType.toLowerCase().contains("charset")) {
            filterChain.doFilter(request, response);
            return;
        }

        byte[] corpo = request.getInputStream().readAllBytes();

        if (!isUtf8Valido(corpo)) {
            corpo = new String(corpo, WINDOWS_1252).getBytes(StandardCharsets.UTF_8);
        }

        filterChain.doFilter(new CorpoUtf8Request(request, corpo), response);
    }

    private boolean isUtf8Valido(byte[] bytes) {
        try {
            StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT)
                .decode(ByteBuffer.wrap(bytes));
            return true;
        } catch (CharacterCodingException e) {
            return false;
        }
    }

    private static class CorpoUtf8Request extends HttpServletRequestWrapper {

        private final byte[] corpo;

        CorpoUtf8Request(HttpServletRequest request, byte[] corpo) {
            super(request);
            this.corpo = corpo;
        }

        @Override
        public ServletInputStream getInputStream() {
            ByteArrayInputStream stream = new ByteArrayInputStream(corpo);

            return new ServletInputStream() {
                @Override
                public int read() {
                    return stream.read();
                }

                @Override
                public int read(byte[] b, int off, int len) {
                    return stream.read(b, off, len);
                }

                @Override
                public boolean isFinished() {
                    return stream.available() == 0;
                }

                @Override
                public boolean isReady() {
                    return true;
                }

                @Override
                public void setReadListener(ReadListener listener) {
                    throw new UnsupportedOperationException();
                }
            };
        }

        @Override
        public BufferedReader getReader() {
            return new BufferedReader(new InputStreamReader(getInputStream(), StandardCharsets.UTF_8));
        }

        @Override
        public String getCharacterEncoding() {
            return StandardCharsets.UTF_8.name();
        }

        @Override
        public int getContentLength() {
            return corpo.length;
        }

        @Override
        public long getContentLengthLong() {
            return corpo.length;
        }
    }
}
