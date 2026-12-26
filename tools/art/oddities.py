"""Items, enemies and things to meet that only this version has. Also what the usual enemies and floors look like now. Usage: oddities.py <originals> <assets folder>"""
import sys, colorsys
from PIL import Image, ImageDraw
def rgb(h): return tuple(int(h[i:i+2],16) for i in (0,2,4))+(255,)
OUT=(39,37,48,255)
def draw(rows,pal,w=16,h=16,ox=0,oy=0):
    c=Image.new('RGBA',(w,h))
    for y,r in enumerate(rows):
        for x,ch in enumerate(r):
            if ch in pal and 0<=x+ox<w and 0<=y+oy<h: c.putpixel((x+ox,y+oy),rgb(pal[ch]))
    return c
def outlined(c):
    o=c.copy()
    for y in range(c.height):
        for x in range(c.width):
            if c.getpixel((x,y))[3]==0 and any(0<=x+a<c.width and 0<=y+b<c.height and c.getpixel((x+a,y+b))[3] for a,b in ((1,0),(-1,0),(0,1),(0,-1))): o.putpixel((x,y),OUT)
    return o
P=dict(k='272530',w='f0ece0',W='c4c0b4',g='8a8e98',G='5c606c',r='c83c34',R='8a2430',o='e08a3a',y='f0c848',Y='b08828',b='4a86b4',B='2c5478',n='8a5a36',N='5a3824',t='c08a56',e='7ac24a',E='3e7a34',p='e88aa0',c='8ae0d4',m='a05a2c',M='6e3a1e',s='e8b890')
ITEMS=[
 #tape
 ['','','','....gGGGg','..gGgggggGg','.gGgGGGGGgGg','.GgGg...gGgG','.GgG.....GgG','.GgG.....GgG','.GgGg...gGgGg','.gGgGGGGGgGgg','..gGgggggGgggW','....gGGGggggW'],
 #glue
 ['','.......r','......rr','......rr','.....yyy','....yyyyy','....ywwwyy','...yywrwyy','...ywwrwwy','...ywrrrwy','...ywwrwwy','...yywrwyy','...yyyyyyy','...YYYYYYY'],
 #golden wrench
 ['','..........y..y','.........yy..yy','.........yy..yY','.........yyyyyY','..........yyyY','.........yyyY','........yyyY','.......yyyY','......yyyY','....yyyyY','...yyyyyY','..yy..yyY','..yy..yY','...y..Y'],
 #protective scroll
 ['','...ssssssssss','..tssssssssss','..tnswwwwwwwss','...twwbbbbbwwt','...twwbccbbwwt','...twwbcbbbwwt','...twwbbbbBwwt','...twwwbbBwwwt','...twwwwBwwwwt','...twwwwwwwwwt','..tsssssssssst','..tnnssssssssn','...ttttttttttt'],
 #poop on a stick
 ['.........m','........mm.','.......mtmm','......mmmmm','.....mtmmmmm','.....mmmmmmM','....mtmmmmmmM','....mwkmwkmMM','....mmmmmmmMM','.....MMnMMMM','......nN','.....nN','....nN','...nN','..nN'],
 #frying pan
 ['','.......GGGGG','.....GGgggggGG','.....GggwgggGG','....GggwggggggG','....GgwgggggggG','....GgggggggggG','....GgggggggggG','.....GggggggGG','.....GGgggggGG','....nNGGGGGG','...nN','..nN','.nN'],
 #plunger
 ['...........t','..........tn','.........tn','........tn','.......tn','......tn','.....tn','...rrn','..rrrrr','.rrwrrrR','.rwrrrrrR','.rrrrrrrR','..rrrrrRR','...RRRR'],
 #car door
 ['','.....cccccc','....cbbbbbcr','...cbbwbbbcr','..cbbwbbbbcr','..rrrrrrrrrr','..rrrrrrrrrr','..rrrrrrwwrr','..rrrrrrrrrr','..rRrrrrrrRr','..rrrrrrrrrr','..rRRrrrrRRr','..RRRRRRRRRR'],
 #stop sign
 ['.....rrrrrr','....rwwwwwwr','...rwrrrrrrwr','...rwwrwrwrwr','...rwrwwwwrwr','...rwrrrrrrwr','...rwrwwwrrwr','....rwwwwwwr','.....rrrrrr','.......gG','.......gG','.......gG','.......gG','.......gG','.......gG'],
 #chainsaw
 ['','.............w','...........wgg','..........wggw','.........wggw','........wggw','.......wggw','..ooo.wggw','.oooooggw','.oOooooo','ooooooo','okkoooo','okkkooR','ooooooR','.RRRRR'],
 #mystery can
 ['','','....WWWWWW','...WggggggW','...WWWWWWWW','...ggwwwwGG','...gwwkkwwG','...gwkwwkwG','...gwwwkwwG','...gwwwkwwG','...gwwwwwwG','...gggkwGGG','...gGGGGGGG','....GGGGGG'],
 #noodles
 ['.........N.N','........N.N','.......N.N','...ywyNyNwyy','..ywywyyywywy','..rrrrrrrrrrr','..rwwwwwwwwwr','..rrrrrrrrrrr','...rrryyyrrr','...rryrryrrr','...rrryyrrrr','....rrrrrrr','....RRRRRRR'],
 #stale bar
 ['','','...........oo','..........onno','.........onnNo','........rrnNo','.......rrrro','......rwwrr','.....rwwrr','....rwwrr','...rrrrr','..Rrrrr','..RRrr','...RR'],
 #moonshine
 ['......nn','......tn','.....wwww','......cc','......cc','.....cccc','....ccwccc','...cwcccccc','...cwwwwwwc','...cwkwwkwc','...cwwkkwwc','...cwkwwkwc','...cwwwwwwc','...ccccccbb','....bbbbbb'],
 #toilet paper
 ['','....wwwwwww','...wwWWWWWww','..wwWnnnnWwwW','..wWnNNNNnWwW','..wwWnnnnWwwW','..wwwWWWWwwwW','..wwwwwwwwwwW','..wWwwWwwWwwW','..wwwwwwwwwwW','..wwwwwwwwwwW','..wwWwwWwwwW','..wwwwwwwWW','..wwww','..w.ww'],
 #sealed envelope
 ['','','','.wwwwwwwwwwwww','.wWwwwwwwwwwWw','.wwWwwwwwwwWww','.wwwWwwwwwWwww','.wwwwWwwwWwwww','.wwwwwWrWwwwww','.wwwwwrrrwwwww','.wwwWwwRwwWwww','.wwWwwwwwwwWww','.wWwwwwwwwwwWw','.WWWWWWWWWWWWW'],
 #rubber duck
 ['','.....yyyy','....yywyyy','....yykyyy','..oooyyyyy','...ooyyyy','.....yyyy....y','....yyyyyyy.yy','...yyyyyyyyyyy','..yyyyYYYYyyyy','..yyyyyyYyyyyY','..yyyyyyyyyyyY','...yyyyyyyyyY','....YYYYYYYY'],
 #smelly sock
 ['.e........e','..e..rrrrr','.e...wwwww..e','.....rrrrr.e','.....wwwww..e','.....wwwww','.....wwWww','....wwwwWw','...wwwwwWw','..wwwwewww','.wwwewwwW','.wwwwwwW','.rrwwwW','.rrrWW'],
]
P['O']='a85a20'
def items():
    im=Image.new('RGBA',(256,256))
    for i,r in enumerate(ITEMS): im.paste(outlined(draw(r,P)),((i%16)*16,(i//16)*16))
    return im
# *** things to meet, 16x20, two frames each ***
def frame(): 
    im=Image.new('RGBA',(16,20)); return im,ImageDraw.Draw(im)
def c(h): return rgb(P[h] if len(h)==1 else h)
def base(d,x0,x1): d.line((x0,19,x1,19),fill=(0,0,0,90))
def vending(f):
    im,d=frame(); d.rectangle((2,1,13,18),fill=c('r'),outline=OUT); d.rectangle((4,3,9,13),fill=c('27343c'),outline=OUT)
    for i in range(3):
        for j in range(3): d.line((5+i*2,5+j*3,5+i*2,6+j*3),fill=c('yce'[(i+j+f)%3]))
    d.rectangle((11,4,12,6),fill=c('e' if f else 'c')); d.point([(11,9),(12,9),(11,11)],fill=c('w')); d.rectangle((5,15,10,16),fill=OUT); d.line((3,2,3,17),fill=c('e06a58')); base(d,3,13); return im
def toilet(f):
    im,d=frame(); d.rectangle((2,3,13,18),fill=c('b'),outline=OUT); d.rectangle((1,1,14,3),fill=c('w'),outline=OUT); d.rectangle((4,5,11,18),fill=c('3a6c94'),outline=OUT)
    d.line((6,7,9,7),fill=OUT); d.line((6,9,9,9),fill=OUT); d.rectangle((10,11,10,12),fill=c('r' if f else 'e')); d.point([(7,13),(8,13),(7,14),(8,14)],fill=c('w')); d.point([(3+f,0),(12-f,0)],fill=c('e')); base(d,2,13); return im
def locker(f):
    im,d=frame(); d.rectangle((1,2,14,18),fill=c('y'),outline=OUT); d.rectangle((2,3,13,3),fill=c('ffe88a'))
    for x in (2,11):
        for y in (5,8,11,14): d.rectangle((x,y,x+2,y+1),fill=c('g')); d.line((x,y+2,x+2,y+2),fill=c('G'))
    d.rectangle((6,5,9,9),fill=c('27343c'),outline=OUT); d.point([(7,6+f),(8,6+f),(7,8)],fill=c('c')); d.rectangle((6,11,9,13),fill=c('w')); d.point([(6,12),(8,12)],fill=OUT); d.rectangle((6,15,9,16),fill=c('t')); d.point((7,15),fill=c('n')); base(d,2,13); return im
def fridge(f):
    im,d=frame(); d.rectangle((3,1,12,18),fill=c('d8e0dc'),outline=OUT); d.line((3,7,12,7),fill=OUT); d.line((4,2,4,17),fill=c('ffffff')); d.line((10,3,10,5),fill=c('G')); d.line((10,9,10,13),fill=c('G'))
    d.point([(6,3),(7,11),(5,14),(6,14)],fill=c('m')); d.rectangle((6,10,7,11),fill=c('y')); d.point([(2,17-f),(13,15+f),(1,14+f)],fill=c('e')); base(d,3,13); return im
def radio(f):
    im,d=frame(); d.rectangle((2,12,13,18),fill=c('n'),outline=OUT); d.rectangle((1,6,12,12),fill=c('E'),outline=OUT); d.rectangle((3,8,6,10),fill=c('27343c')); d.rectangle((8,8,8,8),fill=c('r' if f else 'R')); d.rectangle((10,8,10,10),fill=c('w'))
    d.line((11,6,14,0),fill=c('g')); 
    if f: d.arc((9,-3,17,5),90,200,fill=c('y'))
    d.rectangle((3,14,6,16),fill=c('N')); base(d,2,13); return im
def gnome(f):
    im,d=frame(); d.rectangle((3,15,12,18),fill=c('g'),outline=OUT); d.polygon([(8,0),(4,6),(11,6)],fill=c('r'),outline=OUT); d.rectangle((5,6,10,8),fill=c('s')); d.point([(6,7),(9,7)],fill=OUT); d.polygon([(4,8),(11,8),(8,13)],fill=c('w')); d.rectangle((4,11,11,14),fill=c('b')); d.polygon([(5,8),(10,8),(8,13)],fill=c('w'))
    d.rectangle((3,11,3,13),fill=c('b')); d.rectangle((12,11,12,13),fill=c('b')); d.rectangle((1,16,1,18),fill=c('w')); d.point((1,15-f%1),fill=c('y')); d.rectangle((14,16,14,18),fill=c('w')); d.point((14,15),fill=c('o' if f else 'y')); d.point((1,14 if f else 15),fill=c('y')); base(d,2,13); return im
def traveler(f):
    im,d=frame(); y=f
    d.rectangle((3,13,12,17),fill=c('7a5a3a'),outline=OUT); d.rectangle((4,16,14,18),fill=c('3e4658'),outline=OUT); d.rectangle((13,16,15,18),fill=c('N')); d.rectangle((4,5+y,10,11+y),fill=c('s'),outline=OUT); d.rectangle((4,4+y,10,6+y),fill=c('w')); d.point((9,5+y),fill=c('r')); d.point([(7,8+y),(9,8+y)],fill=OUT); d.rectangle((5,12+y,9,14),fill=c('e08a3a')); d.rectangle((0,11,3,18),fill=c('E'),outline=OUT); d.line((11,16,12,16),fill=c('r')); base(d,1,15); return im
def oddities():
    im=Image.new('RGBA',(32,140))
    for r,fn in enumerate((vending,toilet,locker,fridge,radio,gnome,traveler)):
        for f in (0,1): im.paste(fn(f),(16*f,20*r))
    return im
# *** a pigeon with wings up and down, an attack, and a fall, 15x15 ***
PIGEON=[
 ['','','.v.........v','.vv.......vv','.vGv.....vGv','..vGv.GG.vGv','..vGGgGGgGGv','...vgrGGrgv','....gGGGGg','....geooeg','.....gggg','.....VggV','......VV','.....o..o'],
 ['','','','','......GG','.....GGGG','....grGGrg','..vvgGGGGgvv','.vGGgeooegGGv','vGGvgggggg.vGGv'[:15],'vGv..VggV..vGv','vv....VV....vv','.....o..o'],
 ['','.vv.......vv','.vGv.....vGv','..vGv.GG.vGv','..vGGrGGrGGv','...vGGGGGGv','....gGooGg','....geyyeg','....gg..gg','.....gwwg','......ww','.....o..o'],
 ['','','','......GG','.....GGGG','....rGGGGr','..vvGGooGGvv','.vGGgeyyegGGv','.vGvgg..ggvGv','.vv..gwwg..vv','......ww','.....owwo','......w'],
 ['','','','','....v...v','...vGv.vGv','....GGGGG','...gkGGkGg','...gGooGGg','....gggVg','.....VV'],
 ['','','','','','','','...v....v','..vGGGGGvv','.vgkGGkGGGv','..ggooGgVv','...gggVV'],
 ['','','','','','','','','','.....w','...gGGg.v','.vGkGkGGVv','.vgoogVVv'],
]
def pigeon():
    im=Image.new('RGBA',(128,16)); pal=dict(P,v='4a4e60',V='34384a',G='8088a0',g='646a84',e='5ec07a',r='ff5030')
    for i,r in enumerate(PIGEON): im.paste(draw(r,pal,15,15),(15*i,0))
    return im
# *** enemies, made from the original ones: their shapes stay, colors change ***
def recolor(im,fn):
    im=im.convert('RGBA'); px=im.load()
    for y in range(im.height):
        for x in range(im.width):
            if px[x,y][3]:
                r,g,b,a=px[x,y]; h,s,v=colorsys.rgb_to_hsv(r/255,g/255,b/255); q=fn(h,s,v,x,y)
                if q: 
                    if len(q)==3: q=tuple(int(max(0,min(1,w))*255) for w in colorsys.hsv_to_rgb(*q))
                    px[x,y]=tuple(int(w) for w in q[:3])+(a,)
    return im
def ramp(cols,v): cs=[rgb(k) for k in cols.split()]; return cs[max(0,min(len(cs)-1,int(v*len(cs))))]
def frames(im,w,h,n,fn):
    for i in range(n): 
        x=(i%(im.width//w))*w; y=(i//(im.width//w))*h; cell=im.crop((x,y,x+w,y+h))
        if cell.getbbox(): fn(cell,i); im.paste(cell,(x,y))
    return im
def monsters(src,dst):
    def o(n,h=None):
        im=Image.open(f'{src}/{n}.png').convert('RGBA')
        #the sheet keeps its size, as frames of the original sprites are parts of it
        if h: im.paste((0,0,0,0),(0,h,im.width,im.height))
        return im
    def dump(im,n): im.save(f'{dst}/{n}.png')
    red=lambda h,s: s>.6 and (h<.04 or h>.95)
    dump(pigeon(),'mutant_pigeon')
    dump(recolor(o('thief',13),lambda h,s,v,x,y: None if v<.16 else ramp('2e2a26 5a4a32 8a6c3e b8925a e0c088',v) if y%13>5 else ramp('26302a 3e5a44 6a8a5e c8b890 f0d8a8',v)),'scavenger')
    dump(recolor(o('dm100',14),lambda h,s,v,x,y: (.3,.65,min(1,v*1.05)) if s<.35 else (.08,.9,v)),'mower')
    dump(recolor(o('statue',15),lambda h,s,v,x,y: ramp('3a2c30 8a6a5e c89c84 ecc8a8 f8e4cc',v*1.15) if (y%15)<8 else ramp('2c2038 5c3260 8e4a86 c070aa e8a0c8',v*1.15)),'mannequin')
    glow=lambda h,s,v,x,y: ramp('14240e 2e5a1c 5ea02a a0e040 e8ff9a',v*1.2)
    dump(recolor(o('ghoul',14),glow),'glowing')
    dump(recolor(o('rat',15),lambda h,s,v,x,y: (.96,.45,min(1,v*1.15)) if s>.25 and v>.55 else ramp('2a1c20 5a3a34 86584a b07a60 d8a888',v*1.1)),'fat_rat')
    dump(recolor(o('guard'),lambda h,s,v,x,y: (.6,.55,v*.95) if s<.3 else (.03,.75,v)),'warden')
    dump(recolor(o('dm200',36),lambda h,s,v,x,y: (.02,.78,min(1,v*1.05)) if s<.3 else (.14,.9,min(1,v*1.2))),'mower3000')
    dump(recolor(o('warlock'),lambda h,s,v,x,y: ramp('16161e 2a2c3c 464a60 e8e4dc ffffff',v) if y<9 else ramp('16161e 262838 3a3e54 b83038 e8e4dc',v)),'manager')
def wasteland(src,dst):
    """The usual enemies after the end of the world. Only their first rows, others belong to rare kinds."""
    def do(n,h,fn):
        im=Image.open(f'{src}/{n}.png').convert('RGBA'); top=recolor(im.crop((0,0,im.width,h)),fn); im.paste(top,(0,0)); im.save(f'{dst}/{n}.png')
    do('rat',15,lambda h,s,v,x,y: ramp('2a2622 4a443a 6c6656 8e8c74 b6b494',v*1.15) if s<.5 and v<.75 else (.27,.75,1) if v>.8 and s>.5 else (h,s,v))
    do('snake',11,lambda h,s,v,x,y: (.80,.55,v*.9) if .2<h<.4 else (.13,.55,v) if .1<h<.2 else None)
    do('gnoll',15,lambda h,s,v,x,y: ramp('2a2420 4a3c34 6e5644 94785a',v) if s>.45 and y%15>7 else (.07,.35,v*.85) if s>.45 else (.3,.35,v*.8) if y%15>7 else None)
    do('crab',16,lambda h,s,v,x,y: (.09,.55,v*.85) if h>.9 or h<.05 else (.27,.8,v) if .1<h<.2 else None)
    do('slime',12,lambda h,s,v,x,y: (.21,.85,min(1,v*1.25)))
    do('skeleton',15,lambda h,s,v,x,y: (.09,.20,v*.95) if y%15<8 else ((.09,.80,min(1,v*1.0)) if v>.45 else (.09,.8,v)))
    do('brute',16,lambda h,s,v,x,y: (.13,.75,min(1,v*1.7)) if s<.12 and y<9 else None)
    do('monk',14,lambda h,s,v,x,y: (.93,.55,v) if s>.5 and y>7 else None)
    do('golem',16,lambda h,s,v,x,y: (.57,.30,min(1,v*1.9)) if s<.5 else (.0,.9,1))
    do('succubus',15,lambda h,s,v,x,y: (.33,.75,v) if .5<h<.7 else None)
    do('eye',18,lambda h,s,v,x,y: (.24,.60,min(1,v*1.15)) if .65<h<.9 else None)
def tiles(src,dst):
    def sign(im,x,y,rows,pal): im.alpha_composite(draw(rows,pal,16,16),(x,y))
    def tint(im,fn): return recolor(im,lambda h,s,v,x,y: None if (48<=y<64 and x>=128) or (112<=y<128 and x<128) or (224<=y<240 and x<128) else fn(h,s,v))
    #things to paint on the walls, and to leave on the floor
    PAL=dict(P,q='1c1a20',z='b8ff5a')
    NUKE=['','','...qqqqqqqqqq','...qyyyyyyyyq','...qyqqyyqqyq','...qyqqyyqqyq','...qyyyqqyyyq','...qyyyqqyyyq','...qyyyyyyyyq','...qyyqqqqyyq','...qyyyqqyyyq','...qqqqqqqqqq']
    HAZ=['','','...qqqqqqqqqq','...qyyqqyyqqq','...qyqqyyqqyq','...qqqyyqqyyq','...qwwwwwwwwq','...qwrwrrwrwq','...qwwwwwwwwq','...qqqqqqqqqq']
    SALE=['','','..qqqqqqqqqqqq','..qrrrrrrrrrrq','..qrwrwwrwrwrq','..qrrwrwrrwrrq','..qrwrrwrwrwrq','..qrrrrrrrrrrq','..qyyyyyyyyyyq','..qqqqqqqqqqqq']
    WANTED=['','','....qqqqqqqq','....qttttttq','....qrrrrrrq','....qtsssstq','....qtqssqtq','....qtssss tq'.replace(' ',''),'....qttsstTq'.replace('T','t'),'....qNNNNNNq','....qttttttq','....qqqqqqqq']
    GRAF=['','','','.......e..ee','..ee..eze.ez','.ez.e.e.e.e','.e..eeezeeze','.ez...e.e.ze','..ee..e.e..e','...z.....z','...z','...e']
    TRASH1=['','','','','..ww','.wWWw....r','.wwWw...rrR','..ww....rrR','.........R','','....y','...yyY......g','....Y......gG','','']
    TRASH2=['','...G','..GgG','...G.......w','..........wWw','.........wwWw','..........ww','','.....r','....rwr','....rrr','.....R....N','.........Nn']
    todo=dict(sewers=(lambda h,s,v: (.22,.16,v*.90) if s<.15 and v>.35 else (.24,.30,v*.95) if s<.3 else None,GRAF,1),
              prison=(lambda h,s,v: (.42,.13,v*.92) if .08<h<.2 and s<.35 else None,WANTED,0),
              caves =(lambda h,s,v: (.06,.34,v*.95) if s<.2 and v>.18 else None,HAZ,1),
              city  =(lambda h,s,v: (.52,.10,min(1,v*1.02)) if h<.12 and s<.35 else (.07,.12,v*1.1) if .5<h<.95 and v<.5 else None,SALE,1),
              halls =(lambda h,s,v: (.26,.85,min(1,v*1.25)) if (h<.09 or h>.93) and s>.6 and v>.3 else (.55,.10,v*1.1) if s<.45 else None,NUKE,0))
    for n,(fn,art,every) in todo.items():
        im=tint(Image.open(f'{src}/tiles_{n}.png').convert('RGBA'),fn)
        im.alpha_composite(draw(TRASH1,PAL),(16,0)); im.alpha_composite(draw(TRASH2,PAL),(112,0))
        for x,y in [(16,48),(80,48)]+[(64+16*i,80+16*j) for i in range(4) for j in range(2)]:
            if every and (x//16+y//16)%2: continue
            #glass windows and the like make room for it
            if n in ('halls','prison') : 
                plain=im.crop((x-16 if y==48 else x-64,y,x if y==48 else x-48,y+16)); im.paste(plain,(x,y))
            sign(im,x,y,art,PAL)
        im.save(f'{dst}/tiles_{n}.png')
    water=lambda f: lambda h,s,v,x,y: f(v)
    for i,f in enumerate((lambda v:(.27,.62,v*.95),lambda v:(.45,.45,v*.9),lambda v:(.09,.65,v*.9),lambda v:(.50,.45,v),lambda v:(.24,.9,min(1,v*1.15)))): recolor(Image.open(f'{src}/water{i}.png'),water(f)).save(f'{dst}/water{i}.png')
if __name__=='__main__':
    s,d=sys.argv[1:3]; items().save(d+'/custom/items_custom.png'); oddities().save(d+'/sprites/oddities.png'); monsters(s+'/sprites',d+'/sprites'); wasteland(s+'/sprites',d+'/sprites'); tiles(s+'/environment',d+'/environment')
