"""The sealed parcel of delivery contracts. Usage: parcel.py <items_custom.png, changed in place>"""
import sys
from PIL import Image, ImageDraw
OUT=(26,20,26,255)
def draw(path):
    im=Image.open(path).convert('RGBA'); cell=Image.new('RGBA',(16,16)); d=ImageDraw.Draw(cell)
    d.polygon([(1,5),(4,2),(14,2),(14,11),(11,14),(1,14)],fill=OUT)
    d.rectangle((2,6,10,13),fill=(176,128,78,255))                                   #front
    d.polygon([(2,5),(4,3),(13,3),(11,5)],fill=(214,170,112,255))                    #top
    d.polygon([(11,6),(13,4),(13,10),(11,13)],fill=(128,88,52,255))                  #side
    d.line((6,6,6,13),fill=(200,50,50,255),width=2); d.line((7,5,9,3),fill=(224,80,70,255),width=2)
    d.line((2,9,10,9),fill=(200,50,50,255)); d.line((11,9,13,7),fill=(150,36,40,255))
    d.rectangle((2,7,4,8),fill=(236,226,200,255))                                    #label
    d.ellipse((5,7,8,10),fill=(232,190,70,255)); d.point((6,8),fill=(255,240,160,255))  #seal
    #the sheet of custom items is 16 to a row
    im.paste(cell,(2*16,16)); im.save(path)
draw(sys.argv[1])
