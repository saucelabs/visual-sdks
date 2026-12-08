package com.saucelabs.visual.utils;

import com.saucelabs.visual.exception.VisualApiException;
import java.io.StringReader;
import java.io.StringWriter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.openqa.selenium.Rectangle;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.ErrorHandler;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

/**
 * Rewrites a native app's page source (its view hierarchy XML) so element coordinates match a
 * screenshot that was clipped to an element: every rect is shifted into clip-relative coordinates.
 * No elements are removed - content outside the clip keeps its (now negative or out-of-bounds)
 * coordinates, leaving the hierarchy itself untouched.
 *
 * <p>iOS (XCUITest) rects are x/y/width/height attributes in points; Android (UiAutomator2) uses
 * bounds="[x1,y1][x2,y2]" in pixels. Both match the units of WebElement#getRect() on their
 * platform, so the clip rect obtained from the clip element needs no unit conversion.
 */
public class NativePageSourceClipper {

  private static final Pattern BOUNDS_PATTERN =
      Pattern.compile("^\\[(-?\\d+),(-?\\d+)]\\[(-?\\d+),(-?\\d+)]$");

  private static final ErrorHandler QUIET_ERROR_HANDLER =
      new ErrorHandler() {
        @Override
        public void warning(SAXParseException e) {}

        @Override
        public void error(SAXParseException e) throws SAXException {
          throw e;
        }

        @Override
        public void fatalError(SAXParseException e) throws SAXException {
          throw e;
        }
      };

  private NativePageSourceClipper() {}

  /**
   * Shifts all element rects by the clip origin. Elements without parseable coordinates (e.g. the
   * AppiumAUT / hierarchy roots) are left untouched.
   *
   * @param pageSource the raw view hierarchy XML from WebDriver#getPageSource()
   * @param clipRect the clip element's rect, in the platform's page source units
   * @param android true for Android (bounds attribute), false for iOS (x/y/width/height attributes)
   * @throws VisualApiException when the page source cannot be parsed or re-serialized
   */
  public static String clipPageSource(String pageSource, Rectangle clipRect, boolean android) {
    try {
      DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
      factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
      factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
      DocumentBuilder builder = factory.newDocumentBuilder();
      // The default handler prints "[Fatal Error] ..." to stderr before throwing; rethrow
      // silently instead - the caller logs the failure.
      builder.setErrorHandler(QUIET_ERROR_HANDLER);
      Document doc = builder.parse(new InputSource(new StringReader(pageSource)));

      shiftElement(doc.getDocumentElement(), clipRect, android);

      TransformerFactory transformerFactory = TransformerFactory.newInstance();
      transformerFactory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
      Transformer transformer = transformerFactory.newTransformer();
      // wrapNativePageSource strips any declaration and provides its own
      transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");
      StringWriter writer = new StringWriter();
      transformer.transform(new DOMSource(doc), new StreamResult(writer));
      return writer.toString();
    } catch (Exception e) {
      throw new VisualApiException("Unable to clip native page source: " + e.getMessage(), e);
    }
  }

  private static void shiftElement(Element element, Rectangle clipRect, boolean android) {
    NodeList nodes = element.getChildNodes();
    for (int i = 0; i < nodes.getLength(); i++) {
      Node node = nodes.item(i);
      if (node instanceof Element) {
        shiftElement((Element) node, clipRect, android);
      }
    }

    int[] rect = android ? parseBounds(element) : parseXYWH(element);
    if (rect == null) {
      // No parseable coordinates (wrapper roots, exotic elements): leave untouched.
      return;
    }

    writeRect(
        element, rect[0] - clipRect.getX(), rect[1] - clipRect.getY(), rect[2], rect[3], android);
  }

  /** Returns {x, y, width, height} or null when not parseable. */
  private static int[] parseXYWH(Element element) {
    try {
      // XCUITest emits fractional point values on scaled displays (e.g. y="395.33333333333331"),
      // so parse as double and round.
      return new int[] {
        (int) Math.round(Double.parseDouble(element.getAttribute("x"))),
        (int) Math.round(Double.parseDouble(element.getAttribute("y"))),
        (int) Math.round(Double.parseDouble(element.getAttribute("width"))),
        (int) Math.round(Double.parseDouble(element.getAttribute("height")))
      };
    } catch (NumberFormatException e) {
      return null;
    }
  }

  /** Returns {x, y, width, height} or null when not parseable. */
  private static int[] parseBounds(Element element) {
    Matcher matcher = BOUNDS_PATTERN.matcher(element.getAttribute("bounds"));
    if (!matcher.matches()) {
      return null;
    }
    int x1 = Integer.parseInt(matcher.group(1));
    int y1 = Integer.parseInt(matcher.group(2));
    int x2 = Integer.parseInt(matcher.group(3));
    int y2 = Integer.parseInt(matcher.group(4));
    return new int[] {x1, y1, x2 - x1, y2 - y1};
  }

  private static void writeRect(
      Element element, int x, int y, int width, int height, boolean android) {
    if (android) {
      element.setAttribute(
          "bounds", "[" + x + "," + y + "][" + (x + width) + "," + (y + height) + "]");
    } else {
      element.setAttribute("x", String.valueOf(x));
      element.setAttribute("y", String.valueOf(y));
    }
  }
}
