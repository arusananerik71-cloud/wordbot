package wordbot.model;

/** Слово на иностранном языке и его перевод. */
public class Word {
    private final String foreign;
    private final String translation;

    public Word(String foreign, String translation) {
        this.foreign = foreign;
        this.translation = translation;
    }

    public String getForeign() { return foreign; }
    public String getTranslation() { return translation; }

    @Override
    public String toString() {
        return foreign + " — " + translation;
    }
}
