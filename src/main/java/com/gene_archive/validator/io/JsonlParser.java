package com.gene_archive.validator.io;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.BufferedReader;
import java.io.Closeable;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.NoSuchElementException;
public class JsonlParser<T> implements Iterator<T>, Closeable {

    private final BufferedReader reader;
    private final ObjectMapper objectMapper;
    private final Class<T> valueType;
    private String nextLine;

    public JsonlParser(Path jsonlFile, Class<T> valueType) throws IOException {
        this.reader = Files.newBufferedReader(jsonlFile);
        this.objectMapper = new ObjectMapper();
        this.valueType = valueType;
    }

    @Override
    public boolean hasNext() {
        if (nextLine != null) {
            return true;
        }
        try {
            nextLine = reader.readLine();
            return nextLine != null;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public T next() {
        if (!hasNext()) {
            throw new NoSuchElementException("No more lines in the JSONL file.");
        }
        try {
            T record = objectMapper.readValue(nextLine, valueType);
            nextLine = null; // Consume the line
            return record;
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to parse JSON line: " + nextLine, e);
        }
    }

    @Override
    public void close() throws IOException {
        reader.close();
    }
}