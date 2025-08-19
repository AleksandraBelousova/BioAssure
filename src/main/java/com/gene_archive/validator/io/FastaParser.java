package com.gene_archive.validator.io;
import com.gene_archive.validator.domain.FastaRecord;
import java.io.BufferedReader;
import java.io.Closeable;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.NoSuchElementException;
public class FastaParser implements Iterator<FastaRecord>, Closeable {

    private final BufferedReader reader;
    private String nextHeader;
    private boolean isPrimed = false;

    public FastaParser(Path fastaFile) throws IOException {
        this.reader = Files.newBufferedReader(fastaFile);
    }

    @Override
    public boolean hasNext() {
        if (!isPrimed) {
            primeNext();
        }
        return nextHeader != null;
    }

    private void primeNext() {
        try {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith(">")) {
                    nextHeader = line.substring(1);
                    isPrimed = true;
                    return;
                }
            }
            nextHeader = null;
            isPrimed = true;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public FastaRecord next() {
        if (!hasNext()) {
            throw new NoSuchElementException("No more FASTA records in the file.");
        }

        String currentHeader = nextHeader;
        StringBuilder sequence = new StringBuilder();
        String line;

        try {
            while ((line = reader.readLine()) != null && !line.startsWith(">")) {
                sequence.append(line.trim());
            }
            nextHeader = (line != null) ? line.substring(1) : null;
            isPrimed = true;

        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }

        return new FastaRecord(currentHeader, sequence.toString());
    }

    @Override
    public void close() throws IOException {
        reader.close();
    }

    public static Iterable<FastaRecord> stream(Path fastaFile) throws IOException {
        return () -> {
            try {
                return new FastaParser(fastaFile);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        };
    }
}