"""Generate the paper, the hand-painted crossed-out envelope and the union uniform. Requires Pillow."""
from pathlib import Path
from PIL import Image, ImageDraw

base = Path(__file__).resolve().parents[1]/'src/main/resources/assets/unsolicited_advice/textures'

def save(image, name):
    path = base/(name+'.png')
    path.parent.mkdir(parents=True, exist_ok=True)
    image.save(path)

sheet = Image.new('RGBA', (16,16))
d = ImageDraw.Draw(sheet)
d.rectangle((2,1,13,14),'#ffffff',outline='#382839')
d.rectangle((3,13,12,13),'#bfbfbf')
d.rectangle((12,2,12,12),'#cecece')
d.rectangle((4,3,11,4),'#3c2938')
for y,w in [(6,8),(8,6),(10,4),(11,3)]: d.line((4,y,3+w,y),'#584458')
d.rectangle((9,9,11,11),'#ad3640')
save(sheet,'item/circular')

sign = Image.new('RGBA',(16,16),'#754126')
d = ImageDraw.Draw(sign)
d.rectangle((0,0,15,11),'#cf9553',outline='#432c25')
d.line((1,1,14,1),'#efc675')
d.rectangle((3,3,12,9),'#fff6c9',outline='#332838')
d.line([(3,3),(7,7),(8,7),(12,3)],'#684039')
d.line((2,10,13,2),'#991725',width=2)
d.line((2,9,12,2),'#ed3732')
save(sign,'block/no_soliciting')

# Villager model UVs. Mustard waistcoat, navy double-breasted coat, red cap and stamp satchel.
skin = Image.new('RGBA',(64,64))
d = ImageDraw.Draw(skin)
def rect(x,y,w,h,c): d.rectangle((x,y,x+w-1,y+h-1),c)
navy, trim, gold, red, shade, face = '#203250','#314877','#f7b936','#b32b34','#79202f','#b57556'
rect(0,0,32,18,face); rect(0,8,32,2,'#613632'); rect(8,11,8,1,'#422634')
for x in [9,13]:
    rect(x,12,2,1,'#fff6dd'); rect(x,13,2,1,'#5a392e'); rect(x+int(x==9),12,1,1,navy)
rect(24,0,8,6,'#9a5541'); rect(26,2,2,3,'#cd8660')
rect(32,0,32,10,red); rect(32,8,32,1,shade); rect(32,9,32,1,navy); rect(43,6,2,3,gold)
rect(0,22,16,20,navy); rect(0,37,16,5,'#432735'); rect(16,20,28,18,trim)
# Mirrored 4×8×4 sleeve cuboids share (44,22); the crossed-arm strip below is separate.
rect(44,22,16,12,trim); rect(44,31,16,2,navy); rect(44,33,16,1,gold)
rect(0,44,32,20,navy); rect(0,61,32,2,trim); rect(8,50,8,10,trim)
rect(10,50,4,10,gold); rect(11,50,2,10,navy); rect(0,58,32,1,'#7a4831')
for y in [52,55,58]: rect(11,y,1,1,gold)
rect(40,38,24,26,trim); rect(40,47,24,2,navy); rect(40,49,24,1,gold)
rect(44,50,9,4,face); rect(41,51,4,4,'#fff1bb'); rect(43,52,1,1,red)
save(skin,'entity/representative')
