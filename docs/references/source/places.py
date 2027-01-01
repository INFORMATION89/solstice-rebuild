"""Draws the Places pictures: references/places.jpg and references/places-editing.jpg.

    python3 docs/references/source/places.py <folder of app/src/main/res>

The font and most icons come from the app, which isn't on every branch, so give the folder that has them.
Needs Pillow, NumPy and fontTools. The icons beside this file are Google's Material Symbols (Apache-2.0).
Skies, colors and contrast come from docs/BACKGROUND.md. The weather is sample data.
It is a drawing, not the design: build from docs/PLACES_AND_SEARCH.md.
"""
import os,sys
HERE=os.path.dirname(os.path.abspath(__file__));DOCS=os.path.dirname(os.path.dirname(HERE))
import re,math,functools
import numpy as np
from PIL import Image,ImageDraw,ImageFont,ImageFilter,ImageChops
from fontTools.svgLib.path import parse_path
from fontTools.pens.recordingPen import RecordingPen
R=os.path.join(sys.argv[1],'')
K=4                      # px per dp while drawing, halved at the end
WD,HD=411.43,915
px=lambda v:int(round(v*K))
INK=(0x11,0x13,0x14);W=(255,255,255)
h2=lambda s:tuple(int(s[i:i+2],16) for i in(0,2,4))
# ---- type: Google Sans Flex, optical size = size in sp
@functools.lru_cache(None)
def font(sz,w):
    t=ImageFont.truetype(R+'font/google_sans_flex.ttf',px(sz)); t.set_variation_by_axes([min(max(sz,1),144),100,w,0,0]); return t
def tw(s,sz,w=400): return font(sz,w).getlength(s)/K
def text(im,x,yc,s,sz,w=400,col=INK,an='lm'): ImageDraw.Draw(im).text((x*K,yc*K),s,font=font(sz,w),fill=col,anchor=an)
# ---- icons
def _poly(d,inv,vb):
    N=960;s=N/vb;out=Image.new('1',(N,N),0);pen=RecordingPen();parse_path(d,pen);subs=[];pts=[]
    for op,a in pen.value:
        if op=='moveTo': pts=[a[0]]
        elif op=='lineTo': pts.append(a[0])
        elif op=='qCurveTo':
            p0=pts[-1];ofs=list(a[:-1]);end=a[-1]
            for i,c in enumerate(ofs):
                e=end if i==len(ofs)-1 else ((c[0]+ofs[i+1][0])/2,(c[1]+ofs[i+1][1])/2)
                pts+=[tuple((1-u)**2*p0[j]+2*u*(1-u)*c[j]+u*u*e[j] for j in(0,1)) for u in [k/8 for k in range(1,9)]];p0=e
        elif op=='curveTo':
            p0=pts[-1];b,c,e=a;pts+=[tuple((1-u)**3*p0[j]+3*u*(1-u)**2*b[j]+3*u*u*(1-u)*c[j]+u**3*e[j] for j in(0,1)) for u in [k/8 for k in range(1,9)]]
        else: subs.append(pts)
    for z in subs:
        if len(z)>2:
            m=Image.new('1',(N,N),0);ImageDraw.Draw(m).polygon([(p[0]*s,(p[1]+(vb if inv else 0))*s) for p in z],fill=1);out=ImageChops.logical_xor(out,m)
    return out.convert('L')
@functools.lru_cache(None)
def glyph(n):
    if n in('arrow_up','arrow_down'):
        k=960/24;o=Image.new('L',(960,960),0);d=ImageDraw.Draw(o);f=(lambda y:y) if n=='arrow_up' else (lambda y:24-y);wd=2.25
        for a in([(12,19),(12,5)],[(6,11),(12,5),(18,11)]):
            q=[(x*k,f(y)*k) for x,y in a];d.line(q,fill=255,width=int(wd*k),joint='curve')
            for x,y in q:d.ellipse((x-wd*k/2,y-wd*k/2,x+wd*k/2,y+wd*k/2),fill=255)
        return o
    if os.path.exists(f'{HERE}/icons/{n}.svg'):
        x=open(f'{HERE}/icons/{n}.svg').read();return functools.reduce(ImageChops.lighter,[_poly(d,True,960) for d in re.findall(r'<path d="([^"]+)"',x)])
    x=open(R+f'drawable/ic_{n}.xml').read();vb=float(re.search(r'viewportWidth="([\d.]+)"',x).group(1));assert '<group' not in x
    return functools.reduce(ImageChops.lighter,[_poly(d,False,vb) for d in re.findall(r'pathData="([^"]+)"',x)])
def icon(im,n,x,y,s,col,a=1):
    g=glyph(n).resize((px(s),)*2,Image.LANCZOS)
    if a<1:g=g.point(lambda v:int(v*a))
    im.paste(Image.new('RGB',g.size,col),(px(x),px(y)),g)
def clock(im,x,y,s,col,hh,mm):
    """Material's schedule ring (radius 9.9, line 2.27 of 24), hands at the real time"""
    N=960;k=N/24;g=Image.new('L',(N,N),0);d=ImageDraw.Draw(g);c=N/2;r=9.97*k;w=2.27*k
    d.ellipse((c-r,c-r,c+r,c+r),fill=255);d.ellipse((c-r+w,c-r+w,c+r-w,c+r-w),fill=0)
    for ang,l in(((hh%12+mm/60)*30,3.6*k),(mm*6,5.4*k)):
        a=math.radians(ang);e=(c+l*math.sin(a),c-l*math.cos(a));d.line([(c,c),e],fill=255,width=int(1.9*k))
        for p in((c,c),e):d.ellipse((p[0]-.95*k,p[1]-.95*k,p[0]+.95*k,p[1]+.95*k),fill=255)
    g=g.resize((px(s),)*2,Image.LANCZOS);im.paste(Image.new('RGB',g.size,col),(px(x),px(y)),g)
# ---- shapes
def rmask(size,b,r):
    m=Image.new('L',size,0);ImageDraw.Draw(m).rounded_rectangle([px(v) for v in b[:2]]+[px(v)-1 for v in b[2:]],px(r),fill=255);return m
def rrect(im,b,r,fill,line=None,lw=1,la=1):
    im.paste(fill if isinstance(fill,Image.Image) else Image.new('RGB',im.size,fill),(0,0),rmask(im.size,b,r))
    if line:
        o=ImageChops.subtract(rmask(im.size,b,r),rmask(im.size,(b[0]+lw,b[1]+lw,b[2]-lw,b[3]-lw),r-lw)).point(lambda v:int(v*la));im.paste(Image.new('RGB',im.size,line),(0,0),o)
mix=lambda a,b,t:tuple(round(x*(1-t)+y*t) for x,y in zip(a,b))
# ---- skies, straight from docs/BACKGROUND.md
SK={};GR={'Clear day':.20,'Partly cloudy day':.20,'Cloudy day':.20,'Rain day':.22,'Storm day':.24,'Snow day':.18,'Fog day':.16,'Sunrise':.20,'Sunset':.20,'Twilight':.26,'Clear night':.42,'Partly cloudy night':.34,'Cloudy night':.28,'Rain night':.28,'Storm night':.30,'Snow night':.28,'Fog night':.22}
for l in open(f'{DOCS}/BACKGROUND.md'):
    c=[v.strip() for v in l.strip().strip('|').split('|')]
    if len(c)==11 and c[2].startswith('`#'): SK[c[0]]=dict(col=[h2(v.strip('`#')) for v in c[2:7]],st=int(c[7][:-1])/100,lr=int(c[8][:-1])/100,ink=INK if c[9]=='dark' else W)
assert len(SK)==17
def fall(d):d=np.clip(d,0,1);return (1-d*d)**2
def skyimg(n,w,h,light,grain='away',seed=3,res=1.3125):
    """Grain at the half-size image BACKGROUND.md asks for. 'away' = only away from the text color, 'both' = as in the first drawing."""
    s=SK[n];cw,ch=int(round(w*res)),int(round(h*res));y,x=np.mgrid[0:ch,0:cw];X=(x+.5)/cw;Y=(y+.5)/ch;b,u,si,lo,li=s['col'];a=np.empty((ch,cw,3));a[:]=b
    for(cx,cy,rx,ry),c in zip([(0,0,1,.75),(1,.5,1,.5),(0,1,1.25,.5)],(u,si,lo)):
        k=fall(np.hypot((X-cx)/rx,(Y-cy)/ry))[...,None];a=a*(1-k)+np.array(c)*k
    lx,ly=light;k=(fall(np.hypot(X-lx,(Y-ly)*ch/cw)/s['lr'])*s['st'])[...,None];a=a*(1-k)+np.array(li)*k
    if grain:
        g=np.random.default_rng(seed).normal(0,1,(ch,cw))[...,None]
        if grain=='away': g=(np.clip(g,-1.5,1.5)+1.5)*.55*(-1 if s['ink']==W else 1)
        lum=a.mean(2,keepdims=True)/255;a=a+g*GR[n]*255*.22*np.sqrt(np.clip(lum,.02,1)*np.clip(1.15-lum,.05,1))*1.3
    return Image.fromarray(np.clip(a,0,255).round().astype('uint8'))
def lum(a):
    a=np.asarray(a,float)/255;a=np.where(a<=.04045,a/12.92,((a+.055)/1.055)**2.4);return a@np.array([.2126,.7152,.0722])
def cr(a,ink):
    l=lum(a);i=lum(ink);return (np.maximum(l,i)+.05)/(np.minimum(l,i)+.05)
# ---- sun, for the light's real position
def sun(lat,lon,utc):
    from datetime import datetime,timezone
    d=(utc-datetime(2000,1,1,12,tzinfo=timezone.utc)).total_seconds()/86400;g=math.radians(357.529+.98560028*d);q=280.459+.98564736*d;L=math.radians(q+1.915*math.sin(g)+.02*math.sin(2*g));e=math.radians(23.439)
    ra=math.atan2(math.cos(e)*math.sin(L),math.cos(L));dec=math.asin(math.sin(e)*math.sin(L));H=math.radians((18.697374558+24.06570982441908*d)*15+lon)-ra;H=(H+math.pi)%(2*math.pi)-math.pi;la=math.radians(lat)
    el=math.asin(math.sin(la)*math.sin(dec)+math.cos(la)*math.cos(dec)*math.cos(H));H0=math.acos(-math.tan(la)*math.tan(dec))
    if abs(H)<H0: p=(H+H0)/(2*H0)
    else: p=((H-H0)%(2*math.pi))/(2*math.pi-2*H0)
    return math.degrees(el),p
def lightpos(lat,lon,utc): el,p=sun(lat,lon,utc);return (p,.5-.5*abs(math.sin(math.radians(el)))),el
from datetime import datetime,timezone
U=datetime(2026,12,31,23,0,tzinfo=timezone.utc)   # 3 PM in Tijuana
LT=dict(page=W,ink=INK,glass=h2('E6EEF7'),sel=h2('CFE5FF'),out=h2('C3C7CF'),t2=mix(W,INK,.85))
DK=dict(page=(0,0,0),ink=W,glass=h2('272A2F'),sel=h2('36485C'),out=h2('43474E'),t2=mix((0,0,0),W,.85))
# name, region, sky, lat, lon, clock, day, difference, condition, icon, feels, high, low   (sample weather; Tijuana and London as on Forecast's picture)
C=dict(
 tij=('Tijuana','Home','Clear day',32.5,-117,None,'','','Sunny','sunny',18,19,9),
 mex=('Mexico City','Mexico','Partly cloudy day',19.4,-99.1,(17,0),'','+2 h','Partly cloudy','partly_cloudy_day',21,23,8),
 tok=('Tokyo','Japan','Rain day',35.7,139.7,(8,0),'tomorrow','+17 h','Rain','rainy',6,9,4),
 lon=('London','United Kingdom','Clear night',51.5,-.1,(23,0),'','+8 h','Clear','dark_mode',5,7,3),
 delh=('New Delhi','India','Fog night',28.6,77.2,(4,30),'tomorrow','+13:30 h','Fog','foggy',8,18,7))
ORDER=['tij','mex','tok','lon','delh']
X0,X1=16,WD-16;CW=X1-X0
def t12(h,m): return f"{(h-1)%12+1}:{m:02d} {'AM' if h<12 else 'PM'}"
def when(c): h,m=c[5];return t12(h,m)+(' '+c[6] if c[6] else '')+', '+c[7]
def sky(c,w,h,grain='away'): lp,_=lightpos(c[3],c[4],U);return skyimg(c[2],w,h,lp,grain)
def panel(im,c,y,h,th,grain='away',x0=X0,w=CW):
    bg=Image.new('RGB',im.size);s=sky(c,w,h,grain).resize((px(w)+2,px(h)+2),Image.BILINEAR);bg.paste(s,(px(x0),px(y)));rrect(im,(x0,y,x0+w,y+h),28,bg,th['out'])
def fit(s,sz,w,width):
    """shrink once to the next size down (16), then end in an ellipsis"""
    if tw(s,sz,w)<=width:return s,sz
    sz=sz*16/20
    if tw(s,sz,w)<=width:return s,sz
    while tw(s+'…',sz,w)>width:s=s[:-1].rstrip()
    return s+'…',sz
def card(im,c,y,th):
    ink=SK[c[2]]['ink'];h=108;panel(im,c,y,h,th);L,Rr=X0+16,X1-16;b=y+h-16-10
    T=f'{c[10]}°';text(im,Rr,y+36,T,32,400,ink,'rm')
    x=Rr-tw(T,32)-16-16-max(tw(f'{v}°',14) for v in c[11:13])
    for i,(n,v) in enumerate((('arrow_up',c[11]),('arrow_down',c[12]))): icon(im,n,x,y+18+20*i,16,ink);text(im,x+16,y+26+20*i,f'{v}°',14,400,ink)
    s,z=fit(c[0],20,500,x-16-L);text(im,L,y+30,s,z,500,ink);text(im,L,y+54,c[1],14,400,ink)
    if c[5]: clock(im,L,b-10,20,ink,*c[5]);text(im,L+28,b,when(c),14,400,ink)
    text(im,Rr,b,c[8],14,400,ink,'rm');icon(im,c[9],Rr-tw(c[8],14)-28,b-10,20,ink)
    return h
def toolbar(im,th):
    y=HD-24-16-64;g=mix(th['page'],th['glass'],.75);pw=8+48+4+48+4+56+8;x=(WD-pw-8-64)/2
    rrect(im,(x,y,x+pw,y+64),32,g,th['out']);rrect(im,(x+pw+8,y,x+pw+72,y+64),32,g,th['out'])
    icon(im,'calendar',x+20,y+20,24,th['ink']);icon(im,'sunny',x+72,y+20,24,th['ink']);rrect(im,(x+112,y+8,x+168,y+56),24,th['sel']);icon(im,'map_filled',x+128,y+20,24,th['ink']);icon(im,'search',x+pw+28,y+20,24,th['ink'])
def new(th): return Image.new('RGB',(px(WD),px(HD)),th['page'])
def title(im,th,settings=True):
    text(im,16,44+36,'Places',32,700,th['ink'])
    if settings: icon(im,'settings',X1-24,44+24,24,th['ink'])
def places(th):
    im=new(th);title(im,th);y=116
    for k in ORDER: y+=card(im,C[k],y,th)+8
    text(im,WD/2,y+24,'Edit places',14,500,th['ink'],'mm')
    toolbar(im,th);return im
# ---- editing
def row(im,c,y,th,x0=X0,w=CW,home=False,press=False):
    ink=SK[c[2]]['ink'];panel(im,c,y,56,th,x0=x0,w=w);L=x0+16
    icon(im,'home' if home else 'do_not_disturb_on',L,y+16,24,ink);text(im,L+40,y+6+12,c[0],16,500,ink);text(im,L+40,y+6+24+10,'Home, always first' if home else c[1],14,400,ink)
    if not home:
        if press:
            o=Image.new('L',im.size,0);ImageDraw.Draw(o).ellipse([px(v) for v in(x0+w-28-20,y+8,x0+w-28+20,y+48)],fill=int(255*.1));im.paste(Image.new('RGB',im.size,ink),(0,0),o)
        icon(im,'drag_handle',x0+w-40,y+16,24,ink)
def done(im,th):
    y=HD-24-16-64;w=tw('Done',14,500)+48+16;x=(WD-w)/2;rrect(im,(x,y,x+w,y+64),32,mix(th['page'],th['glass'],.75),th['out']);rrect(im,(x+8,y+8,x+w-8,y+56),24,th['sel']);text(im,WD/2,y+32,'Done',14,500,th['ink'],'mm')
def message(im,th,s):
    y=HD-24-16-64-8-48;w=16+24+16+tw(s,14)+24+tw('Undo',14,500)+20;x=(WD-w)/2;rrect(im,(x,y,x+w,y+48),24,mix(th['page'],th['glass'],.75),th['out']);icon(im,'delete',x+16,y+12,24,th['ink']);text(im,x+56,y+24,s,14,400,th['ink']);text(im,x+w-20,y+24,'Undo',14,500,th['ink'],'rm')
def editing(th,kind):
    im=new(th);title(im,th,False);y=116
    if kind=='menu':
        for k in ORDER: row(im,C[k],y,th,home=k=='tij',press=k=='tok');y+=64
        mw=tw('Move down',14,500)+32;x=X1-16-mw;yy=116+2*64+56+4;b=(x,yy,x+mw,yy+112);rrect(im,b,16,th['glass'],th['out'])
        for i,s in enumerate(('Move up','Move down')): text(im,x+16,yy+8+24+48*i,s,14,500,th['ink'])
    elif kind=='removed':
        for k in('tij','mex','lon','delh'): row(im,C[k],y,th,home=k=='tij');y+=64
        message(im,th,'Tokyo removed')
    else:
        for i,k in enumerate(('tij','mex',None,'tok','delh')):
            if k: row(im,C[k],116+64*i,th,home=k=='tij')
        l=Image.new('RGB',im.size,th['page']);row(l,C['lon'],200,th);m=rmask(im.size,(X0,200,X1,256),28);s=1.03;cx,cy=px(WD/2),px(228);dy=px(116+128+28-10)-cy
        aff=lambda q:q.rotate(1.3,Image.BICUBIC,center=(cx,cy)).transform(q.size,Image.AFFINE,(1/s,0,cx-cx/s,0,1/s,cy-(cy+dy)/s),Image.BICUBIC)
        l=Image.new('RGB',im.size);row(l,C['lon'],200,th);l2=aff(l);m2=aff(m);sh=m2.filter(ImageFilter.GaussianBlur(px(6))).point(lambda v:int(v*.5));sh=ImageChops.offset(sh,0,px(4));im.paste(Image.new('RGB',im.size),(0,0),sh);im.paste(l2,(0,0),m2)
    done(im,th);return im
def board(items,out,w=823,bg=h2('F0F0EE'),crop=HD):
    g=48;h=int(w*crop/WD);im=Image.new('RGB',(len(items)*(w+g)+g,h+g+120),bg);d=ImageDraw.Draw(im);f=ImageFont.truetype(R+'font/google_sans_flex.ttf',36);f.set_variation_by_axes([18,100,500,0,0])
    for i,(t,l) in enumerate(items):
        t=t.crop((0,0,px(WD),px(crop))).resize((w,h),Image.LANCZOS);m=Image.new('L',(w*2,h*2),0);ImageDraw.Draw(m).rounded_rectangle((0,0,w*2-1,h*2-1),112,fill=255);x=g+i*(w+g);im.paste(t,(x,g),m.resize((w,h),Image.LANCZOS));d.text((x+12,h+g+48),l,font=f,fill=INK,anchor='lm')
    im.save(out,quality=90);return im.size

if __name__=='__main__':
    for n in SK: # text contrast anywhere 16 dp in from a card's edges, grain included
        for h in(108,56):
            a=np.asarray(skyimg(n,CW,h,(.5,.2)));m=int(16*1.3125);assert cr(a[m:-m,m:-m],SK[n]['ink']).min()>=4.5,n
    O=os.path.join(DOCS,'references','')
    board([(places(LT),'Light mode'),(places(DK),'Dark mode')],O+'places.jpg')
    board([(editing(LT,'menu'),'Tap the handle to move without dragging'),(editing(LT,'removed'),'After removing Tokyo'),(editing(DK,'drag'),'Dark mode, dragging London up')],O+'places-editing.jpg')
