"""Generates the Frostbite variant skins from the zombie variants and vanilla frostbite.png."""
import random
"""Helpers for 64x64 humanoid skin UVs and frostbite conversion."""
import colorsys, random
from PIL import Image
import sys, os
# usage: python3 tools/make_frostbite_skins.py <vanilla assets/minecraft/textures dir>
T=os.path.join(sys.argv[1] if len(sys.argv)>1 else 'vanilla-textures','entity/zombie/')
ROOT=os.path.join(os.path.dirname(os.path.abspath(__file__)),'..','common/src/main/resources/assets/moremobvariants/textures/entity/')
R=os.path.join(ROOT,'zombie/')
ZOMBIE=Image.open(T+'zombie.png').convert('RGBA')
FROST=Image.open(T+'frostbite.png').convert('RGBA')

def box_faces(ox,oy,w,h,d):
    """UV rects of a cube part (x,y,w,h) keyed by face."""
    return {'top':(ox+d,oy,w,d),'bottom':(ox+d+w,oy,w,d),
            'right':(ox,oy+d,d,h),'front':(ox+d,oy+d,w,h),
            'left':(ox+d+w,oy+d,d,h),'back':(ox+2*d+w,oy+d,w,h)}
HEAD=box_faces(0,0,8,8,8); HAT=box_faces(32,0,8,8,8)
RLEG=box_faces(0,16,4,12,4); BODY=box_faces(16,16,8,12,4); RARM=box_faces(40,16,4,12,4)
LLEG=box_faces(16,48,4,12,4); LARM=box_faces(32,48,4,12,4)
JACKET=box_faces(16,32,8,12,4); RSLEEVE=box_faces(40,32,4,12,4); RPANTS=box_faces(0,32,4,12,4)
LSLEEVE=box_faces(48,48,4,12,4); LPANTS=box_faces(0,48,4,12,4)

def mirror_limb(im,src,dst):
    """Copy a right limb to the left limb slot, mirrored like a real left limb."""
    swap={'left':'right','right':'left'}
    for f,(x,y,w,h) in src.items():
        reg=im.crop((x,y,x+w,y+h)).transpose(Image.FLIP_LEFT_RIGHT)
        dx,dy,_,_=dst[swap.get(f,f)]
        im.paste(reg,(dx,dy))

def rgb2hsv(c): return colorsys.rgb_to_hsv(*(v/255 for v in c[:3]))
def hsv2rgb(h,s,v,a=255): return tuple(int(round(t*255)) for t in colorsys.hsv_to_rgb(h,s,max(0,min(1,v))))+(a,)
def lum(c): return (0.299*c[0]+0.587*c[1]+0.114*c[2])/255

def chill(c, amount=1.0):
    """Cool a clothing colour: pull hue toward blue a bit, desaturate, lift blues."""
    h,s,v=rgb2hsv(c)
    r,g,b=c[:3]
    gray=lum(c)*255
    k=0.22*amount
    r,g,b=[(1-k)*t+k*gray for t in (r,g,b)]
    r*=1-0.10*amount; g*=1-0.02*amount; b=min(255,b*(1+0.10*amount)+6*amount)
    return (int(r),int(g),int(b),c[3])

def is_zombie_skin(c):
    h,s,v=rgb2hsv(c)
    return 0.2<h<0.42 and s>0.2

def frostify(src, seed=1, frost=True):
    im=src.copy()
    rnd=random.Random(seed)
    for y in range(32):
        for x in range(64):
            c=im.getpixel((x,y))
            if c[3]==0: continue
            z=ZOMBIE.getpixel((x,y)); f=FROST.getpixel((x,y))
            if c==z:
                im.putpixel((x,y),f)
            elif is_zombie_skin(c) and is_zombie_skin(z):
                # retouched skin: keep relative brightness against the frostbite pixel
                k=lum(c)/max(0.05,lum(z))
                im.putpixel((x,y),tuple(max(0,min(255,int(t*k))) for t in f[:3])+(255,))
            else:
                im.putpixel((x,y),chill(c))
    # the hat layer carries vanilla frostbite frost
    for y in range(0,16):
        for x in range(32,64):
            im.putpixel((x,y),FROST.getpixel((x,y)))
    mirror_limb(im,RLEG,LLEG); mirror_limb(im,RARM,LARM)
    if frost: add_frost(im,rnd)
    return im

FROST_RAMP=[(236,247,247,255),(205,236,240,255),(172,221,233,255),(130,186,204,255)]
def add_frost(im,rnd):
    """Rime on the shoulders and the tops of clothes: clusters on top faces and the first rows of sides."""
    def rime(face,rows=2,density=0.55):
        x,y,w,h=face
        for yy in range(rows):
            for xx in range(w):
                p=density*(1-yy/rows*0.7)
                if rnd.random()<p:
                    im.putpixel((x+xx,y+yy),FROST_RAMP[min(3,yy+rnd.randrange(2))])
    for part,rows in ((BODY,0),(RARM,0),(LARM,0)):
        x,y,w,h=part['top']
        for yy in range(h):
            for xx in range(w):
                if rnd.random()<0.75: im.putpixel((x+xx,y+yy),FROST_RAMP[rnd.randrange(3)])
    for part in (RARM,LARM):
        for f in ('front','right','left','back'): rime(part[f],2,0.6)
    # hem frost at the bottom of the shirt / boots
    for part in (RLEG,LLEG):
        x,y,w,h=part['front']
        for xx in range(w):
            if rnd.random()<0.5: im.putpixel((x+xx,y+h-1),FROST_RAMP[2])

def big(im,s=8):
    return im.resize((im.size[0]*s,im.size[1]*s),Image.NEAREST)

OUTER=Image.open(T+'frostbite_outer_layer.png').convert('RGBA')
def paper_doll(im, outer=OUTER, s=8):
    """Front view: head, body, arms, legs and the overlay layers."""
    W,H=16,32
    d=Image.new('RGBA',(W,H),(0,0,0,0))
    def put(face,dx,dy,src=im):
        x,y,w,h=face; d.alpha_composite(src.crop((x,y,x+w,y+h)),(dx,dy))
    put(HEAD['front'],4,0); put(BODY['front'],4,8); put(RARM['front'],0,8); put(LARM['front'],12,8)
    put(RLEG['front'],4,20); put(LLEG['front'],8,20)
    for src in (im,):
        put(HAT['front'],4,0,src); put(JACKET['front'],4,8,src); put(RSLEEVE['front'],0,8,src); put(LSLEEVE['front'],12,8,src)
        put(RPANTS['front'],4,20,src); put(LPANTS['front'],8,20,src)
    if outer is not None:
        put(HAT['front'],4,0,outer); put(JACKET['front'],4,8,outer); put(RSLEEVE['front'],0,8,outer); put(LSLEEVE['front'],12,8,outer)
        put(RPANTS['front'],4,20,outer); put(LPANTS['front'],8,20,outer)
    return d.resize((W*s,H*s),Image.NEAREST)

def fill(im,face,ramp,rnd,weights=None,blob=2):
    """Fill a face with a material ramp using small horizontal clusters (not single-pixel noise)."""
    x,y,w,h=face
    weights=weights or [1]*len(ramp)
    for yy in range(h):
        xx=0
        while xx<w:
            c=rnd.choices(ramp,weights)[0]
            n=rnd.randint(1,blob)
            for k in range(n):
                if xx+k<w: im.putpixel((x+xx+k,y+yy),c)
            xx+=n
def hline(im,face,row,c,start=0,end=None):
    x,y,w,h=face
    for xx in range(start,w if end is None else end): im.putpixel((x+xx,y+row),c)
def vline(im,face,col,c,start=0,end=None):
    x,y,w,h=face
    for yy in range(start,h if end is None else end): im.putpixel((x+col,y+yy),c)
def px(im,face,xx,yy,c):
    x,y,w,h=face; im.putpixel((x+xx,y+yy),c)
def all_faces(part,skip=()):
    return [part[f] for f in ('top','bottom','right','front','left','back') if f not in skip]


def base():
    im=FROST.copy()
    return im

def clear_overlay(im):
    for part in (JACKET,RSLEEVE,RPANTS,LSLEEVE,LPANTS):
        for f in all_faces(part):
            x,y,w,h=f
            for yy in range(h):
                for xx in range(w): im.putpixel((x+xx,y+yy),(0,0,0,0))

def trapper():
    rnd=random.Random(11); im=base()
    hide=[(92,58,36,255),(112,72,44,255),(128,86,52,255),(78,48,32,255)]
    fur=[(222,214,198,255),(200,190,172,255),(240,234,222,255),(176,164,146,255)]
    capfur=[(96,70,48,255),(120,90,60,255),(140,108,74,255),(74,54,38,255)]
    for part in (BODY,RARM,LARM):
        for f in all_faces(part,('bottom',)): fill(im,f,hide,rnd,[3,4,2,1])
    # fur trim: hem, cuffs and collar
    for f in ('front','back','left','right'):
        hline(im,BODY[f],11,fur[1]); hline(im,BODY[f],10,fur[0])
        for arm in (RARM,LARM):
            hline(im,arm[f],11,fur[1]); hline(im,arm[f],10,fur[2])
    hline(im,BODY['front'],0,fur[2]); hline(im,BODY['front'],1,fur[0],2,6)
    fill(im,BODY['top'],fur,rnd)
    # toggles down the front
    vline(im,BODY['front'],4,hide[3],2,10)
    for r in (3,6,8): px(im,BODY['front'],3,r,(214,190,120,255))
    # belt
    hline(im,BODY['front'],7,(52,36,26,255)); px(im,BODY['front'],4,7,(190,170,110,255))
    # fur trapper hat on the hat layer: crown, flaps over the ears
    for f in ('top',): fill(im,HAT[f],capfur,rnd,[3,3,1,1])
    for f in ('front','back','left','right'):
        x,y,w,h=HAT[f]
        for yy in range(h):
            for xx in range(w): im.putpixel((x+xx,y+yy),(0,0,0,0))
        fill(im,(x,y,w,3),capfur,rnd,[3,3,1,1])
        hline(im,HAT[f],2,fur[1])
    for f in ('left','right'):
        x,y,w,h=HAT[f]
        fill(im,(x+1,y+3,6,4),capfur,rnd,[3,3,1,1])
        hline(im,HAT[f],6,fur[0],1,7)
    return im

def mountaineer():
    rnd=random.Random(22); im=base()
    shell=[(214,96,34,255),(236,124,44,255),(186,74,30,255),(246,150,70,255)]
    dark=(52,40,46,255)
    pants=[(58,62,78,255),(70,76,94,255),(48,50,64,255)]
    for part in (BODY,RARM,LARM):
        for f in all_faces(part,('bottom',)): fill(im,f,shell,rnd,[4,2,2,1])
    for part in (RLEG,LLEG):
        for f in all_faces(part,('bottom',)): fill(im,f,pants,rnd,[3,2,2])
        for f in ('front','back','left','right'):
            hline(im,part[f],10,(34,30,36,255)); hline(im,part[f],11,(26,22,28,255))
            hline(im,part[f],9,(130,120,108,255))
    vline(im,BODY['front'],4,dark,0,12); vline(im,BODY['front'],3,(150,56,24,255),0,12)
    for f in ('front','back','left','right'):
        for arm in (RARM,LARM): hline(im,arm[f],11,dark); hline(im,arm[f],5,(60,60,80,255))
        hline(im,BODY[f],11,dark)
    hline(im,BODY['front'],0,dark,1,7)
    # chest pocket zip
    hline(im,BODY['front'],3,(150,56,24,255),5,8)
    # backpack straps
    for c in (1,6): vline(im,BODY['front'],c,(60,64,74,255),0,8)
    # goggles strap around the hat layer, lenses on the front
    for f in ('front','back','left','right'):
        x,y,w,h=HAT[f]
        for yy in range(h):
            for xx in range(w): im.putpixel((x+xx,y+yy),(0,0,0,0))
        hline(im,HAT[f],2,(40,36,40,255))
    for xx,c in ((1,(80,180,210,255)),(2,(150,220,240,255)),(5,(80,180,210,255)),(6,(150,220,240,255))):
        px(im,HAT['front'],xx,2,c)
    for xx in (0,3,4,7): px(im,HAT['front'],xx,2,(70,66,72,255))
    for xx in (1,2,5,6): px(im,HAT['front'],xx,1,(70,66,72,255)); px(im,HAT['front'],xx,3,(70,66,72,255))
    # snowy crown stays from vanilla frost on the hat top
    return im

def ice_fisher():
    rnd=random.Random(33); im=base()
    knit=[(176,40,46,255),(196,56,58,255),(150,32,40,255)]
    cream=(232,226,210,255); navy=(40,52,96,255)
    for part in (BODY,RARM,LARM):
        for f in all_faces(part,('bottom',)): fill(im,f,knit,rnd,[4,2,1],blob=3)
        for f in ('front','back','left','right'):
            x,y,w,h=part[f]
            # fair-isle band: navy rows with cream diamonds
            for xx in range(w):
                im.putpixel((x+xx,y+2),navy); im.putpixel((x+xx,y+5),navy)
                if (x+xx)%2==0: im.putpixel((x+xx,y+3),cream)
                else: im.putpixel((x+xx,y+4),cream)
            hline(im,part[f],h-1,navy)
    fill(im,BODY['top'],knit,rnd)
    # beanie on the hat layer: navy/cream stripes and a red bobble on top
    for f in ('front','back','left','right'):
        x,y,w,h=HAT[f]
        for yy in range(h):
            for xx in range(w): im.putpixel((x+xx,y+yy),(0,0,0,0))
        hline(im,HAT[f],0,navy); hline(im,HAT[f],1,cream); hline(im,HAT[f],2,navy)
        hline(im,HAT[f],3,(30,40,78,255))
    fill(im,HAT['top'],[navy,(52,66,116,255)],rnd)
    for xx in (3,4):
        for yy in (3,4): px(im,HAT['top'],xx,yy,(196,56,58,255))
    # thick wool trousers
    for part in (RLEG,LLEG):
        for f in all_faces(part,('bottom',)): fill(im,f,[(84,78,70,255),(98,92,82,255),(70,64,58,255)],rnd,[3,2,1])
        for f in ('front','back','left','right'):
            hline(im,part[f],11,(44,38,34,255)); hline(im,part[f],10,(60,52,46,255))
    return im


if __name__=='__main__':
    out=os.path.join(ROOT,'frostbite')
    os.makedirs(out,exist_ok=True)
    for i,n in enumerate('alex ari efe kai makena noor sunny zuri'.split()):
        frostify(Image.open(R+n+'.png').convert('RGBA'),seed=i).save(os.path.join(out,n+'.png'))
    for fn in (trapper,mountaineer,ice_fisher):
        fn().save(os.path.join(out,fn.__name__+'.png'))
