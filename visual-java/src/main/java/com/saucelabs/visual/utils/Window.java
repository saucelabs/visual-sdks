package com.saucelabs.visual.utils;

import java.util.Collections;
import java.util.List;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Point;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.UnsupportedCommandException;
import org.openqa.selenium.WebElement;

public class Window {
  private final JavascriptExecutor driver;

  public Window(JavascriptExecutor javascriptExecutor) {
    this.driver = javascriptExecutor;
  }

  /**
   * Returns the current scroll offset and viewport size. Falls back to an empty rectangle on
   * sessions that don't support JS execution (e.g. mobile browsers automated through Appium), since
   * there's no WebDriver-native equivalent for scroll position.
   */
  public Rectangle getViewport() {
    try {
      Object result = driver.executeScript(jsViewportTupleSnippet);
      return convertJsTupleToRectangle(result);
    } catch (UnsupportedCommandException e) {
      return new Rectangle(0, 0, 0, 0);
    }
  }

  public Rectangle scrollTo(Point point) {
    Object result =
        driver.executeScript(
            String.format(
                    "window.scrollTo({left: %d, top: %d, behavior: 'instant'});", point.x, point.y)
                + jsViewportTupleSnippet);
    return convertJsTupleToRectangle(result);
  }

  /**
   * Capture the scroll offsets of every scrollable ancestor of the given element, so they can be
   * restored after an operation that may scroll them (e.g. scrollIntoView). The window scroll
   * position is tracked separately via getViewport() / scrollTo().
   *
   * @param element the element whose scrollable ancestors should be captured; may be null
   * @return opaque scroll state to pass to restoreNestedScrollState
   */
  public List<?> saveNestedScrollState(WebElement element) {
    if (element == null) {
      return Collections.emptyList();
    }
    Object result = driver.executeScript(jsSaveNestedScrollSnippet, element);
    return result instanceof List<?> ? (List<?>) result : Collections.emptyList();
  }

  /**
   * Restore the scroll offsets previously captured with saveNestedScrollState.
   *
   * @param state the state returned by saveNestedScrollState
   */
  public void restoreNestedScrollState(List<?> state) {
    if (state == null || state.isEmpty()) {
      return;
    }
    driver.executeScript(jsRestoreNestedScrollSnippet, state);
  }

  /** Id of the style tag injected into the page to hide elements overlapping the clip element. */
  public static final String HIDE_OVERLAPPING_STYLE_ID = "sauce-visual-hide-overlapping";

  /** Attribute applied to elements hidden by hideElementsOverlapping. */
  public static final String HIDE_OVERLAPPING_ATTRIBUTE = "data-sauce-visual-hidden";

  /**
   * Hit tests the given element and hides every element painted on top of it, so that the clipped
   * screenshot shows the element itself rather than e.g. a sticky header, cookie banner or tooltip
   * covering it. This happens in a single round trip:
   *
   * <ul>
   *   <li>Elements on top of the target are found purely by hit testing: elementsFromPoint() on the
   *       target's own root at an evenly spaced grid of points spanning the target edge to edge (at
   *       most ~10k points, at least 4px apart), with pointer-events temporarily forced on so that
   *       pointer-events: none overlays are found too. Only elements before the target in the
   *       hit-test stack (i.e. painted above it) are collected, never its ancestors or descendants.
   *       Overlays thinner than the grid spacing can slip between points.
   *   <li>The results are deduplicated to their outermost element. Every ancestor of those that
   *       overlaps the target, paints something of its own (a background, a shadow, a backdrop
   *       filter, including through a ::before / ::after) and is itself painted in front of the
   *       target is hidden as well, up to but not including the target's own ancestors. Hit testing
   *       never reports some boxes at all - a table row or row group in Blink, or a box that opts
   *       out with pointer-events - so a header bar built out of one would keep covering the target
   *       once only its cells or links were hidden.
   *   <li>What's left is lifted to a common parent when every child of that parent is hidden and
   *       the parent's own box doesn't touch the target, so only a few elements get marked.
   *   <li>A style tag with id {@value #HIDE_OVERLAPPING_STYLE_ID} hides every element marked with
   *       {@value #HIDE_OVERLAPPING_ATTRIBUTE} (and its descendants) with visibility: hidden, which
   *       doesn't change the page layout.
   * </ul>
   *
   * <p>When fullPage is true, the window is scrolled across the whole target to hit test parts
   * outside the viewport, then the original scroll position is restored. Call
   * restoreHiddenElements() afterward to undo every change made to the page.
   *
   * @param element the element to uncover
   * @param fullPage whether the whole element will be captured, rather than only the part visible
   *     in the viewport
   */
  public void hideElementsOverlapping(WebElement element, boolean fullPage) {
    if (element == null) {
      return;
    }
    driver.executeScript(
        jsHideOverlappingSnippet,
        element,
        fullPage,
        HIDE_OVERLAPPING_STYLE_ID,
        HIDE_OVERLAPPING_ATTRIBUTE);
  }

  /**
   * Undo hideElementsOverlapping: removes the hidden attribute from every marked element and
   * deletes the injected style tag. Safe to call when nothing has been hidden.
   */
  public void restoreHiddenElements() {
    driver.executeScript(
        jsRestoreHiddenSnippet, HIDE_OVERLAPPING_STYLE_ID, HIDE_OVERLAPPING_ATTRIBUTE);
  }

  private static final String jsRestoreHiddenSnippet =
      "const [styleId, attr] = arguments;\n"
          + "document.querySelectorAll('[' + attr + ']').forEach((el) => el.removeAttribute(attr));\n"
          + "const style = document.getElementById(styleId);\n"
          + "if (style) style.remove();";

  private static final String jsHideOverlappingSnippet =
      "const [target, fullPage, styleId, attr] = arguments;\n"
          // clear out anything left behind by a previous check that never got cleaned up
          + "document.querySelectorAll('[' + attr + ']').forEach((el) => el.removeAttribute(attr));\n"
          + "const stale = document.getElementById(styleId);\n"
          + "if (stale) stale.remove();\n"
          // upper bound on hit-test points per viewport; the grid spacing grows for large targets
          + "const MAX_GRID_POINTS = 10000;\n"
          + "const MIN_GRID_STEP = 4;\n"
          + "const MAX_SCROLL_STEPS = 100;\n"
          + "const style = document.createElement('style');\n"
          + "style.id = styleId;\n"
          // make everything hit-testable during the scan so pointer-events: none overlays count
          + "style.textContent = '* { pointer-events: auto !important; }';\n"
          + "(document.head || document.documentElement).appendChild(style);\n"
          + "const isTargetOrChild = (el) => el === target || target.contains(el);\n"
          // Hit test against the target's own root. For an element inside a shadow tree
          // document.elementsFromPoint() retargets to the host and never reports the element
          // itself, so every point would be skipped and nothing would be hidden. A shadow root's
          // own elementsFromPoint() reports it, in the same stack as the elements outside it. For
          // an ordinary element this is document, i.e. unchanged.
          + "const hitRoot = target.getRootNode && target.getRootNode()\n"
          + "    && typeof target.getRootNode().elementsFromPoint === 'function'\n"
          + "  ? target.getRootNode() : document;\n"
          + "const occluders = new Set();\n"
          + "const scanViewport = () => {\n"
          + "  const vw = document.documentElement.clientWidth || window.innerWidth;\n"
          + "  const vh = document.documentElement.clientHeight || window.innerHeight;\n"
          + "  const t = target.getBoundingClientRect();\n"
          + "  const left = Math.max(t.left, 0), top = Math.max(t.top, 0);\n"
          + "  const right = Math.min(t.right, vw), bottom = Math.min(t.bottom, vh);\n"
          + "  if (right <= left || bottom <= top) return;\n"
          // evenly spaced points spanning the visible part of the target edge to edge (inset half a
          // pixel so edge points still land inside it)
          + "  const w = right - left, h = bottom - top;\n"
          + "  const step = Math.max(MIN_GRID_STEP, Math.sqrt((w * h) / MAX_GRID_POINTS));\n"
          + "  const axis = (start, size) => {\n"
          + "    const n = Math.max(1, Math.ceil(size / step) + 1);\n"
          + "    if (n === 1 || size <= 1) return [start + size / 2];\n"
          + "    return Array.from({length: n}, (_, i) => start + 0.5 + (i * (size - 1)) / (n - 1));\n"
          + "  };\n"
          + "  const xs = axis(left, w);\n"
          + "  for (const y of axis(top, h)) for (const x of xs) {\n"
          + "    const stack = hitRoot.elementsFromPoint(x, y);\n"
          // everything before the last target-or-descendant entry is painted above the target.
          // if the target isn't in the stack at all (e.g. a rounded corner) we can't tell what's
          // above vs below it, so skip the point.
          + "    let last = -1;\n"
          + "    for (let j = stack.length - 1; j >= 0; j--) {\n"
          + "      if (isTargetOrChild(stack[j])) { last = j; break; }\n"
          + "    }\n"
          + "    for (let j = 0; j < last; j++) {\n"
          + "      const el = stack[j];\n"
          + "      if (!isTargetOrChild(el) && !el.contains(target)) occluders.add(el);\n"
          + "    }\n"
          + "  }\n"
          + "};\n"
          + "try {\n"
          + "  if (fullPage) {\n"
          + "    const startX = window.scrollX, startY = window.scrollY;\n"
          + "    const vw = Math.max(1, document.documentElement.clientWidth || window.innerWidth);\n"
          + "    const vh = Math.max(1, document.documentElement.clientHeight || window.innerHeight);\n"
          + "    const t = target.getBoundingClientRect();\n"
          + "    const docLeft = t.left + startX, docTop = t.top + startY;\n"
          + "    let steps = 0;\n"
          + "    for (let y = docTop; y < docTop + t.height && steps < MAX_SCROLL_STEPS; y += vh) {\n"
          + "      for (let x = docLeft; x < docLeft + t.width && steps < MAX_SCROLL_STEPS; x += vw) {\n"
          + "        window.scrollTo({left: x, top: y, behavior: 'instant'});\n"
          + "        scanViewport();\n"
          + "        steps++;\n"
          + "      }\n"
          + "    }\n"
          + "    window.scrollTo({left: startX, top: startY, behavior: 'instant'});\n"
          + "  } else {\n"
          + "    scanViewport();\n"
          + "  }\n"
          + "  const t = target.getBoundingClientRect();\n"
          + "  const touchesTarget = (r) =>\n"
          + "    r.left < t.right && r.right > t.left && r.top < t.bottom && r.bottom > t.top;\n"
          + "  const hasOwnText = (el) => [...el.childNodes].some(\n"
          + "    (n) => n.nodeType === Node.TEXT_NODE && n.textContent.trim() !== '');\n"
          // whether an element paints anything of its own that hides what is behind it
          + "  const conceals = (el) => ['', '::before', '::after'].some((pseudo) => {\n"
          + "    const cs = getComputedStyle(el, pseudo || null);\n"
          + "    if (!cs || cs.visibility === 'hidden' || cs.display === 'none') return false;\n"
          + "    if (pseudo && (!cs.content || cs.content === 'none' || cs.content === 'normal')) return false;\n"
          + "    if (cs.backgroundImage !== 'none' || cs.boxShadow !== 'none') return true;\n"
          + "    if (cs.backdropFilter && cs.backdropFilter !== 'none') return true;\n"
          + "    const rgba = /^rgba?\\(([^)]+)\\)/.exec(cs.backgroundColor || '');\n"
          + "    const parts = rgba ? rgba[1].split(',') : [];\n"
          + "    return parts.length > 0 && (parts.length < 4 || parseFloat(parts[3]) > 0);\n"
          + "  });\n"
          // Whether an element is painted in front of the target. An ancestor of an occluder is
          // NOT necessarily in front of it: z-index on a child of a box that isn't a stacking
          // context lifts the child out on its own, leaving the box itself behind the target. So
          // ask the hit test where the two boxes meet. Coming back after the target means behind
          // it - leave it alone, it may be what shows through a transparent target. Not coming
          // back at all means it isn't hit-testable (a table row, pointer-events), which is the
          // case the scan cannot see and this pass exists for.
          + "  const aboveTarget = (el) => {\n"
          + "    const r = el.getBoundingClientRect();\n"
          + "    const vw = document.documentElement.clientWidth || window.innerWidth;\n"
          + "    const vh = document.documentElement.clientHeight || window.innerHeight;\n"
          + "    const x1 = Math.max(r.left, t.left, 0), y1 = Math.max(r.top, t.top, 0);\n"
          + "    const x2 = Math.min(r.right, t.right, vw), y2 = Math.min(r.bottom, t.bottom, vh);\n"
          + "    if (x2 <= x1 || y2 <= y1) return false;\n"
          + "    const stack = hitRoot.elementsFromPoint((x1 + x2) / 2, (y1 + y2) / 2);\n"
          + "    const idx = stack.indexOf(el);\n"
          + "    if (idx === -1) return true;\n"
          + "    let lastT = -1;\n"
          + "    for (let j = stack.length - 1; j >= 0; j--) {\n"
          + "      if (isTargetOrChild(stack[j])) { lastT = j; break; }\n"
          + "    }\n"
          + "    return lastT === -1 || idx < lastT;\n"
          + "  };\n"
          // keep only the outermost elements - hiding a parent hides its children too
          + "  const outermost = (found) => new Set([...found].filter((el) => {\n"
          + "    for (let p = el.parentElement; p; p = p.parentElement) if (found.has(p)) return false;\n"
          + "    return true;\n"
          + "  }));\n"
          + "  let roots = outermost(occluders);\n"
          // The scan can only collect an element at a point where the target is in the hit-test
          // stack too, so a bar that never comes back from a hit test at all - a table row or row
          // group, which Blink leaves out, or a box that opts out with pointer-events - keeps
          // covering the target once only its children are hidden. Walk up from each occluder and
          // hide those as well, stopping below the target's own ancestors (hiding one would take
          // the target with it) and skipping anything painted behind the target.
          + "  for (const el of roots) {\n"
          + "    for (let p = el.parentElement;\n"
          + "         p && p !== document.body && p !== document.documentElement;\n"
          + "         p = p.parentElement) {\n"
          + "      if (p.contains(target)) break;\n"
          + "      if (touchesTarget(p.getBoundingClientRect()) && conceals(p) && aboveTarget(p)) {\n"
          + "        occluders.add(p);\n"
          + "      }\n"
          + "    }\n"
          + "  }\n"
          + "  roots = outermost(occluders);\n"
          // lift to a common parent when every child of the parent is hidden, the parent's own box
          // doesn't touch the target and it has no text of its own - hiding it then changes nothing
          // else inside the clipped area.
          + "  let changed = true;\n"
          + "  while (changed) {\n"
          + "    changed = false;\n"
          + "    const parents = new Set([...roots].map((el) => el.parentElement));\n"
          + "    for (const p of parents) {\n"
          + "      if (!p || p === document.body || p === document.documentElement) continue;\n"
          + "      if (p.contains(target) || hasOwnText(p)) continue;\n"
          + "      if (![...p.children].every((c) => roots.has(c))) continue;\n"
          + "      if (touchesTarget(p.getBoundingClientRect())) continue;\n"
          + "      for (const c of p.children) roots.delete(c);\n"
          + "      roots.add(p);\n"
          + "      changed = true;\n"
          + "    }\n"
          + "  }\n"
          + "  style.textContent = '[' + attr + '], [' + attr + '] * { visibility: hidden !important; transition: none !important; }';\n"
          // The style tag below lives in the document, and stylesheets don't cross a shadow
          // boundary, so marking an element inside a shadow tree would hide nothing and leave an
          // attribute behind that the cleanup query can't find either. Skip those.
          + "  roots.forEach((el) => {\n"
          + "    if (!el.getRootNode || el.getRootNode() === document) el.setAttribute(attr, '');\n"
          + "  });\n"
          + "  return roots.size;\n"
          + "} catch (e) {\n"
          + "  style.remove();\n"
          + "  document.querySelectorAll('[' + attr + ']').forEach((el) => el.removeAttribute(attr));\n"
          + "  throw e;\n"
          + "}";

  private final String jsSaveNestedScrollSnippet =
      "const [element] = arguments;\n"
          + "const saved = [];\n"
          + "let el = element ? element.parentElement : null;\n"
          + "while (el && el !== document.documentElement && el !== document.body) {\n"
          + "  if (el.scrollHeight > el.clientHeight || el.scrollWidth > el.clientWidth) {\n"
          + "    saved.push([el, el.scrollTop, el.scrollLeft]);\n"
          + "  }\n"
          + "  el = el.parentElement;\n"
          + "}\n"
          + "return saved;";

  // scrollTo with behavior 'instant' because plain scrollTop assignment respects
  // `scroll-behavior: smooth` and would race the user's next command
  private final String jsRestoreNestedScrollSnippet =
      "const saved = arguments[0];\n"
          + "for (const entry of saved) {\n"
          + "  if (!entry[0]) continue;\n"
          + "  entry[0].scrollTo({top: entry[1], left: entry[2], behavior: 'instant'});\n"
          + "}";

  private final String jsViewportTupleSnippet =
      "return [Math.round(window.scrollX), Math.round(window.scrollY), Math.round(window.innerWidth), Math.round(window.innerHeight)];";

  private Rectangle convertJsTupleToRectangle(Object result) {
    if (!(result instanceof List<?>)) {
      return new Rectangle(0, 0, 0, 0);
    }

    List<?> list = (List<?>) result;
    Object rawScrollX = list.get(0);
    Object rawScrollY = list.get(1);
    Object rawWidth = list.get(2);
    Object rawHeight = list.get(3);

    int scrollX = rawScrollX instanceof Long ? ((Long) rawScrollX).intValue() : 0;
    int scrollY = rawScrollY instanceof Long ? ((Long) rawScrollY).intValue() : 0;
    int width = rawWidth instanceof Long ? ((Long) rawWidth).intValue() : 0;
    int height = rawHeight instanceof Long ? ((Long) rawHeight).intValue() : 0;

    return new Rectangle(scrollX, scrollY, height, width);
  }
}
