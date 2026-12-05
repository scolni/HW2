package il.ac.tau.cs.software1.bigram;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Locale;

public class BigramModel {
    public static final int MAX_VOCABULARY_SIZE = 14500;
    public static final String VOC_FILE_SUFFIX = ".voc";
    public static final String COUNTS_FILE_SUFFIX = ".counts";
    public static final String SOME_NUM = "some_num";
    public static final int ELEMENT_NOT_FOUND = -1;

    String[] mVocabulary;
    int[][] mBigramCounts;

    // DO NOT CHANGE THIS !!!
    public void initModel(String fileName) throws IOException {
        mVocabulary = buildVocabularyIndex(fileName);
        mBigramCounts = buildCountsArray(fileName, mVocabulary);
    }

    /*
     * @pre: token != null
     */
    public static String normalizeWord(String token) {
        boolean hasLetter = false;
        boolean allDigits = !token.isEmpty();
        for (int i = 0; i < token.length(); i++) {
            char c = token.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')) {
                hasLetter = true;
            }
            if (c < '0' || c > '9') {
                allDigits = false;
            }
        }
        if (hasLetter) {
            return token.toLowerCase(Locale.ROOT);
        }
        if (allDigits) {
            return SOME_NUM;
        }
        return null;
    }

    /*
     * @pre: vocabulary != null
     * @post: $ret = the index of word in vocabulary, or ELEMENT_NOT_FOUND if
     * word is null or does not appear in it
     */
    public static int findIndex(String[] vocabulary, String word) {
        if (word == null) {
            return ELEMENT_NOT_FOUND;
        }
        for (int i = 0; i < vocabulary.length; i++) {
            if (word.equals(vocabulary[i])) {
                return i;
            }
        }
        return ELEMENT_NOT_FOUND;
    }

    private static int findIndexInPrefix(String[] arr, int len, String word) {
        for (int i = 0; i < len; i++) {
            if (word.equals(arr[i])) {
                return i;
            }
        }
        return ELEMENT_NOT_FOUND;
    }

    /*
     * @post: mVocabulary = prev(mVocabulary)
     * @post: mBigramCounts = prev(mBigramCounts)
     */
    public String[] buildVocabularyIndex(String fileName) throws IOException { // Question 1
        String[] temp = new String[MAX_VOCABULARY_SIZE];
        int size = 0;
        BufferedReader reader = new BufferedReader(new FileReader(fileName));
        try {
            String line;
            while ((line = reader.readLine()) != null && size < MAX_VOCABULARY_SIZE) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }
                for (String token : line.split("\\s+")) {
                    String word = normalizeWord(token);
                    if (word == null || size >= MAX_VOCABULARY_SIZE) {
                        continue;
                    }
                    if (findIndexInPrefix(temp, size, word) == ELEMENT_NOT_FOUND) {
                        temp[size++] = word;
                    }
                }
            }
        } finally {
            reader.close();
        }
        String[] vocabulary = new String[size];
        for (int i = 0; i < size; i++) {
            vocabulary[i] = temp[i];
        }
        return vocabulary;
    }

    /*
     * @post: mVocabulary = prev(mVocabulary)
     * @post: mBigramCounts = prev(mBigramCounts)
     */
    public int[][] buildCountsArray(String fileName, String[] vocabulary) throws IOException { // Question 2
        int n = vocabulary.length;
        int[][] counts = new int[n][n];
        BufferedReader reader = new BufferedReader(new FileReader(fileName));
        try {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }
                int prev = ELEMENT_NOT_FOUND;
                for (String token : line.split("\\s+")) {
                    int cur = findIndex(vocabulary, normalizeWord(token));
                    if (prev != ELEMENT_NOT_FOUND && cur != ELEMENT_NOT_FOUND) {
                        counts[prev][cur]++;
                    }
                    prev = cur;
                }
            }
        } finally {
            reader.close();
        }
        return counts;
    }

    /*
     * @pre: the method initModel was called (the language model is initialized)
     * @pre: fileName is a legal file path
     */
    public void saveModel(String fileName) throws IOException { // Question 3
        BufferedWriter voc = new BufferedWriter(new FileWriter(fileName + VOC_FILE_SUFFIX));
        try {
            voc.write(mVocabulary.length + " words\n");
            for (int i = 0; i < mVocabulary.length; i++) {
                voc.write(i + "," + mVocabulary[i] + "\n");
            }
        } finally {
            voc.close();
        }

        BufferedWriter cnt = new BufferedWriter(new FileWriter(fileName + COUNTS_FILE_SUFFIX));
        try {
            for (int i = 0; i < mBigramCounts.length; i++) {
                for (int j = 0; j < mBigramCounts[i].length; j++) {
                    if (mBigramCounts[i][j] != 0) {
                        cnt.write(i + "," + j + ":" + mBigramCounts[i][j] + "\n");
                    }
                }
            }
        } finally {
            cnt.close();
        }
    }

    /*
     * @pre: fileName is a legal file path
     */
    public void loadModel(String fileName) throws IOException { // Question 4
        String[] vocabulary;
        BufferedReader voc = new BufferedReader(new FileReader(fileName + VOC_FILE_SUFFIX));
        try {
            int n = Integer.parseInt(voc.readLine().trim().split(" ")[0]);
            vocabulary = new String[n];
            for (int i = 0; i < n; i++) {
                String line = voc.readLine();
                int comma = line.indexOf(',');
                vocabulary[Integer.parseInt(line.substring(0, comma))] = line.substring(comma + 1);
            }
        } finally {
            voc.close();
        }

        int[][] counts = new int[vocabulary.length][vocabulary.length];
        BufferedReader cnt = new BufferedReader(new FileReader(fileName + COUNTS_FILE_SUFFIX));
        try {
            String line;
            while ((line = cnt.readLine()) != null) {
                if (line.isEmpty()) {
                    continue;
                }
                String[] parts = line.split(":");
                String[] idx = parts[0].split(",");
                counts[Integer.parseInt(idx[0])][Integer.parseInt(idx[1])] = Integer.parseInt(parts[1]);
            }
        } finally {
            cnt.close();
        }

        mVocabulary = vocabulary;
        mBigramCounts = counts;
    }

    /*
     * @pre: sentence is in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @pre: each two words in the sentence are separated with a single space
     * @post: if sentence is probable, according to the model, $ret = true, else, $ret = false
     */
    public boolean isLegalSentence(String sentence) { // Question 5
        if (sentence.isEmpty()) {
            return true;
        }
        String[] words = sentence.split(" ");
        int prev = ELEMENT_NOT_FOUND;
        for (int k = 0; k < words.length; k++) {
            int cur = getWordIndex(words[k]);
            if (cur == ELEMENT_NOT_FOUND) {
                return false;
            }
            if (k > 0 && mBigramCounts[prev][cur] == 0) {
                return false;
            }
            prev = cur;
        }
        return true;
    }

    /*
     * @pre: word is in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = -1 if word is not in vocabulary, otherwise $ret = the index of word in vocabulary
     */
    public int getWordIndex(String word) {
        return findIndex(mVocabulary, word);
    }

    /*
     * @pre: word1, word2 are in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = the count for the bigram <word1, word2>. if one of the words does not
     * exist in the vocabulary, $ret = 0
     */
    public int getBigramCount(String word1, String word2) {
        int index1 = getWordIndex(word1);
        int index2 = getWordIndex(word2);
        if (index1 == ELEMENT_NOT_FOUND || index2 == ELEMENT_NOT_FOUND) {
            return 0;
        }
        return mBigramCounts[index1][index2];
    }

    /*
     * @pre: word is in lowercase, and is in mVocabulary
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = the word with the lowest vocabulary index that appears most frequently after word
     * (if a bigram starting with word was never seen, $ret will be null)
     */
    public String getMostFrequentProceeding(String word) {
        int[] row = mBigramCounts[getWordIndex(word)];
        int best = ELEMENT_NOT_FOUND;
        for (int i = 0; i < row.length; i++) {
            if (row[i] > 0 && (best == ELEMENT_NOT_FOUND || row[i] > row[best])) {
                best = i;
            }
        }
        return best == ELEMENT_NOT_FOUND ? null : mVocabulary[best];
    }

    /*
     * @pre: arr1.length = arr2.length
     * @post: if arr1 or arr2 are only filled with zeros, $ret = -1, otherwise calculates CosineSim
     */
    public static double calcCosineSim(int[] arr1, int[] arr2) {
        double dot = 0;
        double norm1 = 0;
        double norm2 = 0;
        for (int i = 0; i < arr1.length; i++) {
            dot += (double) arr1[i] * arr2[i];
            norm1 += (double) arr1[i] * arr1[i];
            norm2 += (double) arr2[i] * arr2[i];
        }
        if (norm1 == 0 || norm2 == 0) {
            return -1;
        }
        return dot / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }

    /*
     * @pre: word is in vocabulary
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = w implies that w is the word with the largest cosineSimilarity(vector for word, vector for w)
     * among all the other words in vocabulary (the lowest index wins a tie)
     */
    public String getClosestWord(String word) {
        int wordIndex = getWordIndex(word);
        int best = ELEMENT_NOT_FOUND;
        double bestSim = 0;
        for (int i = 0; i < mVocabulary.length; i++) {
            if (i == wordIndex) {
                continue;
            }
            double sim = calcCosineSim(mBigramCounts[wordIndex], mBigramCounts[i]);
            if (best == ELEMENT_NOT_FOUND || sim > bestSim) {
                best = i;
                bestSim = sim;
            }
        }
        return best == ELEMENT_NOT_FOUND ? word : mVocabulary[best];
    }
}
