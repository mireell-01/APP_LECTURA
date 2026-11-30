"""
Paisajes de los cinco mundos para el camino del Inicio y la mascota exploradora.
Cada mundo tiene dos piezas que se adaptan a cualquier cantidad de cuentos:
  - escena_N_arriba: cielo, montañas y decoración de los costados (se ancla arriba);
  - escena_N_abajo: hierba delantera, flores y libros (se ancla abajo, con fondo transparente).
El medio se rellena en la app con el color de la pradera de cada mundo.
Uso: python escenas.py <carpeta_salida>
"""
import math, os, sys

W = 900

MUNDOS = {
    1: dict(cielo=('#7CC8FF', '#DDF3FF'), monte=('#A99BF0', '#8C7BE0'), colina=('#9BE07A', '#7FD35E'), pradera='#86D45F', acento='#FFC93C', rio=('#8FDBFF', '#3FA9F5')),
    2: dict(cielo=('#7FD8D0', '#E3FAF6'), monte=('#8FCFC8', '#6FB8B0'), colina=('#A6E3B8', '#8ED6A4'), pradera='#86CF98', acento='#20C997', rio=('#8FF0E6', '#22B8CF')),
    3: dict(cielo=('#2E2A6B', '#8C6FE0'), monte=('#4B3F99', '#3A3080'), colina=('#7FC77A', '#62B05E'), pradera='#5FA866', acento='#FFD447', rio=('#748FFC', '#3B5BDB')),
    4: dict(cielo=('#FF9F7A', '#FFE7B0'), monte=('#E9A0C0', '#D985AE'), colina=('#B6E38A', '#9FD873'), pradera='#93CF6A', acento='#FF6FA5', rio=('#B5D8FF', '#5C9DF5')),
    5: dict(cielo=('#FFD27A', '#FFF4D6'), monte=('#C9B6FF', '#B197FC'), colina=('#A8E07E', '#8FD86D'), pradera='#86CF62', acento='#B07CFF', rio=('#A5E9FF', '#4DABF7')),
}


def grad(id_, c1, c2):
    return f'<linearGradient id="{id_}" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="{c1}"/><stop offset="1" stop-color="{c2}"/></linearGradient>'


def nube(x, y, s=1.0, op=1):
    return (f'<g transform="translate({x},{y}) scale({s})" fill="#FFFFFF" opacity="{op}">'
            '<ellipse cx="0" cy="0" rx="62" ry="28"/><circle cx="-30" cy="-12" r="28"/><circle cx="12" cy="-26" r="36"/><circle cx="46" cy="-8" r="24"/></g>')


def arbol(x, y, s=1.0, c1='#4FB34A', c2='#3E9A3B'):
    return (f'<g transform="translate({x},{y}) scale({s})"><rect x="-14" y="-80" width="28" height="90" rx="10" fill="#8B5A35"/>'
            f'<circle cx="0" cy="-130" r="72" fill="{c2}"/><circle cx="-40" cy="-104" r="52" fill="{c1}"/><circle cx="36" cy="-150" r="54" fill="{c1}"/>'
            f'<circle cx="22" cy="-100" r="44" fill="{c1}"/><circle cx="-14" cy="-160" r="34" fill="#6CC963" opacity=".7"/></g>')


def pino(x, y, s=1.0, c='#3E9A3B'):
    return (f'<g transform="translate({x},{y}) scale({s})"><rect x="-8" y="-30" width="16" height="36" fill="#8B5A35"/>'
            f'<path d="M0 -170 L54 -60 L-54 -60 Z" fill="{c}"/><path d="M0 -130 L66 -24 L-66 -24 Z" fill="{c}"/></g>')


def cartel_libro(x, y, s=1.0, rot=0):
    return (f'<g transform="translate({x},{y}) scale({s}) rotate({rot})"><rect x="-9" y="-10" width="18" height="120" rx="5" fill="#9C6A3E"/>'
            '<path d="M-90 -90 L80 -100 L96 -60 L80 -20 L-90 -30 Z" fill="#B9814E" stroke="#8B5A35" stroke-width="6" stroke-linejoin="round"/>'
            '<path d="M-48 -78 Q-22 -88 0 -74 Q22 -88 48 -78 L48 -40 Q22 -50 0 -36 Q-22 -50 -48 -40 Z" fill="#FFF3DC" stroke="#8B5A35" stroke-width="4"/>'
            '<line x1="0" y1="-74" x2="0" y2="-36" stroke="#8B5A35" stroke-width="3"/></g>')


def flores(xs, y, colores=('#FF6FA5', '#FFD447', '#FFFFFF', '#B07CFF')):
    out = []
    for k, x in enumerate(xs):
        c = colores[k % len(colores)]
        yy = y + (k % 3) * 14
        out.append(f'<g transform="translate({x},{yy})"><line x1="0" y1="0" x2="0" y2="26" stroke="#3E9A3B" stroke-width="4"/>'
                   + ''.join(f'<circle cx="{9 * math.cos(a):.1f}" cy="{9 * math.sin(a):.1f}" r="7" fill="{c}"/>' for a in [i * math.pi / 2.5 for i in range(5)])
                   + '<circle r="5" fill="#FFB020"/></g>')
    return ''.join(out)


def matas(xs, y, c='#5CB845'):
    return ''.join(f'<path d="M{x - 40} {y} Q{x - 30} {y - 50} {x - 10} {y - 20} Q{x} {y - 70} {x + 12} {y - 22} Q{x + 30} {y - 56} {x + 42} {y} Z" fill="{c}"/>' for x in xs)


def libros(x, y, s=1.0):
    cols = [('#B07CFF', '#8A5CFF'), ('#FFC93C', '#E0A000'), ('#FF8FB8', '#E5486B')]
    out = [f'<g transform="translate({x},{y}) scale({s})">']
    for k, (a, b) in enumerate(cols):
        yy = -k * 34
        out.append(f'<rect x="{-70 + k * 6}" y="{yy - 34}" width="140" height="32" rx="6" fill="{a}"/><rect x="{-70 + k * 6}" y="{yy - 10}" width="140" height="8" fill="{b}"/>'
                   f'<rect x="{-58 + k * 6}" y="{yy - 28}" width="116" height="6" rx="3" fill="#FFFFFF" opacity=".55"/>')
    out.append('</g>')
    return ''.join(out)


def roca(x, y, s=1.0):
    return f'<g transform="translate({x},{y}) scale({s})"><path d="M-60 0 Q-56 -50 -10 -58 Q40 -60 60 0 Z" fill="#B7BCD0"/><path d="M-30 -40 Q0 -54 30 -42" stroke="#D9DDEA" stroke-width="8" fill="none"/></g>'


def estrella(x, y, r, c='#FFFFFF', op=1):
    pts = ' '.join(f'{x + (r if i % 2 == 0 else r * .45) * math.cos(-math.pi / 2 + i * math.pi / 5):.1f},{y + (r if i % 2 == 0 else r * .45) * math.sin(-math.pi / 2 + i * math.pi / 5):.1f}' for i in range(10))
    return f'<polygon points="{pts}" fill="{c}" opacity="{op}"/>'


def destellos(n, alto, color='#FFFFFF', semilla=3):
    out = []
    for k in range(n):
        x = (k * 173 + semilla * 57) % W
        y = (k * 97 + semilla * 31) % alto
        r = 6 + (k % 4) * 3
        out.append(f'<path d="M{x} {y - r} Q{x} {y} {x + r} {y} Q{x} {y} {x} {y + r} Q{x} {y} {x - r} {y} Q{x} {y} {x} {y - r} Z" fill="{color}" opacity=".85"/>')
    return ''.join(out)


def casa(x, y, s=1.0, pared='#FFE3B3', techo='#E8590C'):
    return (f'<g transform="translate({x},{y}) scale({s})"><rect x="-70" y="-110" width="140" height="110" fill="{pared}"/>'
            f'<path d="M-90 -100 L0 -170 L90 -100 Z" fill="{techo}"/><rect x="-18" y="-60" width="36" height="60" rx="6" fill="#8B5A35"/>'
            '<rect x="-56" y="-90" width="30" height="28" rx="4" fill="#8FD3FF"/><rect x="26" y="-90" width="30" height="28" rx="4" fill="#8FD3FF"/></g>')


def castillo(x, y, s=1.0):
    torre = lambda tx, h: (f'<rect x="{tx - 30}" y="{-h}" width="60" height="{h}" fill="#E9E2FF"/>'
                           + ''.join(f'<rect x="{tx - 30 + i * 22}" y="{-h - 18}" width="16" height="20" fill="#E9E2FF"/>' for i in range(3))
                           + f'<path d="M{tx} {-h - 18} L{tx} {-h - 70}" stroke="#8B5A35" stroke-width="4"/><path d="M{tx} {-h - 70} L{tx + 40} {-h - 58} L{tx} {-h - 46} Z" fill="#B07CFF"/>')
    return (f'<g transform="translate({x},{y}) scale({s})">{torre(-90, 210)}{torre(90, 210)}<rect x="-70" y="-160" width="140" height="160" fill="#F3EEFF"/>'
            + ''.join(f'<rect x="{-70 + i * 26}" y="-178" width="18" height="20" fill="#F3EEFF"/>' for i in range(6))
            + '<path d="M-26 0 L-26 -60 Q0 -90 26 -60 L26 0 Z" fill="#8B5A35"/><circle cx="0" cy="-120" r="20" fill="#FFD447"/>'
            '<path d="M-14 -126 L-8 -112 L0 -130 L8 -112 L14 -126 L14 -108 L-14 -108 Z" fill="#E0A000"/></g>')


def arriba(n):
    m = MUNDOS[n]
    H = 760
    defs = '<defs>' + grad('cielo', *m['cielo']) + grad('pradera', m['colina'][0], m['pradera']) + '</defs>'
    g = [defs, f'<rect width="{W}" height="{H}" fill="url(#cielo)"/>']
    if n == 3:  # noche estrellada con luna
        g.append(''.join(estrella((k * 131) % W, 30 + (k * 71) % 360, 3 + k % 4, '#FFFFFF', .85) for k in range(40)))
        g.append('<circle cx="700" cy="130" r="62" fill="#FFF6C9"/><circle cx="728" cy="112" r="56" fill="#3E3586"/>')
    else:
        g.append('<circle cx="760" cy="110" r="120" fill="#FFF6B8" opacity=".55"/><circle cx="760" cy="110" r="58" fill="#FFE45C"/>' if n != 4 else
                 '<circle cx="450" cy="300" r="170" fill="#FFF3C4" opacity=".6"/><circle cx="450" cy="300" r="90" fill="#FFD27A"/>')
        g += [nube(160, 130, 1.1), nube(560, 80, .8, .9), nube(820, 260, .7, .85)]
    # montañas
    m1, m2 = m['monte']
    g.append(f'<path d="M-40 520 L170 250 L360 520 Z" fill="{m1}"/><path d="M250 520 L470 220 L700 520 Z" fill="{m2}"/><path d="M600 520 L800 280 L980 520 Z" fill="{m1}"/>')
    if n in (1, 5):
        g.append('<path d="M170 250 L205 300 L185 296 L170 318 L152 296 L135 300 Z" fill="#FFFFFF"/><path d="M470 220 L510 276 L488 270 L470 296 L450 272 L428 276 Z" fill="#FFFFFF"/>')
    # temas
    if n == 2:
        g += [casa(150, 560, .95), casa(760, 570, .85, '#FFD8E8', '#7048E8')]
    if n == 3:
        g.append('<g transform="translate(150,560)"><path d="M-70 0 L0 -110 L70 0 Z" fill="#FFD447"/><path d="M0 -110 L0 0" stroke="#E0A000" stroke-width="5"/>'
                 '<path d="M-12 0 L0 -40 L12 0 Z" fill="#8C6FE0"/></g>'
                 '<g transform="translate(770,560) rotate(-30)"><rect x="-80" y="-22" width="150" height="40" rx="18" fill="#FFC93C"/><rect x="62" y="-28" width="30" height="52" rx="8" fill="#E0A000"/>'
                 '<line x1="0" y1="18" x2="-30" y2="90" stroke="#8B5A35" stroke-width="7"/><line x1="0" y1="18" x2="30" y2="90" stroke="#8B5A35" stroke-width="7"/></g>')
    if n == 4:
        g.append(''.join(f'<g transform="translate({x},{y})"><line x1="0" y1="-60" x2="0" y2="0" stroke="#FFFFFF" stroke-width="3"/>'
                         f'<circle cy="22" r="26" fill="#FFF3B0"/><circle cy="22" r="14" fill="#FFD447"/><rect x="-10" y="44" width="20" height="14" rx="3" fill="#ADB5BD"/></g>'
                         for x, y in [(120, 330), (260, 290), (650, 300), (790, 340)]))
    if n == 5:
        g.append(castillo(470, 500, .9))
    # colinas y pradera hacia abajo (se funde con el color de la pradera de la app)
    c1, c2 = m['colina']
    g.append(f'<path d="M0 520 Q220 430 470 500 T900 470 V{H} H0 Z" fill="{c1}"/>')
    g.append(f'<path d="M0 590 Q300 520 620 580 T900 560 V{H} H0 Z" fill="url(#pradera)"/>')
    g.append(f'<rect y="{H - 60}" width="{W}" height="60" fill="{m["pradera"]}"/>')
    # cascada central: nace en las montañas y baja hasta el borde, donde sigue el río de la app
    r1, r2 = m['rio']
    g.append(f'<defs><linearGradient id="agua" x1="0" y1="0" x2="1" y2="0"><stop offset="0" stop-color="{r2}"/><stop offset=".5" stop-color="{r1}"/><stop offset="1" stop-color="{r2}"/></linearGradient></defs>')
    g.append(f'<path d="M420 430 Q450 420 480 430 L470 520 Q520 600 538 {H} L362 {H} Q380 600 430 520 Z" fill="url(#agua)"/>')
    g.append(''.join(f'<path d="M{440 + k * 10} {450 + k * 22} q6 18 0 36" stroke="#FFFFFF" stroke-width="5" fill="none" opacity=".75" stroke-linecap="round"/>' for k in range(3)))
    g.append(f'<ellipse cx="450" cy="{H - 70}" rx="110" ry="18" fill="#FFFFFF" opacity=".35"/>')
    g.append(''.join(f'<circle cx="{450 + dx}" cy="{H - 80 + dy}" r="{rr}" fill="#FFFFFF" opacity=".8"/>' for dx, dy, rr in [(-70, 0, 12), (-40, -10, 9), (60, -4, 11), (84, 6, 8), (20, -16, 7)]))
    # costados: árboles y carteles con libros
    if n in (1, 4):
        g.append(arbol(70, 700, 1.25))
    if n in (2, 5):
        g.append(pino(60, 700, 1.1) + pino(130, 720, .8, '#4FB34A'))
    if n == 3:
        g.append(pino(70, 700, 1.1, '#2F7F3A'))
    g.append(cartel_libro(800, 660, .9, -4))
    g.append(flores(range(40, 900, 95), 690))
    g.append(destellos(10, 520, '#FFFFFF' if n != 5 else '#FFFFFF', semilla=n))
    return f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {W} {H}" width="{W}" height="{H}">{"".join(g)}</svg>'


def abajo(n):
    m = MUNDOS[n]
    H = 520
    g = [f'<path d="M0 220 Q200 160 450 210 T900 190 V{H} H0 Z" fill="{m["pradera"]}"/>',
         f'<path d="M0 300 Q260 250 520 300 T900 280 V{H} H0 Z" fill="{m["colina"][1]}"/>',
         matas([60, 170, 760, 860], 330, '#4FB34A'), matas([300, 600], 360, '#5CB845'),
         (lambda r1, r2: f'<defs><linearGradient id="agua2" x1="0" y1="0" x2="1" y2="0"><stop offset="0" stop-color="{r2}"/><stop offset=".5" stop-color="{r1}"/><stop offset="1" stop-color="{r2}"/></linearGradient></defs>'
          f'<path d="M362 0 L538 0 Q560 120 520 200 L380 200 Q340 120 362 0 Z" fill="url(#agua2)"/>'
          f'<ellipse cx="450" cy="290" rx="300" ry="120" fill="url(#agua2)"/><ellipse cx="450" cy="276" rx="250" ry="88" fill="#FFFFFF" opacity=".18"/>'
          + ''.join(f'<g transform="translate({x},{y})"><ellipse rx="34" ry="16" fill="#5CB845"/><path d="M0 0 L30 -6 L30 6 Z" fill="{r2}"/><circle cx="-8" cy="-6" r="7" fill="#FF8FB8"/></g>' for x, y in [(240, 300), (660, 280), (560, 360)]))(*m['rio']),
         libros(780, 470, 1.0), roca(130, 470, 1.0), flores(range(30, 900, 80), 400, ('#FF6FA5', '#FFD447', '#FFFFFF', '#B07CFF')),
         cartel_libro(110, 300, .75, 4) if n != 3 else '',
         destellos(6, 240, '#FFFFFF', semilla=n + 5)]
    return f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {W} {H}" width="{W}" height="{H}">{"".join(g)}</svg>'


def mascota():
    """Niña exploradora que navega en un barquito de papel (hecho con una página) y saluda con su libro."""
    P, C = '#E0A47A', '#3B2416'
    return f'''<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 440 460" width="440" height="460">
<ellipse cx="220" cy="430" rx="190" ry="20" fill="#FFFFFF" opacity=".5"/>
<path d="M60 410 q20 -14 40 0 q20 -14 40 0" stroke="#FFFFFF" stroke-width="7" fill="none" stroke-linecap="round"/>
<path d="M300 420 q20 -14 40 0 q20 -14 40 0" stroke="#FFFFFF" stroke-width="7" fill="none" stroke-linecap="round"/>
<path d="M110 150 Q96 250 140 290 L262 290 Q306 250 292 150 Z" fill="{C}"/>
<path d="M136 260 Q90 210 70 160" stroke="#F4E3C1" stroke-width="30" fill="none" stroke-linecap="round"/>
<circle cx="66" cy="150" r="19" fill="{P}"/>
<path d="M130 250 Q200 232 272 250 L282 340 L120 340 Z" fill="#F4E3C1"/>
<path d="M150 252 L200 296 L252 252" stroke="#FF6B6B" stroke-width="14" fill="none" stroke-linejoin="round"/>
<g transform="translate(262,300) rotate(-12)"><rect x="-10" y="-46" width="96" height="70" rx="8" fill="#1C7ED6"/><rect x="-10" y="-46" width="14" height="70" fill="#1864AB"/>
<rect x="14" y="-30" width="58" height="9" rx="4" fill="#A5D8FF"/><rect x="14" y="-12" width="44" height="7" rx="3" fill="#A5D8FF"/></g>
<circle cx="256" cy="304" r="18" fill="{P}"/>
<circle cx="201" cy="170" r="82" fill="{P}"/>
<path d="M120 170 Q118 98 200 92 Q284 98 282 170 Q252 128 200 130 Q150 128 120 170 Z" fill="{C}"/>
<ellipse cx="170" cy="182" rx="11" ry="14" fill="#2B1B2F"/><ellipse cx="232" cy="182" rx="11" ry="14" fill="#2B1B2F"/>
<circle cx="174" cy="177" r="4" fill="#FFF"/><circle cx="236" cy="177" r="4" fill="#FFF"/>
<circle cx="146" cy="208" r="13" fill="#FF8FA3" opacity=".55"/><circle cx="256" cy="208" r="13" fill="#FF8FA3" opacity=".55"/>
<path d="M180 214 Q201 240 222 214 Z" fill="#8E2F3A"/><path d="M190 226 Q201 232 212 226" stroke="#FF8FA3" stroke-width="5" fill="none"/>
<ellipse cx="200" cy="110" rx="150" ry="26" fill="#D9B77A"/><path d="M118 108 Q120 30 200 28 Q280 30 282 108 Z" fill="#E8CB8E"/>
<path d="M120 96 Q200 80 280 96 L280 110 Q200 94 120 110 Z" fill="#8B5A35"/>
<path d="M40 330 L400 330 L340 420 L100 420 Z" fill="#FFFFFF" stroke="#D9CCFF" stroke-width="6" stroke-linejoin="round"/>
<path d="M40 330 L220 300 L400 330" fill="#F4F0FF" stroke="#D9CCFF" stroke-width="6" stroke-linejoin="round"/>
<g stroke="#C9BDF5" stroke-width="6" stroke-linecap="round"><line x1="130" y1="360" x2="310" y2="360"/><line x1="150" y1="384" x2="290" y2="384"/></g>
<path d="M330 40 l7 16 17 2 -13 12 4 17 -15 -9 -15 9 4 -17 -13 -12 17 -2 Z" fill="#FFD447"/>
<path d="M60 70 l5 11 12 1 -9 8 3 12 -11 -6 -11 6 3 -12 -9 -8 12 -1 Z" fill="#FFD447" opacity=".9"/>
</svg>'''


if __name__ == '__main__':
    salida = sys.argv[1]
    os.makedirs(salida, exist_ok=True)
    for n in MUNDOS:
        open(os.path.join(salida, f'escena_{n}_arriba.svg'), 'w', encoding='utf-8').write(arriba(n))
        open(os.path.join(salida, f'escena_{n}_abajo.svg'), 'w', encoding='utf-8').write(abajo(n))
    open(os.path.join(salida, 'mascota_exploradora.svg'), 'w', encoding='utf-8').write(mascota())
    print('listo', {n: MUNDOS[n]['pradera'] for n in MUNDOS})
