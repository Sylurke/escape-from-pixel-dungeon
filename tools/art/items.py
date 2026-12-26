"""New looks for the class items. Usage: items.py <original items.png> <output file>"""
import sys
from PIL import Image
OUT=(39,37,48,255)
def rgb(h): return tuple(int(h[i:i+2],16) for i in (0,2,4))+(255,)
def lum(p): return (.3*p[0]+.59*p[1]+.11*p[2])/255
def shade(cols,t): cols=cols.split(); return rgb(cols[max(0,min(len(cols)-1,int(t*len(cols))))])
im=Image.open(sys.argv[1]).convert('RGBA')
def cell(x,y): return im.crop((x*16,y*16,x*16+16,y*16+16))
def put(c,x,y): im.paste(c,(x*16,y*16))
def outlined(c):
    o=c.copy()
    for y in range(16):
        for x in range(16):
            if c.getpixel((x,y))[3]==0 and any(0<=x+a<16 and 0<=y+b<16 and c.getpixel((x+a,y+b))[3]==255 and c.getpixel((x+a,y+b))!=OUT for a,b in ((1,0),(-1,0),(0,1),(0,-1))): o.putpixel((x,y),OUT)
    return o
def draw(rows,pal):
    c=Image.new('RGBA',(16,16))
    for y,r in enumerate(rows):
        for x,ch in enumerate(r):
            if ch!='.': c.putpixel((x,y),rgb(pal[ch]))
    return c
#a forest bow with an arrow on the string
b=cell(0,9)
for y in range(16):
    for x in range(16):
        p=b.getpixel((x,y))
        if p[3]<255 or p[:3]==OUT[:3]: continue
        if p[2]>p[0]: b.putpixel((x,y),rgb('d8d0b0'))
        elif lum(p)>.28: b.putpixel((x,y),shade('2f4a22 4a6e30 6e9444 a2c068',(lum(p)-.28)/.5))
a=Image.new('RGBA',(16,16))
for i in range(3,12): a.putpixel((i,15-i),rgb('b07c42' if i%2 else '8a5e2e'))
for x,y in ((12,3),(13,2),(12,2),(13,3)): a.putpixel((x,y),rgb('e8f0f4'))
for x,y in ((1,13),(2,13),(2,14),(1,12),(3,14)): a.putpixel((x,y),rgb('de3a2c'))
b.alpha_composite(outlined(a)); put(b,0,9)
#a steel shield with a crack, 13x13
put(outlined(draw(['.............','.gggg.ggggg..','.gssg.gsssg..','.gsss.gsssg..','.gsrrr.rrsg..','.gsrrr.rrsg..','.gssr.rrssg..','.gdds.srddg..','..gdd.sddg...','..gddd.dg....','...gdd.g.....','....gg.......'],dict(g='e8b838',s='b4bcc8',d='78808e',r='b32222'))),2,4-1)
#a crystal grows from the end of the staff
s=cell(5,6)
c=draw(['...........vV...','..........vVWV..','..........vVVV..','...........vv...'],dict(v='5c44a0',V='a68fdc',W='f0e8ff'))
s.alpha_composite(outlined(c)); 
for x,y in ((9,5),(10,4),(8,6)): s.putpixel((x,y),rgb('e8b838'))
put(s,5,6)
#a hooded cloak with a mask in it, 12x15
put(outlined(draw(['............','....cccc....','...cCCCcc...','..cCkkkkcc..','..cCkekecc..','..cctTTTcc..','..ctTTTttc..','.cCCtttccc..','.cCcCCcccc..','.cCcCccccc..','.cCcCcccdc..','.cCcCccddc..','.ccCcccddcc.','.dccdccdddc.'],dict(c='38444e',C='5a6670',d='222b32',k='0c1014',e='f0e8b0',t='17504e',T='2a7d78'))),0,16-1)
#a white book of prayers
t=cell(7,16)
for y in range(16):
    for x in range(16):
        p=t.getpixel((x,y))
        if p[3]<255 or p[:3]==OUT[:3]: continue
        if p[0]>p[2]+60 and lum(p)<.5: t.putpixel((x,y),rgb('ece0c0') if lum(p)>.3 else rgb('b8a880'))
        elif p[0]>p[2]+60: t.putpixel((x,y),rgb('d89020'))
put(t,7,16)
#the training rapier is made of wood and has a cork on its tip
r=cell(3,6)
for y in range(16):
    for x in range(16):
        p=r.getpixel((x,y))
        if p[3]==255 and p[:3]!=OUT[:3] and lum(p)>.55: r.putpixel((x,y),rgb('d6a868') if lum(p)>.85 else rgb('a87a48'))
        elif p[3]==255 and p[:3]!=OUT[:3]: r.putpixel((x,y),rgb('8a2036') if (x+y)%2 else rgb('b83a4c'))
tip=[(x,y) for y in range(3) for x in range(16) if r.getpixel((x,y))[:3] in (rgb('d6a868')[:3],rgb('a87a48')[:3])]
for q in tip: r.putpixel(q,rgb('de3a2c'))
put(r,6,6)
im.save(sys.argv[2])
