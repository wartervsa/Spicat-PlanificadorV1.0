package modelo;

import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

public class LimitarCaracter extends DocumentFilter {

    private int max;

    public LimitarCaracter(int max) {
        this.max = max;
    }

    @Override
    public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr)
            throws BadLocationException {

        if ((fb.getDocument().getLength() + string.length()) <= max) {
            super.insertString(fb, offset, string, attr);
        }
        // Si supera el límite, NO inserta nada
    }

    @Override
    public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
            throws BadLocationException {

        int longitudActual = fb.getDocument().getLength();
        int nuevaLongitud = longitudActual - length + text.length();

        if (nuevaLongitud <= max) {
            super.replace(fb, offset, length, text, attrs);
        }
        // Si supera el límite, NO reemplaza
    }
}
