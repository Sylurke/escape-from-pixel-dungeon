"""Backgrounds of the title screen and the camp. Usage: scenes.py <output folder>"""
import sys, math, random
from PIL import Image
sys.path.insert(0,__file__.rsplit('/',1)[0] or '.')
from title import doorway, mix
BAYER=[[0,8,2,10],[12,4,14,6],[3,11,1,9],[15,7,13,5]]
def quant(pal,t,x,y):
    t=max(0,min(.999,t))*(len(pal)-1); i=int(t); return pal[i+1] if t-i>(BAYER[y%4][x%4]+.5)/16 else pal[i]
STONE=[(12,10,16),(20,17,26),(30,26,38),(43,37,50),(62,51,60),(92,69,64),(134,94,66),(190,134,76),(236,186,110)]
def corridor(door,n=512,end=30,tall=1.35):
    im=Image.new('RGBA',(n,n)); c=n//2; rnd=random.Random(1); shade={}
    def tint(*key):
        if key not in shade: shade[key]=rnd.uniform(-.05,.05)
        return shade[key]
    for y in range(n):
        for x in range(n):
            dx,dy=x-c+.5,y-c+.5
            side=abs(dx)>=abs(dy)/tall; k=max(abs(dx),abs(dy)/tall)
            if k<end:
                row=(y//7); joint=y%7==0 or (x+(row%2)*7)%14==0
                l=math.exp(-math.hypot(dx,dy-8)/26)
                im.putpixel((x,y),quant(STONE,.18+l*(.62 if door else .16)-(.12 if joint else 0),x,y)+(255,)); continue
            z=end/k                      #1 at the end wall, 0 at the viewer
            depth=8*math.log(k/end)      #even steps along the corridor
            light=(.60 if door else .36)*z**1.15+.035
            if side:
                v=dy/abs(dx)/tall; row=math.floor((v+1)*4.5); f=(v+1)*4.5-row
                along=depth*1.1+(row%2)*.5; col=math.floor(along); g=along-col
                w=max(.05,1.2/(k*tall*2/9))
                t=light+tint('w',dx>0,row,col)-(.10 if f<w or g<.09 else 0)+(.05 if w<=f<2*w else 0)-abs(v)*.05
            elif dy>0:
                u=dx/(dy/tall); lane=math.floor((u+1)*2.5); f=(u+1)*2.5-lane
                along=depth*1.1; col=math.floor(along); g=along-col
                t=light+.05+tint('f',lane,col)-(.09 if f<.05 or g<.1 else 0)+max(0,.34-abs(u)*.75)*z**.45*(1 if door else .4)
            else:
                u=dx/(-dy/tall); lane=math.floor((u+1)*2); f=(u+1)*2-lane
                t=light*.72+tint('c',lane,math.floor(depth))-(.07 if f<.06 else 0)
            rib=depth%2.6                #stone ribs hold the corridor up
            if (side or dy<0) and depth>.4 and rib<.55:
                t=light*1.15+.07-(.12 if rib<.07 or rib>.48 else 0)
            im.putpixel((x,y),quant(STONE,t,x,y)+(255,))
    w,h=30,54
    if door: doorway(im,c-w//2,c+round(end*tall)-h,w,h,False)
    return im
def camp(n=512,ground=58):
    im=Image.new('RGBA',(n,n)); rnd=random.Random(4); c=n//2
    SKY=[(14,16,34),(20,24,48),(30,36,64),(48,50,80),(74,64,88)]
    for y in range(n):
        for x in range(n):
            if y<ground: im.putpixel((x,y),quant(SKY,(y/ground)**1.3,x,y)+(255,))
            else:
                d=(y-ground); EARTH=[(14,14,18),(19,19,22),(26,26,26),(36,35,30),(52,46,34)]
                t=max(.12,.8-d/34)+rnd.uniform(-.05,.05)
                if d<16: t+=.5*math.exp(-math.hypot((x-c)/2.4,d*2)/12)
                im.putpixel((x,y),quant(EARTH,t,x,y)+(255,))
    for _ in range(170): im.putpixel((rnd.randrange(n),rnd.randrange(30)),rnd.choice([(120,126,160),(190,196,220),(240,240,230)])+(255,))
    #two rows of firs
    for (col,edge,size,step,base) in (((24,30,46),(34,42,60),(20,34),9,ground),((13,18,26),(24,34,40),(16,30),13,ground+1)):
        x=-5
        while x<n+8:
            h=rnd.randint(*size); near=abs(x-c)
            if step==13 and near<46: x+=step; continue
            for i in range(h):
                half=((i%6)*.55+i*.16); y=base-h+i
                for q in range(int(-half),int(half)+1):
                    if 0<=x+q<n and 0<=y<n: im.putpixel((x+q,y),(edge if q==int(half) or q==int(-half) and i%2 else col)+(255,))
            x+=step+rnd.randint(-3,4)
    #a tent to the left of the fire
    bx,w,h=c-34,26,19
    for i in range(h):
        half=round((i+1)*w/2/h)
        for q in range(-half,half+1):
            y=ground+3-h+i; face=(176,128,78) if q>0 else (122,86,58)
            if abs(q)==half: face=(66,44,36)
            if abs(q)<=i*.32-1.5: face=(34,22,26) if q<1 else (54,34,30)
            im.putpixel((bx+q,y),face+(255,))
    for i in range(3): im.putpixel((bx,ground+3-h-1-i),(66,44,36,255))
    #crates and a barrel to the right
    def box(x,y,w,h,col,dark):
        for a in range(w):
            for b in range(h):
                e=a in(0,w-1) or b in(0,h-1); im.putpixel((x+a,y+b),(dark if e or b==h//2 else col)+(255,))
    box(c+30,ground-7,11,10,(140,96,56),(78,50,34)); box(c+40,ground-5,9,8,(120,82,50),(66,42,30)); box(c+32,ground-14,8,7,(156,110,66),(84,56,38))
    #logs under the fire, the flames are animated by the game
    for q in range(-6,7): im.putpixel((c+q,ground+4),(74,46,32,255)); im.putpixel((c+q,ground+5),(46,28,24,255))
    for q in (-7,-5,-2,2,5,7): im.putpixel((c+q,ground+6),(92,90,98,255))
    return im
def save(im,p): im.convert('RGB').quantize(64,dither=0).save(p)
def icons(dst):
    import os
    from title import icon, RUNNER
    n=54; bg=icon(n); fg=Image.new('RGBA',(n,n)); w,h=26,34; doorway(fg,(n-w)//2,(n-h)//2,w,h)
    mono=Image.new('RGBA',(n,n))
    for y in range(n):
        for x in range(n):
            p=fg.getpixel((x,y))
            if p[3] and p[0]<190 and (p[0]>60 or p[:3]==(32,18,24)): mono.putpixel((x,y),(255,255,255,255))
    full=bg.copy(); full.alpha_composite(fg); small=full.crop((9,9,45,45))
    px=small.load()
    for a,b in ((0,0),(1,0),(0,1),(2,0),(0,2)):
        for X in (a,35-a):
            for Y in (b,35-b): px[X,Y]=(0,0,0,0)
    def size(im,s): return im.resize((im.width*32,im.height*32),0).resize((s,s),Image.BOX)
    R=dst+'/res'
    for d,s in dict(ldpi=36,mdpi=48,hdpi=72,xhdpi=96,xxhdpi=144,xxxhdpi=192).items():
        o=f'{R}/mipmap-{d}'; os.makedirs(o,exist_ok=True); size(small,s).save(o+'/ic_launcher.png')
        if d!='ldpi':
            k=s*108//48//n
            for name,im in (('foreground',fg),('background',bg),('monochrome',mono)): im.resize((n*k,n*k),0).save(f'{o}/ic_launcher_{name}.png')
    os.makedirs(dst+'/icons',exist_ok=True)
    for s in (16,32,48,64,128,256): size(small,s).save(f'{dst}/icons/icon_{s}.png')
if __name__=='__main__':
    d=sys.argv[1]; save(corridor(False),d+'/corridor.png'); save(corridor(True),d+'/exit.png'); save(camp(),d+'/camp.png'); icons(d)
