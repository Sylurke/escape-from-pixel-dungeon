"""Logo, its glow and the app icons. Usage: title.py <original banners> <output folder>"""
import sys, math, random
from PIL import Image
G={
'E':"XXXXXXX.|XXXXXXX.|XX......|XX......|XXXXX...|XXXXX...|XX......|XX......|XX......|XXXXXXX.|XXXXXXX.",
'S':".XXXXXX.|XXXXXXX.|XX......|XX......|XXXXXX..|.XXXXXX.|.....XX.|.....XX.|.....XX.|XXXXXXX.|XXXXXX..",
'C':".XXXXXX.|XXXXXXX.|XX......|XX......|XX......|XX......|XX......|XX......|XX......|XXXXXXX.|.XXXXXX.",
'A':"..XXXX..|.XXXXXX.|XX....XX|XX....XX|XX....XX|XXXXXXXX|XXXXXXXX|XX....XX|XX....XX|XX....XX|XX....XX",
'P':"XXXXXX..|XXXXXXX.|XX...XX.|XX...XX.|XX...XX.|XXXXXXX.|XXXXXX..|XX......|XX......|XX......|XX......",
'F':"XXXXXXX.|XXXXXXX.|XX......|XX......|XXXXX...|XXXXX...|XX......|XX......|XX......|XX......|XX......",
'R':"XXXXXX..|XXXXXXX.|XX...XX.|XX...XX.|XX...XX.|XXXXXX..|XXXXX...|XX.XX...|XX..XX..|XX...XX.|XX...XX.",
'O':".XXXXXX.|XXXXXXXX|XX....XX|XX....XX|XX....XX|XX....XX|XX....XX|XX....XX|XX....XX|XXXXXXXX|.XXXXXX.",
'M':"XX....XX|XXX..XXX|XXXXXXXX|XXXXXXXX|XX.XX.XX|XX.XX.XX|XX....XX|XX....XX|XX....XX|XX....XX|XX....XX",
'I':"XXXX|XXXX|.XX.|.XX.|.XX.|.XX.|.XX.|.XX.|.XX.|XXXX|XXXX",
'X':"XX....XX|XX....XX|.XX..XX.|.XX..XX.|..XXXX..|...XX...|..XXXX..|.XX..XX.|.XX..XX.|XX....XX|XX....XX",
'L':"XX......|XX......|XX......|XX......|XX......|XX......|XX......|XX......|XX......|XXXXXXX.|XXXXXXX.",
'D':"XXXXXX..|XXXXXXX.|XX...XXX|XX....XX|XX....XX|XX....XX|XX....XX|XX....XX|XX...XXX|XXXXXXX.|XXXXXX..",
'U':"XX....XX|XX....XX|XX....XX|XX....XX|XX....XX|XX....XX|XX....XX|XX....XX|XX....XX|XXXXXXXX|.XXXXXX.",
'N':"XX....XX|XXX...XX|XXXX..XX|XXXX..XX|XX.XX.XX|XX.XX.XX|XX..XXXX|XX..XXXX|XX...XXX|XX....XX|XX....XX",
'T':"XXXXXXXX|XXXXXXXX|...XX...|...XX...|...XX...|...XX...|...XX...|...XX...|...XX...|...XX...|...XX...",
'H':"XX....XX|XX....XX|XX....XX|XX....XX|XXXXXXXX|XXXXXXXX|XX....XX|XX....XX|XX....XX|XX....XX|XX....XX",
'G':".XXXXXX.|XXXXXXX.|XX......|XX......|XX......|XX..XXXX|XX..XXXX|XX....XX|XX....XX|XXXXXXXX|.XXXXXX.",
}
def grid(ch):
    rows=G[ch].split('|'); w=max(len(r.rstrip('.')) for r in rows)
    return [[c=='X' for c in r[:w].ljust(w,'.')] for r in rows]
def epx(g):
    h,w=len(g),len(g[0]); at=lambda y,x: 0<=y<h and 0<=x<w and g[y][x]
    o=[[False]*(2*w) for _ in range(2*h)]
    for y in range(h):
        for x in range(w):
            p=g[y][x]; a,b,c,d=at(y-1,x),at(y,x+1),at(y,x-1),at(y+1,x)
            o[2*y][2*x]    = a if c==a and c!=d and a!=b else p
            o[2*y][2*x+1]  = b if a==b and a!=c and b!=d else p
            o[2*y+1][2*x]  = c if d==c and d!=b and c!=a else p
            o[2*y+1][2*x+1]= d if b==d and b!=a and d!=c else p
    return o
def width(word,k,gap): return sum(len(grid(c)[0])*k+gap if c!=' ' else 5*k for c in word)-gap
def layout(mask,word,x,y,k,gap,door=None):
    """marks the letters, returns where the door goes instead of a letter"""
    spot=None
    for i,c in enumerate(word):
        if c==' ': x+=5*k; continue
        g=grid(c); g=epx(g) if k==2 else g
        if i==door: spot=(x,y,len(g[0]),len(g))
        else:
            for yy,r in enumerate(g):
                for xx,v in enumerate(r):
                    if v: mask[(x+xx,y+yy)]=(yy/len(g),k)
        x+=len(g[0])+gap
    return spot
mix=lambda a,b,t: tuple(round(a[i]+(b[i]-a[i])*t) for i in range(3))
RUNNER=["...XX...","...XX...","..XXX...",".PXXXX..","PPXX.XX.","PPXXX...","...XXX..","..XX.XX.",".XX...X.","XX....XX"]
def doorway(im,x,y,w,h,runner=True):
    """an arch full of daylight, stairs, and somebody getting out with a pack on their back"""
    cx=x+w/2-.5; r=w/2
    def inside(px,py,m):
        rr=r-m
        if py>=y+r: return abs(px-cx)<=rr and py<=y+h-1
        return (px-cx)**2+(py-(y+r))**2<=rr*rr
    for py in range(y-2,y+h+2):
        for px in range(x-2,x+w+2):
            if inside(px,py,-2) or (py>=y+h and abs(px-cx)<=r+1.5): im.putpixel((px,py),(14,11,16,255))
    for py in range(y,y+h):
        for px in range(x,x+w):
            if not inside(px,py,0): continue
            m=max(2,round(w/6))
            if inside(px,py,m):
                t=(py-y)/h; d=abs(px-cx)/(w/2)
                c=mix((255,252,220),(255,190,70),min(1,d*.8+t*.5)); im.putpixel((px,py),c+(255,))
            else:
                block=(py-y)%max(4,h//5)==0
                im.putpixel((px,py),((88,64,50) if block else (178,134,92) if px<cx else (150,106,72))+(255,))
    #stairs
    for i in range(max(2,h//9)):
        py=y+h-1-i
        for px in range(x,x+w):
            if inside(px,py,max(2,round(w/6))): im.putpixel((px,py),((120,78,40) if i%2==0 else (224,160,80))+(255,))
    if runner:
        k=max(1,round((h*.5)/len(RUNNER))); rw=len(RUNNER[0])*k; ox=round(cx+.5-rw/2); oy=y+h-max(2,h//9)-len(RUNNER)*k
        for yy,row in enumerate(RUNNER):
            for xx,c in enumerate(row):
                if c!='.':
                    for a in range(k):
                        for b in range(k): im.putpixel((ox+xx*k+a,oy+yy*k+b),((32,18,24) if c=='X' else (96,40,24))+(255,))
def paint(size,lines,seed):
    rnd=random.Random(seed); im=Image.new('RGBA',size); mask={}; spot=None
    for (word,y,k,gap,door) in lines:
        x=(size[0]-width(word,k,gap))//2
        spot=layout(mask,word,x,y,k,gap,door) or spot
    dx,dy=spot[0]+spot[2]/2,spot[1]+spot[3]/2
    for (x,y) in mask:
        for a in range(-1,2):
            for b in range(-1,4):
                q=(x+a,y+b)
                if q not in mask and 0<=q[0]<size[0] and 0<=q[1]<size[1]:
                    im.putpixel(q,(14,11,16,255) if b<=2 else (14,11,16,150) if im.getpixel(q)[3]==0 else im.getpixel(q))
    glow=Image.new('RGBA',size)
    pits={p for p in mask if rnd.random()<.025}
    cracks=set()
    for _ in range(len(mask)//130):
        x,y=rnd.choice(sorted(mask))
        for _ in range(rnd.randint(3,8)): cracks.add((x,y)); x+=rnd.choice((-1,0,1)); y+=1
    for (x,y),(t,k) in mask.items():
        light=math.exp(-math.hypot(x-dx,(y-dy)*1.2)/34)
        base=mix((150,156,170),(70,70,88),t)
        base=mix(base,mix((255,206,110),(178,84,30),t),min(1,.12+light*1.35))
        up=(x,y-1) not in mask; down=(x,y+1) not in mask; toward=(x+(1 if dx>x else -1),y) not in mask
        if up: base=mix(base,(255,250,230),.62)
        elif down: base=mix(base,(20,14,24),.5)
        elif toward: base=mix(base,(255,226,150),.15+light*.6)
        if (x,y) in cracks and not up: base=mix(base,(20,14,24),.55)
        elif (x,y) in pits: base=mix(base,(20,14,24),.25)
        im.putpixel((x,y),base+(255,))
        if toward or up:
            a=int(230*min(1,light*1.5))
            if a>16: glow.putpixel((x,y),(255,170,60,a))
    sx,sy,sw,sh=spot; doorway(im,sx,sy-2,sw,sh+4)
    for y in range(size[1]):
        for x in range(size[0]):
            d=math.hypot((x-dx)/1.1,y-dy)
            if d<24:
                q=glow.getpixel((x,y)); a=max(q[3],int(110*(1-d/24)**1.6))
                glow.putpixel((x,y),(255,176,72,a))
    return im,glow
def icon(n):
    """a square of n pixels of art: the door in a dark wall, with light falling from it"""
    im=Image.new('RGBA',(n,n)); rnd=random.Random(3)
    c=n/2
    for y in range(n):
        for x in range(n):
            row=y//6; off=(row%2)*5; edge=y%6==0 or (x+off)%10==0
            b=(40,36,50) if edge else mix((66,60,78),(56,50,68),rnd.random())
            l=math.exp(-math.hypot(x-c,(y-c))/(n*.22)); im.putpixel((x,y),mix(b,(255,160,60),min(.75,l*.8))+(255,))
    return im
def door_layer(n,scale=1):
    im=Image.new('RGBA',(n,n)); w=round(n*.42*scale)//2*2; h=round(n*.56*scale); doorway(im,(n-w)//2,(n-h)//2,w,h); return im
if __name__=='__main__':
    src,dst=sys.argv[1:3]
    b=Image.open(src).convert('RGBA')
    p,pg=paint((139,100),[('ESCAPE FROM',10,1,2,None),('PIXEL',30,2,3,None),('DEPTHSO',62,2,3,6)],5)
    l,lg=paint((240,57),[('ESCAPE FROM',3,1,2,None),('PIXEL DEPTHSO',25,2,2,12)],9)
    b.paste((0,0,0,0),(0,0,512,157))
    for im,at in ((p,(0,0)),(pg,(139,0)),(l,(0,100)),(lg,(240,100))): b.paste(im,at)
    b.save(dst+'/banners.png')
