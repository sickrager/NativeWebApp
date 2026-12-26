package com.sickrager.nativewebapp.helper

import java.util.Locale

/**
 * Erzeugt das rein diagnostische JavaScript für #389.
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
      candidates: candidates.map(describe)
    });
  } catch (e) {
    return JSON.stringify({error: String(e)});
  }
})()
"""
}
