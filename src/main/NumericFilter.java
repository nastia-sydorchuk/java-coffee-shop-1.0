package main;
import javax.swing.text.*;

public class NumericFilter extends DocumentFilter {
    @Override
    public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
        if (string.matches("\\d+")) { // Only allow numbers
            super.insertString(fb, offset, string, attr);
        }
    }

    @Override
    public void replace(FilterBypass fb, int offset, int length, String string, AttributeSet attr) throws BadLocationException {
        if (string.matches("\\d+") || string.isEmpty()) { // Only allow numbers
            super.replace(fb, offset, length, string, attr);
        }
    }
}