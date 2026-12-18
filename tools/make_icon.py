from PIL import Image
R='/home/user/more-mob-variants-port/common/src/main/resources/assets/moremobvariants/textures/entity/'
N=32
def inside(x,y):
    if not (0<=x<N and 0<=y<N): return False
    for cx,cy in ((x,y),(N-1-x,y),(x,N-1-y),(N-1-x,N-1-y)):
        if cx+cy<3: return False
    return True
RIM=(66,124,58); LIGHT=(140,214,96); SHADOW=(40,78,36); BG=(24,31,58); OUT=(10,12,24)
im=Image.new('RGBA',(N,N),(0,0,0,0))
def ring(x,y):
    return any(not inside(x+dx,y+dy) for dx,dy in ((1,0),(-1,0),(0,1),(0,-1)))
for y in range(N):
    for x in range(N):
        if not inside(x,y): continue
        if ring(x,y): c=RIM
        elif any(ring(x+dx,y+dy) for dx,dy in ((1,0),(-1,0),(0,1),(0,-1))):
            c=LIGHT if x+y<N-1 else SHADOW
        else: c=BG
        im.putpixel((x,y),c+(255,))
def crop(p,b): return Image.open(R+p).convert('RGBA').crop(b)
faces=[crop('zombie/alex.png',(8,8,16,16)), crop('pig/spotted.png',(8,8,16,16)),
       crop('cow/cookie.png',(6,6,14,14)), crop('spider/tarantula.png',(40,12,48,20))]
faces[1].paste(Image.open(R+'pig/spotted.png').convert('RGBA').crop((17,17,21,20)),(2,5))
for f,(px,py) in zip(faces,[(6,6),(18,6),(6,18),(18,18)]):
    for y in range(-1,9):
        for x in range(-1,9):
            im.putpixel((px+x,py+y),OUT+(255,))
    im.alpha_composite(f,(px,py))
im.save('/tmp/icon/v2_32.png')
# symmetry check of the frame mask and art bbox
a=[(x,y) for y in range(N) for x in range(N) if im.getpixel((x,y))[:3]==OUT]
print('art bbox x',min(p[0] for p in a),max(p[0] for p in a),'y',min(p[1] for p in a),max(p[1] for p in a))
bgp=[(x,y) for y in range(N) for x in range(N) if im.getpixel((x,y))[:3] in (BG,OUT) or (6<=x<=25 and 6<=y<=25)]
print('interior x',min(p[0] for p in bgp),max(p[0] for p in bgp),'y',min(p[1] for p in bgp),max(p[1] for p in bgp))
mask=[[im.getpixel((x,y))[3]>0 for x in range(N)] for y in range(N)]
print('mask symmetric LR',all(mask[y][x]==mask[y][N-1-x] for y in range(N) for x in range(N)),'TB',all(mask[y][x]==mask[N-1-y][x] for y in range(N) for x in range(N)))
for n in (128,256,512): im.resize((n,n),Image.NEAREST).save(f'/tmp/icon/v2_{n}.png')
