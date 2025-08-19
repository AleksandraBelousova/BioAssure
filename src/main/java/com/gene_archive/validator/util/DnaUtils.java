package com.gene_archive.validator.util;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public final class DnaUtils {

    private static final Map<Character, Character> COMPLEMENT_MAP;
    private static final Map<String, Character> CODON_TABLE;

    static {
        Map<Character, Character> complement = new HashMap<>();
        complement.put('A', 'T'); complement.put('T', 'A');
        complement.put('C', 'G'); complement.put('G', 'C');
        complement.put('N', 'N');
        COMPLEMENT_MAP = Collections.unmodifiableMap(complement);
        Map<String, Character> codons = new HashMap<>(64);
        String[] codonData = {
                "UUU", "F", "UUC", "F", "UUA", "L", "UUG", "L", "UCU", "S", "UCC", "S", "UCA", "S", "UCG", "S",
                "UAU", "Y", "UAC", "Y", "UAA", "*", "UAG", "*", "UGU", "C", "UGC", "C", "UGA", "*", "UGG", "W",
                "CUU", "L", "CUC", "L", "CUA", "L", "CUG", "L", "CCU", "P", "CCC", "P", "CCA", "P", "CCG", "P",
                "CAU", "H", "CAC", "H", "CAA", "Q", "CAG", "Q", "CGU", "R", "CGC", "R", "CGA", "R", "CGG", "R",
                "AUU", "I", "AUC", "I", "AUA", "I", "AUG", "M", "ACU", "T", "ACC", "T", "ACA", "T", "ACG", "T",
                "AAU", "N", "AAC", "N", "AAA", "K", "AAG", "K", "AGU", "S", "AGC", "S", "AGA", "R", "AGG", "R",
                "GUU", "V", "GUC", "V", "GUA", "V", "GUG", "V", "GCU", "A", "GCC", "A", "GCA", "A", "GCG", "A",
                "GAU", "D", "GAC", "D", "GAA", "E", "GAG", "E", "GGU", "G", "GGC", "G", "GGA", "G", "GGG", "G"
        };
        for (int i = 0; i < codonData.length; i += 2) {
            codons.put(codonData[i], codonData[i + 1].charAt(0));
        }
        CODON_TABLE = Collections.unmodifiableMap(codons);
    }

    private DnaUtils() { throw new IllegalStateException("Utility class"); }
    public static String reverseComplement(String dna) {
        if (dna == null) return null;
        final int len = dna.length();
        final char[] result = new char[len];
        for (int i = 0; i < len; i++) {
            result[len - 1 - i] = COMPLEMENT_MAP.getOrDefault(
                    Character.toUpperCase(dna.charAt(i)), 'N'
            );
        }
        return new String(result);
    }

    public static String transcribe(String dna) {
        if (dna == null) return null;
        return dna.toUpperCase().replace('T', 'U');
    }

    public static String translate(String rna) {
        if (rna == null || rna.length() < 3) return "";

        final StringBuilder protein = new StringBuilder(rna.length() / 3);
        for (int i = 0; i < rna.length() - 2; i += 3) {
            final String codon = rna.substring(i, i + 3);
            final Character aminoAcid = CODON_TABLE.get(codon);

            if (aminoAcid == null) {
                protein.append('X');
            } else if (aminoAcid == '*') {
                break;
            } else {
                protein.append(aminoAcid);
            }
        }
        return protein.toString();
    }
}