"""Icons of the talents that only this version has: a thing on the color of its class. Usage: talents.py <items.png> <talent_icons_custom.png to write>
The order is the order of the ids in Talent.java."""
import sys
from PIL import Image, ImageDraw
from oddities import rgb, OUT, P, outlined
from things import c, mul, paint
items=Image.open(sys.argv[1]).convert('RGBA')
def item(x,y):
    t=items.crop((x*16,y*16,x*16+16,y*16+16)); return t.crop(t.getbbox())
def eye(d): #a small eye in the corner, for those that show things
    d.polygon([(7,13),(9,11),(13,11),(15,13),(13,15),(9,15)],fill=c('ffffff'),outline=OUT); d.rectangle((10,12,12,14),fill=c('b')); d.point((11,13),fill=OUT)
def up(d): d.polygon([(10,13),(12,10),(14,13)],fill=c('y'),outline=OUT); d.rectangle((11,13,13,15),fill=c('y')); d.line((10,15,10,14),fill=OUT); d.line((14,15,14,14),fill=OUT)
def bolt(d): d.polygon([(9,1),(4,8),(7,8),(5,14),(12,6),(8,6),(11,1)],fill=c('fff080'))
def headbutt(d): d.ellipse((1,4,8,11),fill=c('s')); d.rectangle((1,4,8,6),fill=c('r')); d.point((6,8),fill=OUT); d.line((11,3,13,1),fill=c('y')); d.line((11,7,14,7),fill=c('y')); d.line((11,11,13,13),fill=c('y'))
def heart(d): d.ellipse((1,2,7,8),fill=c('r')); d.ellipse((7,2,13,8),fill=c('r')); d.polygon([(1,6),(13,6),(7,13)],fill=c('r')); d.point([(3,4),(4,3)],fill=c('ffc0b0')); d.line([(1,7),(5,7),(6,5),(8,9),(9,7),(13,7)],fill=c('w'))
def plug(d): d.rectangle((4,5,10,9),fill=c('w')); d.line((5,1,5,4),fill=c('W')); d.line((9,1,9,4),fill=c('W')); d.rectangle((6,10,8,11),fill=c('W')); d.line((7,12,7,14),fill=c('e')); d.line((4,13,10,13),fill=c('e'))
def pockets(d): d.polygon([(2,1),(12,1),(13,14),(8,14),(7,6),(6,14),(1,14)],fill=c('4a6a9a')); d.rectangle((2,1,12,2),fill=c('n')); d.rectangle((9,4,11,7),fill=c('6a8aba')); d.rectangle((3,4,5,7),fill=c('6a8aba')); d.point([(4,3),(10,3)],fill=c('y'))
def trap(d): d.pieslice((1,3,13,15),180,360,fill=c('g')); [d.polygon([(x,8),(x+2,8),(x+1,5)],fill=c('w')) for x in (2,5,8,11)]; d.rectangle((1,9,13,11),fill=c('G'))
def exit(d): d.rectangle((1,1,8,14),fill=c('E')); d.rectangle((2,2,7,14),fill=c('b0f0a0')); d.line((5,8,13,8),fill=c('w'),width=2); d.polygon([(11,4),(15,8),(11,12)],fill=c('w'))
def syringe(d): d.line((4,11,10,5),fill=c('w'),width=4); d.line((5,11,8,8),fill=c('e'),width=2); d.line((1,14,3,12),fill=c('W')); d.line((10,5,13,2),fill=c('W')); d.line((11,1,14,4),fill=c('W'))
def sprout(d): d.line((7,14,7,6),fill=c('e')); d.ellipse((1,3,7,7),fill=c('e')); d.ellipse((7,1,13,5),fill=c('b0f080')); d.rectangle((3,13,11,14),fill=c('n'))
def fire(d): d.polygon([(7,0),(11,6),(11,11),(3,11),(3,6)],fill=c('o')); d.polygon([(7,4),(9,8),(9,11),(5,11),(5,8)],fill=c('y')); d.line((1,14,13,11),fill=c('n'),width=2); d.line((1,11,13,14),fill=c('m'),width=2)
def snare(d): d.ellipse((2,5,12,13),outline=c('t'),width=2); d.line((7,5,11,0),fill=c('t'),width=2)
def brain(d): d.rectangle((1,3,13,8),fill=c('G')); d.rectangle((3,1,11,4),fill=c('30343c')); d.rectangle((2,5,6,8),fill=OUT); d.rectangle((8,5,12,8),fill=OUT); d.line((3,6,4,6),fill=c('c')); d.line((9,6,10,6),fill=c('c')); d.polygon([(4,11),(10,11),(9,13),(5,13)],fill=c('w')) #sunglasses and a smile
def runner(d,k='w'): d.ellipse((7,0,10,3),fill=c(k)); d.line((8,4,6,9),fill=c(k),width=2); d.line((3,5,11,6),fill=c(k)); d.line((6,9,10,13),fill=c(k)); d.line((6,9,2,13),fill=c(k))
def dodge(d): runner(d); d.line((12,2,14,2),fill=c('y')); d.line((12,9,14,9),fill=c('y')); d.line((12,5,15,5),fill=c('y'))
def coin(d): d.ellipse((1,1,13,13),fill=c('y')); d.ellipse((3,3,11,11),fill=c('Y')); d.line((7,4,7,10),fill=c('w')); d.arc((4,4,9,7),60,350,fill=c('w')); d.arc((5,7,10,10),240,120,fill=c('w'))
def gym(d): d.line((1,1,13,1),fill=c('W')); d.line((5,2,6,5),fill=c('w')); d.line((9,2,8,5),fill=c('w')); d.ellipse((6,3,8,5),fill=c('s')); d.rectangle((6,6,8,9),fill=c('r')); d.line((8,10,12,12),fill=c('w')); d.line((6,10,3,13),fill=c('w'))
def wind(d): [ (d.line((1,y,w,y),fill=c('c')),d.arc((w-3,y-4,w+1,y),270,90,fill=c('c'))) for y,w in ((5,10),(12,12))]; d.line((3,8,13,8),fill=c('w'))
def cross(d): d.rectangle((5,1,9,13),fill=c('r')); d.rectangle((1,5,13,9),fill=c('r')); d.line((5,1,5,4),fill=c('ffb0a0'))
def skull(d): d.ellipse((1,0,12,10),fill=c('w')); d.rectangle((4,9,9,13),fill=c('w')); d.ellipse((3,4,5,7),fill=c('8030c0')); d.ellipse((8,4,10,7),fill=c('8030c0')); d.line((6,11,6,13),fill=OUT)
def hat(d): d.polygon([(2,5),(12,5),(11,12),(3,12)],fill=c('30343c')); d.ellipse((1,3,13,7),fill=c('G')); d.ellipse((3,1,7,5),fill=c('y')); d.ellipse((8,0,11,3),fill=c('y')); d.rectangle((3,9,11,10),fill=c('r'))
def bread(d): d.ellipse((1,3,13,12),fill=c('t')); d.ellipse((2,3,12,9),fill=c('e0a868')); [d.line((x,4,x+2,8),fill=c('n')) for x in (3,6,9)]
def candle(d): d.rectangle((5,6,9,14),fill=c('w')); d.line((5,7,5,13),fill=c('ffffff')); d.ellipse((5,0,9,5),fill=c('o')); d.rectangle((7,2,7,4),fill=c('y')); d.line((3,14,11,14),fill=c('Y'))
def overload(d): bolt(d); d.point([(1,3),(2,4),(13,10),(12,11),(1,11),(13,2)],fill=c('w'))
W,M,R,H,D,C='7a2c2c','4a3a80','34384a','2c5a34','6a3a6a','8a6a28'
LIST=[
 (W,item(3,11)),(W,item(12,27)),(W,item(2,11),eye),(W,headbutt),(W,item(1,30),up),(W,item(11,5)),(W,item(14,9)),(W,heart),(W,item(5,26)),
 (M,item(5,13),eye),(M,bolt),(M,item(0,26)),(M,item(8,26)),(M,item(0,18),eye),(M,overload,up),(M,item(1,3)),(M,plug),
 (R,pockets),(R,trap,eye),(R,item(2,26)),(R,item(1,29)),(R,exit),(R,item(6,26)),(R,syringe),(R,item(0,6)),
 (H,sprout),(H,item(7,15)),(H,item(0,10),up),(H,item(2,16)),(H,fire),(H,item(4,5)),(H,snare),
 (D,item(2,25)),(D,brain),(D,dodge),(D,coin),(D,gym),(D,item(2,6)),(D,wind),
 (C,cross),(C,skull,eye),(C,hat),(C,bread),(C,candle)]
if __name__=='__main__':
    im=Image.new('RGBA',(512,64))
    for i,(bg,what,*mark) in enumerate(LIST):
        t=Image.new('RGBA',(16,16),c(bg)); d=ImageDraw.Draw(t); d.rectangle((0,8,15,15),fill=mul(c(bg),.85))
        what=paint(what) if callable(what) else what; b=what.getbbox(); what=what.crop(b)
        t.paste(what,((16-what.width)//2,(16-what.height)//2),what)
        if mark: mark[0](ImageDraw.Draw(t))
        im.paste(t,((i%32)*16,(i//32)*16))
    im.save(sys.argv[2]); print(len(LIST),'icons')
