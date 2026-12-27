package com.sickrager.nativewebapp.helper

import java.util.Locale

/**
 * Erzeugt das JavaScript für Diagnose und begrenzten Bild-Fallback aus #389.
 *
 * Die native Position wird sowohl direkt als auch über den visuellen Viewport
 * in CSS-Pixel umgerechnet. So bleibt eine abweichende Zoom- oder Scrollabbildung
 * im Protokoll sichtbar. Der Elemente-Stack macht auch verdeckte Treffer sichtbar.
 */
internal object ImageDomDiagnostics {

    fun buildScript(x: Float, y: Float, density: Float): String {
        val safeDensity = if (density.isFinite() && density > 0f) density else 1f
        return SCRIPT
            .replace("__X__", x.toJsNumber())
            .replace("__Y__", y.toJsNumber())
            .replace("__DENSITY__", safeDensity.toJsNumber())
    }

    private fun Float.toJsNumber(): String =
        if (isFinite()) String.format(Locale.US, "%.3f", this) else "0.000"

    private const val SCRIPT = """(() => {
  try {
    const density = __DENSITY__;
    const vv = window.visualViewport;
    const scale = vv && vv.scale > 0 ? vv.scale : 1;
    const offsetLeft = vv ? vv.offsetLeft : 0;
    const offsetTop = vv ? vv.offsetTop : 0;
    const plainX = __X__ / density;
    const plainY = __Y__ / density;
    const visualX = plainX / scale + offsetLeft;
    const visualY = plainY / scale + offsetTop;
    const short = value => typeof value === 'string' && value ? value.slice(0, 300) : null;
    const describe = node => {
      if (!node) return null;
      const style = window.getComputedStyle(node);
      const rect = node.getBoundingClientRect();
      return {
        tag: node.tagName,
        id: short(node.id),
        cls: short(typeof node.className === 'string' ? node.className : null),
        currentSrc: short(node.currentSrc),
        src: short(node.src),
        backgroundImage: short(style.backgroundImage === 'none' ? null : style.backgroundImage),
        pointerEvents: style.pointerEvents,
        shadow: Boolean(node.shadowRoot),
        rect: [rect.left, rect.top, rect.width, rect.height]
      };
    };
    const plainHit = document.elementFromPoint(plainX, plainY);
    const visualHit = document.elementFromPoint(visualX, visualY);
    const stack = document.elementsFromPoint
      ? document.elementsFromPoint(visualX, visualY).slice(0, 8).map(describe)
      : [];
    const chain = [];
    let node = visualHit;
    for (let i = 0; node && i < 4; i++, node = node.parentElement) {
      chain.push(describe(node));
    }
    const candidates = visualHit ? [visualHit] : [];
    if (visualHit) {
      const found = visualHit.querySelectorAll('img,video,canvas,iframe,[style*="background-image"]');
      for (let i = 0; i < found.length && candidates.length < 6; i++) {
        candidates.push(found[i]);
      }
    }
    const imageNodes = [];
    if (visualHit && visualHit.tagName === 'IMG') imageNodes.push(visualHit);
    if (visualHit) {
      const foundImages = visualHit.querySelectorAll('img');
      for (let i = 0; i < foundImages.length; i++) imageNodes.push(foundImages[i]);
    }
    // Nur der Treffer und seine Nachfahren zählen. Ein Bild unter einem Text-Overlay
    // aus dem elementsFromPoint-Stack darf nicht zum Bild-Langdruck werden.
    // pointerEvents wird absichtlich nicht gefiltert, Facebook setzt es auf none.
    const fallbackImageCandidate = imageNodes.find(node => {
      const style = window.getComputedStyle(node);
      const rect = node.getBoundingClientRect();
      return style.display !== 'none' &&
        style.visibility !== 'hidden' && style.visibility !== 'collapse' &&
        parseFloat(style.opacity || '1') > 0 &&
        rect.width > 0 && rect.height > 0 &&
        visualX >= rect.left && visualX <= rect.left + rect.width &&
        visualY >= rect.top && visualY <= rect.top + rect.height;
    }) || null;
    return JSON.stringify({
      plain: [plainX, plainY],
      visual: [visualX, visualY],
      scale: scale,
      offset: [offsetLeft, offsetTop],
      dpr: window.devicePixelRatio,
      viewport: [window.innerWidth, window.innerHeight],
      url: short(window.location.href),
      plainHit: describe(plainHit),
      visualHit: describe(visualHit),
      stack: stack,
      chain: chain,
      candidates: candidates.map(describe),
      fallbackImageCandidate: describe(fallbackImageCandidate),
      fallbackImageUrl: fallbackImageCandidate
        ? fallbackImageCandidate.currentSrc || fallbackImageCandidate.src || null
        : null
    });
  } catch (e) {
    return JSON.stringify({error: String(e)});
  }
})()
"""
}
