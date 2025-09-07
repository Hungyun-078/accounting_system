package yourmoney;

import javax.swing.*;
import java.awt.*;

/**
 * A custom label component used to represent days in the calendar.
 * <p>
 * The {@code DayLabel} class extends {@code JLabel} and provides additional
 * styling options such as background color, text color, and whether the label
 * is enabled.
 * </p>
 * @author Kao Li Ping B11505063
 */
public class DayLabel extends JLabel {

    /**
     * Constructs a {@code DayLabel} with the specified text, background color,
     * text color, and enabled state.
     *
     * @param text           the text to be displayed on the label
     * @param backgroundColor the background color of the label
     * @param textColor       the color of the text
     * @param isEnabled       whether the label is enabled
     */
    public DayLabel(String text, Color backgroundColor, Color textColor, boolean isEnabled) {
        super(text);
        setHorizontalAlignment(CENTER);
        setOpaque(true);
        setBackground(backgroundColor);
        setForeground(textColor);
        setEnabled(isEnabled);
        if (!isEnabled) {
            setBackground(Color.LIGHT_GRAY);
        }
        setBorder(BorderFactory.createLineBorder(Color.GRAY));
    }

    /**
     * Sets the background color of the label.
     *
     * @param backgroundColor the new background color
     */
    @Override
    public void setBackground(Color backgroundColor) {
        super.setBackground(backgroundColor);
    }

    /**
     * Sets the foreground (text) color of the label.
     *
     * @param textColor the new text color
     */
    @Override
    public void setForeground(Color textColor) {
        super.setForeground(textColor);
    }

    /**
     * Sets whether this label is enabled. Disabled labels will appear with a
     * light gray background.
     *
     * @param isEnabled {@code true} if this label should be enabled;
     *                  {@code false} otherwise
     */
    @Override
    public void setEnabled(boolean isEnabled) {
        super.setEnabled(isEnabled);
        if (!isEnabled) {
            setBackground(Color.LIGHT_GRAY);
        }
    }
}
