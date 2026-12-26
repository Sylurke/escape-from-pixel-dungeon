"""The camp and its places at every level, and the world above. Usage: camp.py <assets folder>"""
import sys, math, random
from PIL import Image, ImageDraw
W,H=60,44
K=(26,20,26)                                   #outline
WOOD=((74,48,34),(112,74,46),(150,104,62)); RUST=((82,42,30),(134,70,40),(176,102,56)); STEEL=((62,66,76),(102,108,120),(152,160,170))
BLUE=((34,58,84),(52,92,126),(86,136,168)); GREEN=((38,62,42),(66,102,60),(110,150,82)); RED=((96,30,32),(158,48,42),(206,88,62)); CLOTH=((92,78,58),(140,120,86),(186,166,122))
YEL=(240,196,72); GLOW=(255,232,150); TOX=(150,230,70)

class Cell:
    def __init__(s): s.im=Image.new('RGBA',(W,H)); s.d=ImageDraw.Draw(s.im); s.r=random.Random(5)
    def px(s,x,y,c):
        if 0<=x<W and 0<=y<H: s.im.putpixel((int(x),int(y)),c+(255,))
    def box(s,x,y,w,h,c,edge=K):
        s.d.rectangle((x,y,x+w-1,y+h-1),fill=c+(255,),outline=(edge or c)+(255,))
    def line(s,a,b,c): s.d.line((a,b),fill=c+(255,))
    def poly(s,p,c,edge=K): s.d.polygon(p,fill=c+(255,),outline=edge+(255,))
    def shadow(s,x0,x1):
        for x in range(x0,x1+1):
            for y in (42,43):
                if 0<=x<W and s.im.getpixel((x,y))[3]==0 and (y==42 or x0+2<x<x1-2): s.im.putpixel((x,y),(0,0,0,90))
    def sheet(s,x,y,w,h,pal,rust=True):         #corrugated metal
        s.box(x,y,w,h,pal[1])
        for i in range(1,w-1):
            for j in range(1,h-1): s.px(x+i,y+j,pal[0] if i%4==0 else pal[2] if i%4==2 else pal[1])
        if rust:
            for _ in range(w*h//45): 
                a,b=s.r.randrange(1,max(2,w-1)),s.r.randrange(1,max(2,h-1))
                for q in range(s.r.randint(1,3)):
                    if b+q<h-1: s.px(x+a,y+b+q,RUST[1])
    def planks(s,x,y,w,h,pal=WOOD,step=4):
        s.box(x,y,w,h,pal[1])
        for j in range(1,h-1):
            for i in range(1,w-1): s.px(x+i,y+j,pal[0] if j%step==0 else pal[2] if (i*7+j*3)%11==0 else pal[1])
    def crate(s,x,y,w=9,h=8,pal=WOOD):
        s.planks(x,y,w,h,pal,3); s.line((x+1,y+1),(x+w-2,y+h-2),pal[0])
    def barrel(s,x,y,pal=RUST,h=10):
        s.box(x,y,8,h,pal[1]); s.line((x+2,y+1),(x+2,y+h-2),pal[2]); s.line((x+6,y+1),(x+6,y+h-2),pal[0])
        for j in (3,h-4): s.line((x,y+j),(x+7,y+j),pal[0])
    def tires(s,x,y,n=3):
        for i in range(n): s.box(x,y-4*i-4,10,4,(44,42,48)); s.line((x+2,y-4*i-3),(x+7,y-4*i-3),(72,70,78))
    def awning(s,x,y,w,a,b,h=6):
        for i in range(w):
            c=a if (i//4)%2==0 else b
            for j in range(h - (0 if i%4 in (1,2) else 1)): s.px(x+i,y+j,tuple(int(v*(1-.05*j)) for v in c))
        s.line((x,y),(x+w-1,y),K)
    def man(s,x,y,coat,hair,skin=(214,160,120),extra=None):     #feet at y
        s.box(x+1,y-12,6,5,skin); s.box(x+1,y-13,6,3,hair,hair); s.px(x+3,y-9,K); s.px(x+5,y-9,K)
        s.box(x,y-8,8,6,coat); s.box(x+1,y-2,3,3,(50,46,58)); s.box(x+4,y-2,3,3,(50,46,58))
        if extra=='mask': s.box(x+2,y-10,4,3,(60,80,60)); s.px(x+3,y-9,TOX); s.px(x+5,y-9,TOX)
        if extra=='beard': s.box(x+2,y-9,4,3,hair,hair)
        if extra=='hat': s.box(x-1,y-13,10,2,hair,hair); s.box(x+1,y-15,6,3,hair,hair)
    def lamp(s,x,y):
        s.px(x,y,GLOW); s.px(x,y+1,YEL)
        for a,b in ((1,0),(-1,0),(0,-1),(1,1),(-1,1),(0,2)): s.im.putpixel((x+a,y+b),(255,190,80,150)) if 0<=x+a<W and 0<=y+b<H and s.im.getpixel((x+a,y+b))[3]<255 else None
    def lights(s,x0,x1,y,sag=3):
        for x in range(x0,x1+1):
            t=(x-x0)/(x1-x0); yy=round(y+sag*4*t*(1-t)); s.px(x,yy,(60,50,50))
            if (x-x0)%6==3: s.px(x,yy+1,(YEL,(240,110,80),(120,210,190))[(x//6)%3])
    def paper(s,x,y,c=(230,222,196),w=4,h=5):
        s.box(x,y,w,h,c,c); s.line((x+1,y+2),(x+w-2,y+2),(140,120,100)); s.px(x+w//2,y,(200,50,50))
    def bottle(s,x,y,c): s.box(x,y,3,4,c,c); s.px(x+1,y-1,(210,200,180)); s.px(x,y+1,(255,255,255))

def plot(c,seed):
    r=random.Random(seed)
    for x in (8,50): c.box(x,34,3,9,WOOD[1])
    for x in range(11,50): 
        t=(x-10)/40; c.px(x,round(36+4*t*(1-t)*4),(210,190,90) if (x//3)%2 else (60,50,40))
    for _ in range(9):
        x=r.randint(13,44); s=r.randint(2,5); c.box(x,43-s,s+1,s,r.choice((STEEL[0],RUST[0],(84,76,72),(66,60,62))))
    c.box(28,28,2,14,WOOD[0]); c.planks(20,22,18,9)
    #a hammer on the sign
    c.line((26,28),(31,24),(230,220,190)); c.line((30,23),(33,26),(230,220,190)); c.line((31,23),(33,25),(230,220,190))
    c.shadow(6,54)

def board(l):
    c=Cell()
    if l==0: plot(c,1)
    elif l==1:
        c.box(28,20,4,23,WOOD[1]); c.poly([(15,20),(44,17),(45,31),(16,33)],WOOD[1]); c.line((17,26),(44,24),WOOD[0]); c.paper(19,22); c.paper(27,20,w=5,h=6); c.paper(37,21); c.shadow(20,40)
    elif l==2:
        for x in (10,47): c.box(x,14,4,29,WOOD[1])
        c.planks(8,14,45,22); c.sheet(5,9,51,6,STEEL)
        for i,(x,y) in enumerate(((12,18),(19,17),(26,20),(33,17),(41,19),(15,26),(30,27),(38,26))): c.paper(x,y,((230,222,196),(240,220,140),(200,222,220))[i%3],5,6)
        c.shadow(6,54)
    else:
        for x in (8,48): c.box(x,4,4,39,STEEL[1])
        c.sheet(3,9,54,26,STEEL); c.planks(6,12,48,20)
        c.sheet(1,4,58,6,RED)
        for i in range(12): c.paper(8+(i%6)*8,14+(i//6)*9,((230,222,196),(240,220,140),(200,222,220),(236,170,140))[i%4],5,6)
        c.line((30,4),(30,0),STEEL[2]); c.line((27,1),(33,1),STEEL[2]); 
        for x in (12,30,47): c.lamp(x,10)
        c.crate(24,36,10,7); c.shadow(3,56)
    return c
def trader(l):
    c=Cell(); coat=(120,84,50)
    if l==0: plot(c,2)
    elif l==1:
        c.line((30,8),(30,42),WOOD[0]); c.poly([(14,16),(30,6),(46,16)],RED[1]); c.poly([(24,16),(30,6),(36,16)],CLOTH[2])
        c.man(36,42,coat,(70,50,36),extra='hat'); c.planks(9,33,24,3); c.box(11,36,2,7,WOOD[0]); c.box(29,36,2,7,WOOD[0])
        c.bottle(12,29,(90,170,160)); c.box(17,29,5,4,STEEL[2]); c.box(24,28,5,5,RED[1]); c.crate(48,35); c.shadow(8,56)
    elif l==2:
        for x in (6,51): c.box(x,14,3,29,WOOD[1])
        c.planks(8,16,44,18,(((50,36,30)),(66,48,38),(82,60,46))); 
        for i in range(6): c.bottle(11+i*4,19,((90,170,160),(200,120,60),(120,180,80))[i%3])
        c.box(38,18,10,5,STEEL[1]); c.man(26,36,coat,(70,50,36),extra='hat')
        c.awning(3,8,54,RED[1],CLOTH[2],7); c.planks(4,33,52,10); c.box(9,29,6,5,STEEL[2]); c.box(41,28,5,6,(200,160,60)); c.bottle(18,30,(200,90,90)); c.shadow(3,57)
    else:
        #an old bus
        c.box(1,8,58,30,(196,146,48)); c.box(1,8,58,5,(226,182,84)); c.line((1,28),(58,28),(120,80,34))
        for x in (4,14): c.box(x,15,8,8,(90,140,150)); c.line((x+2,16),(x+5,19),(170,210,210))
        c.box(25,15,24,19,(52,38,34)); 
        for i in range(5): c.bottle(28+i*4,17,((90,170,160),(200,120,60),(120,180,80))[i%3])
        c.man(33,36,coat,(70,50,36),extra='hat'); c.planks(23,30,28,5)
        for x in (8,48): c.d.ellipse((x-4,34,x+5,43),fill=(40,38,44,255),outline=K+(255,)); c.box(x-1,37,3,3,STEEL[2])
        c.awning(23,12,28,RED[1],CLOTH[2],5); c.box(18,1,24,8,(50,30,50)); 
        for x,p in ((20,'111100111001111'),(24,'111010010010010'),(28,'111101101101111'),(32,'111101110101101'),(36,'111100110100111')):
            for i,b in enumerate(p):
                if b=='1': c.px(x+i%3,2+i//3,(120,240,220))
        c.lights(2,58,9,2); c.shadow(1,58)
    return c
def sword(c,x,y,h=11):
    c.line((x,y),(x,y+h-4),STEEL[2]); c.line((x+1,y+1),(x+1,y+h-4),STEEL[1]); c.line((x-1,y+h-3),(x+2,y+h-3),YEL); c.line((x,y+h-2),(x,y+h),WOOD[1])
def shield(c,x,y,p=BLUE):
    c.poly([(x,y),(x+8,y),(x+8,y+5),(x+4,y+10),(x,y+5)],p[1]); c.line((x+4,y+1),(x+4,y+8),YEL); c.line((x+1,y+3),(x+7,y+3),YEL)
def armorer(l):
    c=Cell(); coat=(86,60,70); hair=(214,84,40)
    if l==0: plot(c,3)
    elif l==1:
        c.box(8,20,2,23,WOOD[1]); c.box(32,20,2,23,WOOD[1]); c.box(7,24,28,3,WOOD[1]); c.box(7,35,28,3,WOOD[1])
        for x in (12,18): sword(c,x,20,14)
        shield(c,22,26,RED); c.man(40,42,coat,hair); c.crate(49,36,9,7); c.shadow(6,57)
    elif l==2:
        c.sheet(6,12,48,31,STEEL); c.poly([(3,13),(9,5),(51,5),(57,13)],RUST[1]); c.line((9,8),(51,8),RUST[2])
        c.box(20,18,30,25,(44,34,38)); 
        for x in (24,29): sword(c,x,20,12)
        shield(c,37,20,RED); c.man(30,41,coat,hair); c.planks(18,36,34,7,WOOD,3); c.box(9,20,8,8,(60,44,40)); shield(c,9,18); c.lamp(35,13); c.shadow(5,55)
    else:
        c.sheet(2,8,56,28,GREEN); c.box(14,13,38,23,(40,32,36)); 
        for x in (18,23,28): sword(c,x,15,13)
        shield(c,33,15,RED); shield(c,43,15,BLUE); c.man(27,37,coat,hair); 
        c.sheet(0,4,60,5,RUST); shield(c,3,12,((90,70,20),(200,150,50),(240,210,120)))
        for r in range(3):
            for i in range(9-r): 
                x=3+i*6+r*3; c.box(x,40-r*3,7,4,CLOTH[1],CLOTH[0])
        for x in (16,33,50): c.lamp(x,10)
        c.shadow(1,58)
    return c
def chemist(l):
    c=Cell(); coat=(206,214,206); hair=(196,196,190)
    def still(x,y):
        c.d.ellipse((x,y,x+11,y+10),fill=(186,104,52,255),outline=K+(255,)); c.px(x+3,y+3,(244,190,120)); c.box(x+4,y-4,4,5,(186,104,52)); c.line((x+7,y-3),(x+14,y-3),(214,140,80)); c.line((x+14,y-3),(x+14,y+5),(214,140,80))
    if l==0: plot(c,4)
    elif l==1:
        c.planks(8,34,32,3); c.box(10,37,2,6,WOOD[0]); c.box(36,37,2,6,WOOD[0]); still(10,23); c.bottle(28,30,TOX); c.bottle(33,30,(220,90,120)); c.man(42,42,coat,hair,extra='mask'); c.shadow(7,53)
    elif l==2:
        c.poly([(3,43),(12,12),(30,5),(48,12),(57,43)],GREEN[1]); c.line((30,5),(30,14),GREEN[0]); c.line((12,12),(6,42),GREEN[2])
        c.poly([(16,43),(20,17),(40,17),(44,43)],(38,34,40)); c.planks(18,24,24,2); 
        for i in range(5): c.bottle(20+i*4,20,(TOX,(220,90,120),(90,170,220))[i%3])
        c.man(31,41,coat,hair,extra='mask'); still(17,30); c.lamp(30,16); c.barrel(49,33,GREEN); c.shadow(2,58)
    else:
        c.box(3,10,42,28,(196,190,176)); c.line((4,14),(43,14),(150,70,60)); c.line((4,15),(43,15),(150,70,60)); c.poly([(3,10),(7,5),(41,5),(45,10)],(160,152,140))
        c.box(8,17,22,14,(46,60,50)); 
        for i in range(5): c.bottle(10+i*4,19,(TOX,(220,90,120),(90,170,220))[i%3])
        c.man(17,33,coat,hair,extra='mask'); c.planks(6,30,26,4); c.box(34,18,8,20,(120,112,104)); c.box(35,20,6,6,(90,140,150))
        c.d.ellipse((9,34,18,43),fill=(40,38,44,255),outline=K+(255,)); 
        #tanks with something that glows
        for x in (46,53): c.box(x,14,7,29,STEEL[1]); c.box(x+2,18,3,20,TOX,(90,150,50)); c.px(x+3,22,(230,255,170)); c.px(x+3,30,(230,255,170))
        c.line((45,12),(56,12),STEEL[2]); c.line((56,12),(56,14),STEEL[2]); c.box(22,0,3,6,STEEL[1]); c.px(23,-1,TOX); c.lamp(32,16); c.shadow(3,59)
    return c
def anvil(c,x,y): c.box(x+3,y+3,5,3,STEEL[0]); c.box(x,y,11,4,STEEL[1]); c.line((x+1,y+1),(x+9,y+1),STEEL[2]); c.box(x+1,y+6,9,5,WOOD[1])
def flame(c,x,y,w,h):
    for i in range(w):
        t=1-abs(i-(w-1)/2)/(w/2); top=round(h*t*(.75+.25*((i*5)%3)/2))
        for j in range(top): c.px(x+i,y-j,(255,240,170) if j<top*.35 else YEL if j<top*.65 else (232,104,40))
def smith(c,x,y): c.man(x,y,(92,60,44),(60,40,34),extra='beard'); c.line((x+8,y-6),(x+11,y-11),WOOD[2]); c.box(x+9,y-14,5,4,STEEL[1])
def forge(l):
    c=Cell(); BR=((84,44,38),(128,66,50),(164,92,66))
    def bricks(x,y,w,h):
        c.box(x,y,w,h,BR[1])
        for j in range(1,h-1):
            for i in range(1,w-1): c.px(x+i,y+j,BR[0] if j%3==0 or (i+(j//3%2)*3)%6==0 else BR[2] if (i*3+j*5)%13==0 else BR[1])
    def smoke(x,y):
        for i,(a,b,r) in enumerate(((0,0,2),(2,-4,3),(5,-8,3))):
            for u in range(-r,r+1):
                for v in range(-r,r+1):
                    if u*u+v*v<=r*r+1 and 0<=y+b+v<H and 0<=x+a+u<W and c.im.getpixel((x+a+u,y+b+v))[3]==0: c.im.putpixel((x+a+u,y+b+v),(120,112,120,150-35*i))
    if l==0: plot(c,5)
    elif l==1:
        flame(c,10,32,8,9); c.barrel(10,32,h=11); c.box(12,35,4,3,(255,150,50),(90,40,20)); anvil(c,24,32); smith(c,40,42); c.shadow(8,54)
    elif l==2:
        bricks(5,18,20,25); bricks(9,6,12,13); c.box(10,28,10,10,(40,20,20)); flame(c,11,36,8,8); smoke(13,6); anvil(c,28,32); smith(c,44,42); c.tires(48,28,0); c.shadow(4,57)
    elif l==3:
        for x in (3,53): c.box(x,14,3,29,WOOD[1])
        c.box(6,18,48,16,(40,30,34)); bricks(6,16,20,27); bricks(10,2,12,15); c.box(11,27,10,11,(40,20,20)); flame(c,12,36,8,9)
        c.sheet(22,11,37,6,RUST); c.sheet(0,12,11,5,RUST)
        for i,x in enumerate((30,35,40)): c.line((x,19),(x,25),STEEL[1]); c.box(x-1,19,3,3,STEEL[2])
        anvil(c,29,32); smith(c,44,42); c.lamp(48,18); c.shadow(2,58)
    else:
        c.box(4,14,52,22,(44,32,36)); bricks(2,12,26,31); bricks(5,0,9,13); bricks(17,3,8,10); c.box(6,24,18,14,(40,20,20)); flame(c,7,36,16,12)
        c.sheet(26,7,34,7,RED); c.box(56,13,3,30,STEEL[1]); c.line((30,14),(30,20),STEEL[2]); c.box(28,20,5,4,YEL)      #hoist
        c.box(38,17,16,8,STEEL[0]); 
        for i in range(3): c.d.ellipse((39+i*5,18,43+i*5,22),fill=STEEL[2]+(255,),outline=K+(255,))
        anvil(c,31,32); c.box(31,31,8,2,(255,170,70),(230,90,40)); smith(c,44,42)
        for x in (30,43,54): c.lamp(x,15)
        c.barrel(51,33,BLUE); c.shadow(1,59)
    return c
def stash(l):
    c=Cell()
    def container(x,y,w,h,p,open_=False):
        c.sheet(x,y,w,h,p); c.box(x,y,w,3,p[0]); c.box(x,y+h-3,w,3,p[0])
        if open_:
            c.box(x+w-20,y+3,17,h-6,(34,28,34)); c.crate(x+w-18,y+h-10,7,7); c.crate(x+w-11,y+h-11,7,8,RUST); c.box(x+w-3,y+2,4,h-4,p[2])
        else:
            for q in (w-12,w-7): c.line((x+q,y+3),(x+q,y+h-4),p[0]); c.px(x+q+1,y+h//2,STEEL[2])
    if l==0:
        c.planks(18,30,26,13,WOOD,4); c.box(18,27,26,6,WOOD[2]); c.box(28,31,5,5,YEL); c.px(30,33,K); c.crate(46,35); c.barrel(7,33); c.shadow(6,55)
    elif l==1: container(8,22,44,21,BLUE,True); c.barrel(1,33); c.shadow(2,56)
    elif l==2:
        container(2,18,56,25,BLUE,True); c.crate(6,10,10,9); c.crate(16,11,9,8,RUST); c.tires(30,18,2); c.box(8,26,10,8,(230,222,196)); c.line((10,29),(15,29),(150,50,40)); c.line((10,31),(14,31),(150,50,40)); c.shadow(1,58)
    else:
        container(2,22,56,21,BLUE,True); container(5,3,50,20,RED); c.box(10,8,12,8,(230,222,196)); c.line((12,11),(19,11),(150,50,40)); c.line((12,13),(17,13),(150,50,40))
        c.line((3,6),(3,41),STEEL[2]); c.line((0,6),(0,41),STEEL[2]); 
        for y in range(8,42,4): c.line((0,y),(3,y),STEEL[2])
        c.lights(6,55,2,2); c.barrel(24,33,GREEN); c.crate(12,35); c.shadow(1,58)
    return c
def trophies(l):
    c=Cell()
    def things(y,n,o=0):
        for i in range(n):
            x=15+i*8; k=(i+o)%4
            if k==0: c.box(x,y-5,3,5,(240,230,200)); c.px(x+1,y-6,YEL)
            if k==1: c.poly([(x,y-6),(x+4,y-6),(x+2,y-1)],(150,210,230))
            if k==2: c.d.ellipse((x,y-5,x+5,y-1),fill=(220,60,60,255),outline=K+(255,)); c.px(x+2,y-3,K)
            if k==3: c.box(x,y-5,5,5,YEL)
    c.box(12,14 if l<2 else 7,2,29 if l<2 else 36,WOOD[1]); c.box(46,14 if l<2 else 7,2,29 if l<2 else 36,WOOD[1])
    if l==2: c.planks(12,6,36,37,((44,32,30),(58,42,36),(66,48,40)),5); c.sheet(9,3,42,5,((90,70,20),(200,150,50),(240,210,120)),False)
    for y in ((20,30,39) if l<2 else (16,26,36)): c.planks(11,y,38,3)
    if l==1: things(20,2); things(30,2,2)
    if l==2:
        for i,y in enumerate((16,26,36)): things(y,4,i)
        c.lamp(20,9); c.lamp(39,9)
    if l==0: c.line((24,18),(29,14),(90,84,90)); c.line((29,14),(33,19),(90,84,90))
    c.crate(49,35,10,8); c.poly([(49,33),(54,31),(58,33),(58,35),(49,35)],(236,228,204)); c.line((54,31),(54,34),K); c.shadow(8,59); return c
def door(l):
    """Row 0 is closed, row 1 is open. The game lights a lamp for every piece of the cipher, at x=17+6*i, y=5."""
    c=Cell(); CON=((58,56,60),(84,82,84),(112,110,108))
    c.box(2,0,56,43,CON[1])
    for x in range(3,57):
        for y in range(1,42):
            if (x*7+y*13)%17==0: c.px(x,y,CON[0])
            if (x*5+y*11)%29==0: c.px(x,y,CON[2])
    for i in range(3,57):                       #hazard stripes along the bottom
        for y in (39,40,41): c.px(i,y,YEL if ((i+y)//3)%2 else K)
    c.box(13,2,34,8,(36,34,40))
    for i in range(5): c.box(16+6*i,4,4,4,(70,30,30),K)
    if l==0:
        c.d.ellipse((15,11,44,40),fill=STEEL[0]+(255,),outline=K+(255,)); c.d.ellipse((18,14,41,37),fill=STEEL[1]+(255,),outline=K+(255,)); c.d.arc((19,15,40,36),180,290,fill=STEEL[2]+(255,))
        for k in range(8): 
            q=k*math.pi/4; c.box(round(29.5+13*math.cos(q))-1,round(25.5+13*math.sin(q))-1,3,3,STEEL[2])
        c.line((23,25),(36,25),RUST[1]); c.line((23,26),(36,26),RUST[0]); c.line((29,19),(29,32),RUST[1]); c.line((30,19),(30,32),RUST[0]); c.d.ellipse((26,22,33,29),fill=RUST[2]+(255,),outline=K+(255,))
        c.box(47,18,8,11,(40,44,40)); c.box(49,20,4,3,TOX,TOX); 
        for i in range(4): c.px(49+i%2*3,24+i//2*2,(220,220,200))
    else:
        c.d.ellipse((15,11,44,40),fill=(255,236,170,255),outline=K+(255,)); 
        for i in range(6): 
            w=11-i; y=38-i*4; c.d.rectangle((30-w,y-2,29+w,y),fill=((190,150,96),(206,168,110),(222,186,126),(236,204,142),(246,220,156),(250,230,168))[i]+(255,)); c.line((30-w,y-3,),(29+w,y-3),(140,104,70))
        c.d.ellipse((1,12,12,40),fill=STEEL[1]+(255,),outline=K+(255,)); c.d.ellipse((3,16,9,36),fill=STEEL[0]+(255,)); c.box(47,18,8,11,(40,44,40)); c.box(49,20,4,3,TOX,TOX)
        for x in range(12,48):
            for y in (42,43): c.px(x,y,(255,226,150)) if (x+y)%2 else None
    return c
def places():
    out=Image.new('RGBA',(5*W,8*H))
    for r,(f,n) in enumerate(((board,4),(trader,4),(armorer,4),(chemist,4),(forge,5),(stash,4),(trophies,3),(door,2))):
        for l in range(n): out.paste(f(l).im,(l*W,r*H))
    b=Cell(); b.barrel(0,0,h=14); 
    for q in ((2,4),(4,4),(5,8),(3,9)): b.px(q[0],q[1],(255,170,60))
    wide=Image.new('RGBA',(14,14)); wide.paste(b.im.crop((0,0,8,14)),(3,0)); out.paste(wide,(4*W,5*H))
    return out
BAYER=[[0,8,2,10],[12,4,14,6],[3,11,1,9],[15,7,13,5]]
def quant(pal,t,x,y):
    t=max(0,min(.999,t))*(len(pal)-1); i=int(t); return pal[i+1] if t-i>(BAYER[y%4][x%4]+.5)/16 else pal[i]
def hall(n=512,ground=90):
    """An old underground station, where the camp is."""
    im=Image.new('RGBA',(n,n)); r=random.Random(3); c=n//2
    WALL=[(16,14,20),(26,24,31),(38,36,43),(52,49,55),(70,65,68),(92,84,80)]
    EARTH=[(30,28,33),(42,39,43),(56,51,52),(72,66,62),(92,83,74)]
    lamps=[c-210,c-126,c-42,c+42,c+126,c+210]
    def light(x,y): return max(math.exp(-(((x-a)/26)**2+((y-24)/34)**2)) for a in lamps)
    for y in range(n):
        for x in range(n):
            if y<ground:
                u=(x-c)%84; arch=30+18*(abs(u-42)/42)**2.5             #vaults between the pillars
                if u<9 or u>75: t=.34+.10*(1 if u<4 or u>79 else 0)+.35*light(x,y)
                elif y<arch: t=.10+.22*light(x,y)
                else:
                    tile=(y%6==0) or ((x+(y//6%2)*5)%10==0); t=.30-(.10 if tile else 0)+.45*light(x,y)+r.uniform(-.03,.03)
                im.putpixel((x,y),quant(WALL,t,x,y)+(255,))
            else:
                d=y-ground; slab=(d%26==0) or ((x+(d//26%2)*20)%40==0); t=.52-.25*min(1,d/190)-(.12 if slab else 0)+r.uniform(-.04,.04)+(.12 if d<4 else 0)
                im.putpixel((x,y),quant(EARTH,t,x,y)+(255,))
    d=ImageDraw.Draw(im)
    #a faded colored band and pipes along the wall
    for x in range(n):
        u=(x-c)%84
        if 9<=u<=75:
            for y in (66,67,68,69,70): 
                if r.random()<.8: im.putpixel((x,y),((112,48,42) if y<69 else (84,36,36))+(255,))
    for y,col in ((8,(74,60,54)),(12,(56,66,66))):
        d.line((0,y,n,y),fill=col+(255,)); d.line((0,y+1,n,y+1),fill=(24,20,26,255))
    for x in range(10,n,37): d.rectangle((x,6,x+2,14),fill=(92,74,62,255))
    for a in lamps:
        d.line((a,0,a,16),fill=(20,18,22,255)); d.polygon([(a-5,20),(a+5,20),(a+2,16),(a-2,16)],fill=(60,58,62,255)); d.rectangle((a-3,20,a+3,21),fill=(255,232,160,255))
    #the yellow line at the edge of the platform, cracks, puddles and litter
    for x in range(n):
        if (x//9)%2 and r.random()<.85: im.putpixel((x,ground+3),(184,150,58,255)); im.putpixel((x,ground+4),(150,118,46,255))
    for _ in range(60):
        x,y=r.randrange(n),r.randrange(ground+10,n)
        for i in range(r.randint(4,14)):
            x+=r.choice((1,1,0)); y+=r.choice((-1,0,1))
            if 0<=x<n and ground+6<y<n: im.putpixel((x,y),(26,23,28,255))
    for _ in range(18):
        x,y,w=r.randrange(n),r.randrange(ground+16,n-6),r.randint(5,12)
        d.ellipse((x,y,x+w,y+w//3),fill=(48,66,58,255)); d.line((x+w//3,y+1,x+w//2,y+1),fill=(120,160,130,255))
    for _ in range(130):
        x,y=r.randrange(n-3),r.randrange(ground+8,n-3); d.rectangle((x,y,x+r.randint(0,2),y+r.randint(0,1)),fill=r.choice(((122,110,98),(134,72,44),(96,104,112),(24,20,24)))+(255,))
    return im
def land(n=512,ground=90):
    im=Image.new('RGBA',(n,n)); r=random.Random(11); c=n//2
    SKYC=[(23,19,28),(40,30,44),(74,46,56),(122,70,58),(178,108,62),(222,158,84)]
    EARTH=[(30,26,30),(44,38,38),(60,52,46),(80,68,56),(102,86,66)]
    for y in range(n):
        for x in range(n):
            if y<ground: im.putpixel((x,y),quant(SKYC,(y/ground)**1.6*.98,x,y)+(255,))
            else:
                d=y-ground; t=.55-.25*min(1,d/160)+.10*math.sin(x/23+d/9)*math.sin(x/41-d/17)+r.uniform(-.04,.04)
                if d<5: t+=.2
                im.putpixel((x,y),quant(EARTH,t,x,y)+(255,))
    d=ImageDraw.Draw(im)
    #a pale sun behind the smog
    for y in range(40,76):
        for x in range(c+52,c+88):
            if math.hypot(x-c-70,y-58)<13+.5*((x+y)%2): im.putpixel((x,y),(244,206,130,255))
    #three rows of ruined blocks
    for col,win,lo,hi,step,base in (((92,58,58),None,24,58,17,ground),((60,42,48),(98,64,60),16,46,21,ground),((36,29,35),(206,140,70),8,30,27,ground)):
        x=-10
        while x<n+10:
            w=step+r.randint(-6,8); h=r.randint(lo,hi); 
            for i in range(w):
                #the tops are broken
                top=base-h+(0 if r.random()<.6 else r.randint(0,4))+(abs(i-w//2)//3 if r.random()<.3 else 0)
                for y in range(max(0,top),base):
                    if 0<=x+i<n: im.putpixel((x+i,y),col+(255,))
            if win:
                for yy in range(base-h+6,base-3,5):
                    for xx in range(x+3,x+w-3,5):
                        if 0<=xx<n-1 and r.random()<(.5 if win[0]<150 else .07): d.rectangle((xx,yy,xx+1,yy+1),fill=win+(255,))
            if r.random()<.3 and 0<x+w//2<n: d.line((x+w//2,base-h-r.randint(4,9),x+w//2,base-h),fill=col+(255,))
            x+=w+r.randint(-3,7)
    #a leaning pylon
    for a,b in (((c-118,90),(c-108,36)),((c-98,90),(c-106,36)),((c-120,48),(c-94,44)),((c-116,60),(c-96,56))): d.line((a,b),fill=(30,24,30,255))
    #cracks, puddles that glow a little, and litter
    for _ in range(70):
        x,y=r.randrange(n),r.randrange(ground+8,n)
        for i in range(r.randint(4,14)):
            x+=r.choice((1,1,0)); y+=r.choice((-1,0,1))
            if 0<=x<n and ground+4<y<n: im.putpixel((x,y),(28,24,28,255))
    for _ in range(26):
        x,y,w=r.randrange(n),r.randrange(ground+14,n-6),r.randint(5,12)
        d.ellipse((x,y,x+w,y+w//3),fill=(66,92,48,255)); d.line((x+w//3,y+1,x+w//2,y+1),fill=(150,190,90,255))
    for _ in range(150):
        x,y=r.randrange(n-3),r.randrange(ground+6,n-3); d.rectangle((x,y,x+r.randint(0,2),y+r.randint(0,1)),fill=r.choice(((112,96,82),(134,72,44),(96,104,112),(24,20,24)))+(255,))
    return im
if __name__=='__main__':
    o=sys.argv[1]; hall().convert('RGB').quantize(96,dither=0).save(o+'/splashes/title/camp.png'); land().convert('RGB').quantize(96,dither=0).save(o+'/splashes/title/surface.png'); places().save(o+'/interfaces/camp_places.png')
