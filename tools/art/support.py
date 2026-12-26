"""Hats, companions, trails and finishers for those who support the game. Usage: support.py <assets/sprites/support.png to write>
Places of the pictures are listed in raid/SupportArt.java."""
import sys
from PIL import Image, ImageDraw
from oddities import rgb, OUT, P, outlined
from things import c, mul
sheet=Image.new('RGBA',(128,128))
def art(x,y,w,h,fn,line=True):
    im=Image.new('RGBA',(w,h)); fn(ImageDraw.Draw(im)); sheet.paste(outlined(im) if line else im,(x,y))
# hats, 16x16, their lowest lines go over the head
def cone(d): d.polygon([(7,1),(8,1),(12,12),(3,12)],fill=c('ff7a20')); d.line((6,5,9,5),fill=c('ffffff')); d.rectangle((5,8,10,9),fill=c('ffffff')); d.rectangle((1,13,14,14),fill=c('e06010'))
def colander(d): d.pieslice((2,4,13,19),180,360,fill=c('W')); d.line((1,12,14,12),fill=c('g')); [d.point((x,y),fill=c('G')) for x,y in ((5,8),(8,7),(11,9),(6,10),(9,10),(4,10),(7,5))]; d.point([(4,7),(5,6)],fill=c('ffffff')); d.line((0,11,0,12),fill=c('g')); d.line((15,11,15,12),fill=c('g'))
def propeller(k): 
    def f(d): d.pieslice((3,6,12,18),180,360,fill=c('r')); d.pieslice((6,6,9,18),180,360,fill=c('y')); d.line((3,12,14,12),fill=c('b')); d.line((8,3,8,6),fill=c('G')); d.line((2,3,13,3) if k else (6,3,9,3),fill=c('8ae0ff')); d.point((8,2),fill=c('r'))
    return f
def hen(d): d.ellipse((2,5,11,12),fill=c('ffffff')); d.polygon([(1,3),(4,7),(2,9)],fill=c('e8e4d8')); d.ellipse((9,2,13,7),fill=c('ffffff')); d.point((12,4),fill=OUT); d.rectangle((14,4,14,5),fill=c('o')); d.line((10,1,12,1),fill=c('r')); d.point((13,7),fill=c('r')); d.line((4,9,8,9),fill=c('W')); d.line((2,13,12,13),fill=c('t')); d.line((3,14,11,14),fill=c('n'))
def shade(d): d.polygon([(5,2),(10,2),(14,12),(1,12)],fill=c('f0d080')); d.line((1,12,14,12),fill=c('Y')); d.line((5,2,10,2),fill=c('Y')); d.line((6,3,4,11),fill=c('fff0b8')); [d.point((x,13),fill=c('Y')) for x in range(1,15,2)]
def halo(d): d.ellipse((2,3,13,8),outline=c('ffe860'),width=1); d.ellipse((3,4,12,7),outline=c('fffbd0')); d.line((12,8,12,12),fill=c('G'))
for i,f in enumerate((cone,colander,propeller(0),propeller(1),hen,shade,halo)): art(i*16,0,16,16,f)
# pieces of the finishers
def duck(d): d.ellipse((1,5,9,10),fill=c('y')); d.ellipse((5,1,10,6),fill=c('y')); d.point((8,3),fill=OUT); d.line((11,4,12,4),fill=c('o')); d.line((3,7,6,7),fill=c('Y')); d.point((6,2),fill=c('fff8c0'))
art(0,16,14,12,duck)
def note(d): d.ellipse((1,7,4,9),fill=c('8ae0ff')); d.line((4,1,4,8),fill=c('8ae0ff')); d.line((4,1,7,3),fill=c('8ae0ff'))
art(16,16,9,11,note)
def star(d): d.polygon([(4,0),(5,3),(8,4),(5,5),(4,8),(3,5),(0,4),(3,3)],fill=c('fff8a0'))
art(26,16,9,9,star,False)
def ball(d): 
    d.ellipse((1,1,12,12),fill=c('c4c8d8'))
    for y in range(2,12):
        for x in range(2,12):
            if (x-6.5)**2+(y-6.5)**2<26 and (x+2*y)%3==0: d.point((x,y),fill=c(('8ae0ff','ff90d0','ffffff','b090ff')[(x*y)%4]))
art(36,16,14,14,ball)
def receipt(d):
    d.rectangle((1,1,14,24),fill=c('f8f6ee')); [d.point((x,24),fill=(0,0,0,0)) for x in range(1,15,2)]
    d.rectangle((4,3,11,4),fill=c('G')); [(d.line((3,y,3+w,y),fill=c('g')),d.line((11,y,12,y),fill=c('g'))) for y,w in ((7,5),(9,3),(11,6),(13,4))]; d.line((3,16,12,16),fill=OUT); d.line((3,18,7,18),fill=OUT); d.line((10,18,12,18),fill=c('r')); [d.line((x,20,x,22),fill=OUT) for x in (3,4,6,8,9,11,12)]
art(0,32,16,26,receipt)
def ufo(d): d.pieslice((8,1,19,15),180,360,fill=c('8ae0ff')); d.line((11,3,10,6),fill=c('ffffff')); d.ellipse((12,4,15,8),fill=c('e')); d.point([(13,6),(15,6)],fill=OUT); d.ellipse((1,6,26,13),fill=c('g')); d.ellipse((2,6,25,10),fill=c('W')); [d.point((x,11),fill=c('y')) for x in (5,9,14,18,22)]
art(18,32,28,15,ufo)
def beam(d):
    for y in range(24): d.line((8-3-y*5//24,y,8+2+y*5//24,y),fill=(180,255,140,150-y*3))
art(48,32,16,24,beam,False)
def piano(d): 
    d.rectangle((1,1,26,14),fill=c('30242c')); d.rectangle((2,2,25,3),fill=c('5a4450')); d.rectangle((1,14,26,17),fill=c('ffffff')); [d.line((x,14,x,17),fill=c('W')) for x in range(3,26,3)]; [d.rectangle((x,14,x+1,15),fill=OUT) for x in (4,7,13,16,19)]; d.rectangle((2,18,4,21),fill=c('30242c')); d.rectangle((23,18,25,21),fill=c('30242c')); d.rectangle((9,5,18,10),fill=c('f0ece0')); [d.line((10,y,17,y),fill=c('g')) for y in (6,8)]
art(66,32,28,23,piano)
FONT={'-':('...','...','###','...','...'),'1':('.#.','##.','.#.','.#.','###'),'0':('###','#.#','#.#','#.#','###'),'%':('#.#','..#','.#.','#..','#.#')}
def tag(d):
    d.rectangle((1,1,24,11),fill=c('ffffff')); d.rectangle((2,2,23,10),fill=c('e02828')); x=4
    for ch in '-100%':
        for y,r in enumerate(FONT[ch]): [d.point((x+i,4+y),fill=c('ffffff')) for i,k in enumerate(r) if k=='#']
        x+=4
art(96,32,26,13,tag)
def swirl(d): 
    d.ellipse((0,0,23,23),fill=(90,170,230,190)); d.arc((2,2,21,21),20,260,fill=c('d0f0ff'),width=2); d.arc((6,6,17,17),200,80,fill=c('ffffff'),width=2); d.ellipse((9,9,14,14),fill=(30,60,110,255))
art(0,60,24,24,swirl,False)
# companions, two frames each
def vacuum(k):
    def f(d): d.ellipse((1,7,14,14),fill=c('30343c')); d.ellipse((2,7,13,12),fill=c('5c606c')); d.point((12,10),fill=c('e' if k else 'r')); y=k; d.ellipse((4,3+y,10,8+y),fill=c('y')); d.ellipse((7,0+y,11,4+y),fill=c('y')); d.point((10,2+y),fill=OUT); d.point((12,3+y),fill=c('o'))
    return f
def drone(k):
    def f(d): d.rectangle((4,4,11,8),fill=c('4a86b4')); d.rectangle((6,5,8,6),fill=c('8ae0ff')); d.line((1,3,14,3),fill=c('G')); d.line((0,2,4,2) if k else (1,2,2,2),fill=c('ffffff')); d.line((11,2,15,2) if k else (13,2,14,2),fill=c('ffffff')); d.line((7,8,7,9),fill=c('W')); d.rectangle((5,10,10,14),fill=c('t')); d.line((7,10,7,14),fill=c('n')); d.point((11,6),fill=c('r' if k else 'e'))
    return f
for i in (0,1): art(26+16*i,60,16,16,vacuum(i)); art(58+16*i,60,16,16,drone(i))
# trails
def bubble(d): d.ellipse((0,0,6,6),outline=c('b8f0ff')); d.point([(2,1),(1,2)],fill=c('ffffff'))
art(0,88,7,7,bubble,False)
def foot(d): d.line((3,6,3,3),fill=c('ff9a30')); d.line((3,4,0,0),fill=c('ff9a30')); d.line((3,4,3,0),fill=c('ff9a30')); d.line((3,4,6,0),fill=c('ff9a30'))
art(8,88,7,7,foot,False)
def money(d): d.rectangle((1,1,8,5),fill=c('7ac24a')); d.rectangle((4,2,5,4),fill=c('d0f0b0'))
art(16,88,10,7,money)
def glow(d): [d.ellipse((i,i,9-i,9-i),fill=(140,255,60,a)) for i,a in ((0,60),(1,110),(2,170),(3,230))]
art(27,88,10,10,glow,False)
def heart(d): d.ellipse((1,1,7,7),fill=c('ff4060')); d.ellipse((7,1,13,7),fill=c('ff4060')); d.polygon([(1,5),(13,5),(7,12)],fill=c('ff4060')); d.point([(3,3),(3,4),(4,3)],fill=c('ffffff')); d.line((9,8,7,11),fill=c('c02040'))
art(42,88,15,14,heart)
# more hats, and more companions
def tophat(d): d.rectangle((4,2,11,11),fill=c('30343c')); d.line((5,3,5,10),fill=c('5c606c')); d.rectangle((4,8,11,9),fill=c('8030c0')); d.line((1,12,14,12),fill=c('30343c')); d.point((10,8),fill=c('y'))
def fireman(d): d.pieslice((2,4,12,19),180,360,fill=c('r')); d.rectangle((1,11,14,12),fill=c('R')); d.line((7,3,7,10),fill=c('y')); d.rectangle((8,7,11,10),fill=c('y')); d.point((9,8),fill=c('r')); d.point([(4,7),(5,6)],fill=c('ff9080'))
def pot(d): d.rectangle((3,4,11,11),fill=c('G')); d.line((4,5,4,10),fill=c('W')); d.line((2,12,12,12),fill=c('30343c')); d.line((12,6,15,6),fill=c('n')); d.line((5,3,9,3),fill=c('30343c'))
def octopus(d): d.ellipse((3,2,12,10),fill=c('d060a0')); [d.line((x,9,x+(-1 if x<7 else 1),13),fill=c('d060a0')) for x in (3,5,7,9,11)]; d.rectangle((8,5,9,7),fill=c('ffffff')); d.rectangle((11,5,11,7),fill=c('ffffff')); d.point([(9,6),(11,6)],fill=OUT); d.line((5,3,4,5),fill=c('f0a0d0'))
for i,f in enumerate((tophat,fireman,pot,octopus)): art(16*i,104,16,16,f)
def cactus(k):
    def f(d): d.polygon([(4,10),(11,10),(10,13),(5,13)],fill=c('b8603a')); d.rectangle((6,2,9,9),fill=c('e')); d.line((6,2,6,9),fill=c('b0f080')); d.line((3,5-k,3,7-k),fill=c('e')); d.line((3,7-k,5,7-k),fill=c('e')); d.line((12,3+k,12,6+k),fill=c('e')); d.line((10,6+k,12,6+k),fill=c('e')); d.point([(7,5),(9,5)],fill=OUT); d.rectangle((7,1,8,1),fill=c('ff70b0')); d.point((5+k,14),fill=OUT); d.point((9+k,14),fill=OUT)
    return f
def washer(k):
    def f(d): y=k; d.rectangle((3,2+y,12,13+y),fill=c('ffffff')); d.line((4,4+y,11,4+y),fill=c('W')); d.point((11,3+y),fill=c('r' if k else 'e')); d.point((5,3+y),fill=c('b')); d.ellipse((4,6+y,11,12+y),fill=c('b')); d.arc((5,7+y,10,11+y),0+180*k,150+180*k,fill=c('ffffff'))
    return f
for i in (0,1): art(64+16*i,104,16,16,cactus(i)); art(96+16*i,104,16,16,washer(i))
# to stand in the camp
def flamingo(d): d.ellipse((2,9,10,14),fill=c('ff70a8')); d.arc((6,1,12,12),270,120,fill=c('ff70a8'),width=2); d.line((8,1,10,1),fill=c('ff70a8'),width=2); d.point((9,2),fill=OUT); d.line((6,2,6,4),fill=c('30343c')); d.line((6,15,6,20),fill=c('W')); d.line((4,11,7,11),fill=c('ffb0d0'))
art(90,60,14,22,flamingo)
def dancer(k):
    def f(d):
        z=-1 if k else 1
        d.rectangle((4,24,8,26),fill=c('G')); d.line([(6,23),(6+z,17),(6-z,11),(6,8)],fill=c('ff5030'),width=3); d.rectangle((4,2,8,7),fill=c('ff5030')); d.point([(5,4),(7,4)],fill=OUT); d.line((5,6,7,6),fill=c('ffffff')); d.line([(6,12),(2,9 if k else 15)],fill=c('ff5030')); d.line([(6,12),(10,15 if k else 8)],fill=c('ff5030')); d.line((5,0,5,1),fill=c('y')); d.line((7,0,7,1),fill=c('y'))
    return f
for i in (0,1): art(104+12*i,60,12,28,dancer(i))
if __name__=='__main__': sheet.save(sys.argv[1])
