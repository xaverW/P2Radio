package de.p2tools.p2radio.controller.picon;

import de.p2tools.p2lib.ikonli.P2IconFactory;
import org.kordamp.ikonli.javafx.FontIcon;

public class PIconFactory {

    public enum PICON implements P2IconFactory.P2Icon {

        ICON_BOOLEAN_ON("gmi-done-outline", 18),
        TOOLBAR_BTN_SELECT("gmi-filter-tilt-shift", 25);

        private final String literal;
        private int size = 18;

        PICON(String literal, int size) {
            this.literal = literal;
            this.size = size;
        }

        public String getLiteral() {
            return literal;
        }

        public int getSize() {
            return size;
        }

        public void setSize(int size) {
            this.size = size;
        }

        public FontIcon getFontIcon() {
            return P2IconFactory.getIcon(literal, size);
        }

        public FontIcon getFontIcon(int size) {
            this.size = size;
            return P2IconFactory.getIcon(literal, size);
        }
    }

    private PIconFactory() {
    }
}
