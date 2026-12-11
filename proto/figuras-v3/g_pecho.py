# -*- coding: utf-8 -*-
from forja_core import E

def build():
    # ---- banco plano tumbado: px=38 py=40 to=-90  -> hombro (22.2,40)
    FLAT = dict(px=38, py=40, to=-90, hpN=70, snN=-12, hpF=64, snF=-16)
    INC = dict(px=36, py=41, to=-62, hpN=72, snN=-14, hpF=66, snF=-16)

    E("bench", "Press de banca", "Pecho", ["chest"], ["delt", "tri"],
      gear=["benchflat", "plate"], gp=dict(off=4.4, back=2.6, fwd=5.0, r=3.1),
      pose=dict(FLAT, wrN=(24, 26), ebN=90, wrF=(22.6, 27.4), ebF=90),
      shadow=(30, 13))

    E("incline", "Press inclinado con barra", "Pecho", ["chest", "delt"], ["tri"],
      gear=["benchflat", "plate"], gp=dict(off=4.4, back=2.0, fwd=4.5, r=3.1),
      pose=dict(INC, wrN=(25, 20), ebN=90, wrF=(23.6, 21.4), ebF=90),
      shadow=(32, 13))

    E("dbpress", "Press con mancuernas", "Pecho", ["chest"], ["delt", "tri"],
      gear=["benchflat", "db2"], gp=dict(off=4.4, back=2.6, fwd=5.0, vert=1),
      pose=dict(FLAT, wrN=(24.5, 25.5), ebN=90, wrF=(22.2, 27.6), ebF=90),
      shadow=(30, 13))

    E("machinepress", "Press de pecho en maquina", "Pecho", ["chest"], ["delt", "tri"],
      gear=["machinepress"], gp=dict(ay=3.0, sy=30),
      pose=dict(px=25, py=43.5, to=-6, hd=6, wrN=(38, 26), ebN=20,
                wrF=(37.0, 27.4), ebF=20, hpN=88, snN=4, hpF=84, snF=10),
      shadow=(32, 14))

    E("pecdeck", "Contractora (peck deck)", "Pecho", ["chest"], ["delt"],
      gear=["seatback", "armpad"], gp=dict(sw=10.2),
      pose=dict(px=27, py=43.5, to=-4, hd=6, shN=95, faN=175,
                hpN=88, snN=4, hpF=84, snF=10),
      shadow=(32, 14))

    E("cablefly", "Aperturas en polea", "Pecho", ["chest"], ["delt"],
      view="front", gear=["cable2"], gp=dict(x0=6, x1=58, cy=13),
      pose=dict(px=32, py=32, to=0, shN=70, faN=-70, shF=-70, faF=70,
                hpN=4, snN=4, hpF=-4, snF=-4),
      shadow=(32, 11))

    E("dips", "Fondos en paralelas", "Pecho", ["chest", "tri"], ["delt"],
      foot="free", gear=["dipbars"], shadow=None,
      pose=dict(px=30, py=34, to=25, hd=-12, wrN=(36, 30), ebN=-90,
                wrF=(34.8, 31.0), ebF=-90, hpN=-25, snN=-55, hpF=-30, snF=-60))

    E("pushup", "Flexiones", "Pecho", ["chest"], ["tri", "abs"],
      foot="tiptoe", floorN=57, floorF=57, gear=["fists"],
      pose=dict(px=32.1, py=45.7, to=-63, hd=30, wrN=(18, 55), ebN=90, hnN=0,
                wrF=(17.2, 54.6), ebF=90, hnF=0,
                hpN=63, snN=66, hpF=59, snF=68),
      shadow=(34, 14))

    E("smithbench", "Press de banca en Smith", "Pecho", ["chest"], ["delt", "tri"],
      gear=["benchflat", "smith", "plate"],
      gp=dict(off=4.4, back=2.6, fwd=5.0, r=3.1, x0=17, x1=31),
      pose=dict(FLAT, wrN=(24, 26), ebN=90, wrF=(22.6, 27.4), ebF=90),
      shadow=(30, 13))

    E("inclinedb", "Press inclinado con mancuernas", "Pecho", ["chest", "delt"], ["tri"],
      gear=["benchflat", "db2"], gp=dict(off=4.4, back=2.0, fwd=4.5, vert=1),
      pose=dict(INC, wrN=(25.5, 20.5), ebN=90, wrF=(23.4, 22.0), ebF=90),
      shadow=(32, 13))

    E("dbfly", "Aperturas con mancuernas", "Pecho", ["chest"], ["delt"],
      gear=["benchflat", "db2"], gp=dict(off=4.4, back=2.6, fwd=5.0, vert=0),
      pose=dict(FLAT, wrN=(24, 28), ebN=90, wrF=(22.4, 29.2), ebF=90),
      shadow=(30, 13))

    E("crossover", "Cruce de poleas", "Pecho", ["chest"], ["delt"],
      view="front", gear=["cable2"], gp=dict(x0=6, x1=58, cy=11),
      pose=dict(px=32, py=32, to=0, shN=-30, faN=-58, shF=30, faF=58,
                hpN=4, snN=4, hpF=-4, snF=-4),
      shadow=(32, 11))

    E("pullover", "Pullover con mancuerna", "Pecho", ["chest", "lats"], ["tri"],
      gear=["benchflat", "db"], gp=dict(off=4.4, back=2.6, fwd=5.0, vert=0),
      pose=dict(FLAT, wrN=(12.5, 29), ebN=180, wrF=(13.4, 30.0), ebF=180),
      shadow=(30, 13))

    E("declinebench", "Press declinado", "Pecho", ["chest"], ["tri"],
      foot="free", gear=["benchflat", "plate"],
      gp=dict(off=4.4, back=2.0, fwd=5.0, r=3.1),
      pose=dict(px=32, py=42, to=-115, wrN=(20, 34), ebN=90, wrF=(18.8, 35.2), ebF=90,
                hpN=100, snN=70, hpF=96, snF=66),
      shadow=(34, 14))

    E("declinedb", "Press declinado con mancuernas", "Pecho", ["chest"], ["tri"],
      foot="free", gear=["benchflat", "db2"],
      gp=dict(off=4.4, back=2.0, fwd=5.0, vert=1),
      pose=dict(px=32, py=42, to=-115, wrN=(20.5, 33.5), ebN=90, wrF=(18.6, 35.0), ebF=90,
                hpN=100, snN=70, hpF=96, snF=66),
      shadow=(34, 14))

    E("floorpress", "Press en el suelo", "Pecho", ["chest", "tri"], ["delt"],
      gear=["mat", "plate"], gp=dict(x0=12, w=42, r=3.1), shadow=None,
      pose=dict(px=38, py=53.5, to=-90, wrN=(24, 40), ebN=90, wrF=(22.8, 41.0), ebF=90,
                hpN=100, snN=-75, hpF=104, snF=-80))

    E("weightedpushup", "Flexion con lastre", "Pecho", ["chest"], ["tri", "abs"],
      foot="tiptoe", floorN=57, floorF=57, gear=["fists", "backplate"],
      pose=dict(px=32.1, py=45.7, to=-63, hd=30, wrN=(18, 55), ebN=90, hnN=0,
                wrF=(17.2, 54.6), ebF=90, hnF=0,
                hpN=63, snN=66, hpF=59, snF=68),
      shadow=(34, 14))

    E("inclinemachine", "Press inclinado en maquina", "Pecho", ["chest", "delt"], ["tri"],
      gear=["machinepress"], gp=dict(ay=2.0, sy=30),
      pose=dict(px=26, py=43.5, to=-16, hd=8, wrN=(34, 20), ebN=40,
                wrF=(33.0, 21.4), ebF=40, hpN=88, snN=4, hpF=84, snF=10),
      shadow=(32, 14))

    E("lowcablefly", "Aperturas en polea baja", "Pecho", ["chest"], ["delt"],
      view="front", gear=["cable2"], gp=dict(x0=6, x1=58, cy=50),
      pose=dict(px=32, py=32, to=0, shN=55, faN=-45, shF=-55, faF=45,
                hpN=4, snN=4, hpF=-4, snF=-4),
      shadow=(32, 11))
