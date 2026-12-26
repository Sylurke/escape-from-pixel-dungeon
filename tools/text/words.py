"""Replaces the usual words of fantasy games in the original English and Polish texts: potions, scrolls, wands and so on.
Meant to be run once, on texts of a new version of the original game. Usage: words.py <messages folder>"""
import re, sys, glob
PL={}
def add(old,new): PL.update(zip(old.split(),new.split())); assert len(old.split())==len(new.split()),old
add('mikstura mikstury miksturze miksturę miksturą mikstur miksturom miksturami miksturach','nalewka nalewki nalewce nalewkę nalewką nalewek nalewkom nalewkami nalewkach')
add('różdżka różdżki różdżce różdżkę różdżką różdżek różdżkom różdżkami różdżkach','latarka latarki latarce latarkę latarką latarek latarkom latarkami latarkach')
add('zwój zwoju zwojowi zwojem zwoje zwojów zwojom zwojami zwojach','wydruk wydruku wydrukowi wydrukiem wydruki wydruków wydrukom wydrukami wydrukach')
add('pierścień pierścienia pierścieniowi pierścieniem pierścieniu pierścienie pierścieni pierścieniom pierścieniami pierścieniach','zegarek zegarka zegarkowi zegarkiem zegarku zegarki zegarków zegarkom zegarkami zegarkach')
add('kostur kostura kosturowi kosturem kosturze kostury kosturów','reflektor reflektora reflektorowi reflektorem reflektorze reflektory reflektorów')
add('artefakt artefaktu artefaktowi artefaktem artefakcie artefakty artefaktów artefaktom artefaktami artefaktach','gadżet gadżetu gadżetowi gadżetem gadżecie gadżety gadżetów gadżetom gadżetami gadżetach')
add('relikt reliktu reliktowi reliktem relikcie relikty reliktów reliktom reliktami reliktach','brelok breloka brelokowi brelokiem breloku breloki breloków brelokom brelokami brelokach')
add('eliksir eliksiru eliksirowi eliksirem eliksirze eliksiry eliksirów eliksirom eliksirami eliksirach','bimber bimbru bimbrowi bimbrem bimbrze bimbry bimbrów bimbrom bimbrami bimbrach')
add('bukłak bukłaka bukłakowi bukłakiem bukłaku bukłaki','bidon bidonu bidonowi bidonem bidonie bidony')
add('rylec rylca rylcem rylce rylców','grawer grawera grawerem grawery grawerów')
add('opończa opończy opończę opończą','peleryna peleryny pelerynę peleryną')
STONE=dict(zip('kamień kamienia kamieniowi kamieniem kamieniu kamienie kamieni kamieniom kamieniami kamieniach'.split(),'kapsel kapsla kapslowi kapslem kapslu kapsle kapsli kapslom kapslami kapslach'.split()))
EN=dict(potion='tonic',potions='tonics',scroll='printout',scrolls='printouts',wand='flashlight',wands='flashlights',staff='floodlight',staffs='floodlights',ring='smartwatch',rings='smartwatches',
 artifact='gadget',artifacts='gadgets',trinket='keychain',trinkets='keychains',elixir='moonshine',elixirs='moonshines',runestone='bottle cap',runestones='bottle caps',ankh='defibrillator',ankhs='defibrillators',waterskin='canteen')
L='A-Za-zżźćńółęąśŻŹĆĄŚĘŁÓŃ'
def like(new,old): return new.upper() if old.isupper() and len(old)>1 else new[0].upper()+new[1:] if old[0].isupper() else new
def swap(words,text):
    return re.sub('(?<!['+L+"$.])("+'|'.join(sorted(map(re.escape,words),key=len,reverse=True))+')(?!['+L+'])',lambda m: like(words[m[1].lower()],m[1]),text,flags=re.I)
def polish(k,t):
    t=re.sub('(?<!['+L+'])('+'|'.join(STONE)+r') runiczn\w+',lambda m: like(STONE[m[1].lower()],m[1]),t,flags=re.I)
    if k.startswith('items.stones.'): t=swap(STONE,t)
    t=re.sub(r'magiczn(\w+) ryl',r'elektryczn\1 ryl',t)
    return swap(PL,t)
def english(k,t):
    if k.startswith('items.stones.'): t=swap(dict(stone='cap',stones='caps'),t)
    t=re.sub(r'\bstone of (?=[a-z])','cap of ',t)
    for a,b in (('arcane stylus','electric engraver'),('arcane styli','electric engravers')): t=swap({a:b},t)
    t=re.sub(r'\b([Aa])n (_?)(?=(artifact|elixir|ankh)\b)',r'\1 \2',t)
    t=swap(EN,t)
    return re.sub(r'\b([Aa]) (_?)(?=electric engraver)',r'\1n \2',t)
if __name__=='__main__':
    n=0
    for f in glob.glob(sys.argv[1]+'/*/*.properties'):
        name=f.split('/')[-1][:-11]
        #texts in custom are written for this game already
        if '/custom/' in f or ('_' in name and not name.endswith('_pl')): continue
        out=[]
        for line in open(f,encoding='utf8'):
            if '=' in line and not line.startswith('#'):
                k,t=line.split('=',1); new=(polish if name.endswith('_pl') else english)(k,t); n+=new!=t; line=k+'='+new
            out.append(line)
        open(f,'w',encoding='utf8').write(''.join(out))
    print(n,'texts changed')
