# -*- coding: utf-8 -*-
from forja_core import E

def build():
    E("squat", "Sentadilla", "Piernas", ["quads"], ["glute", "lowback", "hams"],
      gear=["barback"],
      pose=dict(px=28, py=43, to=30, hd=-18, akN=(32, 53.6), kbN=90,
                akF=(30.4, 54.0), kbF=90, shN=-18, faN=165, shF=-22, faF=161),
      shadow=(31, 11))

    E("frontsquat", "Sentadilla frontal", "Piernas", ["quads"], ["glute", "abs"],
      gear=["barfront"], gp=dict(dx=2.2, up=0.4),
      pose=dict(px=28, py=43, to=16, hd=-8, akN=(32, 53.6), kbN=90,
                akF=(30.4, 54.0), kbF=90, wrN=(35.5, 26), ebN=90,
                wrF=(34.6, 27.0), ebF=90),
      shadow=(31, 11))

    E("smithsquat", "Sentadilla en Smith", "Piernas", ["quads"], ["glute"],
      gear=["smith", "barback"], gp=dict(x0=21, x1=43),
      pose=dict(px=28, py=43, to=22, hd=-12, akN=(32, 53.6), kbN=90,
                akF=(30.4, 54.0), kbF=90, shN=-18, faN=165, shF=-22, faF=161),
      shadow=(31, 11))

    E("boxsquat", "Sentadilla al cajon", "Piernas", ["quads", "glute"], ["hams"],
      gear=["box", "barback"], gp=dict(top=48.5, x=23),
      pose=dict(px=28, py=45, to=32, hd=-18, akN=(33, 53.8), kbN=90,
                akF=(31.4, 54.2), kbF=90, shN=-18, faN=165, shF=-22, faF=161),
      shadow=(31, 11))

    E("jumpsquat", "Salto en sentadilla", "Piernas", ["quads"], ["glute", "calf"],
      foot="free", footF="free", gear=["fists"],
      pose=dict(px=30, py=34, to=18, hd=-8, hpN=20, snN=-45, hpF=16, snF=-49,
                shN=120, faN=130, shF=124, faF=134),
      shadow=(30, 8))

    E("legpress", "Prensa de piernas", "Piernas", ["quads"], ["glute", "hams"],
      foot="free", footF="free", gear=["legpressm"],
      pose=dict(px=26, py=46, to=-75, hd=10, akN=(40, 32), kbN=180,
                akF=(38.6, 33.2), kbF=180, shN=60, faN=30, shF=64, faF=34),
      shadow=(28, 14))

    E("presscalf", "Elevacion de talon en prensa", "Piernas", ["calf"], [],
      foot="free", footF="free", gear=["legpressm"],
      pose=dict(px=26, py=46, to=-75, hd=10, akN=(41, 31), kbN=180, ftN=-40,
                akF=(39.6, 32.2), kbF=180, ftF=-40, shN=60, faN=30, shF=64, faF=34),
      shadow=(28, 14))

    E("hacksquat", "Sentadilla hack", "Piernas", ["quads"], ["glute"],
      gear=["hackm"], gp=dict(rx=13),
      pose=dict(px=26, py=44, to=-24, hd=8, akN=(36, 53.8), kbN=90,
                akF=(34.6, 54.2), kbF=90, shN=20, faN=60, shF=24, faF=64),
      shadow=(32, 12))

    E("bulgarian", "Sentadilla bulgara", "Piernas", ["quads", "glute"], ["hams"],
      footF="free", gear=["benchbox", "db2"], gp=dict(by=44, bx=5, bw=17, vert=1),
      pose=dict(px=28, py=40, to=12, hd=-6, akN=(33, 53.8), kbN=90,
                akF=(13.5, 43.6), kbF=-90, shN=4, faN=6, shF=8, faF=10),
      shadow=(33, 10))

    E("lunge", "Zancada", "Piernas", ["quads", "glute"], ["hams"],
      footF="tiptoe", floorF=57, gear=["db2"], gp=dict(vert=1),
      pose=dict(px=30, py=40, to=6, hd=-4, akN=(36, 53.8), kbN=90,
                akF=(23.5, 54.2), kbF=90, shN=4, faN=6, shF=8, faF=10),
      shadow=(30, 13))

    E("walkinglunge", "Zancada caminando", "Piernas", ["quads", "glute"], ["hams", "calf"],
      footF="tiptoe", floorF=57, gear=["db2"], gp=dict(vert=1),
      pose=dict(px=30, py=40, to=10, hd=-6, akN=(37, 53.8), kbN=90,
                akF=(24.5, 54.2), kbF=90, shN=4, faN=6, shF=8, faF=10),
      shadow=(31, 13))

    E("reverselunge", "Zancada hacia atras", "Piernas", ["quads", "glute"], ["hams"],
      footF="tiptoe", floorF=57, gear=["db2"], gp=dict(vert=1),
      pose=dict(px=32, py=40, to=4, hd=-2, akN=(36, 53.8), kbN=90,
                akF=(25, 54.2), kbF=90, shN=4, faN=6, shF=8, faF=10),
      shadow=(31, 13))

    E("stepup", "Subida al cajon", "Piernas", ["quads", "glute"], ["hams", "calf"],
      floorN=48.5, footF="free", gear=["box", "db2"], gp=dict(top=48.5, x=38, vert=1),
      pose=dict(px=28, py=36, to=14, hd=-6, akN=(36, 45.5), kbN=90,
                akF=(24, 53.8), kbF=90, shN=4, faN=6, shF=8, faF=10),
      shadow=(26, 10))

    E("legext", "Extension de cuadriceps", "Piernas", ["quads"], [],
      foot="free", footF="free", gear=["seatpad", "legext"],
      pose=dict(px=23, py=40, to=-14, hd=10, hpN=90, snN=110, ftN=-30,
                hpF=86, snF=106, ftF=-30, shN=8, faN=8, shF=12, faF=12),
      shadow=(24, 10))

    E("legcurl", "Curl femoral tumbado", "Piernas", ["hams"], ["calf"],
      foot="free", footF="free", gear=["highbench", "proncurl"],
      gp=dict(by=47, bx=10, bw=38),
      pose=dict(px=30, py=44, to=95, hd=-8, hpN=-88, snN=170, ftN=200,
                hpF=-92, snF=166, ftF=200, shN=60, faN=30, shF=64, faF=34),
      shadow=(28, 14))

    E("seatedlegcurl", "Curl femoral sentado", "Piernas", ["hams"], ["calf"],
      foot="free", footF="free", gear=["seatback", "legcurlm"],
      pose=dict(px=24, py=42, to=-14, hd=8, hpN=88, snN=-20, ftN=60,
                hpF=84, snF=-24, ftF=60, shN=8, faN=8, shF=12, faF=12),
      shadow=(26, 11))

    E("rdl", "Peso muerto rumano", "Piernas", ["hams"], ["glute", "lowback", "forearm"],
      gear=["plate"], gp=dict(r=3.35),
      pose=dict(px=22.6, py=36, to=63, hd=-31, akN=(31, 54.7), kbN=72,
                akF=(29.6, 54.9), kbF=72, wrN=(33.5, 45.6), ebN=-22,
                wrF=(32.9, 45.2), ebF=-22),
      shadow=(28, 12))

    E("stiffdeadlift", "Peso muerto piernas rigidas", "Piernas", ["hams"], ["glute", "lowback"],
      gear=["plate"], gp=dict(r=4.0, dy=1.4),
      pose=dict(px=23, py=35, to=66, hd=-33, akN=(30, 53.8), kbN=60,
                akF=(28.6, 54.2), kbF=60, wrN=(35, 45), ebN=-15,
                wrF=(34.4, 44.6), ebF=-15),
      shadow=(29, 12))

    E("singlelegrdl", "Peso muerto a una pierna", "Piernas", ["hams"], ["glute", "lowback"],
      footF="free", gear=["db"], gp=dict(vert=1),
      pose=dict(px=30, py=34, to=80, hd=-42, akN=(32, 53.8), kbN=90,
                hpF=-70, snF=-75, shN=0, faN=0),
      shadow=(32, 11))

    E("goodmorning", "Buenos dias", "Piernas", ["hams", "lowback"], ["glute"],
      gear=["barback"],
      pose=dict(px=29, py=34, to=60, hd=-38, akN=(30, 53.6), kbN=88,
                akF=(28.6, 54.0), kbF=88, shN=5, faN=182, shF=9, faF=186),
      shadow=(31, 12))

    E("gobletsquat", "Sentadilla goblet", "Piernas", ["quads"], ["glute", "abs"],
      gear=["kb"],
      pose=dict(px=28, py=43, to=18, hd=-8, akN=(32, 53.6), kbN=90,
                akF=(30.4, 54.0), kbF=90, wrN=(35, 31), ebN=0,
                wrF=(34.2, 32.0), ebF=0),
      shadow=(31, 11))

    E("beltsquat", "Sentadilla con cinturon", "Piernas", ["quads"], ["glute"],
      gear=["beltw"], gp=dict(wy=52),
      pose=dict(px=28, py=43, to=16, hd=-6, akN=(32, 53.6), kbN=90,
                akF=(30.4, 54.0), kbF=90, shN=6, faN=8, shF=10, faF=12),
      shadow=(31, 11))

    E("pistolsquat", "Sentadilla a una pierna", "Piernas", ["quads"], ["glute", "abs"],
      footF="free", gear=["fists"],
      pose=dict(px=28, py=46, to=30, hd=-14, akN=(31, 53.8), kbN=90,
                hpF=85, snF=88, shN=80, faN=80),
      shadow=(30, 9))

    E("sissysquat", "Sentadilla sisu", "Piernas", ["quads"], [],
      foot="tiptoe", footF="tiptoe", floorN=57, floorF=57, gear=["fists"],
      pose=dict(px=28, py=42, to=-16, hd=8, hpN=70, snN=-20, hpF=66, snF=-29,
                shN=30, faN=70, shF=34, faF=74),
      shadow=(34, 10))

    E("wallsit", "Sentadilla isometrica en pared", "Piernas", ["quads"], ["glute"],
      gear=["wall"], gp=dict(x=16, y0=14),
      pose=dict(px=20, py=42, to=-2, hd=4, hpN=88, snN=2, hpF=84, snF=6,
                shN=70, faN=95, shF=74, faF=99),
      shadow=(26, 10))

    E("calf", "Elevacion de pantorrilla", "Piernas", ["calf"], [],
      foot="tiptoe", footF="tiptoe", gear=["step", "db"], gp=dict(vert=1, top=55.3),
      pose=dict(px=30, py=32.5, to=2, hd=0, hpN=3, snN=1, hpF=-1, snF=-3,
                shN=8, faN=10, shF=12, faF=14),
      shadow=(31, 7.5))

    E("seatedcalf", "Elevacion de pantorrilla sentado", "Piernas", ["calf"], [],
      foot="tiptoe", footF="tiptoe", floorN=55.3, floorF=55.3,
      gear=["seatpad", "step", "calfseat"], gp=dict(top=55.3, sw=9.0),
      pose=dict(px=24, py=41, to=-6, hd=6, hpN=86, snN=6, hpF=82, snF=2,
                shN=40, faN=95, shF=44, faF=99),
      shadow=(28, 11))

    E("donkeycalf", "Elevacion de talon burro", "Piernas", ["calf"], [],
      foot="tiptoe", footF="tiptoe", gear=["step", "benchbox"],
      gp=dict(top=55.3, by=32, bx=48, bw=13),
      pose=dict(px=24, py=32.5, to=75, hd=-34, hpN=3, snN=1, hpF=-1, snF=-3,
                shN=80, faN=80, shF=84, faF=84),
      shadow=(26, 10))

    E("nordiccurl", "Curl nordico", "Piernas", ["hams"], ["glute", "calf"],
      foot="free", footF="free", gear=["mat", "ankhold"], gp=dict(x0=12, w=40),
      pose=dict(px=30, py=42, to=55, hd=-22, hpN=-20, snN=-95, hpF=-24, snF=-99,
                shN=30, faN=30, shF=34, faF=34),
      shadow=(26, 12))

    E("sledpush", "Empuje de trineo", "Piernas", ["quads", "glute"], ["calf", "delt"],
      gear=["sled"],
      pose=dict(px=23, py=40, to=45, hd=-20, akN=(17, 53.8), kbN=90,
                akF=(30, 53.8), kbF=90, shN=95, faN=95, shF=99, faF=99),
      shadow=(28, 13))

    E("sumodeadlift", "Peso muerto sumo", "Piernas", ["glute", "quads"], ["adduct", "lowback", "traps"],
      view="front", gear=["bbfront"], gp=dict(r=3.9),
      pose=dict(px=32, py=42, to=0, hd=0, akN=(44, 53.8), kbN=90,
                akF=(20, 53.8), kbF=-90, shN=2, faN=2, shF=-2, faF=-2),
      shadow=(32, 14))
