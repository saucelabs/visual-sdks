package com.saucelabs.visual.utils;

import static org.junit.jupiter.api.Assertions.*;

import com.saucelabs.visual.exception.VisualApiException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import javax.xml.parsers.DocumentBuilderFactory;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Rectangle;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

class NativePageSourceClipperTest {

  // Catalog-like iOS hierarchy: a clipped fragment at y=113 (points), one price label inside the
  // clip, one in an off-screen cell below it, and a header above the clip.
  private static final String IOS_PAGE_SOURCE =
      "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
          + "<AppiumAUT>"
          + "<XCUIElementTypeApplication x=\"0\" y=\"0\" width=\"393\" height=\"852\">"
          + "<XCUIElementTypeWindow x=\"0\" y=\"0\" width=\"393\" height=\"852\">"
          + "<XCUIElementTypeOther x=\"0\" y=\"0\" width=\"393\" height=\"113\" name=\"header\"/>"
          + "<XCUIElementTypeCollectionView x=\"0\" y=\"113\" width=\"393\" height=\"635\">"
          + "<XCUIElementTypeStaticText x=\"18\" y=\"395\" width=\"62\" height=\"18\" label=\"$ 29.99\"/>"
          + "<XCUIElementTypeStaticText x=\"18\" y=\"949\" width=\"62\" height=\"18\" label=\"$ 29.99\"/>"
          + "</XCUIElementTypeCollectionView>"
          + "</XCUIElementTypeWindow>"
          + "</XCUIElementTypeApplication>"
          + "</AppiumAUT>";

  // Selenium Rectangle constructor order is (x, y, height, width).
  private static final Rectangle IOS_CLIP = new Rectangle(0, 113, 635, 393);

  @Test
  void iosRectsAreShiftedToClipRelativeCoordinates() {
    Document result =
        parse(NativePageSourceClipper.clipPageSource(IOS_PAGE_SOURCE, IOS_CLIP, false));

    // CollectionView at y=113 becomes the clip origin.
    Element collectionView = single(result, "XCUIElementTypeCollectionView");
    assertEquals("0", collectionView.getAttribute("x"));
    assertEquals("0", collectionView.getAttribute("y"));

    // Price label inside the clip: 395 - 113 = 282; width/height untouched.
    List<Element> labels = all(result, "XCUIElementTypeStaticText");
    assertEquals("18", labels.get(0).getAttribute("x"));
    assertEquals("282", labels.get(0).getAttribute("y"));
    assertEquals("62", labels.get(0).getAttribute("width"));
    assertEquals("18", labels.get(0).getAttribute("height"));

    // Window shifts above the origin.
    Element window = single(result, "XCUIElementTypeWindow");
    assertEquals("-113", window.getAttribute("y"));
  }

  @Test
  void iosElementsOutsideClipAreKeptAndShifted() {
    Document result =
        parse(NativePageSourceClipper.clipPageSource(IOS_PAGE_SOURCE, IOS_CLIP, false));

    // Header above the clip stays, shifted to negative coordinates.
    Element header = single(result, "XCUIElementTypeOther");
    assertEquals("-113", header.getAttribute("y"));

    // Off-screen cell label below the clip stays too: 949 - 113 = 836.
    List<Element> labels = all(result, "XCUIElementTypeStaticText");
    assertEquals(2, labels.size());
    assertEquals("836", labels.get(1).getAttribute("y"));
  }

  @Test
  void iosCoordinatelessRootsAreKeptUntouched() {
    Document result =
        parse(NativePageSourceClipper.clipPageSource(IOS_PAGE_SOURCE, IOS_CLIP, false));

    assertEquals("AppiumAUT", result.getDocumentElement().getTagName());
    assertFalse(result.getDocumentElement().hasAttribute("x"));
    assertEquals(1, all(result, "XCUIElementTypeApplication").size());
  }

  @Test
  void androidBoundsAreShifted() {
    String pageSource =
        "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
            + "<hierarchy rotation=\"0\">"
            + "<android.widget.FrameLayout bounds=\"[0,0][1080,2400]\">"
            + "<android.widget.TextView bounds=\"[54,1185][240,1239]\" text=\"$ 29.99\"/>"
            + "<android.widget.TextView bounds=\"[54,2847][240,2901]\" text=\"$ 29.99\"/>"
            + "</android.widget.FrameLayout>"
            + "</hierarchy>";
    Rectangle clip = new Rectangle(0, 340, 1905, 1080);

    Document result = parse(NativePageSourceClipper.clipPageSource(pageSource, clip, true));

    // Both text views stay; corners shifted by -340, including the one below the clip.
    List<Element> textViews = all(result, "android.widget.TextView");
    assertEquals(2, textViews.size());
    assertEquals("[54,845][240,899]", textViews.get(0).getAttribute("bounds"));
    assertEquals("[54,2507][240,2561]", textViews.get(1).getAttribute("bounds"));

    // Frame layout shifts too; the coordinateless hierarchy root is untouched.
    Element frame = single(result, "android.widget.FrameLayout");
    assertEquals("[0,-340][1080,2060]", frame.getAttribute("bounds"));
    assertFalse(result.getDocumentElement().hasAttribute("bounds"));
  }

  @Test
  void iosFractionalCoordinatesAreShiftedAndRounded() {
    // XCUITest emits fractional points on scaled displays; they must still shift.
    String pageSource =
        "<AppiumAUT>"
            + "<XCUIElementTypeStaticText x=\"18.333333333333332\" y=\"395.66666666666669\""
            + " width=\"61.666666666666664\" height=\"18\" label=\"inside\"/>"
            + "<XCUIElementTypeStaticText x=\"18\" y=\"949.33333333333337\" width=\"62\""
            + " height=\"18\" label=\"below clip\"/>"
            + "</AppiumAUT>";
    Rectangle clip = new Rectangle(0, 113, 635, 393);

    Document result = parse(NativePageSourceClipper.clipPageSource(pageSource, clip, false));

    List<Element> labels = all(result, "XCUIElementTypeStaticText");
    assertEquals(2, labels.size());
    assertEquals("18", labels.get(0).getAttribute("x"));
    // 396 (rounded) - 113 = 283
    assertEquals("283", labels.get(0).getAttribute("y"));
    // 949 (rounded) - 113 = 836
    assertEquals("836", labels.get(1).getAttribute("y"));
  }

  @Test
  void iosElementsWithPartialCoordinatesAreKeptUntouched() {
    // Missing width/height means the rect isn't parseable as a whole - x/y must not be shifted.
    String pageSource =
        "<AppiumAUT>"
            + "<XCUIElementTypeOther x=\"10\" y=\"200\" name=\"partial\"/>"
            + "<XCUIElementTypeStaticText x=\"18\" y=\"395\" width=\"62\" height=\"18\"/>"
            + "</AppiumAUT>";

    Document result = parse(NativePageSourceClipper.clipPageSource(pageSource, IOS_CLIP, false));

    Element partial = single(result, "XCUIElementTypeOther");
    assertEquals("10", partial.getAttribute("x"));
    assertEquals("200", partial.getAttribute("y"));
    // The fully-specified sibling still shifts.
    assertEquals("282", single(result, "XCUIElementTypeStaticText").getAttribute("y"));
  }

  @Test
  void androidNegativeBoundsAreShifted() {
    // UiAutomator can report negative corners for views partially scrolled off-screen.
    String pageSource =
        "<hierarchy rotation=\"0\">"
            + "<android.widget.TextView bounds=\"[-20,-50][240,100]\"/>"
            + "</hierarchy>";
    Rectangle clip = new Rectangle(0, 340, 1905, 1080);

    Document result = parse(NativePageSourceClipper.clipPageSource(pageSource, clip, true));

    assertEquals(
        "[-20,-390][240,-240]", single(result, "android.widget.TextView").getAttribute("bounds"));
  }

  @Test
  void unparseablePageSourceThrows() {
    assertThrows(
        VisualApiException.class,
        () -> NativePageSourceClipper.clipPageSource("<not-closed", IOS_CLIP, false));
  }

  private static Document parse(String xml) {
    try {
      return DocumentBuilderFactory.newInstance()
          .newDocumentBuilder()
          .parse(new InputSource(new StringReader(xml)));
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  private static List<Element> all(Document doc, String tagName) {
    NodeList nodes = doc.getElementsByTagName(tagName);
    List<Element> elements = new ArrayList<>();
    for (int i = 0; i < nodes.getLength(); i++) {
      elements.add((Element) nodes.item(i));
    }
    return elements;
  }

  private static Element single(Document doc, String tagName) {
    List<Element> elements = all(doc, tagName);
    assertEquals(1, elements.size(), "expected exactly one <" + tagName + ">");
    return elements.get(0);
  }
}
