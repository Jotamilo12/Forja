# -*- coding: utf-8 -*-
from forja_core import E

def build():
    FLOORLEG = dict(hpN=100, snN=-70, hpF=96, snF=-74)

    E("plank", "Plancha", "Core", ["abs"], ["delt", "glute"],
      foot="tiptoe", floorN=57, floorF=57, gear=["mat"], gp=dict(x0=10, w=48),
      shadow=None,
      pose=dict(px=32, py=50, to=-72, hd=30, shN=25, faN=90, shF=29, faF=94,
                hpN=80, snN=75, hpF=76, snF=78))

    E("crunch", "Crunch", "Core", ["abs"], [],
      gear=["mat"], gp=dict(x0=10, w=44), shadow=None,
      pose=dict(FLOORLEG, px=30, py=52, to=-60, hd=20, wrN=(12, 40), ebN=0,
                wrF=(12.6, 41), ebF=0))

    E("situp", "Abdominales", "Core", ["abs"], ["obli"],
      gear=["mat"], gp=dict(x0=10, w=44), shadow=None,
      pose=dict(FLOORLEG, px=30, py=52, to=-40, hd=16, wrN=(15, 36), ebN=0,
                wrF=(15.6, 37), ebF=0))

    E("declinesitup", "Abdominales en banco declinado", "Core", ["abs"], ["obli"],
      foot="free", footF="free", gear=["benchflat", "ankhold"],
      gp=dict(off=4.4, back=2.0, fwd=4.0),
      pose=dict(px=32, py=44, to=-50, hd=16, wrN=(15, 30), ebN=0,
                wrF=(15.6, 31), ebF=0, hpN=110, snN=120, hpF=106, snF=116),
      shadow=(34, 14))

    E("cablecrunch", "Crunch en polea", "Core", ["abs"], ["obli"],
      foot="free", footF="free", gear=["cable"],
      gp=dict(cx=52, cy=8, h=1, sy=26, ty=6, grip="rope"),
      pose=dict(px=30, py=42, to=40, hd=-16, wrN=(44, 21), ebN=90,
                wrF=(43.2, 22), ebF=90, hpN=-10, snN=-90, hpF=-14, snF=-94),
      shadow=(26, 12))

    E("russiantwist", "Giro ruso", "Core", ["obli", "abs"], [],
      foot="free", footF="free", gear=["mat", "plateheld"],
      gp=dict(x0=12, w=42, dx=1.4, ry=3.4), shadow=None,
      pose=dict(px=30, py=48, to=-35, hd=10, wrN=(28, 42), ebN=0,
                wrF=(27.2, 42.8), ebF=0, hpN=120, snN=150, hpF=116, snF=146))

    E("legraise", "Elevacion de piernas", "Core", ["abs"], ["quads"],
      foot="free", footF="free", gear=["mat"], gp=dict(x0=8, w=44), shadow=None,
      pose=dict(px=30, py=52, to=-88, hd=10, shN=90, faN=90, shF=94, faF=94,
                hpN=150, snN=155, hpF=146, snF=151))

    E("abwheel", "Rueda abdominal", "Core", ["abs"], ["lats", "delt"],
      foot="free", footF="free", gear=["mat", "wheel"], gp=dict(x0=8, w=48),
      shadow=None,
      pose=dict(px=30, py=44, to=60, hd=-24, wrN=(52, 48), ebN=90,
                wrF=(51.2, 48.8), ebF=90, hpN=-20, snN=-95, hpF=-24, snF=-99))

    E("machinecrunch", "Crunch en maquina", "Core", ["abs"], [],
      gear=["seatpad", "machinelever"], gp=dict(px=24, py=16, sw=10.2),
      pose=dict(px=26, py=43.5, to=24, hd=-10, wrN=(30, 20), ebN=90,
                wrF=(29.4, 21), ebF=90, hpN=88, snN=4, hpF=84, snF=10),
      shadow=(32, 13))

    E("woodchopper", "Lenador en polea", "Core", ["obli"], ["abs", "delt"],
      view="front", gear=["cable"],
      gp=dict(cx=6, cy=10, h=0, ty=6, grip="none"),
      pose=dict(px=32, py=34, to=8, hd=6, akN=(38, 53.8), kbN=90,
                akF=(26, 53.8), kbF=-90, shN=60, faN=60, shF=50, faF=50),
      shadow=(32, 13))

    E("mountainclimber", "Escalador", "Core", ["abs"], ["quads", "delt"],
      foot="tiptoe", footF="free", floorN=57, gear=["mat"], gp=dict(x0=8, w=50),
      shadow=None,
      pose=dict(px=32, py=46, to=-72, hd=30, wrN=(15, 55), ebN=90,
                wrF=(15.8, 54.4), ebF=90, akN=(52, 54.5), kbN=-90,
                hpF=-100, snF=-40))

    # una rodilla recogida hacia el pecho y la otra pierna estirada en el aire,
    # con los codos abiertos y las manos en la nuca
    E("bicyclecrunch", "Bicicleta", "Core", ["obli"], ["abs"],
      foot="free", footF="free", gear=["mat"], gp=dict(x0=10, w=46), shadow=None,
      pose=dict(px=30, py=50, to=-58, hd=18, wrN=(13, 38), ebN=90,
                wrF=(13.6, 39), ebF=90, hpN=105, snN=100, hpF=170, snF=20))

    # apoyo sobre un antebrazo, cuerpo recto en diagonal y piernas estiradas
    # una encima de la otra, con el brazo de arriba levantado
    E("sideplank", "Plancha lateral", "Core", ["obli"], ["abs", "delt"],
      gear=["mat"], gp=dict(x0=4, w=52), shadow=None,
      pose=dict(px=29.6, py=50.6, to=-81, hd=0, shN=8, faN=90, hnN=0,
                shF=175, faF=175, hpN=81, snN=81, hpF=79, snF=79))

    # boca arriba: un brazo recto al techo + el brazo contrario estirado por
    # encima de la cabeza; una rodilla a 90 grados y la pierna contraria estirada
    E("deadbug", "Dead bug", "Core", ["abs"], ["quads"],
      foot="free", footF="free", gear=["mat"], gp=dict(x0=4, w=52), shadow=None,
      pose=dict(px=31, py=52, to=-88, hd=10, shN=180, faN=180, shF=-140, faF=-150,
                hpN=180, snN=90, hpF=95, snF=92))

    E("birddog", "Bird dog", "Core", ["abs", "lowback"], ["glute"],
      foot="free", footF="free", gear=["mat"], gp=dict(x0=4, w=54), shadow=None,
      pose=dict(px=26, py=43, to=70, hd=-20, shN=95, faN=95, shF=10, faF=10,
                hpN=-95, snN=-93, hpF=2, snF=-92))
