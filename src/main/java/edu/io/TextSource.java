package edu.io;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TextSource implements Iterable<String> {
    private final String text;

    public TextSource(String text) {
        this.text = text != null ? text : "";
    }

    @Override
    public Iterator<String> iterator() {
        return charIterator();
    }

    public Iterator<String> charIterator() {
        return new Iterator<String>() {
            private int currentIndex = 0;

            @Override
            public boolean hasNext() {
                return currentIndex < text.length();
            }

            @Override
            public String next() {
                if (!hasNext()) {
                    throw new NoSuchElementException();
                }
                return String.valueOf(text.charAt(currentIndex++));
            }
        };
    }

    public Iterator<String> wordIterator() {
        return new Iterator<String>() {
            private final String[] words = text.trim().split("\\s+");
            private int currentIndex = 0;

            @Override
            public boolean hasNext() {
                return currentIndex < words.length && 
                       !words[currentIndex].isEmpty() && 
                       !text.isEmpty();
            }

            @Override
            public String next() {
                if (!hasNext()) {
                    throw new NoSuchElementException();
                }
                return words[currentIndex++];
            }
        };
    }

    public Iterator<String> sentenceIterator() {
        return new Iterator<String>() {
            private final Pattern sentencePattern = Pattern.compile("[^.!?]+[.!?]");
            private final Matcher matcher = sentencePattern.matcher(text);
            private String nextSentence = findNext();

            @Override
            public boolean hasNext() {
                return nextSentence != null && !text.isEmpty();
            }

            @Override
            public String next() {
                if (!hasNext()) {
                    throw new NoSuchElementException();
                }
                String current = nextSentence;
                nextSentence = findNext();
                return current.trim();
            }

            private String findNext() {
                return matcher.find() ? matcher.group() : null;
            }
        };
    }

    public Iterator<String> numberIterator() {
        return new Iterator<String>() {
            private final Pattern numberPattern = Pattern.compile("\\b\\d+(?:\\.\\d+)?\\b");
            private final Matcher matcher = numberPattern.matcher(text);
            private String nextNumber = findNext();

            @Override
            public boolean hasNext() {
                return nextNumber != null && !text.isEmpty();
            }

            @Override
            public String next() {
                if (!hasNext()) {
                    throw new NoSuchElementException();
                }
                String current = nextNumber;
                nextNumber = findNext();
                return current;
            }

            private String findNext() {
                return matcher.find() ? matcher.group() : null;
            }
        };
    }

    public Iterator<String> regexIterator() {
        return regexIterator(".*");
    }

    public Iterator<String> regexIterator(String pattern) {
        return new Iterator<String>() {
            private final Pattern regexPattern = Pattern.compile(pattern);
            private final Matcher matcher = regexPattern.matcher(text);
            private String nextMatch = findNext();

            @Override
            public boolean hasNext() {
                return nextMatch != null && !text.isEmpty();
            }

            @Override
            public String next() {
                if (!hasNext()) {
                    throw new NoSuchElementException();
                }
                String current = nextMatch;
                nextMatch = findNext();
                return current;
            }

            private String findNext() {
                return matcher.find() ? matcher.group() : null;
            }
        };
    }
}