# -*- coding: utf-8 -*-
from forja_core import E

def build():
    HANG = dict(px=30, py=40, to=0, hd=-8, hpN=-25, snN=-100, hpF=-30, snF=-105)
    SEAT = dict(hpN=88, snN=4, hpF=84, snF=10)

    E("pullup", "Dominadas", "Espalda", ["lats"], ["bi", "forearm", "traps"],
      foot="free", gear=["pullbar"], shadow=None,
      pose=dict(HANG, wrN=(30, 7.5), ebN=90, wrF=(28.8, 8.2), ebF=90))

    E("assistpullup", "Dominadas asistidas", "Espalda", ["lats"], ["bi", "forearm"],
      foot="free", gear=["pullbar", "assist"], shadow=None,
      pose=dict(HANG, wrN=(30, 7.5), ebN=90, wrF=(28.8, 8.2), ebF=90))

    E("chinup", "Dominadas supinas", "Espalda", ["lats", "bi"], ["forearm"],
      foot="free", gear=["pullbar"], shadow=None,
      pose=dict(HANG, wrN=(30, 7.5), ebN=90, wrF=(28.8, 8.2), ebF=90))

    E("bbrow", "Remo con barra", "Espalda", ["lats"], ["bi", "lowback", "traps"],
      gear=["plate"], gp=dict(r=3.6, dy=0.4),
      pose=dict(px=24, py=34, to=62, hd=-30, wrN=(36, 36), ebN=-90,
                wrF=(35.0, 37.0), ebF=-90, akN=(27, 53.8), kbN=90,
                akF=(25.6, 54.2), kbF=90),
      shadow=(29, 13))

    E("tbarrow", "Remo en T", "Espalda", ["lats"], ["bi", "traps", "lowback"],
      gear=["landmine"], gp=dict(ax=7),
      pose=dict(px=24, py=34, to=60, hd=-28, wrN=(36, 37), ebN=-90,
                wrF=(35.0, 38.0), ebF=-90, akN=(27, 53.8), kbN=90,
                akF=(25.6, 54.2), kbF=90),
      shadow=(29, 13))

    E("latpulldown", "Jalon al pecho", "Espalda", ["lats"], ["bi", "forearm"],
      gear=["seatpad", "thighpad", "pulldown"], gp=dict(cx=30, cy=8, px=13, bw=5.2),
      pose=dict(SEAT, px=27, py=43.5, to=-8, hd=6, shN=155, faN=175,
                shF=160, faF=180),
      shadow=(33, 14))

    E("closegrippulldown", "Jalon agarre cerrado", "Espalda", ["lats"], ["bi"],
      gear=["seatpad", "thighpad", "pulldown"], gp=dict(cx=30, cy=8, px=13, bw=2.6),
      pose=dict(SEAT, px=27, py=43.5, to=-8, hd=6, shN=160, faN=182,
                shF=165, faF=187),
      shadow=(33, 14))

    E("cablerow", "Remo sentado en polea", "Espalda", ["lats"], ["bi", "traps", "lowback"],
      foot="free", gear=["cablerowm", "footplate"], gp=dict(cx=52, cy=46, rw=44),
      pose=dict(px=22, py=46, to=-10, hd=6, wrN=(28, 40), ebN=-30,
                wrF=(27.0, 41.0), ebF=-30, akN=(40, 50), kbN=180,
                akF=(40, 51.6), kbF=180),
      shadow=(30, 14))

    E("machinerow", "Remo en maquina", "Espalda", ["lats"], ["bi", "traps"],
      gear=["machinerow"], gp=dict(sy=28),
      pose=dict(SEAT, px=26, py=43.5, to=-4, hd=4, wrN=(33, 29), ebN=-60,
                wrF=(32.2, 30.2), ebF=-60),
      shadow=(33, 14))

    E("chestrow", "Remo con apoyo en pecho", "Espalda", ["lats", "traps"], ["bi"],
      gear=["benchflat", "plate"], gp=dict(off=-4.2, back=1.0, fwd=3.0, r=3.1),
      pose=dict(px=28, py=40, to=52, hd=-22, wrN=(40, 43), ebN=-70,
                wrF=(39.0, 43.8), ebF=-70, akN=(30, 53.8), kbN=90,
                akF=(28.6, 54.2), kbF=90),
      shadow=(31, 13))

    E("dbrow", "Remo con mancuerna", "Espalda", ["lats"], ["bi", "traps"],
      foot="free", footF="free", gear=["benchbox", "db"],
      gp=dict(by=44, bx=24, bw=22, vert=0),
      pose=dict(px=26, py=38, to=55, hd=-24, wrN=(38, 38), ebN=-90,
                wrF=(44, 44), ebF=90, akN=(24, 53.8), kbN=90,
                hpF=70, snF=-100),
      shadow=(27, 12))

    E("deadlift", "Peso muerto", "Espalda", ["lowback", "glute"], ["hams", "lats", "traps", "forearm"],
      gear=["plate"], gp=dict(r=4.2, dy=0.6),
      pose=dict(px=24, py=42, to=62, hd=-30, wrN=(38.6, 51), ebN=90,
                wrF=(37.6, 51.6), ebF=90, akN=(29, 53.8), kbN=90,
                akF=(27.6, 54.2), kbF=90),
      shadow=(32, 13))

    E("rackpull", "Peso muerto desde rack", "Espalda", ["traps", "lowback"], ["glute", "lats", "forearm"],
      gear=["rackposts", "plate"], gp=dict(r=4.0, dy=0.4),
      pose=dict(px=24, py=40, to=52, hd=-24, wrN=(37.2, 47), ebN=90,
                wrF=(36.2, 46.6), ebF=90, akN=(29, 53.8), kbN=90,
                akF=(27.6, 54.2), kbF=90),
      shadow=(32, 13))

    E("trapbardeadlift", "Peso muerto con barra hexagonal", "Espalda", ["glute", "quads"], ["lowback", "traps", "forearm"],
      gear=["trapbar"],
      pose=dict(px=24, py=42, to=56, hd=-26, wrN=(36.5, 50), ebN=90,
                wrF=(35.6, 49.6), ebF=90, akN=(29, 53.8), kbN=90,
                akF=(27.6, 54.2), kbF=90),
      shadow=(32, 13))

    E("backext", "Hiperextensiones", "Espalda", ["lowback"], ["glute", "hams"],
      gear=["backextm"],
      pose=dict(px=30, py=34, to=50, hd=-18, wrN=(46, 30), ebN=0,
                wrF=(45.2, 31.0), ebF=0, hpN=-14, snN=-14, hpF=-18, snF=-18),
      shadow=(28, 12))

    E("straightarm", "Jalon con brazos rectos", "Espalda", ["lats"], ["tri", "abs"],
      gear=["pulldown"], gp=dict(cx=46, cy=9, px=54, bw=4.0),
      pose=dict(px=28, py=33, to=18, hd=-10, shN=40, faN=40, shF=44, faF=44,
                akN=(29, 53.8), kbN=90, akF=(27.6, 54.2), kbF=90),
      shadow=(30, 12))

    E("invrow", "Remo invertido", "Espalda", ["lats"], ["bi", "abs"],
      gear=["pullbar"], gp=dict(floor=1, hw=12),
      pose=dict(px=34, py=44, to=-70, hd=14, wrN=(26, 28.4), ebN=-20,
                wrF=(25, 29.4), ebF=-20, akN=(52, 54), kbN=-90,
                akF=(50.6, 54.4), kbF=-90),
      shadow=(35, 14))

    E("pendlayrow", "Remo Pendlay", "Espalda", ["lats"], ["bi", "traps", "lowback"],
      gear=["plate"], gp=dict(r=4.2, dy=3.0),
      pose=dict(px=24, py=34, to=80, hd=-40, wrN=(38, 46), ebN=-90,
                wrF=(37.0, 47.0), ebF=-90, akN=(27, 53.8), kbN=90,
                akF=(25.6, 54.2), kbF=90),
      shadow=(30, 13))

    E("sealrow", "Remo Seal", "Espalda", ["lats"], ["bi", "traps"],
      foot="free", footF="free", gear=["highbench", "plate"],
      gp=dict(by=39, bx=8, bw=44, r=3.1, dy=0.0),
      pose=dict(px=30, py=36, to=92, hd=-6, wrN=(38, 46), ebN=-90,
                wrF=(37, 45), ebF=-90, hpN=-88, snN=-88, hpF=-92, snF=-92),
      shadow=(30, 14))

    E("meadowsrow", "Remo Meadows", "Espalda", ["lats"], ["bi", "traps"],
      gear=["landmine"], gp=dict(ax=8),
      pose=dict(px=25, py=34, to=70, hd=-40, wrN=(37, 42), ebN=-90,
                wrF=(28.5, 39.5), ebF=40, akN=(28, 53.8), kbN=90,
                akF=(26.6, 54.2), kbF=90),
      shadow=(30, 13))

    E("machinepullover", "Pullover en maquina", "Espalda", ["lats"], ["tri", "abs"],
      gear=["seatback", "machinelever"], gp=dict(px=26, py=12),
      pose=dict(SEAT, px=26, py=43.5, to=-6, hd=6, shN=150, faN=140,
                shF=155, faF=145),
      shadow=(33, 14))

    E("renegaderow", "Remo renegado", "Espalda", ["lats"], ["abs", "bi", "delt"],
      foot="tiptoe", floorN=57, floorF=57, gear=["db2"], gp=dict(vert=0),
      pose=dict(px=32, py=44, to=-60, hd=28, wrN=(17, 52), ebN=90,
                wrF=(22, 44), ebF=-90, hpN=59, snN=65, hpF=55, snF=61),
      shadow=(34, 14))
