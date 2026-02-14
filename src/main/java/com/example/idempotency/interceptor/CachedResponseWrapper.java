package com.example.idempotency.interceptor;

import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * HttpServletResponseWrapper that captures the response body
 * for storage in the idempotency cache.
 */
public class CachedResponseWrapper extends HttpServletResponseWrapper {
    
    private final ByteArrayOutputStream outputBuffer = new ByteArrayOutputStream();
    private ServletOutputStream servletOutputStream;
    private PrintWriter printWriter;
    
    public CachedResponseWrapper(HttpServletResponse response) {
        super(response);
    }
    
    @Override
    public ServletOutputStream getOutputStream() throws IOException {
        if (servletOutputStream == null) {
            servletOutputStream = new BufferedServletOutputStream(outputBuffer);
        }
        return servletOutputStream;
    }
    
    @Override
    public PrintWriter getWriter() throws IOException {
        if (printWriter == null) {
            printWriter = new PrintWriter(outputBuffer);
        }
        return printWriter;
    }
    
    @Override
    public void flushBuffer() throws IOException {
        if (printWriter != null) {
            printWriter.flush();
        }
        if (servletOutputStream != null) {
            servletOutputStream.flush();
        }
    }
    
    public String getCachedBody() throws IOException {
        flushBuffer();
        return outputBuffer.toString();
    }
    
    /**
     * Custom ServletOutputStream that writes to ByteArrayOutputStream
     */
    private static class BufferedServletOutputStream extends ServletOutputStream {
        private final ByteArrayOutputStream buffer;
        
        BufferedServletOutputStream(ByteArrayOutputStream buffer) {
            this.buffer = buffer;
        }
        
        @Override
        public void write(int b) throws IOException {
            buffer.write(b);
        }
        
        @Override
        public void write(byte[] b) throws IOException {
            buffer.write(b);
        }
        
        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            buffer.write(b, off, len);
        }
        
        @Override
        public boolean isReady() {
            return true;
        }
        
        @Override
        public void setWriteListener(jakarta.servlet.WriteListener listener) {
            // No-op for this implementation
        }
    }
}
