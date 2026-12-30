package turbowin;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import javax.swing.JButton;
import javax.swing.SwingUtilities;
import org.junit.Assume;
import org.junit.Test;

public class StationDataWindowTest {
  @Test
  public void bottomControlsFitInTheWindow() throws Exception {
    Assume.assumeFalse(GraphicsEnvironment.isHeadless());
    SwingUtilities.invokeAndWait(() -> {
      mystationdata window = new mystationdata();
      try {
        window.setVisible(true);
        Container content = window.getContentPane();
        for (String label : new String[] {"OK", "Cancel", "import"}) {
          JButton button = findButton(content, label);
          assertNotNull(button);
          Rectangle bounds =
              SwingUtilities.convertRectangle(
                  button, new Rectangle(0, 0, button.getWidth(), button.getHeight()), content);
          assertTrue(
              label + " should fit within the window",
              content.getBounds().getSize().width >= bounds.x + bounds.width);
          assertTrue(
              label + " should fit within the window",
              content.getBounds().getSize().height >= bounds.y + bounds.height);
          assertTrue(button.getWidth() > 0 && button.getHeight() > 0);
        }
      } finally {
        window.dispose();
      }
    });
  }

  private static JButton findButton(Container parent, String text) {
    for (Component component : parent.getComponents()) {
      if (component instanceof JButton button && text.equals(button.getText())) {
        return button;
      }
      if (component instanceof Container container) {
        JButton button = findButton(container, text);
        if (button != null) {
          return button;
        }
      }
    }
    return null;
  }
}
