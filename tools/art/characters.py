"""People and monsters after the end of the world: what oddities.py does not cover. Usage: characters.py <original sprites> <assets/sprites> <items.png, chests are repainted in it>"""
import sys, colorsys
from PIL import Image, ImageDraw
from oddities import rgb, OUT, P, draw, outlined, recolor, ramp
def c(h): return rgb(P[h]) if h in P else rgb(h)
src,dst,items=sys.argv[1:4]
def o(n): return Image.open(f'{src}/{n}.png').convert('RGBA')
def save(im,n): im.save(f'{dst}/{n}.png')
def rows(im,y0,y1,fn):
    im.paste(recolor(im.crop((0,y0,im.width,y1)),fn),(0,y0)); return im
def heads(im,w,h,y,count,fn,first=0):
    """draws something on the head of each frame: fn gets the frame, x of its middle and y of its top"""
    for i in range(first,count):
        f=im.crop((i*w,y,i*w+w,y+h)); a=f.getchannel('A').point(lambda v:255 if v>100 else 0); b=a.getbbox()
        if not b: continue
        top=a.crop((0,b[1],w,min(h,b[1]+4))).getbbox(); fn(ImageDraw.Draw(f),(top[0]+top[2])//2,b[1],i); im.paste(f,(i*w,y))
    return im
def helmet(col,lamp=True):
    def f(d,x,y,i): 
        d.rectangle((x-3,y,x+3,y+2),fill=c(col)); d.line((x-2,y-1,x+2,y-1),fill=c(col)); d.line((x-3,y+3,x+4,y+3),fill=tuple(int(v*.7) for v in c(col)[:3])+(255,))
        if lamp: d.rectangle((x+2,y,x+3,y+1),fill=c('fff8c0'))
    return f
def cap(col,badge='y'):
    def f(d,x,y,i): d.rectangle((x-3,y,x+3,y+1),fill=c(col)); d.line((x-2,y+2,x+5,y+2),fill=OUT); d.point((x+2,y),fill=c(badge))
    return f
# *** neighbors ***
def sheet(name,w,h,*fr):
    im=Image.new('RGBA',o(name).size)
    for i,f in enumerate(fr): im.paste(outlined(f),(i*w,0))
    save(im,name)
def electrician(blink,lift):
    t=Image.new('RGBA',(12,14)); d=ImageDraw.Draw(t)
    d.rectangle((3,1,8,2),fill=c('y')); d.line((2,3,9,3),fill=c('Y')); d.rectangle((3,4,8,6),fill=c('s')); d.point([(5,4),(8,4)],fill=OUT if not blink else c('t')); d.rectangle((4,6,8,7),fill=c('W')); d.rectangle((2,8,8,11),fill=c('4a86b4')); d.rectangle((4,8,6,9),fill=c('c83c34')); d.rectangle((3,12,4,12),fill=c('n')); d.rectangle((6,12,7,12),fill=c('n'))
    d.rectangle((9,9-lift,9,10-lift),fill=c('s')); d.line((10,8-lift,10,5-lift),fill=c('fff080' if lift else 'W')); d.point((10,4),fill=c('fff080')) if lift else None; d.line((3,10,8,10),fill=c('n')); return t
sheet('wandmaker',12,14,electrician(0,0),electrician(0,1),electrician(1,1),electrician(0,2))
def mechanic(k):
    t=Image.new('RGBA',(13,16)); d=ImageDraw.Draw(t); y=[0,0,1,1][k]
    d.rectangle((2,1+y,8,6+y),fill=c('7a9a6a')); d.rectangle((2,1+y,8,2+y),fill=c('30343c')); d.rectangle((5,2+y,8,3+y),fill=c('8ae0d4')); d.point((3,4+y),fill=c('5a7a4a')); d.line((6,6+y,8,6+y),fill=c('f0ece0')); d.rectangle((1,7+y,9,12),fill=c('5c4a3a')); d.rectangle((3,8+y,7,12),fill=c('e08a3a')); d.rectangle((2,13,4,14),fill=c('30343c')); d.rectangle((6,13,8,14),fill=c('30343c'))
    a=[7,6,9,10][k]; d.rectangle((9,a,10,a+1),fill=c('7a9a6a')); d.line((11,a+1,11,a-4),fill=c('W')); d.point([(10,a-5),(12 if a>5 else 11,a-5)],fill=c('W')); d.point((11,a),fill=c('r'))
    if k==3: d.point([(12,13),(11,14)],fill=c('fff080'))
    return t
sheet('blacksmith',13,16,*map(mechanic,range(4)))
def courier(k):
    t=Image.new('RGBA',(12,14)); d=ImageDraw.Draw(t); y=[0,1,0,1,0][k]
    d.rectangle((3,1+y,8,2+y),fill=c('4a86b4')); d.line((8,2+y,10,2+y),fill=c('2c5478')); d.rectangle((3,3+y,8,5+y),fill=c('d85a4a')); d.point([(6,4+y),(8,4+y)],fill=c('fff080')); d.point([(3,0+y),(7,0+y)],fill=c('W')); d.rectangle((3,6+y,8,10),fill=c('4a86b4')); d.line((4,6+y,7,10),fill=c('f0ece0')); d.rectangle((3,11,4,12),fill=c('30343c')); d.rectangle((7,11,8,12),fill=c('30343c'))
    d.rectangle((8,7+y,10,10+y),fill=c('t')); d.line((9,7+y,9,10+y),fill=c('w')); d.rectangle((1,6+y,2,9+y),fill=c('c83c34')); return t
sheet('imp',12,14,*map(courier,range(5)))
def trader(k):
    t=Image.new('RGBA',(14,14)); d=ImageDraw.Draw(t)
    d.rectangle((4,1,9,2),fill=c('3e7a34')); d.line((9,2,11,2),fill=c('2a5424')); d.rectangle((4,3,9,6),fill=c('s')); d.point([(6,4),(9,4)],fill=OUT); d.line((6,6,9,6),fill=c('5a3824')); d.rectangle((2,7,11,12),fill=c('5a4438')); d.rectangle((5,7,8,12),fill=c('f0ece0')); d.point([(3,9),(3,11),(10,9)],fill=c('y')); d.point((10,11),fill=c('8ae0d4'))
    if k: d.rectangle((11,6,12,8),fill=c('s')); d.point((12,5),fill=c('y'))
    return t
sheet('shopkeeper',14,14,trader(0),trader(1))
def pole(k):
    t=Image.new('RGBA',(10,20)); d=ImageDraw.Draw(t); g='8a8e98' if k<2 else '5c606c'
    if k==2: d.line((2,17,5,11),fill=c(g)); d.line((7,17,6,12),fill=c(g)); d.line((3,15,7,14),fill=c(g)); d.point((5,9),fill=c('fff080')); return t
    d.line((2,18,4,2),fill=c(g)); d.line((7,18,5,2),fill=c(g)); d.line((1,4,8,4),fill=c('W')); d.line((1,8,8,8),fill=c('W')); [d.line(q,fill=c('5c606c')) for q in ((3,12,6,10),(3,10,6,12),(3,16,7,13),(3,13,7,16))]
    d.point([(1,5),(8,5),(1,9),(8,9)],fill=c('fff080' if k else 'n')); d.rectangle((3,12,6,14),fill=c('y')); d.point([(5,12),(4,13),(5,14)],fill=OUT)
    if k: d.line((0,6,1,7),fill=c('8ae0ff')); d.line((9,6,8,7),fill=c('8ae0ff')); d.point([(4,0),(5,1),(3,1)],fill=c('fff080')); d.line((0,1,2,3),fill=c('8ae0ff'))
    return t
sheet('pylon',10,20,*map(pole,range(3)))
im=o('ghost'); heads(im,14,15,0,5,lambda d,x,y,i:(cap('4a6a8a')(d,x,y,i),d.line((x+1,y+8,x+1,min(14,y+11)),fill=c('c83c34')))); save(im,'ghost')
im=rows(o('sheep'),0,16,lambda h,s,v,x,y:(.09,.08,min(1,v*1.12)) if v>.5 else None); d=ImageDraw.Draw(im)
for i in range(4): d.rectangle((i*16+7,4,i*16+12,8),fill=c('e08a3a')); d.line((i*16+7,6,i*16+12,6),fill=c('fff8c0'))
save(im,'sheep')
save(rows(o('ratking'),0,128,lambda h,s,v,x,y:(.06,.85,min(1,v*1.05)) if .1<h<.2 and s>.6 and v>.7 else None),'ratking')
# *** chests, and those that bite ***
def crate(h,s,v,x,y): return (.23,.42,v*.85) if s>.35 and .02<h<.12 else None
def safe(h,s,v,x,y): return (.56,.35,min(1,v*1.25)) if (h<.075 or h>.93) and s>.3 else None
im=o('mimic'); rows(im,0,16,crate); rows(im,16,32,safe); save(im,'mimic')
im=Image.open(items).convert('RGBA'); orig=Image.open(f'{src}/../items.png').convert('RGBA')
for x,f in ((4,crate),(5,safe)): im.paste(recolor(orig.crop((x*16,32,x*16+16,48)),f),(x*16,32))
im.save(items)
# *** fire in a bin, a freezer, a short circuit ***
im=o('elemental'); per=im.width//12
for k,col in enumerate(('5c606c','4a6a4a','d8e8f0','e8c040','7a50b0')):
    for i in range(7):
        n=k*14+i; x=n%per*12; y=n//per*14; f=im.crop((x,y,x+12,y+14)); f2=Image.new('RGBA',(12,14)); up=2 if f.getbbox() and f.getbbox()[1]>=2 else 0
        f2.paste(f,(0,-up)); d=ImageDraw.Draw(f2); d.polygon([(1,8),(10,8),(9,13),(2,13)],fill=c(col),outline=OUT); d.line((1,8,10,8),fill=c('W')); [d.line((q,10,q,12),fill=OUT) for q in (4,7)]
        im.paste(f2,(x,y))
save(im,'elemental')
# *** staff of the prison ***
def uniform(h,s,v,x,y): return ramp('1c1e2a 3a3c34 6a6448 9a9268 c8bc88',v*1.1) if s<.3 else None
save(heads(rows(o('guard'),0,16,uniform),12,16,0,13,cap('2c3a5a')),'guard')
def coat(h,s,v,x,y): return ramp('2a5a5a 8a9aa0 b8c4c8 d8e0e0 f8f8f4 ffffff',v*1.6) if s<.3 and v<.75 else None
im=rows(o('necromancer'),0,16,coat); save(im,'necromancer')
save(rows(o('tengu'),0,16,lambda h,s,v,x,y: ramp('14182c 24305a 34487e 8a94b0 e8e8f0 ffffff',v) if s<.3 else None),'tengu')
def hoodie(cols): return lambda h,s,v,x,y: ramp(cols,v*1.5) if s>.3 and (.2<h<.55 or .7<h) else None
im=rows(o('thief'),0,13,hoodie('20242c 3a4658 566a84 7a92b0')); rows(im,13,26,hoodie('18181c 2c2c34 8a2430 c83c34')); save(im,'thief')
# *** animals ***
save(rows(o('bat'),0,16,lambda h,s,v,x,y:(.25,.9,1) if v>.75 else ramp('241a30 46305e 6e4a8e 9a70c0',min(.99,v*2))),'bat')
save(rows(o('spinner'),0,16,lambda h,s,v,x,y: ramp('24262e 4a4e5a 7a808c f0b030 ffe080',v*1.15) if s>.12 and .25<h<.6 else None),'spinner')
im=rows(o('scorpio'),0,17,lambda h,s,v,x,y: ramp('202a18 3c5a20 6a9a28 a8d838 f0ff90',v)); rows(im,17,34,lambda h,s,v,x,y: ramp('2a1838 5a2c78 9048b0 c878e0 f0c0ff',v)); save(im,'scorpio')
save(rows(o('swarm'),0,16,lambda h,s,v,x,y:(.33,.7,v*.85) if (h<.06 or h>.92) and s>.4 else None),'swarm')
save(rows(o('piranha'),0,16,lambda h,s,v,x,y: ramp('7a2c10 c85018 f08028 ffb850 fff0c0',v*1.05) if .5<h<.72 and s>.25 else None),'piranha')
# *** mines and the rest of the gang ***
im=o('shaman'); [heads(im,12,15,15*k,9,helmet(q)) for k,q in enumerate(('d84a3a','4a86d8','9a5ad0'))]; save(im,'shaman')
save(heads(rows(o('gnoll_guard'),0,16,lambda h,s,v,x,y: ramp('1c1c24 34343e 50505e 74748a',v*1.2) if y>7 and s>.35 else None),12,16,0,9,cap('24262e','w')),'gnoll_guard')
def vest(h,s,v,x,y): return ((.07,.85,min(1,v*1.1)) if y!=10 else (.2,.5,1)) if y>7 and v>.55 else None
save(heads(rows(o('gnoll_sapper'),0,15,vest),12,15,0,9,helmet('y')),'gnoll_sapper')
im=o('gnoll_geomancer'); [heads(im,12,16,16*k,9,helmet('w')) for k in (0,)]; save(im,'gnoll_geomancer')
def paint(hue,sat,gain=1.25): return lambda h,s,v,x,y: (hue,sat,min(1,v*gain)) if s<.25 and v>.33 else None
save(rows(o('dm100'),0,14,paint(.14,.8)),'dm100')
im=rows(o('dm200'),0,18,lambda h,s,v,x,y: (.09,.8,min(1,v*1.2)) if s<.25 and v>.33 and y<13 else None); rows(im,18,36,lambda h,s,v,x,y: (.27,.4,v) if s<.25 and v>.33 else None); save(im,'dm200')
save(rows(o('dm300'),0,44,lambda h,s,v,x,y: (.125,.75,min(1,v*1.25)) if s<.25 and v>.4 and y%22<16 else None),'dm300')
# *** the shopping center and the reactor ***
save(rows(o('warlock'),0,15,lambda h,s,v,x,y: ramp('16161e 262a3c 3c4666 e0a884 f0c8a0',v) if y<6 else ramp('1a1c28 2c3450 40507c 6a80b0 f0ece0',v)),'warlock')
save(rows(o('ghoul'),0,14,lambda h,s,v,x,y:(.06,.75,min(1,v*1.2)) if y>6 and .4<h<.7 else None),'ghoul')
save(rows(o('king'),0,16,lambda h,s,v,x,y:(.90,.75,min(1,v*1.15)) if (h<.05 or h>.93) and s>.5 else None),'king')
haz=lambda h,s,v,x,y:(.14,.85,min(1,v*1.35)) if (h<.06 or h>.92) and s>.5 else None
save(rows(o('ripper'),0,14,haz),'ripper')
save(rows(o('spawner'),0,16,lambda h,s,v,x,y: ramp('16300c 2c6a14 58b020 a0f040 f0ffb0',v*1.15)),'spawner')
save(rows(o('goo'),0,16,lambda h,s,v,x,y: ramp('141c10 28381c 46622a 78a040 d0f080',v*1.3)),'goo')
save(rows(o('yog'),0,32,lambda h,s,v,x,y:(.27,.9,v) if s>.5 else (.3,.10,v)),'yog')
save(rows(o('larva'),0,8,lambda h,s,v,x,y:(.24,.6,min(1,v*1.1))),'larva')
save(rows(o('statue'),0,15,lambda h,s,v,x,y:(.09,.5,v*.95) if s<.3 else None),'statue')
save(rows(o('rot_heart'),0,16,lambda h,s,v,x,y:(.09,.7,v*.75) if s>.3 else (.25,.35,v)),'rot_heart')
save(rows(o('rot_lasher'),0,16,lambda h,s,v,x,y:(.33,.6,v*.9)),'rot_lasher')
