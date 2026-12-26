"""Everyday things in place of the weapons, armor, magic and junk of fantasy games.
Usage: things.py <items.png, changed in place> <ItemSpriteSheet.java, sizes of the new sprites are written into it>"""
import sys, re, math
from PIL import Image, ImageDraw
from oddities import rgb, OUT, P, draw, outlined
def c(h): return rgb(P[h]) if h in P else rgb(h)
def mul(p,f): return tuple(max(0,min(255,int(w*f + (255-w)*max(0,f-1)*.35))) for w in p[:3])+(255,)
#long things lie across the tile, handle at the bottom left. u goes along them (0 to 21), v across (to the bottom right)
def lying(*shapes):
    im=Image.new('RGBA',(16,16))
    for y in range(16):
        for x in range(16):
            u=(x+15-y)/1.4142; v=(x-15+y)/1.4142
            for s in shapes:
                k,a,b,p,q,col=s[:6]
                if k=='r': inside=a<=u<=b and p<=v<=q; m=(p+q)/2; h=(q-p)/2
                else: inside=((u-a)/p)**2+((v-b)/q)**2<=1; m=b; h=q
                if not inside: continue
                if col is None: im.putpixel((x,y),(0,0,0,0)); continue
                f=1 if len(s)>6 else 1.25 if v<m-.3*h else .74 if v>m+.35*h else 1
                im.putpixel((x,y),mul(c(col),f))
    return outlined(im)
def r(a,b,p,q,col,*f): return ('r',a,b,p,q,col)+f
def e(a,b,p,q,col,*f): return ('e',a,b,p,q,col)+f
def handle(col='n',a=1,b=6,w=.9): return r(a,b,-w,w,col)
def art(rows,extra={},ox=0,oy=0):
    im=draw(rows,dict(P,**extra),16,16,ox,oy); return outlined(im)
def paint(fn):
    im=Image.new('RGBA',(16,16)); fn(ImageDraw.Draw(im)); return outlined(im)
ALL={}
def put(x,y,im): ALL[(x,y)]=im
# *** close combat ***
steel='b4bac4'; dark='5c606c'; wood='a06a3c'
W={
 (0,6): (handle('30343c',1,6,1.1),r(6,14,-1.4,1.4,'a8a498'),r(14,16,-1.4,.3,'a8a498')),                              #blunt kitchen knife
 (1,6): (r(2,7,-1,1,wood),r(7,12,-1.7,1.7,wood),r(12,13,-2.2,2.2,'7a4e2a'),r(13,17,-1.9,1.9,wood)),                  #table leg
 (3,6): (handle('n',1,5,1.1),r(5,18,-.7,.7,'d0d4da'),e(9,0,1.4,2,'c83c34'),e(12.5,0,1.4,2,'7ac24a'),e(16,0,1.3,1.8,'c08a56')), #skewer
 (4,6): (r(2,11,-1.7,1.7,'f0c848'),r(6,9,-.6,.6,'5c606c',1),r(11,16,-1.4,.9,'d0d4da')),                                #box cutter
 (5,6): (r(1,12,-.8,.8,'5a3824'),r(12,14,-1.5,1.5,'5c606c'),r(14,18,-3.4,3.4,'3a4050'),r(18,20,-3.4,3.4,'b48cf0'),r(15,17,3,4.4,'8a8e98')), #floodlight on a pole
 (8,6): (handle('303a30',1,6,1.1),r(6,16,-1.6,1.6,steel),r(8,17,.5,2.2,steel)),                                       #machete from a leaf spring
 (9,6): (r(1,14,-.9,.9,'c83c34'),r(11,15,-5,1,'c83c34'),r(11,15,-6,-4,'d8dce0'),r(11.5,14,1,3.6,'d8dce0')),              #fire axe
 (10,6):(r(0,14,-.8,.8,'4a86b4'),r(13,15,-1.2,1.2,'d8d0b0'),r(15,20,-1.3,1.1,steel)),                                  #knife on a broomstick
 (11,6):(r(0,20,-1,1,'c08a56'),r(0,3,-1,1,'c83c34'),r(17,20,-1.2,1.2,'c83c34')),                                       #broomstick
 (12,6):(r(2,8,-1.6,1.6,'c83c34'),r(4,8,-.5,.5,'f0c848',1),r(8,17,-.7,.7,'d0d4da')),                                   #sharpened screwdriver
 (13,6):(handle('n',0,7,1.1),e(12,1,6,6,'b4bac4'),e(12,2.6,4.4,4.6,None),r(3,9,3,9,None),handle('n',0,7,1.1)),           #sickle
 (0,7): (handle('30343c',1,5,1),r(5,17,-2.2,2.2,'c83c34'),r(5.6,16.4,-1.3,1.3,'f0ece0'),r(8,14,-.5,.5,'272530',1)),       #road sign sword
 (1,7): (r(1,14,-1,1,wood),e(15,0,3.4,3.6,'8a8e98'),e(15,0,1.4,1.4,'272530',1)),                                       #stick with an M36 nut
 (2,7): (r(1,6,-2,2,'c08a56'),r(3,4.6,-.8,.8,None),r(6,18,-1.5,1.5,steel),r(7,8,1.5,2.4,steel),r(9.4,10.4,1.5,2.4,steel),r(12,13,1.5,2.4,steel),r(14.6,15.6,1.5,2.4,steel)), #bent saw
 (4,7): (handle('272530',0,7,.9),r(7,14,-.7,.7,'d0d4da'),r(13,14.4,-2.4,2.4,'d0d4da'),r(14,18,-2.6,-1.4,'d0d4da'),r(14,18,1.4,2.6,'d0d4da')), #barbecue fork
 (8,7): (handle('n',0,5,1),e(9,-.7,4.6,2.3,'e8e4d8'),e(15,.9,5.2,2.3,'e8e4d8'),r(18,20,-1.4,3,'e08a3a')),                 #propeller
 (9,7): (r(0,12,-.9,.9,wood),e(14.5,0,5,5.6,'8a8e98'),e(14.5,0,1.6,1.6,'272530',1),e(14.5,3.2,.8,.8,'272530',1),e(14.5,-3.2,.8,.8,'272530',1)), #brake disc axe
 (11,7):(handle('272530',0,5,1),r(5,19,-2.2,2.2,'2f8a4a'),r(7,9,-1.2,.6,'272530',1),r(11,14,-1.2,1,'272530',1),r(5,19,1.4,2.2,'f0c848'),r(16,17,-1.2,.4,'c4c0b4',1)), #circuit board blade
 (12,7):(handle('4a86b4',0,5,1),e(10,-1,7.6,3,'e8ecf0'),e(9,-3.2,7.6,2.7,None),r(4,5.6,-2,2,'2c5478')),                    #shark tooth
 (14,7):(r(0,6,-.8,.8,'c83c34'),r(6,7,-1.8,1.8,'f0c848'),r(7,20,-.9,.7,'e8ecf0'),r(7,20,.2,.8,'8a8e98')),                  #katana from a supermarket
 (0,8): (handle('5c606c',0,4,1.1),r(4,20,-2.8,2.8,'d8dce0'),r(4,17,1.4,2.8,'4a86b4'),r(8,9,-2.8,1.2,'8a8e98',1),r(13,14,-2.8,1.2,'8a8e98',1),r(18.8,20,-2.8,2.8,'c83c34')), #plane wing
 (1,8): (r(0,14,-1,1,'f0c848'),r(12,19,-4.6,4.6,'5c606c'),r(12,19,-4.6,-3.4,'272530'),r(14,17,-1,1,'f0c848',1)),           #pile driver
 (2,8): (r(0,11,-.9,.9,'5a3824'),r(11,12.4,-1.8,1.8,'272530'),e(15,-.6,5.6,2.5,'d8dce0'),r(17.6,20,-3,2,'c83c34')),          #rotor blade glaive
 (3,8): (r(0,14,-1,1,'4a7a5a'),r(9,17,-6,-1,'c4c8d0'),r(9,17,-6.6,-5,'f0ece0'),r(11,12,-3.4,-2.4,'272530',1),r(14,15,-3.4,-2.4,'272530',1)), #guillotine
 (6,8): (r(0,14,-.8,.8,'e08a3a'),e(2,.6,2.6,2.4,'c83c34'),r(5,7,-2.4,2,'272530'),e(15.5,0,3.8,3.8,'c4c8d0'),e(15.5,0,1.4,1.4,'5c606c',1)), #petrol scythe
 #thrown ones
 (1,9): (r(3,15,-1,1,'8a5a3a'),r(14,17,-2.2,1,'8a5a3a')),                                                               #railway spike
 (2,9): (r(2,8,-.9,.9,'c4c0b4'),r(8,16,-1.3,1.2,'e8ecf0')),                                                              #butter knife
 (4,9): (r(1,10,-.9,.9,'2c5478'),r(3,4.4,.8,2.6,'5c606c'),r(10,17,-.5,.5,'c4c0b4'),r(17,19,-1.4,1.4,'d8dce0')),            #fishing rod spear
 (6,9): (e(5.5,0,4,2.6,'f0ece0'),r(8,12.4,-1.2,1.2,'f0ece0'),r(9,11,-1.2,1.2,'c83c34'),e(14,0,2.4,1.7,'f0ece0')),            #bowling pin
 (7,9): (r(1,19,-.8,.8,'4a9a4a'),r(5,6,-.8,.8,'2c5a2c'),r(10,11,-.8,.8,'2c5a2c'),r(15,16,-.8,.8,'2c5a2c')),                    #garden stake
 (9,9): (r(1,9,-1.6,1.6,'f0c848'),r(8,9.4,-1.9,1.9,'5c606c'),r(9,17,-1.2,1.2,'d0d4da')),                                   #chisel
 (10,9):(r(0,3,-1.8,1.8,'272530'),r(3,9,-.8,.8,'8a8e98'),r(9,19,-.5,.5,'c4c8d0'),e(19.6,0,1.1,1.1,'d8dce0')),                #antenna
 (11,9):(r(1,11,-.9,.9,wood),r(11,16,-3.4,3.4,'c4c8d0'),r(11,12,-3.4,3.4,'5c606c'),r(15,16,-3.4,3.4,'8a8e98')),               #meat tenderizer
 (13,9):(r(0,13,-.8,.8,wood),r(12,14,-3.6,3.6,'8a8e98'),r(14,20,-3.6,-2.5,'c4c8d0'),r(14,20,-.5,.6,'c4c8d0'),r(14,20,2.5,3.6,'c4c8d0')), #pitchfork
 (14,9):(r(1,13,-1,1,'e08a3a'),r(1,6,-1.2,1.2,'272530'),r(12,15.6,-3.4,2.6,'8a8e98'),r(12.6,14.6,-4.8,-3.4,'c4c8d0')),        #hammer
}
for k,s in W.items(): put(*k,lying(*s))
def shape(x,y): 
    def deco(fn): put(x,y,paint(fn)); return fn
    return deco
@shape(2,6)
def _(d): #gloves with nails
    d.rounded_rectangle((3,4,11,13),2,fill=c('c08a56')); d.rectangle((4,12,10,14),fill=c('n')); d.line((5,5,5,8),fill=c('n')); d.line((7,5,7,8),fill=c('n')); d.line((9,5,9,8),fill=c('n')); d.point([(4,2),(4,3),(6,2),(6,3),(8,2),(8,3),(10,2),(10,3)],fill=c('W')); d.rectangle((12,8,12,10),fill=c('c08a56'))
@shape(3,7)
def _(d): #bin lid
    d.ellipse((1,1,14,14),fill=c('g')); d.ellipse((3,3,12,12),fill=c('W')); d.ellipse((4,4,11,11),fill=c('g')); d.arc((2,2,13,13),160,290,fill=c('w')); d.rectangle((5,7,10,8),fill=c('G')); d.point([(3,10),(12,5)],fill=c('m'))
@shape(5,7)
def _(d): #aerial cable
    for i in (0,3): d.ellipse((2+i,3+i//3,11+i,11+i//3),outline=c('w'))
    d.ellipse((3,5,13,13),outline=c('W')); d.line((1,14,4,11),fill=c('G'),width=2); d.point([(13,2),(14,2),(14,1)],fill=c('y'))
@shape(10,7)
def _(d): #billiard ball on a chain
    d.line((1,14,6,9),fill=c('n'),width=2); d.point([(7,7),(8,5),(9,4),(8,6)],fill=c('W')); d.ellipse((8,3,15,10),fill=c('272530')); d.ellipse((10,5,13,8),fill=c('w')); d.point([(11,6),(12,7)],fill=c('272530')); d.point((9,4),fill=c('W')); d.point([(6,9),(7,8)],fill=c('g'))
@shape(13,7)
def _(d): #coat hanger crossbow
    d.line((2,13,11,4),fill=c('n'),width=2); d.line((4,2,13,11),fill=c('4a86b4')); d.line((3,2,5,2),fill=c('4a86b4')); d.line((13,11,13,9),fill=c('4a86b4')); d.line((4,3,4,10),fill=c('W')); d.line((5,11,12,11),fill=c('W')); d.line((5,10,14,1),fill=c('r')); d.point((14,1),fill=c('w'))
@shape(4,8)
def _(d): #safe door
    d.rectangle((1,0,11,15),fill=c('5a6a72')); d.rectangle((2,1,10,14),fill=c('7a8c94')); d.ellipse((4,4,8,8),fill=c('W')); d.line((6,4,6,8),fill=c('G')); d.line((4,6,8,6),fill=c('G')); d.rectangle((3,11,9,12),fill=c('5a6a72')); d.point([(2,1),(10,1),(2,14),(10,14)],fill=c('y')); d.point((6,6),fill=c('r'))
@shape(5,8)
def _(d): #bumper gauntlet
    d.rectangle((2,2,12,8),fill=c('d8dce0')); d.rectangle((2,3,12,4),fill=c('w')); d.rectangle((3,6,5,7),fill=c('y')); d.rectangle((9,6,11,7),fill=c('y')); d.rectangle((4,9,10,14),fill=c('G')); d.line((4,11,10,11),fill=c('r')); d.rectangle((12,8,13,11),fill=c('G'))
@shape(3,9)
def _(d): #piece of pavement
    d.polygon([(1,5),(5,2),(12,4),(13,9),(8,12),(2,10)],fill=c('9a9890')); d.polygon([(1,5),(5,2),(12,4),(7,7)],fill=c('c0beb4')); d.line((7,7,8,12),fill=c('7a786f')); d.point([(4,8),(10,8),(5,5),(9,4)],fill=c('6a6860')); d.line((3,5,6,3),fill=c('f0ece0'))
@shape(5,9)
def _(d): #saw blade
    for i in range(12):
        a=i*math.pi/6; d.line((7,7,7+6.6*math.cos(a),7+6.6*math.sin(a)),fill=c('W'),width=2)
    d.ellipse((2,2,12,12),fill=c('W')); d.arc((3,3,11,11),170,280,fill=c('ffffff')); d.ellipse((5,5,9,9),fill=c('r')); d.rectangle((7,7,7,7),fill=OUT)
@shape(8,9)
def _(d): #cables with weights
    d.line((3,11,7,5,12,4),fill=c('r')); d.line((7,5,10,11),fill=c('y')); d.ellipse((1,10,5,14),fill=c('G')); d.ellipse((9,10,13,14),fill=c('G')); d.ellipse((11,1,15,5),fill=c('G')); d.point([(2,11),(10,11),(12,2)],fill=c('W'))
@shape(12,9)
def _(d): #coat hanger
    d.line((1,11,7,6),fill=c('W')); d.line((7,6,13,11),fill=c('W')); d.line((1,12,13,12),fill=c('W')); d.line((1,11,1,12),fill=c('W')); d.line((13,11,13,12),fill=c('W')); d.line((7,6,7,4),fill=c('g')); d.arc((5,1,9,5),180,60,fill=c('g'))
@shape(15,9)
def _(d): #puzzle cube
    cols='ryebow'
    for i in range(3):
        for j in range(3):
            d.rectangle((1+i*4,1+j*4,3+i*4,3+j*4),fill=c(cols[(i*2+j*3+i*j)%6]))
    for i in (4,8): d.line((i,1,i,11),fill=OUT); d.line((1,i,11,i),fill=OUT)
# *** armor ***
def top(d,main,sl,f):
    d.polygon([(3,1),(11,1),(14,4),(13,7),(11,6),(11,12),(3,12),(3,6),(1,7),(0,4)],fill=c(main)); d.line((1,4,2,6),fill=c(sl)); d.line((13,4,12,6),fill=c(sl)); f(d)
@shape(0,11)
def _(d): top(d,'2f5fa0','f0ece0',lambda d:(d.line((7,1,7,12),fill=c('w')),d.line((3,3,1,6),fill=c('w')),d.line((11,3,13,6),fill=c('w')),d.polygon([(5,1),(9,1),(7,3)],fill=c('W'))))      #tracksuit
@shape(1,11)
def _(d): top(d,'3a2c28','5a4438',lambda d:(d.line((7,2,7,12),fill=c('W')),d.rectangle((4,1,5,3),fill=c('5a4438')),d.rectangle((9,1,10,3),fill=c('5a4438')),d.rectangle((3,11,11,12),fill=c('c83c34')),d.point([(5,6),(9,6)],fill=c('W')))) #biker jacket
@shape(2,11)
def _(d): top(d,'8a8e98','5c606c',lambda d:[d.point((x,y),fill=c('ryWb'[(x//2+y)%4])) for y in range(2,12,2) for x in range(4+(y//2)%2,11,2)])                                          #bottle cap mail
@shape(3,11)
def _(d): top(d,'c4c0b4','8a8e98',lambda d:[(d.rectangle((3+4*(i%2)-(j%2),2+j*3,6+4*(i%2)-(j%2),3+j*3),fill=c('wy'[(i+j)%2])),d.line((3+4*(i%2)-(j%2),2+j*3,3+4*(i%2)-(j%2),3+j*3),fill=c('b'))) for i in range(2) for j in range(4)])  #number plates
@shape(4,11)
def _(d): top(d,'c83c34','8a2430',lambda d:(d.rectangle((4,2,10,4),fill=c('c')),d.line((3,6,11,6),fill=c('R')),d.rectangle((4,8,5,9),fill=c('y')),d.rectangle((9,8,10,9),fill=c('y')),d.rectangle((3,11,11,12),fill=c('W')))) #car body
# *** flashlights ***
for i,(body,lens) in enumerate((('8a8e98','ffffff'),('c83c34','ffb040'),('e8ecf0','8ae0ff'),('f0c848','fff080'),('272530','b060ff'),('f0ece0','ff90d0'),('8a7a50','e08a3a'),('9a6a30','ffd040'),('4a5a70','c0d0ff'),('3a2c48','707088'),('5c606c','c060ff'),('3e7a34','b0ff60'),('e8e4d8','ff5070'))):
    s=[r(1,10,-1.5,1.5,body),r(10,12,-2,2,mul(c(body),.75)[:3] and body),r(12,16,-3.2,3.2,body),r(16,18,-3.2,3.2,lens,1),r(6,8,-2.1,-.8,'c83c34' if body!='c83c34' else 'f0c848',1),r(1,2.4,-1.5,1.5,'5c606c')]
    im=lying(*s)
    if i==5:
        for k,(x,y) in enumerate(((10,1),(11,2),(12,3),(13,4),(14,5))): im.putpixel((x,y),c(('r','o','y','e','b')[k])) if im.getpixel((x,y))[:3]==(255,144,208) else None
    put(i,13,im)
# *** smartwatches: bands of the old gems' colors ***
for i,col in enumerate(('a02848','e03830','f0a830','30b060','30303c','e8f0f4','40a890','3868d8','9058d0','f0b0c8','b08868','a8e8f8')):
    def watch(d,col=col,i=i):
        d.rectangle((2,0,7,13),fill=mul(c(col),.8)); d.line((3,0,3,13),fill=c(col)); d.rectangle((0,3,9,10),fill=c('30343c')); d.rectangle((1,4,8,9),fill=c('10141c')); d.line((3,6,3,7),fill=c(col)); d.line((5,5,5,8),fill=c(col)); d.line((7,6,7,6),fill=c('w'))
    put(i,14,paint(lambda d,w=watch: w(d)))
# *** printouts: the symbols stay, the parchment turns into paper ***
def paper(im,x,y,exotic):
    old=im.crop((x*16,y*16,x*16+16,y*16+16)); new=Image.new('RGBA',(16,16)); d=ImageDraw.Draw(new); base='2c4a86' if exotic else 'f4f2ea'
    d.rectangle((1,0,12,13),fill=c(base)); d.polygon([(10,0),(12,0),(12,2)],fill=(0,0,0,0)); d.line((10,0,12,2),fill=c('8ab0e8' if exotic else 'c4c0b4')); 
    for i in range(1,13,2): d.point((1,i),fill=c('a0c0f0' if exotic else 'b8c8d8')); 
    d.line((3,12,10,12),fill=c('a0c0f0' if exotic else 'b4b0a4')); d.line((3,1,7,1),fill=c('a0c0f0' if exotic else 'b4b0a4'))
    for yy in range(3,11):
        for xx in range(3,12):
            p=old.getpixel((xx,yy))
            ink = p[0]>180 and p[1]>80 if exotic else p[3]==255 and sum(p[:3])<300
            if ink: new.putpixel((xx,yy),c('ffffff' if exotic else '2a2a3a'))
    return outlined(new)
def caps(im,x):
    old=im.crop((x*16,21*16,x*16+16,22*16)); new=Image.new('RGBA',(16,16)); d=ImageDraw.Draw(new)
    col=('c83c34','4a86b4','8a5a36','e08a3a','3e9a8a','7ac24a','5c50a0','8a8e98','b04a9a','e8e4d8','c8a030','4860c0')[x]
    d.ellipse((1,0,13,12),fill=c('W')); 
    for i in range(14): a=i*math.pi/7; d.point((7+6.4*math.cos(a),6+6.4*math.sin(a)),fill=c('g'))
    d.ellipse((2,1,12,11),fill=c(col)); d.arc((3,2,11,10),180,270,fill=mul(c(col),1.5))
    for yy in range(16):
        for xx in range(16):
            p=old.getpixel((xx,yy))
            if p[3]==255 and p[0]>200 and p[1]>90 and p[2]<90: new.putpixel((xx,yy),c('2a2a3a' if x in (9,) else 'ffffff'))
    return outlined(new)
# *** tonics in all kinds of bottles, and moonshine in jars ***
COL=('d83040','f08030','f0d040','30b060','40d0e0','4070e0','7040c0','e040a0','8a5a36','404048','a0a8b4','f0e8d0')
def bottle(kind,col):
    def f(d):
        l=mul(c(col),1.45); k=mul(c(col),.75)
        if kind==0: d.rectangle((3,5,9,14),fill=c(col)); d.rectangle((5,1,7,5),fill=c('b8d8d0')); d.rectangle((5,0,7,1),fill=c('n')); d.line((4,6,4,13),fill=l); d.rectangle((4,8,8,11),fill=c('f0ece0')); d.line((5,10,7,10),fill=c('g'))
        if kind==1: d.ellipse((1,4,11,14),fill=c(col)); d.rectangle((5,1,7,4),fill=c('b8d8d0')); d.rectangle((4,0,8,1),fill=c('r')); d.arc((2,5,10,13),180,260,fill=l); d.arc((2,5,10,13),0,80,fill=k)
        if kind==2: d.rectangle((2,3,10,14),fill=c('c8e0e0')); d.rectangle((3,6,9,13),fill=c(col)); d.rectangle((2,1,10,2),fill=c('W')); d.line((3,4,3,12),fill=c('ffffff')); d.line((9,7,9,13),fill=k)
    return paint(f)
for i,col in enumerate(COL):
    put(i,22,bottle(0 if i%2 else 1,col)); put(i,23,bottle(2,col))
# *** gadgets, supplies and junk ***
@shape(0,3)
def _(d): #defibrillator
    d.rectangle((1,4,14,14),fill=c('r')); d.rectangle((2,5,13,5),fill=c('e06a58')); d.rectangle((5,1,10,4),outline=c('W')); d.rectangle((4,7,11,12),fill=c('w')); d.line((4,10,6,10),fill=c('r')); d.line((6,10,7,8),fill=c('r')); d.line((7,8,8,12),fill=c('r')); d.line((8,12,9,10),fill=c('r')); d.line((9,10,11,10),fill=c('r')); d.rectangle((13,7,13,8),fill=c('e'))
put(1,3,lying(r(1,10,-1.7,1.7,'2f7a8a'),r(4,7,-.5,.5,'f0c848',1),r(10,13,-1.2,1.2,'5c606c'),r(13,17,-.6,.6,'d0d4da'),e(18,0,1.1,1.1,'fff080',1)))
put(3,3,lying(r(1,13,-1.5,1.5,'c83c34'),r(3,5,-1.5,1.5,'f0ece0'),e(15.5,0,3,2.8,'e08a3a',1),e(15.5,0,1.8,1.6,'fff080',1)))
@shape(4,3)
def _(d): #walkie-talkie
    d.rectangle((3,4,11,15),fill=c('30343c')); d.line((4,0,4,4),fill=c('G')); d.line((4,5,4,14),fill=c('5c606c')); d.rectangle((5,6,9,8),fill=c('7ac24a'));
    for i in (10,12,14): d.line((5,i,9,i),fill=c('G'))
    d.rectangle((9,3,10,3),fill=c('y')); d.point((11,6),fill=c('r'))
def bucket(d,broken):
    d.polygon([(2,4),(13,4),(12,13),(3,13)],fill=c('e8ecf0')); d.ellipse((2,2,13,6),fill=c('Y')); d.ellipse((3,3,12,5),fill=c('y')); d.arc((2,-3,13,8),200,340,fill=c('g')); d.rectangle((4,8,11,11),fill=c('y')); d.point([(6,9),(8,9),(7,10),(9,10)],fill=OUT); d.line((11,5,11,6),fill=c('y'))
    if broken: d.line((6,4,8,8),fill=OUT); d.line((8,8,6,13),fill=OUT); d.rectangle((6,14,10,14),fill=c('y'))
put(5,3,paint(lambda d:bucket(d,0))); put(6,3,paint(lambda d:bucket(d,1)))
@shape(11,3)
def _(d): #hockey mask
    d.ellipse((1,0,10,11),fill=c('f0ece0')); d.ellipse((3,3,4,5),fill=OUT); d.ellipse((7,3,8,5),fill=OUT); d.point([(4,8),(6,8),(5,9),(7,9),(3,7),(8,7)],fill=c('G')); d.polygon([(5,0),(6,0),(5,3)],fill=c('r')); d.point([(2,6),(9,6)],fill=c('r'))
@shape(12,3)
def _(d): #paper crown with a price tag
    d.polygon([(1,1),(4,4),(7,0),(10,4),(13,1),(13,8),(1,8)],fill=c('y')); d.line((1,8,13,8),fill=c('Y')); d.rectangle((5,5,9,7),fill=c('r')); d.point([(6,6),(8,6)],fill=c('w')); d.point([(2,5),(12,5)],fill=c('ffffff'))
@shape(6,4)
def _(d): #capsule
    d.ellipse((1,1,11,11),fill=c('c0e0f0')); d.pieslice((1,1,11,11),0,180,fill=c('r')); d.line((1,6,11,6),fill=c('w')); d.point([(4,3),(5,3),(3,4)],fill=c('ffffff')); d.rectangle((6,4,7,5),fill=c('y'))
@shape(3,1)
def _(d): #batteries
    for x,y,k in ((1,4,'y'),(6,2,'e'),(11,5,'o')): d.rectangle((x,y+1,x+3,y+9),fill=c('30343c')); d.rectangle((x,y+1,x+3,y+4),fill=c(k)); d.rectangle((x+1,y,x+2,y),fill=c('W')); d.line((x,y+2,x,y+8),fill=c('W'))
@shape(7,1)
def _(d): d.ellipse((1,1,7,7),fill=c('W')); d.ellipse((2,2,6,6),fill=c('d8dce0')); d.line((3,4,5,4),fill=c('G')); d.line((4,3,4,5),fill=c('G'))   #flat battery
@shape(6,1)
def _(d): d.ellipse((1,1,6,6),fill=c('e84070')); d.point([(2,2),(3,2)],fill=c('ffc0d0')); d.point((5,6),fill=c('E'))
@shape(2,5)
def _(d): #bottle with a rag
    d.rectangle((3,6,9,14),fill=c('4a7a4a')); d.rectangle((5,3,7,6),fill=c('4a7a4a')); d.line((4,7,4,13),fill=c('8ac08a')); d.rectangle((4,9,8,13),fill=c('e08a3a')); d.line((6,3,9,1),fill=c('w')); d.rectangle((9,0,11,2),fill=c('o')); d.point((10,1),fill=c('y'))
@shape(3,5)
def _(d): #fire extinguisher
    d.rounded_rectangle((3,4,9,14),1,fill=c('r')); d.line((4,5,4,13),fill=c('e06a58')); d.rectangle((4,8,8,10),fill=c('w')); d.rectangle((5,2,7,3),fill=c('G')); d.line((5,1,10,1),fill=OUT); d.line((8,2,11,3),fill=OUT); d.line((11,3,11,8),fill=c('G')); d.point([(5,9),(7,9)],fill=c('b'))
@shape(4,5)
def _(d): #gardener's bomb: a flower pot with a fuse
    d.polygon([(2,7),(11,7),(10,14),(3,14)],fill=c('b8603a')); d.rectangle((1,6,12,8),fill=c('d07a4a')); d.line((6,6,6,2),fill=c('E')); d.ellipse((3,1,6,4),fill=c('e')); d.ellipse((7,2,10,5),fill=c('e')); d.point([(11,5),(12,4)],fill=c('y'))
@shape(6,5)
def _(d): #firecracker
    d.rectangle((3,4,8,14),fill=c('r')); d.rectangle((3,6,8,7),fill=c('y')); d.rectangle((3,11,8,12),fill=c('y')); d.line((4,4,4,14),fill=c('e06a58')); d.line((6,3,7,1),fill=c('W')); d.point([(8,0),(9,1),(8,1)],fill=c('y'))
@shape(7,5)
def _(d): #disco ball
    d.line((6,0,6,3),fill=c('g')); d.ellipse((1,3,11,13),fill=c('W'))
    for y in range(4,13):
        for x in range(2,11):
            if (x-6)**2+(y-8)**2<22 and (x+y*2)%3==0: d.point((x,y),fill=c(('8ae0ff','ff90d0','ffffff','b090ff')[(x*y)%4]))
@shape(8,5)
def _(d): #bomb in a jumper
    d.ellipse((1,3,11,13),fill=c('30343c')); d.rectangle((1,6,11,11),fill=c('r')); 
    for x in range(1,12,2): d.point([(x,7),(x+1,8),(x,9)],fill=c('w'))
    d.rectangle((2,11,10,12),fill=c('R')); d.line((7,3,9,1),fill=c('W')); d.point((10,0),fill=c('y'))
@shape(9,5)
def _(d): #car alarm
    d.rectangle((2,5,11,12),fill=c('30343c')); d.pieslice((3,0,10,9),180,360,fill=c('r')); d.line((5,2,5,3),fill=c('ffb0a0')); d.rectangle((4,8,6,10),fill=c('W')); d.line((8,8,10,8),fill=c('g')); d.line((8,10,10,10),fill=c('g')); d.point([(0,2),(13,2),(1,4),(12,4)],fill=c('y'))
@shape(10,5)
def _(d): #microwave bomb
    d.rectangle((0,3,14,12),fill=c('d8dce0')); d.rectangle((1,4,9,11),fill=c('272c3c')); d.ellipse((3,5,7,10),fill=c('6a50d0')); d.point([(4,6),(5,7)],fill=c('ffffff')); d.rectangle((11,4,13,5),fill=c('e')); d.point([(11,7),(13,7),(11,9),(13,9)],fill=c('G')); d.line((7,3,9,1),fill=c('W')); d.point((10,0),fill=c('y'))
@shape(11,5)
def _(d): #box of bolts
    d.polygon([(1,6),(12,6),(11,13),(2,13)],fill=c('t')); d.line((1,6,12,6),fill=c('n')); d.rectangle((2,3,4,6),fill=c('W')); d.rectangle((6,2,9,5),fill=c('g')); d.point((7,3),fill=OUT); d.line((11,3,10,6),fill=c('W')); d.rectangle((4,8,9,11),fill=c('w')); d.line((5,9,8,9),fill=c('r'))
def bomb(d,x,y):
    d.ellipse((x,y+3,x+8,y+11),fill=c('8a8e98')); d.rectangle((x,y+5,x+8,y+8),fill=c('y')); d.line((x+1,y+5,x+3,y+8),fill=OUT); d.line((x+4,y+5,x+6,y+8),fill=OUT); d.line((x+4,y+3,x+6,y+1),fill=c('W')); d.point((x+7,y),fill=c('o')); d.point((x+2,y+4),fill=c('w'))
put(0,5,paint(lambda d:bomb(d,1,1))); put(1,5,paint(lambda d:(bomb(d,1,0),bomb(d,6,3))))
#gadgets
@shape(1,15)
def _(d): #shoplifter's glove
    d.rounded_rectangle((3,6,11,13),2,fill=c('6a50a0')); 
    for x in (3,5,7,9): d.rectangle((x,2 if x in (5,7) else 3,x+1,7),fill=c('8a70c8' if x%4==1 else '7a60b4'))
    d.rectangle((11,7,13,9),fill=c('7a60b4')); d.rectangle((4,13,10,14),fill=c('W')); d.rectangle((5,8,7,10),fill=c('y'))
@shape(3,15)
def _(d): #motion sensor
    d.rounded_rectangle((1,1,12,12),2,fill=c('f0ece0')); d.ellipse((3,4,10,11),fill=c('W')); d.ellipse((4,5,9,10),fill=c('8a8e98')); d.arc((4,5,9,10),180,270,fill=c('w')); d.rectangle((9,2,10,3),fill=c('ff3020')); d.line((2,12,11,12),fill=c('W'))
@shape(4,15)
def _(d): #stopwatch
    d.rectangle((5,0,7,2),fill=c('W')); d.line((10,2,11,3),fill=c('W')); d.ellipse((0,2,12,14),fill=c('y')); d.ellipse((2,4,10,12),fill=c('w')); d.line((6,8,6,5),fill=c('r')); d.line((6,8,8,9),fill=OUT); d.point([(6,4),(6,12),(2,8),(10,8)],fill=c('G'))
@shape(5,15)
def _(d): #camping chemistry set
    d.rectangle((1,10,13,13),fill=c('4a86b4')); d.point([(3,12),(5,12)],fill=c('y')); d.rectangle((2,4,6,9),fill=c('c8e0e0')); d.rectangle((3,6,5,8),fill=c('e')); d.rectangle((2,3,6,3),fill=c('W')); d.rectangle((8,2,9,9),fill=c('c8e0e0')); d.rectangle((8,5,9,9),fill=c('ff70b0')); d.rectangle((11,6,13,9),fill=c('e08a3a')); d.point([(4,1),(5,0)],fill=c('W'))
@shape(6,15)
def _(d): #e-reader
    d.rounded_rectangle((1,0,11,15),1,fill=c('30343c')); d.rectangle((2,2,10,11),fill=c('d8dcd0'));
    for y,w in ((3,9),(5,7),(7,9),(9,6)): d.line((3,y,w,y),fill=c('5c606c'))
    d.line((7,2,9,6),fill=OUT); d.line((9,6,6,11),fill=OUT); d.rectangle((5,13,7,13),fill=c('b48cf0')); d.point([(8,4),(8,8)],fill=c('ff40c0'))
@shape(7,15)
def _(d): #satnav
    d.rounded_rectangle((0,2,15,12),2,fill=c('30343c')); d.rectangle((2,4,13,10),fill=c('b8dca0')); d.line((2,8,6,8),fill=c('w')); d.line((6,8,9,4),fill=c('b')); d.line((9,7,13,7),fill=c('w')); d.polygon([(6,9),(8,9),(7,6)],fill=c('r')); d.rectangle((6,13,9,14),fill=c('G'))
@shape(8,15)
def _(d): #tow cable
    for k,q in ((0,'e08a3a'),(2,'f0c848')): d.ellipse((2+k,3+k,13-k,13-k),outline=c(q),width=1)
    d.ellipse((3,5,12,14),outline=c('b86a28')); d.line((11,4,14,1),fill=c('e08a3a')); d.arc((11,0,15,4),180,90,fill=c('W')); d.line((2,12,0,14),fill=c('W')); d.point((0,15),fill=c('W'))
for i in range(4): #cooler, fuller and fuller
    @shape(9+i,15)
    def _(d):
        d.polygon([(1,1),(12,1),(14,4),(3,4)],fill=c('f0ece0')) if i<2 else d.polygon([(1,0),(3,0),(3,5),(1,5)],fill=c('f0ece0'))
        d.rectangle((1,5,14,14),fill=c('4a86b4')); d.rectangle((1,5,14,6),fill=c('f0ece0')); d.line((1,10,14,10),fill=c('6aa6d4')); d.rectangle((6,8,9,9),fill=c('f0ece0'))
        if i>0: d.rectangle((4,3,7,5),fill=c('e8b870')); d.line((4,4,7,4),fill=c('e'))
        if i>1: d.rectangle((8,2,10,5),fill=c('r')); d.line((8,3,10,3),fill=c('w'))
        if i>2: d.ellipse((11,2,14,5),fill=c('e')); d.rectangle((4,1,6,3),fill=c('y'))
for i in range(3): #blood donor's mug
    @shape(13+i,15)
    def _(d):
        d.rectangle((1,3,8,14),fill=c('f0ece0')); d.line((2,4,2,13),fill=c('ffffff')); d.arc((6,5,12,11),270,90,fill=c('W')); d.ellipse((3,8,6,12),fill=c('r')); d.polygon([(3,10),(6,10),(4.5,6)],fill=c('r')); d.point([(4,3),(7,3)],fill=(0,0,0,0)); d.rectangle((1,3,8,3+i),fill=c(('W','R','c83c34')[i])); d.point([(3,2),(6,2)],fill=c('f0ece0'))
def shoes(kind):
    def f(d):
        for x in (0,8):
            if kind==0: d.rectangle((x+1,4,x+6,5),fill=c('4a86b4')); d.arc((x+2,1,x+6,6),180,360,fill=c('e'))
            if kind==1: d.rectangle((x+1,2,x+6,5),fill=c('e')); d.rectangle((x+1,5,x+6,5),fill=c('E')); d.point([(x+3,3),(x+5,3)],fill=c('E')); d.rectangle((x+1,1,x+2,2),fill=c('e'))
            if kind==2: d.rectangle((x+1,0,x+4,7),fill=c('E')); d.rectangle((x+1,5,x+6,7),fill=c('E')); d.line((x+2,0,x+2,5),fill=c('e')); d.line((x+1,8,x+6,8),fill=c('n')); d.point((x+4,1),fill=c('y'))
            if kind==3: d.rectangle((x+1,0,x+5,12),fill=c('4a5a34')); d.rectangle((x+1,10,x+6,12),fill=c('4a5a34')); d.line((x+2,0,x+2,10),fill=c('7a8a54')); d.point([(x+4,2),(x+1,5),(x+5,7),(x+3,9),(x+5,4)],fill=c('e')); d.point([(x+5,3),(x+1,8)],fill=c('p')); d.line((x+1,13,x+6,13),fill=c('N'))
    return paint(f)
for i in range(4): put(i,16,shoes(i))
for i in range(3): #plastic rose, more and more of it
    @shape(4+i,16)
    def _(d):
        d.line((3,14,9,6),fill=c('3ab060')); d.line((4,14,10,6),fill=c('2a8048')); d.polygon([(5,9),(2,8),(4,11)],fill=c('3ab060')); k=1+i
        d.ellipse((9-k,5-k,9+k+1,5+k+1),fill=c('ff3a6a')); d.point((9,4),fill=c('ffb0c8')); d.point((10,5),fill=c('b01848')); d.rectangle((3,11,5,12),fill=c('w'))
@shape(8,16)
def _(d): #caretaker's key
    d.ellipse((0,0,6,6),fill=c('W')); d.ellipse((2,2,4,4),fill=(0,0,0,0)); d.rectangle((2,7,4,15),fill=c('W')); d.line((2,7,2,15),fill=c('w')); d.rectangle((5,11,6,11),fill=c('W')); d.rectangle((5,13,6,14),fill=c('W')); d.rectangle((0,7,1,10),fill=c('r'))
#keychains
@shape(1,17)
def _(d): #receipt
    d.rectangle((1,0,8,13),fill=c('f0ece0')); [d.line((2,y,2+w,y),fill=c('a09c90')) for y,w in ((2,5),(4,3),(6,4),(8,2))]; d.line((2,11,7,11),fill=OUT); d.point([(1,13),(3,13),(5,13),(7,13)],fill=(0,0,0,0)); d.point([(7,4),(7,6),(7,8)],fill=c('G'))
@shape(2,17)
def _(d): d.ellipse((1,1,7,8),fill=c('ff80c0')); d.line((3,2,2,5),fill=c('ffd0e8')); d.line((5,3,6,6),fill=c('d04a90'))
@shape(3,17)
def _(d): #rock candy
    for x,y,k in ((2,6,'ff70b0'),(8,2,'8ae0ff'),(10,8,'f0d040'),(5,1,'b0f080')): d.polygon([(x,y+2),(x+2,y),(x+4,y+2),(x+4,y+4),(x+2,y+5),(x,y+4)],fill=c(k)); d.point((x+1,y+2),fill=c('ffffff'))
@shape(4,17)
def _(d): d.ellipse((1,3,11,10),fill=c('E')); d.point([(3,4),(5,5),(8,4),(7,7),(4,8),(10,7)],fill=c('e')); d.line((3,3,2,0),fill=c('e')); d.line((6,3,7,0),fill=c('e')); d.line((9,4,11,1),fill=c('e')); d.point((7,0),fill=c('y'))
@shape(5,17)
def _(d): d.ellipse((1,1,12,12),fill=c('30343c')); d.ellipse((2,2,11,11),fill=c('f0ece0')); d.point([(6,3),(7,3),(6,10),(7,10),(3,6),(10,6),(3,7),(10,7)],fill=OUT); d.rectangle((6,6,7,7),fill=c('r'))
@shape(7,17)
def _(d): #sofa spring
    for i in range(5): d.ellipse((2,1+i*2,10,5+i*2),outline=c('W' if i%2 else 'g'))
    d.line((1,14,11,14),fill=c('G'))
@shape(8,17)
def _(d): #dentures
    d.pieslice((0,0,13,9),180,360,fill=c('p')); d.pieslice((0,4,13,13),0,180,fill=c('p')); d.rectangle((2,4,11,5),fill=c('ffffff')); d.rectangle((2,8,11,9),fill=c('ffffff')); d.rectangle((2,6,11,7),fill=c('8a2430')); [d.line((x,4,x,5),fill=c('W')) for x in (4,7,10)]; [d.line((x,8,x,9),fill=c('W')) for x in (4,7,10)]
@shape(9,17)
def _(d): d.rectangle((3,4,8,13),fill=c('7a60e0')); d.polygon([(4,4),(7,4),(6,0),(5,0)],fill=c('W')); [d.point(q,fill=c('ffffff')) for q in ((4,6),(7,8),(5,11),(6,5))]; [d.point(q,fill=c('y')) for q in ((6,7),(4,9),(7,11))]; d.line((8,5,8,13),fill=c('5a40b0'))
@shape(10,17)
def _(d): d.ellipse((1,1,11,11),fill=c('ffffff')); d.ellipse((4,4,8,8),fill=c('4a86b4')); d.rectangle((6,6,6,6),fill=OUT); d.point((5,5),fill=c('ffffff')); d.line((2,9,4,10),fill=c('e8a0a0')); d.point([(10,8),(9,9)],fill=c('W'))
@shape(11,17)
def _(d): d.rectangle((1,2,11,11),fill=c('ffd8c8')); d.polygon([(1,2),(3,0),(13,0),(11,2)],fill=c('fff0e8')); d.polygon([(11,2),(13,0),(13,9),(11,11)],fill=c('e8b0a0')); d.ellipse((4,5,8,9),fill=c('f0c0b0')); d.point([(2,3),(9,10)],fill=c('ffffff'))
@shape(12,17)
def _(d): d.rectangle((1,3,5,14),fill=c('e8f4f4')); d.rectangle((1,7,5,13),fill=c('c02838')); d.rectangle((0,1,6,3),fill=c('b')); d.rectangle((2,8,4,10),fill=c('w')); d.line((1,4,1,6),fill=c('ffffff'))
@shape(13,17)
def _(d): #unfinished thought
    d.ellipse((2,1,12,9),fill=c('ffffff')); d.ellipse((0,3,7,9),fill=c('ffffff')); d.ellipse((7,3,14,9),fill=c('ffffff')); d.point([(4,6),(7,6),(10,6)],fill=c('G')); d.ellipse((3,11,5,13),fill=c('ffffff')); d.point((1,15),fill=c('ffffff'))
@shape(14,17)
def _(d): #car air freshener
    d.line((6,0,6,3),fill=c('W')); [d.polygon([(6,y),(6-w,y+4),(6+w,y+4)],fill=c('2f9a4a')) for y,w in ((2,3),(5,4),(8,5))]; d.rectangle((5,13,7,14),fill=c('n')); d.line((5,8,7,8),fill=c('b0f0b0')); d.line((4,11,8,11),fill=c('b0f0b0'))
@shape(15,17)
def _(d): #tail
    d.line((2,13,5,10),fill=c('W')); d.polygon([(4,9),(8,3),(13,1),(14,4),(11,9),(7,12)],fill=c('b8784a')); d.line((6,9,8,11),fill=c('5a3824')); d.line((8,6,11,8),fill=c('5a3824')); d.line((10,3,13,5),fill=c('5a3824')); d.point([(13,1),(14,2),(13,2)],fill=c('f0ece0'))
@shape(0,18)
def _(d): #cracked lens
    d.rectangle((2,3,13,13),fill=c('30343c')); d.ellipse((3,3,12,12),fill=c('5c606c')); d.ellipse((4,4,11,11),fill=c('7ab0d8')); d.arc((5,5,10,10),180,270,fill=c('ffffff')); d.line((7,4,8,7),fill=OUT); d.line((8,7,6,9),fill=OUT); d.line((8,7,11,8),fill=OUT); d.rectangle((4,1,8,2),fill=c('30343c')); d.point((12,4),fill=c('r'))
@shape(13,19)
def _(d): d.rectangle((3,3,8,13),fill=c('c8d8ff')); d.rectangle((4,0,7,2),fill=c('b')); d.rectangle((4,5,7,9),fill=c('b')); d.line((6,5,5,7),fill=c('y')); d.line((5,7,6,7),fill=c('y')); d.line((6,7,5,9),fill=c('y')); d.line((3,3,3,13),fill=c('ffffff'))
@shape(13,22)
def _(d): d.rectangle((1,4,6,13),fill=c('b8c0c8')); d.line((2,4,2,13),fill=c('ffffff')); d.rectangle((1,13,6,14),fill=c('8a8e98')); d.polygon([(2,4),(5,4),(4,1),(3,1)],fill=c('r')); d.rectangle((3,7,5,10),fill=c('r'))
#brews
B=[(0,'d83020','hot'),(1,'6a4028','ice'),(2,'40b0ff','can'),(3,'f0c848','drain'),(4,'c83c34','hydrant'),(5,'c060d0','cocktail')]
for x,col,k in B:
    @shape(x,25)
    def _(d):
        if k=='hot': d.rectangle((2,5,8,13),fill=c(col)); d.rectangle((4,1,6,4),fill=c('e')); d.rectangle((3,7,7,11),fill=c('y')); d.line((4,9,6,8),fill=c('r')); d.line((2,5,2,12),fill=c('ff8070'))
        if k=='ice': d.polygon([(1,4),(10,4),(8,13),(3,13)],fill=c('e8f0f4')); d.polygon([(2,7),(9,7),(8,12),(3,12)],fill=c(col)); d.rectangle((3,5,5,7),fill=c('b0e0ff')); d.rectangle((6,6,8,8),fill=c('d0f0ff')); d.line((7,4,9,0),fill=c('r')); d.rectangle((1,3,10,4),fill=c('w'))
        if k=='can': d.rectangle((2,2,9,13),fill=c('2838a0')); d.rectangle((2,1,9,2),fill=c('W')); d.rectangle((2,13,9,13),fill=c('W')); d.polygon([(6,3),(3,8),(5,8),(4,12),(8,6),(6,6),(7,3)],fill=c('y')); d.line((2,3,2,12),fill=c('5868d0'))
        if k=='drain': d.rectangle((2,5,9,13),fill=c(col)); d.rectangle((4,2,7,4),fill=c('r')); d.rectangle((3,7,8,11),fill=c('30343c')); d.ellipse((4,7,7,10),fill=c('w')); d.point([(5,8),(6,8)],fill=OUT); d.line((2,5,2,12),fill=c('ffe8a0'))
        if k=='hydrant': d.rectangle((3,3,7,10),fill=c(col)); d.ellipse((3,0,7,4),fill=c(col)); d.rectangle((1,5,9,6),fill=c('W')); d.rectangle((2,10,8,11),fill=c('R')); d.line((4,2,4,9),fill=c('ff8070')); d.point([(10,7),(10,9)],fill=c('c'))
        if k=='cocktail': d.polygon([(1,3),(11,3),(6,9)],fill=c('e8f4f4')); d.polygon([(3,5),(9,5),(6,8)],fill=c(col)); d.line((6,9,6,13),fill=c('W')); d.line((3,13,9,13),fill=c('W')); d.line((8,4,11,0),fill=c('y')); d.ellipse((2,1,5,4),fill=c('r'))
for i,col in enumerate(('f0b030','30a0b0','c82840','f07020','90c030','90e8ff','606880','f0f0ff')): #jars of moonshine
    @shape(8+i,25)
    def _(d):
        d.rectangle((2,4,10,14),fill=c('c8e0e0')); d.rectangle((3,7,9,13),fill=c(col)); d.rectangle((3,2,9,3),fill=c('y')); d.line((3,5,3,12),fill=c('ffffff')); d.rectangle((5,8,8,11),fill=c('f0ece0')); [d.point(q,fill=OUT) for q in ((5,8),(8,8),(6,9),(7,9),(6,10),(7,10),(5,11),(8,11))]
#one-time spells turned gadgets
S26={0:'powerbank',1:'ticket',2:'picker',3:'remote',4:'spray',5:'patch',6:'tag',7:'swap',8:'recycler',9:'pin'}
for x,k in S26.items():
    @shape(x,26)
    def _(d):
        if k=='powerbank': d.rounded_rectangle((1,1,8,14),1,fill=c('30343c')); d.line((2,2,2,13),fill=c('5c606c')); [d.rectangle((4,3+2*q,6,3+2*q),fill=c('7ac24a' if q>1 else 'r')) for q in range(4)]; d.polygon([(5,10),(3,13),(6,12)],fill=c('y'))
        if k=='ticket': d.rectangle((0,3,14,10),fill=c('e0b0f0')); d.line((10,3,10,10),fill=c('9058b0')); d.rectangle((2,5,8,5),fill=c('6a3a8a')); d.line((2,7,6,7),fill=c('9058b0')); d.point([(0,6),(14,6)],fill=(0,0,0,0)); d.line((12,5,12,7),fill=c('6a3a8a')); d.point((12,9),fill=c('6a3a8a'))
        if k=='picker': d.line((2,13,10,5),fill=c('W'),width=2); d.rectangle((1,11,3,14),fill=c('r')); d.line((10,5,10,1),fill=c('o')); d.line((10,5,14,5),fill=c('o')); d.point([(11,1),(14,4)],fill=c('o'))
        if k=='remote': d.rounded_rectangle((2,0,9,14),1,fill=c('30343c')); d.rectangle((7,1,8,2),fill=c('r')); [d.point((4+2*(q%2),4+q//2*2),fill=c('rybew'[q%5])) for q in range(10)]; d.line((3,1,3,13),fill=c('5c606c'))
        if k=='spray': d.rectangle((1,5,7,14),fill=c('5a2a6a')); d.rectangle((3,2,5,4),fill=c('W')); d.rectangle((2,8,6,11),fill=c('272530')); d.point([(3,9),(5,9)],fill=c('ff4040')); d.line((1,5,1,13),fill=c('8a50a0')); d.point([(7,1),(9,0),(9,2),(8,1)],fill=c('c060e0'))
        if k=='patch': d.rectangle((1,3,11,9),fill=c('e8b890')); d.rectangle((4,3,8,9),fill=c('f4d8b8')); [d.point(q,fill=c('b07a50')) for q in ((2,5),(2,7),(10,5),(10,7))]; d.line((6,4,6,8),fill=c('4ac04a')); d.line((4,6,8,6),fill=c('4ac04a'))
        if k=='tag': d.polygon([(1,5),(5,1),(12,1),(12,11),(5,11)],fill=c('y')); d.point((4,5),fill=OUT); d.line((9,3,9,9),fill=c('Y')); d.arc((7,3,11,6),90,360,fill=c('n')); d.arc((7,6,11,9),270,180,fill=c('n'))
        if k=='swap': d.arc((1,1,11,11),200,340,fill=c('4ac04a'),width=2); d.arc((1,1,11,11),20,160,fill=c('b'),width=2); d.polygon([(9,2),(12,5),(8,6)],fill=c('4ac04a')); d.polygon([(3,10),(0,7),(4,6)],fill=c('b'))
        if k=='recycler': d.polygon([(2,4),(12,4),(11,14),(3,14)],fill=c('2f9a4a')); d.rectangle((1,2,13,4),fill=c('E')); d.rectangle((6,1,8,1),fill=c('E')); d.arc((4,6,10,12),0,300,fill=c('w')); d.point((10,7),fill=c('w'))
        if k=='pin': d.ellipse((1,1,9,9),fill=c('r')); d.polygon([(2,7),(8,7),(5,13)],fill=c('r')); d.ellipse((3,3,7,7),fill=c('w')); d.point((2,3),fill=c('ff9080'))
for x,col in ((10,'b0b4bc'),(11,'f08030'),(12,'60c8ff'),(13,'f0e040'),(14,'c050e0')): #barbecue lighters
    @shape(x,26)
    def _(d): d.rectangle((1,4,7,14),fill=c('f0ece0')); d.rectangle((1,4,7,5),fill=c('r')); d.rectangle((3,2,5,3),fill=c('r')); d.polygon([(4,6),(2,10),(4,12),(6,10)],fill=c(col)); d.point((4,10),fill=c('ffffff')); d.line((1,6,1,13),fill=c('ffffff'))
#food
@shape(8,27)
def _(d): d.ellipse((1,2,10,12),fill=c('b8d890')); [d.arc((1+q,2,10-q,12),90,270,fill=c('7aa850')) for q in (2,4)]; d.line((5,2,6,0),fill=c('n')); d.point((3,4),fill=c('f0ffe0'))
@shape(9,27)
def _(d): d.pieslice((0,-5,8,5),0,180,fill=c('e8f0c0')); d.arc((0,-5,8,5),0,180,fill=c('7aa850')); d.pieslice((7,-3,14,5),0,180,fill=c('e8f0c0')); d.arc((7,-3,14,5),0,180,fill=c('7aa850')); d.point([(4,2),(10,2)],fill=OUT)
@shape(10,27)
def _(d): d.ellipse((1,3,6,8),fill=c('6a3ac0')); d.ellipse((5,5,10,10),fill=c('7a4ad0')); d.ellipse((2,7,6,11),fill=c('5a2ab0')); d.line((5,3,7,0),fill=c('E')); d.rectangle((7,1,9,2),fill=c('e')); d.point([(2,4),(6,6),(3,8)],fill=c('d0b0ff'))
@shape(12,27)
def _(d): d.rectangle((0,3,15,11),fill=c('d8dce0')); d.rectangle((1,4,7,10),fill=c('c08a56')); d.rectangle((9,4,14,6),fill=c('e')); d.rectangle((9,8,14,10),fill=c('e08a3a')); d.point([(3,6),(5,8),(4,5)],fill=c('n')); d.line((1,2,14,2),fill=c('b'))
#other people's things
@shape(1,29)
def _(d): d.rectangle((1,3,11,12),fill=c('b8a890')); d.rectangle((3,1,9,3),fill=c('d8ccb4')); d.ellipse((4,1,8,4),fill=OUT); d.line((2,4,2,11),fill=c('d8ccb4')); d.rectangle((4,7,9,9),fill=c('4a86b4')); d.point([(0,1),(11,1),(12,3),(1,0)],fill=c('g'))
@shape(2,29)
def _(d): d.rectangle((3,5,9,13),fill=c('c02838')); d.rectangle((2,3,10,5),fill=c('y')); d.polygon([(4,3),(8,3),(6,0)],fill=c('y')); d.line((4,6,4,12),fill=c('ff7080')); d.rectangle((6,8,7,10),fill=c('fff080')); d.rectangle((2,13,10,13),fill=c('Y'))
@shape(6,29)
def _(d): d.ellipse((1,1,11,11),fill=c('y')); d.ellipse((2,2,10,10),fill=c('Y')); d.line((3,4,4,4),fill=c('w')); d.polygon([(4,4),(9,4),(8,7),(5,7)],outline=c('w')); d.point([(5,9),(8,9)],fill=c('w'))
@shape(0,30)
def _(d): d.rounded_rectangle((3,4,11,15),2,fill=c('4a86b4')); d.rectangle((5,1,9,3),fill=c('30343c')); d.rectangle((6,0,8,1),fill=c('r')); d.line((4,5,4,14),fill=c('8ac0e8')); d.rectangle((5,8,10,11),fill=c('w')); d.line((6,10,9,9),fill=c('r'))
@shape(1,30)
def _(d): d.rounded_rectangle((2,3,13,15),2,fill=c('c83c34')); d.arc((5,0,10,5),180,360,fill=c('R')); d.rectangle((4,9,11,13),fill=c('R')); d.line((4,9,11,9),fill=c('W')); d.line((3,4,3,14),fill=c('e06a58')); d.rectangle((6,5,9,7),fill=c('y')); d.point((7,10),fill=c('y'))
@shape(2,30)
def _(d): d.arc((0,-2,14,9),20,160,fill=c('30343c')); d.rounded_rectangle((2,6,12,13),2,fill=c('ff50a0')); d.line((3,8,11,8),fill=c('W')); d.point((10,9),fill=c('W')); d.rectangle((4,10,7,11),fill=c('8ae0d4')); d.point((3,7),fill=c('ffc0e0'))
put(3,30,lying(r(1,18,-2.6,2.6,'4a86b4'),r(1,3,-2.8,2.8,'30343c'),r(16,18.6,-2.8,2.8,'30343c'),r(8,12,-1.2,1.2,'f0ece0',1)))
@shape(4,30)
def _(d): d.line((1,2,13,14),fill=c('n'),width=4); d.line((1,1,13,13),fill=c('t')); [ (d.rectangle((x,y,x+2,y+4),fill=c(k)),d.point((x+1,y-1),fill=c('W'))) for x,y,k in ((2,2,'e'),(6,6,'r'),(10,9,'y'))]
@shape(5,30)
def _(d): d.polygon([(4,5),(11,5),(10,15),(5,15)],fill=c('2f7a5a')); d.rectangle((3,4,12,6),fill=c('f0ece0')); d.rectangle((6,9,9,12),fill=c('24604a')); d.line((5,4,3,0),fill=c('W')); d.line((8,4,8,1),fill=c('W')); d.line((10,4,12,1),fill=c('W')); d.rectangle((1,0,3,1),fill=c('G')); d.rectangle((7,0,9,1),fill=c('r')); d.rectangle((12,0,14,1),fill=c('G'))
if __name__=='__main__':
    f,java=sys.argv[1:3]; im=Image.open(f).convert('RGBA'); before=im.copy()
    #symbols are read from the original sheet
    orig=Image.open(__file__.replace('things.py','original/items.png')).convert('RGBA')
    for x in range(12): put(x,19,paper(orig,x,19,False)); put(x,20,paper(orig,x,20,True)); put(x,21,caps(orig,x))
    out=[]
    for (x,y),t in sorted(ALL.items(),key=lambda k:(k[0][1],k[0][0])):
        b=t.getbbox(); t=t.crop(b); cell=Image.new('RGBA',(16,16)); cell.paste(t,(0,0)); im.paste(cell,(x*16,y*16)); out.append((x+1,y+1,t.width,t.height))
    im.save(f)
    s=open(java).read(); a,b='	//sizes of what tools/art/things.py draws\n','	//end of sizes\n'
    block=a+'	static {\n		for (int[] s : new int[][]{\n'
    for i in range(0,len(out),8): block+='				'+' '.join('{%d,%d,%d,%d},'%q for q in out[i:i+8])+'\n'
    block+='		}) assignItemRect(xy(s[0], s[1]), s[2], s[3]);\n	}\n'+b
    if a in s: s=s[:s.index(a)]+s[s.index(b)+len(b):].lstrip('\n')
    #after the usual sizes, so that these ones count
    k=s.rindex('}'); s=s[:k].rstrip('\n')+'\n\n'+block+'}\n'
    open(java,'w').write(s)
    print(len(out),'sprites')
