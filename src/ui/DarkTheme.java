package src.ui;

import javax.swing.BorderFactory;
import javax.swing.UIManager;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.Color;

/**
 * Dark colors for the parts Swing creates on its own:
 * popup dialogs, scrollbars and tooltips.
 * Call apply() once, before any window is created.
 */
public final class DarkTheme {

    private DarkTheme() {
    }

    public static void apply() {

        Color card = new Color(27, 33, 48);
        Color input = new Color(20, 25, 37);
        Color neutral = new Color(44, 53, 74);
        Color border = new Color(50, 60, 82);
        Color selection = new Color(55, 48, 92);
        Color text = new Color(230, 234, 242);
        Color grayText = new Color(150, 161, 182);

        // Popup dialogs
        UIManager.put("Panel.background", card);
        UIManager.put("OptionPane.background", card);
        UIManager.put("OptionPane.messageForeground", text);

        // Text box inside input dialogs
        UIManager.put("TextField.background", input);
        UIManager.put("TextField.foreground", text);
        UIManager.put("TextField.caretForeground", text);
        UIManager.put("TextField.selectionBackground", selection);
        UIManager.put("TextField.selectionForeground", text);
        UIManager.put("TextField.border",
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(border),
                        BorderFactory.createEmptyBorder(4, 6, 4, 6)
                ));

        // Dialog buttons (OK, Cancel, Yes, No)
        UIManager.put("Button.background", neutral);
        UIManager.put("Button.foreground", text);
        UIManager.put("Button.select", selection);
        UIManager.put("Button.focus", grayText);
        UIManager.put("Button.gradient", null);
        UIManager.put("Button.border",
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(border),
                        BorderFactory.createEmptyBorder(5, 14, 5, 14)
                ));

        // Scrollbars: the basic style accepts custom colors
        UIManager.put("ScrollBarUI", BasicScrollBarUI.class.getName());
        UIManager.put("ScrollBar.background", input);
        UIManager.put("ScrollBar.track", input);
        UIManager.put("ScrollBar.trackHighlight", neutral);
        UIManager.put("ScrollBar.thumb", neutral);
        UIManager.put("ScrollBar.thumbHighlight", border);
        UIManager.put("ScrollBar.thumbShadow", border);
        // Also used for the arrow triangles
        UIManager.put("ScrollBar.thumbDarkShadow", grayText);

        // Tooltips
        UIManager.put("ToolTip.background", neutral);
        UIManager.put("ToolTip.foreground", text);
        UIManager.put("ToolTip.border",
                BorderFactory.createLineBorder(border));
    }
}
