package wordbot.model;

import java.util.Objects;

public final class Word {
    private final String foreign;
    private final String translation;

    public Word(String foreign, String translation) {
        if (foreign == null || foreign.isBlank() || translation == null || translation.isBlank()) {
            throw new IllegalArgumentException();
        }
        this.foreign = foreign.trim();
        this.translation = translation.trim();
    }

    public String getForeign() {
        return foreign;
    }

    public String getTranslation() {
        return translation;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Word other)) return false;
        return foreign.equals(other.foreign) && translation.equals(other.translation);
    }

    @Override
    public int hashCode() {
        return Objects.hash(foreign, translation);
    }

    @Override
    public String toString() {
        return foreign + " — " + translation;
    }
}
