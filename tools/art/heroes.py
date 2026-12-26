"""Raider looks for the six heroes, made from the original spritesheets. Usage: heroes.py <originals> <output>"""
import sys, os, subprocess
from PIL import Image
W, H, FRAMES, TIERS = 12, 15, 21, 7
def rgb(h): return tuple(int(h[i:i+2],16) for i in (0,2,4))
def lum(p): return .3*p[0]+.59*p[1]+.11*p[2]
def ramp(cols, t):
    cols=[rgb(c) for c in cols]; t=max(0,min(.9999,t))*(len(cols)-1); i=int(t); f=t-i
    return tuple(round(cols[i][k]*(1-f)+cols[i+1][k]*f) for k in range(3))+(255,)
CLOTH=['6b635b','9e9286','a59f98','c9c1b9','fbf2e7','f7e6d1']
TRIM=['00134d','001c6c','00468c','0054a6','3d689a','7da3c6','afc2d3']
SKIN=['dcb497','ffdabf','b89778','be7f59','855938','ffba8f','ad693c','734e4d','5f3a34','6c4540','351c15']
#dark to light
HERO={
 'warrior': dict(hair='be390c 97310d dc7937 752b0e c4703a', cloth='3a2418 5c3a24 86592f b07c42 d6a868', trim='3a0c0c 7a1717 b32222 de5a3c', pack='4a3020 7a5230 a87a48'),
 'mage':    dict(hair='e8e8e9 a6abad f3f3f4 6d7477 ced1d2', cloth='1d1436 33235c 4f3a88 7458b4 a68fdc', trim='6e4a10 b07a1a e8b838 ffe88a', pack='3a2c50 6a4a30 9a7a50'),
 'rogue':   dict(hair='85490c ab5e10 623709 b88837 d19b3f', cloth='14181c 262c33 3c454e 5a6670 8494a0', trim='0c2c2c 17504e 2a7d78 58b8ac', pack='20262c 38424a 58656e'),
 'huntress':dict(hair='c8ba23 9e791c e2da5f f9ed43 fcf683', cloth='1c2c16 2f4a22 4a6e30 6e9444 a2c068', trim='3a2210 6a4420 9a6c34 cc9c58', pack='5a3a1c 8a5e2e b88848'),
 'duelist': dict(hair='1f131a 271a23 190e14 0f070b', cloth='2a0a14 551424 8a2036 b83a4c e0787c', trim='6e4a10 b07a1a e8b838 ffe88a', pack='30181c 5a3030 8a5048'),
 'cleric':  dict(hair='582a0f 753b0f 774b0f 8a580f 63400f 411e0f', cloth='6a5c48 9a8a6c c8b890 ece0c0 fffaea', trim='6e4a10 b07a1a e8b838 ffe88a', pack='5a4028 8a6840 c0a070'),
}
def eyes(im, x0, y0):
    for y in range(2,10):
        n=[x for x in range(W) if im.getpixel((x0+x,y0+y))==(0,0,0,255)]
        if len(n)==2 and 1<n[1]-n[0]<=4: return y
    return None
def redraw(name, im):
    d=HERO[name]; out=im.copy()
    hair={rgb(c)+(255,) for c in d['hair'].split()}; skin={rgb(c)+(255,) for c in SKIN}
    cloth={rgb(c)+(255,) for c in CLOTH}; trim={rgb(c)+(255,) for c in TRIM}
    for t in range(TIERS):
        last=5
        for f in range(FRAMES):
            if 8<=f<=12: continue
            x0,y0=f*W,t*H
            e=eyes(im,x0,y0); e=last if e is None else e
            last=e
            get=lambda x,y: im.getpixel((x0+x,y0+y)) if 0<=x<W and 0<=y<H else (0,0,0,0)
            def put(x,y,c): out.putpixel((x0+x,y0+y),c)
            for y in range(H):
                for x in range(W):
                    p=get(x,y)
                    if p[3]==0: continue
                    l=lum(p)/255; r=y-e
                    if t in (1,):
                        if p in cloth and r>=3: put(x,y,ramp(d['cloth'].split(),(l-.35)/.62))
                        elif p in trim: put(x,y,ramp(d['trim'].split(),l/.75))
                    if t==6 and name!='warrior': continue
                    if name=='warrior':
                        if r==-1 and (p in hair or p in skin): put(x,y,ramp('6a1010 a81c1c e04838'.split(),(l-.2)/.6))
                    elif name=='mage':
                        if r<=0 and p in hair: put(x,y,ramp('1d1436 3a2868 5c44a0 8a70cc'.split(),(l-.42)/.55))
                    elif name=='rogue':
                        if r<=1 and p in hair: put(x,y,ramp('10161a 222b32 38444e 52626e'.split(),(l-.2)/.45))
                        if r in (1,2) and p in skin and p!=(0,0,0,255): put(x,y,ramp('0c2c2c 17504e 2a7d78'.split(),(l-.35)/.55))
                    elif name=='huntress':
                        if r==-2 and p in skin: put(x,y,rgb('6a9a3e')+(255,))
                        if r<=-2 and p in hair: put(x,y,ramp('223c18 3a5e26 588638 7cac4c'.split(),(l-.45)/.45))
                    elif name=='duelist':
                        if r in (-2,-3) and p in hair: put(x,y,ramp('7a1420 a81c2c d84048'.split(),(l-.03)/.09))
                    elif name=='cleric':
                        if r<=-2 and p in hair: put(x,y,ramp('b0a488 dcd2b4 f6f0dc fffff4'.split(),(l-.2)/.16))
                        if r==-1 and p in hair: put(x,y,ramp('a87018 e0b030 ffe070'.split(),(l-.2)/.16))
            #a pack on the back, behind everything else
            pack=[rgb(c)+(255,) for c in d['pack'].split()]
            shape={3:'.21',4:'221',5:'110',6:'110',7:'000'}
            for r,row in shape.items():
                for x,c in enumerate(row):
                    y=e+r
                    if c!='.' and y<H-2 and get(x,y)[3]==0: put(x,y,pack[int(c)])
    return out
if __name__=='__main__':
    src,dst=sys.argv[1:3]
    for n in HERO: redraw(n,Image.open(f'{src}/{n}.png').convert('RGBA')).save(f'{dst}/{n}.png')
