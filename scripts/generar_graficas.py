#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""Genera las gráficas SVG de HY320 Launcher a partir de los CSV de docs/data/.

Uso:
    python3 scripts/generar_graficas.py
    python3 scripts/generar_graficas.py --png   # además, PNG con rsvg-convert si está instalado

Sin dependencias externas (solo biblioteca estándar). Las gráficas son SVG vectoriales
legibles en GitHub; los datos de origen se conservan en docs/data/.
"""
import csv
import math
import os
import shutil
import subprocess
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DATA = os.path.join(ROOT, 'docs', 'data')
OUT = os.path.join(ROOT, 'docs', 'imagenes', 'graficas')

# Paleta coherente con la aplicación (docs/DISENO.md)
C = {
    'bg': '#FFFFFF',
    'ink': '#0A0F14',
    'muted': '#5B6B78',
    'grid': '#E3EBF0',
    'axis': '#B9C6D0',
    'neutral': '#8FA3B3',
    'neutral2': '#C3CFD8',
    'green_dark': '#1E4434',
    'green': '#2E7A54',
    'green_soft': '#7CCBA2',
    'accent': '#4CE89C',
    'accent_dark': '#163B2A',
    'warn': '#E0A23C',
    'card': '#F7FAFC',
}
FONT = 'DejaVu Sans, Liberation Sans, Arial, sans-serif'


def esc(s):
    return (str(s).replace('&', '&amp;').replace('<', '&lt;').replace('>', '&gt;')
            .replace('"', '&quot;'))


def es(x, dec=2):
    """Número en formato español (coma decimal, punto de miles)."""
    s = f'{x:,.{dec}f}'
    return s.replace(',', '\x00').replace('.', ',').replace('\x00', '.')


def text(x, y, s, size=13, fill=None, weight='normal', anchor='start', opacity=None, family=None):
    extra = f' opacity="{opacity}"' if opacity is not None else ''
    fam = family or FONT
    return (f'<text x="{x:.1f}" y="{y:.1f}" font-family="{fam}" font-size="{size}" '
            f'fill="{fill or C["ink"]}" font-weight="{weight}" text-anchor="{anchor}"{extra}>{esc(s)}</text>')


def rect(x, y, w, h, fill, rx=0, stroke=None, sw=1, opacity=None):
    s = f' stroke="{stroke}" stroke-width="{sw}"' if stroke else ''
    o = f' opacity="{opacity}"' if opacity is not None else ''
    return f'<rect x="{x:.1f}" y="{y:.1f}" width="{max(w, 0):.1f}" height="{max(h, 0):.1f}" rx="{rx}" fill="{fill}"{s}{o}/>'


def line(x1, y1, x2, y2, stroke, sw=1, dash=None):
    d = f' stroke-dasharray="{dash}"' if dash else ''
    return f'<line x1="{x1:.1f}" y1="{y1:.1f}" x2="{x2:.1f}" y2="{y2:.1f}" stroke="{stroke}" stroke-width="{sw}"{d}/>'


def doc(w, h, body, titulo, descripcion):
    return (f'<svg xmlns="http://www.w3.org/2000/svg" width="{w}" height="{h}" viewBox="0 0 {w} {h}" '
            f'role="img" aria-labelledby="titulo desc">\n'
            f'<title id="titulo">{esc(titulo)}</title>\n<desc id="desc">{esc(descripcion)}</desc>\n'
            + '\n'.join(body) + '\n</svg>\n')


def header(titulo, subtitulo, w=960):
    return ['', text(36, 46, titulo, 23, C['ink'], 'bold'),
            text(36, 70, subtitulo, 13, C['muted'])]


def wrap_line(s, max_chars=126):
    words = s.split(' ')
    lines, cur = [], ''
    for w in words:
        if not cur:
            cur = w
        elif len(cur) + 1 + len(w) <= max_chars:
            cur += ' ' + w
        else:
            lines.append(cur); cur = w
    if cur:
        lines.append(cur)
    return lines


def footer(lines, y=470, w=960):
    out = []
    yy = y
    for raw in lines:
        for l in wrap_line(raw):
            out.append(text(36, yy, l, 10.5, C['muted']))
            yy += 14
    return out


def load_csv(name):
    with open(os.path.join(DATA, name), newline='', encoding='utf-8') as f:
        return list(csv.DictReader(f))


LAUNCHERS = load_csv('rendimiento_launchers.csv')
OPT = load_csv('optimizacion_2f.csv')
MON = load_csv('monitor_2g.csv')


def row(serie, cond_fragment):
    for r in LAUNCHERS:
        if r['serie'] == serie and cond_fragment.lower() in r['condicion'].lower():
            return r
    raise KeyError(serie + ' / ' + cond_fragment)


def series_sel():
    """Cinco series comparables (condiciones etiquetadas)."""
    return [
        ('HTC original', 'HOME en reposo', row('HTC original', 'HOME'), C['neutral']),
        ('FLauncher 0.18.0', 'HOME en reposo', row('FLauncher 0.18.0', 'HOME'), C['neutral2']),
        ('HY320 Launcher 0.2.0', 'HOME · benchmark 61 s', row('HY320 Launcher 0.2.0', 'HOME'), C['green_soft']),
        ('HY320 Launcher 0.3.0', 'app normal · benchmark 61 s', row('HY320 Launcher 0.3.0', 'App normal'), C['green']),
        ('HY320 Launcher 0.3.0', 'HOME · monitor 10 min (2G)', row('HY320 Launcher 0.3.0', 'arranque limpio'), C['accent']),
    ]


def bar_hlinear(titulo, subtitulo, items, unidad, maxv, nota, fuente, filename, w=960, h=580, dec=2):
    """items: [(nombre, condicion, valor, color)] — barras horizontales lineales."""
    out = header(titulo, subtitulo, w)
    x0, x1 = 292, 876
    top, bottom = 100, 412
    n = len(items)
    area = bottom - top
    slot = area / n
    bh = min(38, slot * 0.56)
    # rejilla y ticks
    nic = 4
    for i in range(nic + 1):
        v = maxv * i / nic
        xx = x0 + (x1 - x0) * i / nic
        out.append(line(xx, top, xx, bottom, C['grid'], 1))
        out.append(text(xx, bottom + 18, es(v, 0), 11, C['muted'], anchor='middle'))
    out.append(line(x0, bottom, x1, bottom, C['axis'], 1))
    for i, (nombre, cond, valor, color) in enumerate(items):
        cy = top + slot * i + slot / 2
        bw = (x1 - x0) * max(valor, 0) / maxv
        out.append(text(x0 - 14, cy - 3, nombre, 14, C['ink'], 'bold', anchor='end'))
        out.append(text(x0 - 14, cy + 14, cond, 11, C['muted'], anchor='end'))
        out.append(rect(x0, cy - bh / 2, max(bw, 2), bh, color, 4))
        val_txt = f'{es(valor, dec)} {unidad}'
        out.append(text(min(x0 + bw + 8, x1 - 6), cy + 4, val_txt, 13, C['ink'], 'bold'))
    out.extend(footer([nota, fuente], 462, w))
    return doc(w, h, out, titulo, subtitulo + '. ' + nota)


def bar_hlog(titulo, subtitulo, items, unidad, nota, fuente, filename, w=960, h=580, dec=2,
             ticks=None, hi=2.0):
    """items: [(nombre, cond, valor, color)] — barras horizontales escala log."""
    out = header(titulo, subtitulo, w)
    x0, x1 = 292, 870
    top, bottom = 100, 412
    n = len(items)
    slot = (bottom - top) / n
    bh = min(38, slot * 0.56)
    lo = -1.0  # 0.1 %
    ticks = ticks or (0.1, 1, 10, 100)
    def xp(v):
        return x0 + (x1 - x0) * (math.log10(v) - lo) / (hi - lo)
    for tick in ticks:
        xx = xp(tick)
        out.append(line(xx, top, xx, bottom, C['grid'], 1))
        out.append(text(xx, bottom + 18, es(tick, 1 if tick < 1 else 0) + ' %', 11, C['muted'], anchor='middle'))
    out.append(line(x0, bottom, x1, bottom, C['axis'], 1))
    for i, (nombre, cond, valor, color) in enumerate(items):
        cy = top + slot * i + slot / 2
        xv = xp(valor)
        out.append(text(x0 - 14, cy - 3, nombre, 14, C['ink'], 'bold', anchor='end'))
        out.append(text(x0 - 14, cy + 14, cond, 11, C['muted'], anchor='end'))
        out.append(rect(x0, cy - bh / 2, max(xv - x0, 2), bh, color, 4))
        val_txt = f'{es(valor, dec)} {unidad}'
        tx = xv + 8
        anchor = 'start'
        if tx + 8 * len(val_txt) > w - 30:
            tx = xv - 8; anchor = 'end'
        out.append(text(tx, cy + 4, val_txt, 13, C['ink'], 'bold', anchor=anchor))
    out.append(text(x1, top - 8, 'escala logarítmica', 11, C['muted'], anchor='end'))
    out.extend(footer([nota, fuente], 462, w))
    return doc(w, h, out, titulo, subtitulo + '. ' + nota)


def chart_cpu_launcher():
    items = [(n, c, float(r['cpu_launcher_pct']), col) for n, c, r, col in series_sel()]
    return bar_hlog(
        'Consumo de CPU del launcher en reposo',
        'Porcentaje de un núcleo · benchmark de 61 s (media de 3–9 ciclos) y monitor de 10 min',
        items, '%',
        'La escala logarítmica permite ver a la vez el orden de magnitud de HTC/FLauncher y las décimas de punto de HY320 Launcher. '
        'HTC y FLauncher: HOME en reposo (9 ciclos, fases 2D–2D2). HY320 Launcher: 0.2.0 HOME (3 ciclos, 2D.3), '
        '0.3.0 app normal (3 ciclos, 2D.3) y 0.3.0 HOME con monitor de 10 min (30 muestras, 2G, arranque limpio).',
        'Datos: docs/data/rendimiento_launchers.csv · Gráfica: scripts/generar_graficas.py',
        '01_cpu_launcher.svg')


def chart_cpu_sf():
    items = [(n, c, float(r['cpu_sf_pct']), col) for n, c, r, col in series_sel()]
    return bar_hlog(
        'Consumo de CPU de SurfaceFlinger',
        'Porcentaje de un núcleo · misma prueba y mismas condiciones que la gráfica de CPU del launcher',
        items, '%',
        'SurfaceFlinger es el compositor del sistema, no forma parte de HY320 Launcher. En el monitor final de 2G (HOME, arranque limpio) '
        'consume 3,49 %; en el monitor en caliente tras 2F fue 6,07 % (no atribuible al launcher).',
        'Datos: docs/data/rendimiento_launchers.csv · Gráfica: scripts/generar_graficas.py',
        '02_cpu_surfaceflinger.svg')


def chart_cpu_combined():
    items = []
    for n, c, r, col in series_sel():
        v = float(r['cpu_launcher_pct']) + float(r['cpu_sf_pct']) + float(r['cpu_hwc_pct'])
        items.append((n, c, v, col))
    return bar_hlog(
        'Consumo combinado de CPU: launcher + SurfaceFlinger + HWC',
        'Suma de los tres porcentajes de un núcleo · benchmark de 61 s y monitor de 10 min',
        items, '%', 
        'La suma supera el 100 % porque cada proceso se expresa como porcentaje de un núcleo y el dispositivo tiene varios. '
        'HWC = compositor de hardware (android.hardware.graphics.composer). No incluye otros procesos del sistema.',
        'Datos: docs/data/rendimiento_launchers.csv · Gráfica: scripts/generar_graficas.py',
        '03_cpu_combinado.svg', ticks=(0.1, 1, 10, 100, 200), hi=2.4)


def chart_pss():
    items = [(n, c, float(r['pss_mb']), col) for n, c, r, col in series_sel()]
    return bar_hlinear(
        'Memoria PSS del launcher',
        'PSS total del proceso (dumpsys meminfo) · MB · benchmark de 61 s y monitor de 10 min',
        items, 'MB', 160,
        'PSS = memoria proporcional compartida (PSS, no RSS). Es la memoria atribuible al proceso del launcher, '
        'no un aumento neto de RAM disponible del sistema. El monitor final de 2G (HOME, 10,1 min) dio 27,29 MB de media (6 muestras).',
        'Datos: docs/data/rendimiento_launchers.csv · Gráfica: scripts/generar_graficas.py',
        '04_pss.svg')


def chart_temp(which, filename, titulo, nota):
    key = 'temp_cpu_c' if which == 'cpu' else 'temp_gpu_c'
    items = [(n, c, float(r[key]), col) for n, c, r, col in series_sel()]
    return bar_hlinear(
        titulo,
        'Temperatura media del sensor (°C) · benchmark de 61 s y monitor de 10 min',
        items, '°C', 80,
        nota,
        'Datos: docs/data/rendimiento_launchers.csv · Gráfica: scripts/generar_graficas.py',
        filename, dec=2)


def chart_redraw():
    titulo = 'Redibujado de la interfaz en reposo'
    sub = 'Fotogramas por ventana de 61 s: los del launcher (gfxinfo) y los compuestos por SurfaceFlinger (frame-counter)'
    w, h = 960, 610
    out = header(titulo, sub, w)
    sel = series_sel()
    cats = [f'{n}\n{c}' for n, c, _, _ in sel]
    vals_l = [float(r['frames_launcher_61s']) for _, _, r, _ in sel]
    vals_s = [float(r['sf_frames_61s']) for _, _, r, _ in sel]
    x0, x1, top, bottom = 84, 920, 128, 430
    ymax = 4200
    def yp(v): return bottom - (bottom - top) * v / ymax
    for tick in range(0, 4201, 1000):
        yy = yp(tick)
        out.append(line(x0, yy, x1, yy, C['grid'], 1))
        out.append(text(x0 - 10, yy + 4, f'{tick:,}'.replace(',', '.'), 11, C['muted'], anchor='end'))
    out.append(line(x0, bottom, x1, bottom, C['axis'], 1))
    # leyenda
    out.append(rect(84, 88, 14, 14, C['green'], 3)); out.append(text(104, 100, 'Launcher (gfxinfo)', 12, C['ink']))
    out.append(rect(260, 88, 14, 14, C['neutral'], 3)); out.append(text(280, 100, 'SurfaceFlinger (frame-counter)', 12, C['ink']))
    n = len(sel)
    gw = (x1 - x0) / n
    bw = min(38, gw * 0.22)
    for i, (name, cond, r, _) in enumerate(sel):
        cx = x0 + gw * (i + 0.5)
        for j, (v, col) in enumerate(((vals_l[i], C['green']), (vals_s[i], C['neutral']))):
            bx = cx - bw - 3 + j * (bw + 6)
            out.append(rect(bx, yp(v), bw, bottom - yp(v), col, 4))
            label = es(v, 0) if v >= 100 else es(v, 1)
            out.append(text(bx + bw / 2, yp(v) - 6, label, 10.5, C['ink'], 'bold', anchor='middle'))
        # categoría en dos líneas
        parts = name.split(' ', 2)
        l1 = ' '.join(parts[:2]) if parts[0] == 'HY320' else name
        l2 = ('Launcher ' + parts[2]) if (parts[0] == 'HY320' and len(parts) > 2) else ''
        if name.startswith('HY320'):
            l1 = 'HY320 Launcher'
            # sacar versión de la condición
            l2 = cond
        else:
            l1 = name; l2 = cond
        out.append(text(cx, bottom + 20, l1, 11.5, C['ink'], 'bold', anchor='middle'))
        out.append(text(cx, bottom + 35, l2, 10, C['muted'], anchor='middle'))
    out.extend(footer([
        'La barra del launcher es 0 en todas las variantes de HY320 Launcher (no dibuja en reposo). FLauncher marca 0 en gfxinfo pero',
        'SurfaceFlinger sigue componiendo a ~64,5 fps: el coste está en el compositor. HTC redibuja ~55 fps. El monitor final 2G',
        '(606 s) dibujó 0 fotogramas del launcher y 1 142 de SurfaceFlinger (1,88 fps; equivalente a 114,9 por 61 s).',
        'Datos: docs/data/rendimiento_launchers.csv · Gráfica: scripts/generar_graficas.py',
    ], 486, w))
    return doc(w, h, out, titulo, sub)


def chart_evolucion():
    titulo = 'Evolución de la optimización del sistema (fases 2F–2G)'
    sub = 'Perfil personalizado aplicado en 2F y verificación tras el reinicio único de 2G'
    w, h = 960, 600
    out = header(titulo, sub, w)
    cards = [
        ('Servicios activos', '44', '32', '−27 %', 'Tras reinicio 2G: 32', 'ServiceRecord del sistema'),
        ('Puertos TCP en escucha', '11', '4', '−64 %', 'Tras reinicio 2G: 4 estables', 'Plex abrió *:32500 de forma transitoria'),
        ('Hilos', '1 104', '1 007', '−9 %', 'Tras reinicio 2G: 1 070 en frío', 'Procesos: 216 → 214'),
        ('Paquetes instalados', '119', '115', '−4', 'Tras reinicio 2G: 115 · en -d: 14', 'En -d: 9 → 14 (5 desactivados nuevos)'),
    ]
    positions = [(40, 96), (500, 96), (40, 286), (500, 286)]
    for (titulo_c, a, b, delta, post, nota), (x, y) in zip(cards, positions):
        out.append(rect(x, y, 420, 170, C['card'], 14, C['grid'], 1.2))
        out.append(text(x + 22, y + 32, titulo_c, 14, C['muted'], 'bold'))
        out.append(text(x + 22, y + 86, a, 34, C['neutral'], 'bold'))
        out.append(text(x + 108, y + 84, '→', 26, C['muted']))
        out.append(text(x + 148, y + 86, b, 34, C['ink'], 'bold'))
        # pastilla delta
        out.append(rect(x + 300, y + 52, 98, 34, '#E7F8EF', 17))
        out.append(text(x + 349, y + 74, delta, 15, C['green'], 'bold', anchor='middle'))
        out.append(text(x + 22, y + 120, post, 12.5, C['green'], 'bold'))
        out.append(text(x + 22, y + 142, nota, 11, C['muted']))
    out.extend(footer([
        'Antes = estado previo a 2F; Después = estado tras el perfil personalizado de 2F; «tras reinicio 2G» = comprobación 30-12-2026.',
        'La reducción de servicios, puertos, hilos y paquetes se debe al perfil de debloating aplicado, no a HY320 Launcher.',
        'El puerto transitorio de Plex (*:32500) solo aparece mientras su proceso arranca; se cierra solo (ver docs/RENDIMIENTO.md).',
        'Datos: docs/data/optimizacion_2f.csv y evidencia de 2G · Gráfica: scripts/generar_graficas.py',
    ], 496, w))
    return doc(w, h, out, titulo, sub)


def chart_servicios_puertos():
    titulo = 'Reducción de servicios y puertos TCP en escucha (fase 2F)'
    sub = 'Antes y después del perfil personalizado; verificado de nuevo tras el reinicio de 2G'
    w, h = 960, 600
    out = header(titulo, sub, w)
    def panel(x, y, ww, titulo_p, a, b, unidad, detalle, maxv, labels):
        out.append(rect(x, y, ww, 322, C['card'], 14, C['grid'], 1.2))
        out.append(text(x + 22, y + 34, titulo_p, 15, C['ink'], 'bold'))
        out.append(text(x + 22, y + 56, detalle, 11.5, C['muted']))
        base = y + 270
        bw = 90
        for i, (lab, val, col) in enumerate(zip(labels, (a, b), (C['neutral'], C['accent']))):
            bx = x + 62 + i * 170
            bh = 170 * val / maxv
            out.append(rect(bx, base - bh, bw, bh, col, 6))
            out.append(text(bx + bw / 2, base - bh - 12, f'{val} {unidad}'.strip(), 20, C['ink'], 'bold', anchor='middle'))
            out.append(text(bx + bw / 2, base + 22, lab, 12.5, C['muted'], anchor='middle'))
        out.append(line(x + 30, base, x + ww - 30, base, C['axis'], 1))
    panel(40, 100, 420, 'Servicios activos', 44, 32, '', 'Registros ServiceRecord del sistema', 50,
          ['Antes de 2F', 'Después de 2F'])
    panel(500, 100, 420, 'Puertos TCP en escucha', 11, 4, '', 'ss -ltn; solo IPv4/IPv6 en LISTEN', 12,
          ['Antes de 2F', 'Después de 2F'])
    out.extend(footer([
        'Servicios: −12 (toofifi 9, AirPlay 2, Rockchip 1). Puertos: desaparecen 7889, 7890, 8890, 10008, 10012, 10013 y 62110;',
        'quedan 5555 (ADB), 8873 (Bluetooth, solo loopback), 14035 (audioserver) y 65528 (dbgserver). En el arranque de 2G apareció',
        'de forma transitoria *:32500 (Plex, uid 10065) y se cerró al morir el proceso; estado estable tras 2G: 4 puertos.',
        'Datos: docs/data/optimizacion_2f.csv · Gráfica: scripts/generar_graficas.py',
    ], 460, w))
    return doc(w, h, out, titulo, sub)


def chart_almacenamiento():
    titulo = 'Almacenamiento recuperado y PSS de procesos eliminados (fase 2F)'
    sub = 'Medición real con Data-Free y suma de PSS de los tres procesos eliminados en reposo'
    w, h = 960, 620
    out = header(titulo, sub, w)
    # Panel A: almacenamiento Data-Free
    ax, ay, aw = 40, 96, 880
    out.append(rect(ax, ay, aw, 190, C['card'], 14, C['grid'], 1.2))
    out.append(text(ax + 22, ay + 34, 'Almacenamiento interno libre (Data-Free)', 15, C['ink'], 'bold'))
    out.append(text(ax + 22, ay + 56, 'MiB · antes 1 878,6 MiB · después 2 201,8 MiB · ganancia medida +323,2 MiB', 11.5, C['muted']))
    before, after = 1878.6, 2201.8
    maxs = 2400
    bx0 = ax + 130; bx1 = ax + aw - 40
    def xp(v): return bx0 + (bx1 - bx0) * v / maxs
    # barra antes
    out.append(text(ax + 22, ay + 102, 'Antes', 12.5, C['ink'], 'bold'))
    out.append(rect(bx0, ay + 84, xp(before) - bx0, 30, C['neutral'], 5))
    out.append(text(xp(before) + 8, ay + 104, '1 878,6 MiB', 12, C['ink'], 'bold'))
    # barra después: base + ganancia
    out.append(text(ax + 22, ay + 152, 'Después', 12.5, C['ink'], 'bold'))
    out.append(rect(bx0, ay + 134, xp(before) - bx0, 30, C['neutral'], 5))
    out.append(rect(xp(before), ay + 134, xp(after) - xp(before), 30, C['accent'], 5))
    out.append(text(xp(after) + 8, ay + 154, '2 201,8 MiB', 12, C['ink'], 'bold'))
    out.append(text((xp(before) + xp(after)) / 2, ay + 154, '+323,2 MiB', 12, C['accent_dark'], 'bold', anchor='middle'))
    out.append(text(ax + 22, ay + 182, 'Ganancia = APK y datos privados de las 4 apps desinstaladas (Chrome, TV Browser, Aptoide y Aptoide TV).', 10.5, C['muted']))
    # Panel B: PSS eliminados
    bx, by, bw = 40, 304, 880
    out.append(rect(bx, by, bw, 186, C['card'], 14, C['grid'], 1.2))
    out.append(text(bx + 22, by + 30, 'PSS de los procesos que dejan de existir en reposo', 15, C['ink'], 'bold'))
    out.append(text(bx + 22, by + 50, 'MB · suma directa 32,5 MB · no es un aumento neto de RAM disponible del sistema', 11.5, C['muted']))
    items = [('com.android.toofifi', 20.0), ('android.rockchip.update.service', 6.8), ('com.mphotool.airplay', 5.7)]
    maxp = 24
    px0 = bx + 250; px1 = bx + bw - 110
    for i, (nom, val) in enumerate(items):
        yy = by + 76 + i * 30
        out.append(text(px0 - 12, yy + 14, nom, 11, C['ink'], anchor='end'))
        out.append(rect(px0, yy, (px1 - px0) * val / maxp, 20, C['green'], 4))
        out.append(text(px0 + (px1 - px0) * val / maxp + 8, yy + 15, f'{es(val, 1)} MB', 11.5, C['ink'], 'bold'))
    out.extend(footer([
        'El almacenamiento sí aumenta 323,2 MiB medidos. La memoria muestra la desaparición de 32,5 MB de PSS de procesos en reposo;',
        'MemAvailable global varió por el estado de caché (393,7 → 374,2 MB en instantáneas) y no se atribuye a la optimización.',
        'Datos: docs/data/optimizacion_2f.csv · Gráfica: scripts/generar_graficas.py',
    ], 512, w))
    return doc(w, h, out, titulo, sub)


def main():
    os.makedirs(OUT, exist_ok=True)
    charts = {
        '01_cpu_launcher.svg': chart_cpu_launcher(),
        '02_cpu_surfaceflinger.svg': chart_cpu_sf(),
        '03_cpu_combinado.svg': chart_cpu_combined(),
        '04_pss.svg': chart_pss(),
        '05_temperatura_cpu.svg': chart_temp('cpu', '05_temperatura_cpu.svg', 'Temperatura de la CPU',
            'Sensor thermal_zone0. Diferencias entre launchers no demuestran causalidad: dependen de la carga y del entorno; '
            'solo se muestran los valores observados. Referencia final 2G: media 59,67 °C (máx. 61,17 °C).'),
        '06_temperatura_gpu.svg': chart_temp('gpu', '06_temperatura_gpu.svg', 'Temperatura de la GPU',
            'Sensor thermal_zone1. Igual que en CPU, no se atribuyen cambios de temperatura a la app ni al debloating. '
            'Referencia final 2G: media 58,32 °C (máx. 60,90 °C).'),
        '07_redibujado.svg': chart_redraw(),
        '08_evolucion_optimizacion.svg': chart_evolucion(),
        '09_servicios_puertos.svg': chart_servicios_puertos(),
        '10_almacenamiento.svg': chart_almacenamiento(),
    }
    for name, content in charts.items():
        p = os.path.join(OUT, name)
        with open(p, 'w', encoding='utf-8') as f:
            f.write(content)
        print('generada', os.path.relpath(p, ROOT))
    if '--png' in sys.argv and shutil.which('rsvg-convert'):
        for name in charts:
            subprocess.run(['rsvg-convert', '-w', '1920', os.path.join(OUT, name),
                            '-o', os.path.join(OUT, name.replace('.svg', '.png'))], check=True)


if __name__ == '__main__':
    main()
