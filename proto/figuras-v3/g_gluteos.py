# -*- coding: utf-8 -*-
from forja_core import E

def build():
    E("hipthrust", "Empuje de cadera", "Gluteos", ["glute"], ["hams", "quads"],
      gear=["hipbench", "plate"], gp=dict(r=3.4, dx=0.0, dy=0.0),
      pose=dict(px=32, py=42, to=-105, hd=12, akN=(42, 53.8), kbN=180,
                akF=(40.6, 54.2), kbF=180, wrN=(31, 44), ebN=0,
                wrF=(30.2, 45.0), ebF=0),
      shadow=(36, 13))

    E("singlehipthrust", "Empuje de cadera a una pierna", "Gluteos", ["glute"], ["hams"],
      footF="free", gear=["hipbench"],
      pose=dict(px=32, py=42, to=-105, hd=12, akN=(42, 53.8), kbN=180,
                hpF=130, snF=125, wrN=(26, 52), ebN=0, hnN=10,
                wrF=(25, 52.6), ebF=0, hnF=10),
      shadow=(36, 13))

    E("glutebridge", "Puente de gluteos", "Gluteos", ["glute"], ["hams"],
      gear=["mat"], gp=dict(x0=8, w=42), shadow=None,
      pose=dict(px=32, py=46, to=-118, hd=40, akN=(42, 53.8), kbN=180,
                akF=(40.6, 54.2), kbF=180, wrN=(34, 55.4), ebN=180, hnN=0,
                wrF=(33, 55.8), ebF=180, hnF=0))

    E("frogpump", "Puente rana", "Gluteos", ["glute"], ["adduct"],
      foot="free", footF="free", gear=["mat"], gp=dict(x0=8, w=42), shadow=None,
      pose=dict(px=32, py=46, to=-118, hd=40, akN=(37, 51), kbN=180,
                akF=(36.0, 52.0), kbF=180, wrN=(34, 55.4), ebN=180, hnN=0,
                wrF=(33, 55.8), ebF=180, hnF=0))

    E("kickback", "Patada de gluteo", "Gluteos", ["glute"], ["hams"],
      foot="free", footF="free", gear=["mat"], gp=dict(x0=6, w=48), shadow=None,
      pose=dict(px=30, py=43, to=70, hd=-24, hpN=-100, snN=-110,
                hpF=2, snF=-92, shN=6, faN=6, shF=10, faF=10))

    E("kickbackmachine", "Patada de gluteo en maquina", "Gluteos", ["glute"], ["hams"],
      foot="free", gear=["kickbackm"],
      pose=dict(px=30, py=34, to=20, hd=-8, hpN=-40, snN=-60,
                akF=(31, 53.8), kbF=90, shN=60, faN=95, shF=64, faF=99),
      shadow=(30, 10))

    E("abduction", "Abductores en maquina", "Gluteos", ["abduct", "glute"], [],
      view="front", foot="free", footF="free", gear=["abdm"],
      pose=dict(px=32, py=35, to=0, hd=0, akN=(45, 52), kbN=90,
                akF=(19, 52), kbF=-90, shN=10, faN=10, shF=-10, faF=-10),
      shadow=(32, 14))

    E("adduction", "Aductores en maquina", "Gluteos", ["adduct"], ["glute"],
      view="front", foot="free", footF="free", gear=["abdm"], gp=dict(inner=1),
      pose=dict(px=32, py=35, to=0, hd=0, akN=(36, 55.8), kbN=90,
                akF=(27.6, 55.8), kbF=-90, shN=10, faN=10, shF=-10, faF=-10),
      shadow=(32, 12))

    E("sumosquat", "Sentadilla sumo", "Gluteos", ["glute", "adduct"], ["quads"],
      view="front", gear=["dbmid"], gp=dict(r=2.0),
      pose=dict(px=32, py=40, to=0, hd=0, akN=(44, 53.8), kbN=90,
                akF=(20, 53.8), kbF=-90, shN=-4, faN=-8, shF=4, faF=8),
      shadow=(32, 14))

    E("pullthrough", "Pull-through en polea", "Gluteos", ["glute"], ["hams", "lowback"],
      gear=["cable"], gp=dict(cx=8, cy=50, sy=34, ty=22, grip="rope", h=1),
      pose=dict(px=26, py=36, to=58, hd=-26, akN=(30, 53.8), kbN=90,
                akF=(28.6, 54.2), kbF=90, wrN=(33, 43), ebN=90,
                wrF=(32.6, 42.8), ebF=90),
      shadow=(30, 12))

    E("curtsylunge", "Zancada cruzada", "Gluteos", ["glute"], ["quads", "abduct"],
      footF="tiptoe", floorF=57, gear=["db2"], gp=dict(vert=1),
      pose=dict(px=30, py=41, to=8, hd=-4, akN=(35, 53.8), kbN=90,
                akF=(22, 54.2), kbF=90, shN=4, faN=6, shF=8, faF=10),
      shadow=(30, 12))

    E("lateralwalk", "Caminata lateral con banda", "Gluteos", ["abduct", "glute"], ["quads"],
      view="front", gear=["kneeband"],
      pose=dict(px=32, py=38, to=0, hd=0, akN=(43, 53.8), kbN=90,
                akF=(21, 53.8), kbF=-90, shN=-6, faN=-25, shF=6, faF=25),
      shadow=(32, 13))
