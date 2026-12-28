"""Pictures for the page in the app store. Usage: store.py <assets> <output folder>"""
import sys, os
from PIL import Image
from title import icon, doorway, paint
from scenes import corridor

def big_icon():
    n=54; im=icon(n); fg=Image.new('RGBA',(n,n)); w,h=26,34; doorway(fg,(n-w)//2,(n-h)//2,w,h)
    im.alpha_composite(fg); im=im.crop((9,9,45,45))
    return im.resize((36*32,36*32),0).resize((512,512),Image.BOX)

def feature(assets):
    """1024x500, drawn at a quarter of that"""
    w,h=256,125; im=Image.new('RGBA',(w,h),(12,10,16,255))
    hall=corridor(True); n=hall.width; floor=n//2+40
    im.paste(hall.crop((n//2-w//2,floor-h+14,n//2+w//2,floor+14)),(0,0))
    #the logo is easier to read on something darker
    for y in range(66):
        for x in range(w):
            r,g,b,_=im.getpixel((x,y)); k=.45+.55*max(0,(y-46)/20); im.putpixel((x,y),(int(r*k),int(g*k),int(b*k),255))
    logo,glow=paint((240,57),[('ESCAPE FROM',3,1,2,None),('PIXEL DEPTHSO',25,2,2,12)],9)
    im.alpha_composite(logo,(8,3))
    classes=['warrior','mage','rogue','huntress','duelist','cleric']
    for i,c in enumerate(classes):
        #the row of heavier armour, standing
        hero=Image.open(f'{assets}/sprites/{c}.png').convert('RGBA').crop((0,15*3,12,15*4))
        side=i-2.5
        if side>0: hero=hero.transpose(Image.FLIP_LEFT_RIGHT)
        im.alpha_composite(hero,(round(w/2+side*24+(-6 if side<0 else 6)-6),round(floor-(floor-h+14)-13+abs(side)*2)))
    return im.convert('RGB').resize((1024,500),0)

if __name__=='__main__':
    assets,out=sys.argv[1:3]; os.makedirs(out,exist_ok=True)
    big_icon().save(out+'/icon.png'); feature(assets).save(out+'/featureGraphic.png')
