"""Draws the moon sheet: references/moon.jpg and references/moon-scrolled.jpg.

    python3 docs/references/source/moon/moon.py <folder of app/src/main/res>

Add "options" at the end to draw the card ideas in references/options instead.
The font and the close icon come from the app, which isn't on every branch, so give the folder that has them.
Needs Pillow, NumPy, fontTools and ephem. sky.py works out the real moon for Tijuana on Jan 1 2027, 4 AM.
surface.py draws the moon's face. The app uses NASA's map instead. The clouds are a sample.
It is a drawing, not the design: build from docs/SHEETS_AND_MOON.md.
"""
import os,sys
HERE=os.path.dirname(os.path.abspath(__file__));DOCS=os.path.dirname(os.path.dirname(os.path.dirname(HERE)));sys.path.insert(0,HERE)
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
for l in open(DOCS+'/BACKGROUND.md'):
    c=[v.strip() for v in l.strip().strip('|').split('|')]
    if len(c)==11 and c[2].startswith('`#'): SK[c[0]]=dict(col=[h2(v.strip('`#')) for v in c[2:7]],st=int(c[7][:-1])/100,lr=int(c[8][:-1])/100,ink=INK if c[9]=='dark' else W)
assert len(SK)==17
def fall(d):d=np.clip(d,0,1);return (1-d*d)**2
def skyimg(n,w,h,light,grain='away',seed=3,res=1.3125):
    """Grain at the half-size image BACKGROUND.md asks for. 'both' = as drawn on Dec 27, 'away' = only away from the text colour."""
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
import surface as moonpic,sky,ephem,types
from datetime import datetime,timedelta
H=915;TOP=44;BL=(0,0,0);OUT=mix(BL,W,.25)                                # glass outline on skies with light text
SEC=mix(BL,W,.85)                                                         # secondary text, 85%
MARK=h2('A7D4E4')                                                         # Pale King's Blue: night colour of Forecast's moon path
NIGHT=.02                                                                 # by eye
NOW=datetime(2027,1,1,4,0);DAYS=['Tue','Wed','Thu','Today','Sat','Sun','Mon']
PH=[('New moon','Jan 7',180),('First quarter','Jan 15',90),('Full moon','Jan 22',0),('Last quarter','Jan 29',-90)]
mn=sky.moon(NOW);geo={k:mn[k] for k in('blon','blat','slon','slat','limb','q')}
@functools.lru_cache(None)
def ph(slon,d): return moonpic.draw(px(d),slon=slon,night=NIGHT)
def phase(im,cx,cy,d,slon):
    p=ph(slon,d);x,y=px(cx-d/2),px(cy-d/2);im.paste(p,(x,y),p)
    m=Image.new('L',im.size,0);ImageDraw.Draw(m).ellipse((x,y,x+px(d)-1,y+px(d)-1),outline=255,width=px(1));im.paste(Image.new('RGB',im.size,mix(BL,W,.5)),(0,0),m)
def behind(n='Clear night'):
    s=skyimg(n,WD,H,(.9,.4)).resize((px(WD),px(H)),Image.BICUBIC);return Image.blend(s,Image.new('RGB',s.size,BL),.32)
GL=mix(BL,SK['Clear night']['col'][0],.30);P=MARK;SUN=h2('F68C50')
w_=lambda a:mix(GL,W,a)
DAY=[NOW+timedelta(days=i) for i in range(30)];INF=[sky.moon(d) for d in DAY]
def alt(t): m=sky.moon(t);return m['alt'],m['az']
def evs(t0,t1,body=ephem.Moon):
    o=sky.obs(ephem.Date(t0-timedelta(hours=sky.OFF)));return [(sky.loc(f(body())),k) for f,k in((o.next_rising,'r'),(o.next_setting,'s'))]
RISE,SET,SR=sky.riseset(datetime(2027,1,1));SS=evs(datetime(2027,1,1),None,ephem.Sun)[1][0]
hm=lambda t:(t+timedelta(seconds=30)).strftime('%-I:%M %p')
def small(im,cx,cy,d,day=0,real=False,ring=.25,dim=1):
    i=INF[day];g={k:i[k] for k in('blon','blat','slon','slat','limb','q')} if real else dict(slon=round(i['slon'],1))
    p=moonpic.draw(px(d),night=.02 if d>20 else .035,**g)
    if dim<1:p.putalpha(p.getchannel('A').point(lambda v:int(v*dim)))
    im.paste(p,(px(cx-d/2),px(cy-d/2)),p)
    if ring:o=Image.new('L',im.size,0);ImageDraw.Draw(o).ellipse((px(cx-d/2),px(cy-d/2),px(cx+d/2)-1,px(cy+d/2)-1),outline=int(255*ring),width=max(1,px(.75)));im.paste(Image.new('RGB',im.size,W),(0,0),o)
def line(im,pts,wd,col,joint=True):
    d=ImageDraw.Draw(im);q=[(x*K,y*K) for x,y in pts];d.line(q,fill=col,width=px(wd),joint='curve')
    for x,y in(q[0],q[-1]):r=wd*K/2;d.ellipse((x-r,y-r,x+r,y+r),fill=col)
class Board:
    def __init__(s,h):s.im=Image.new('RGB',(px(WD),px(h)),BL)
    def tag(s,x,y,n,name):
        c=(x+14,y+14);ImageDraw.Draw(s.im).ellipse([px(v) for v in(x,y,x+28,y+28)],fill=W);text(s.im,*c,str(n),16,600,BL,'mm');text(s.im,x+36,y+14,name,14,400,SEC);n in(2,3,6,9) and text(s.im,x+36+tw(name,14)+8,y+14,'My pick',14,500,P)
    def card(s,x,y,w,h):rrect(s.im,(x,y,x+w,y+h),28,GL,OUT)
    def head(s,y,t):text(s.im,16,y+16,t,24,500,W)
def c_fist(b,x,y,w):
    im=b.im;b.card(x,y,w,136);
    text(im,x+16,y+28,'Look south, four fists',16,500,W);text(im,x+16,y+52,'above the horizon',16,500,W);text(im,x+16,y+80,'Hold your fist out at',14,400,SEC);text(im,x+16,y+100,'arm’s length to measure.',14,400,SEC)
    gx=x+w-92;gy=y+120;line(im,[(x+w-148,gy),(x+w-16,gy)],1,w_(.5))
    for i in range(4):
        y1=gy-1-i*18;k=.35+.15*i;rrect(im,(gx-34,y1-14,gx-8,y1-3),3,w_(.10),W,1,.3);rrect(im,(gx-15,y1-17,gx+15,y1),7,w_(.20),W,1,.6)
        for j in(1,2,3):line(im,[(gx+1,y1-17*j/4),(gx+13,y1-17*j/4)],.75,w_(.6))
    small(im,gx+44,gy-3.83*18,40,0,True,0);line(im,[(gx+18,gy-3.83*18),(gx+22,gy-3.83*18)],1,w_(.5))
def c_clear(b,x,y,w):
    im=b.im;b.card(x,y,w,152);text(im,x+16,y+28,'The moon will be easiest to see after 5 AM',16,500,W);text(im,x+16,y+52,'The sky will be clear by then.',14,400,SEC);y+=24
    x0,x1,y0,h=x+16,x+w-16,y+52,36;t0=RISE;T=(SR-t0).total_seconds();fx=lambda t:x0+(x1-x0)*(t-t0).total_seconds()/T
    n=(px(x1)-px(x0),px(h));cl=np.interp(np.linspace(0,1,n[0]),[0,.2,.42,.6,.72,1],[.9,.8,.85,.45,.05,0])
    rg=np.random.default_rng(4);N=sum(np.array(Image.fromarray((rg.random((3*2**i,14*2**i))*255).astype('uint8')).resize(n,Image.BICUBIC),float)/255*.5**i for i in range(4))/1.875
    a=np.clip((N-.62+cl[None]*.55)*2.6,0,1)*np.minimum(1,cl[None]*1.5)
    band=Image.new('RGB',im.size,BL);tmp=Image.new('RGB',n,(0,0,0));band.paste(tmp,(px(x0),px(y0)))
    m5=fx(datetime(2027,1,1,5,30));g={k:sky.moon(datetime(2027,1,1,5,30))[k] for k in('blon','blat','slon','slat','limb','q')};mp=moonpic.draw(px(28),night=.02,**g);band.paste(mp,(px(m5-14),px(y0+4)),mp)
    cloud=Image.new('RGB',n,mix(BL,SK['Cloudy night']['col'][4],.9));band.paste(cloud,(px(x0),px(y0)),Image.fromarray((a*255).astype('uint8')))
    im.paste(band,(0,0),rmask(im.size,(x0,y0,x1,y0+h),18))
    o=ImageChops.subtract(rmask(im.size,(x0,y0,x1,y0+h),18),rmask(im.size,(x0+1,y0+1,x1-1,y0+h-1),17)).point(lambda v:v//4);im.paste(Image.new('RGB',im.size,W),(0,0),o)
    for i in(2,3,4,5,6):text(im,fx(datetime(2027,1,1,i)),y+104,f'{i}'+(' AM' if i==2 else ''),12,400,SEC,'mm')
def c_path(b,x,y,w):
    im=b.im;b.card(x,y,w,216);text(im,x+16,y+28,'Look southeast to find the moon',16,500,W)
    s=(w-32)/180;gy=y+148;X=lambda az:x+16+(az-90)*s;pts=[];t=RISE
    while t<=SET:a,z=alt(t);pts.append((t,X(z),gy-max(a,0)*s));t+=timedelta(minutes=5)
    f=[(p,q) for t,p,q in pts if t<=NOW];g=[(p,q) for t,p,q in pts if t>=NOW]
    line(im,[(x+16,gy),(x+w-16,gy)],1,w_(.25));line(im,g,2,w_(.7));line(im,f,3,P)
    mx,my=f[-1];ImageDraw.Draw(im).ellipse([v*K for v in(mx-20,my-20,mx+20,my+20)],fill=GL);small(im,mx,my,32,0,True,0)
    for z,l in((90,'East'),(180,'South'),(270,'West')):
        text(im,X(z),y+198,l,12,400,SEC,{'East':'lm','South':'mm','West':'rm'}[l])
    text(im,pts[0][1],gy+14,hm(RISE),12,500,W,'mm');text(im,pts[-1][1],gy+14,hm(SET),12,500,W,'mm');text(im,pts[0][1],gy+30,'Rises',12,400,SEC,'mm');text(im,pts[-1][1],gy+30,'Sets',12,400,SEC,'mm')
def c_strip(b,x,y,w):
    im=b.im;b.card(x,y,w,136);dk=SR-RISE;text(im,x+16,y+28,f'{round(dk.total_seconds()/3600)} hours of moon before sunrise',16,500,W)
    x0,x1=x+16+48,x+w-16;d0=datetime(2027,1,1);fx=lambda t:x0+(x1-x0)*(t-d0).total_seconds()/86400
    for yy,l,a,z,c in((y+56,'Sun',SR,SS,SUN),(y+80,'Moon',RISE,SET,P)):
        text(im,x+16,yy+8,l,12,400,SEC);rrect(im,(x0,yy,x1,yy+16),8,w_(.10));rrect(im,(fx(a),yy,fx(z),yy+16),8,mix(GL,c,1 if l=='Sun' else .45))
    rrect(im,(fx(RISE),y+80,fx(SR),y+96),8,P)
    for h,l in((0,'12 AM'),(6,'6'),(12,'12 PM'),(18,'6'),(24,'12 AM')):text(im,x0+(x1-x0)*h/24,y+116,l,12,400,SEC,'lm' if h==0 else 'rm' if h==24 else 'mm')
def c_week(b,x,y,w):
    im=b.im;H_=212;b.card(x,y,w,H_);rs=[]
    for i in range(7):
        d=datetime(2026,12,29)+timedelta(days=i);r=evs(d-timedelta(hours=8),None)[0][0];rs.append((d,r))
    mn_=np.mean([(rs[i+1][1]-rs[i][1]).total_seconds()/60-1440 for i in range(6)]);print('later each night',mn_,[hm(r) for d,r in rs])
    text(im,x+16,y+28,'The moon will rise an hour later each night',16,500,W)
    x0=x+16+40;st=(w-32-40)/7;ty,by=y+56,y+172;fy=lambda h:ty+(by-ty)*(h-21)/(31-21)   # 9 PM to 7 AM
    for h,l in((21,'9 PM'),(24,'12 AM'),(27,'3 AM'),(30,'6 AM')):line(im,[(x0,fy(h)),(x+w-16,fy(h))],.75,w_(.14));text(im,x+16,fy(h),l,12,400,SEC)
    for i,(d,r) in enumerate(rs):
        h=(r-(d-timedelta(days=1))).total_seconds()/3600;cx=x0+st*(i+.5);e=6.8+24;c=P if i==3 else w_(.55);rrect(im,(cx-6,fy(h),cx+6,max(fy(e),fy(h)+12)),6,c)
        text(im,cx,y+192,DAYS[i],12,500 if i==3 else 400,W if i==3 else SEC,'mm')
def c_edge(b,x,y,w):
    im=b.im;b.card(x,y,w,232);text(im,x+16,y+28,'The moon is',16,500,W);text(im,x+16,y+52,'shrinking',16,500,W);text(im,x+16,y+78,f'{round(INF[0]["lit"]*100)}% lit, {round(INF[2]["lit"]*100)}% on Sunday',14,400,SEC);y+=24
    d=px(112);k=2;n=d*k;yy,xx=np.mgrid[0:n,0:n];X=(xx+.5)/n*2-1;Y=1-(yy+.5)/n*2;r=X*X+Y*Y;rot=math.radians(mn['limb']-mn['q']);u=-X*math.sin(rot)+Y*math.cos(rot);v=X*math.cos(rot)+Y*math.sin(rot)
    L=np.full((n,n),.09);e=np.sqrt(np.clip(1-v*v,0,1))
    for j,a in((0,.38),(1,.58),(2,.79),(3,1.)):c=1-2*INF[j]['lit'];L=np.where(u>c*e+(0 if j==0 else .012),a,np.where((u>c*e-.012)&(j>0)&(u>(1-2*INF[0]['lit'])*e),.03,L))
    A=np.clip((1-np.sqrt(r))*n/2,0,1);c=np.stack([GL[i]+(W[i]-GL[i])*L for i in range(3)],-1);o=Image.fromarray(np.dstack([c,A*255]).round().astype('uint8')).resize((d,d),Image.LANCZOS);im.paste(o,(px(x+w/2-56),px(y+76)),o)
def c_bright(b,x,y,w):
    im=b.im;b.card(x,y,w,232);a=math.degrees(math.acos(2*mn['lit']-1));f=10**(-.4*(.026*a+4e-9*a**4))*100;print('brightness % of full',f)
    text(im,x+16,y+28,'Little moonlight',16,500,W);text(im,x+16,y+52,f'{round(f)}% of a full moon’s',14,400,SEC);y+=24;s=11.2;x0=x+w/2-4.5*s;y0=y+82
    for i in range(100):
        cx,cy=x0+(i%10)*s,y0+(9-i//10)*s;on=i<round(f);r=3.2;ImageDraw.Draw(im).ellipse([v*K for v in(cx-r,cy-r,cx+r,cy+r)],fill=(0xFC,0xF8,0xEE) if on else w_(.16))
def c_orbit(b,x,y,w):
    im=b.im;b.card(x,y,w,208);text(im,x+16,y+28,'Most of the lit side',16,500,W);text(im,x+16,y+52,'faces away from us',16,500,W);text(im,x+24,y+192,'Sun',12,400,SEC,'mm')
    cx,cy,R_=x+w/2+10,y+134,50;el=180+(360-math.degrees(math.acos(1-2*mn['lit'])));d=ImageDraw.Draw(im)
    d.ellipse([v*K for v in(cx-R_,cy-R_,cx+R_,cy+R_)],outline=w_(.3),width=px(1));pt=lambda a,r=R_:(cx+r*math.cos(math.radians(a)),cy-r*math.sin(math.radians(a)))
    a0=el-360;line(im,[pt(a0+(180-a0)*i/60) for i in range(61)],3,P)
    for j in(-2,-1,0,1,2):line(im,[(x+17,cy+j*20),(x+31,cy+j*20)],2,SUN)
    def half(px_,py_,r,c):d.ellipse([v*K for v in(px_-r-4,py_-r-4,px_+r+4,py_+r+4)],fill=GL);d.ellipse([v*K for v in(px_-r,py_-r,px_+r,py_+r)],fill=w_(.22));d.pieslice([v*K for v in(px_-r,py_-r,px_+r,py_+r)],90,270,fill=c)
    half(*pt(a0),9,(0xFC,0xF8,0xEE));half(cx,cy,14,w_(.75));text(im,cx,cy+26,'Earth',12,400,SEC,'mm');text(im,*[v for v in(pt(180)[0],pt(180)[1]+0)],'',12)
def c_ring(b,x,y,w):
    im=b.im;b.card(x,y,w,208);cx,cy,R_=x+w/2,y+104,76
    for i in range(30):
        a=math.radians(-90+i*12);small(im,cx+R_*math.cos(a),cy+R_*math.sin(a),13,i,False,.3)
    rrect(im,(cx-1.5,cy-R_+10,cx+1.5,cy-R_+20),1.5,P);text(im,cx,cy-6,'New moon',16,500,W,'mm');text(im,cx,cy+14,'on Thursday',14,400,SEC,'mm')
def c_bars(b,x,y,w):
    im=b.im;b.card(x,y,w,160);text(im,x+16,y+28,'The moon will be full on January 22',16,500,W);st=(w-32)/30;by=y+124
    for i in range(30):
        l=INF[i]['lit'];cx=x+16+st*(i+.5);h=max(4,64*l);rrect(im,(cx-2,by-h,cx+2,by),2,P if i==0 else W if i==21 else w_(.6))
    for i,l in((0,'Today'),(6,'New, 7'),(14,'Half, 15'),(21,'Full, 22'),(28,'Half, 29')):text(im,x+16+st*(i+.5) if 0<i<28 else (x+16 if i==0 else x+w-16),y+142,l,12,400,SEC,'mm' if 0<i<28 else 'lm' if i==0 else 'rm')
def c_line(b,x,y,w):
    im=b.im;b.card(x,y,w,144);text(im,x+16,y+28,'The new moon will be on Thursday',16,500,W);x0,x1=x+18,x+w-38;s=(x1-x0)/28.3;ly=y+72;line(im,[(x0,ly),(x1,ly)],2,w_(.3))
    for i in range(1,28):line(im,[(x0+i*s,ly-3),(x0+i*s,ly+3)],.75,w_(.3))
    rrect(im,(x0-2,ly-16,x0+2,ly+16),2,P);text(im,x+16,y+108,'Today',12,500,W)
    for (n,dt,sl),i in zip(PH,(6.27,14.27,21,27.9)):
        cx=x0+i*s;ImageDraw.Draw(im).ellipse([v*K for v in(cx-20,ly-20,cx+20,ly+20)],fill=GL);phase(im,cx,ly,32,sl)
        a,c=(n.split() if len(n)>9 else (n,''));text(im,cx,y+108,{'New moon':'New','Full moon':'Full'}.get(n,a+' q.') if 0 else {'New moon':'New','First quarter':'Half','Full moon':'Full','Last quarter':'Half'}[n],12,500,W,'mm');text(im,cx,y+124,dt,12,400,SEC,'mm')
def one():
    b=Board(1300);F=WD-32;y=16;b.head(y,'Tonight, and where to look');y+=52
    for n,nm,f,h in((1,'Fists',c_fist,136),(2,'Clouds over the moon, sample',c_clear,152),(3,'The real path, by direction',c_path,216),(4,'Moon against the dark',c_strip,136),(5,'The dial’s week, as nights',c_week,212)):
        b.tag(16,y,n,nm);f(b,16,y+36,F);y+=36+h+20
    print('h1',y);return b.im.crop((0,0,b.im.width,px(y)))
def two():
    b=Board(1400);F=WD-32;Hf=(F-8)/2;x2=16+Hf+8;y=16;b.head(y,'Light, and the month ahead');y+=52
    b.tag(16,y,6,'The edge');c_edge(b,16,y+36,Hf);b.tag(x2,y,7,'Moonlight');c_bright(b,x2,y+36,Hf);y+=36+232+20
    b.tag(16,y,8,'Why a crescent');c_orbit(b,16,y+36,Hf);b.tag(x2,y,9,'30 nights');c_ring(b,x2,y+36,Hf);y+=36+208+20
    b.tag(16,y,10,'Light per night');c_bars(b,16,y+36,F);y+=36+160+20;b.tag(16,y,11,'Phases at their real distance');c_line(b,16,y+36,F);y+=36+144+20
    print('h2',y);return b.im.crop((0,0,b.im.width,px(y)))
def ring(b,x,y,w):
    im=b.im;b.card(x,y,w,200);cx,cy,R_=x+16+84,y+100,76
    for i in range(30):
        a=math.radians(-90+i*12);small(im,cx+R_*math.cos(a),cy+R_*math.sin(a),13,i,False,.3)
    rrect(im,(cx-1.5,cy-R_+10,cx+1.5,cy-R_+20),1.5,P);text(im,cx,cy-7,'New moon',16,500,W,'mm');text(im,cx,cy+14,'on Thursday',14,400,SEC,'mm')
    for i,(n,d) in enumerate((('First quarter','Jan 15'),('Full moon','Jan 22'),('Last quarter','Jan 29'))):
        yy=y+48+i*52;text(im,x+w-132,yy-10+10,n,14,500,W);text(im,x+w-132,yy+20,d,14,400,SEC)
def bars(b,x,y,w):
    im=b.im;b.card(x,y,w,160);text(im,x+16,y+28,'The moon will give the most light on Jan 22',16,500,W);st=(w-32)/30;by=y+124
    for i in range(30):
        l=INF[i]['lit'];cx=x+16+st*(i+.5);h=max(4,64*l);rrect(im,(cx-2,by-h,cx+2,by),2,P if i==0 else W if i==21 else w_(.6))
    for i,l in((0,'Today'),(7,'Jan 8'),(14,'15'),(21,'22'),(28,'29')):text(im,x+16+st*(i+.5) if i else x+16,y+142,l,12,400,W if i==21 else SEC,'mm' if i else 'lm')
def whole(H_):
    im=Image.new('RGB',(px(WD),px(H_)),BL);im.paste(behind().crop((0,0,px(WD),px(120))),(0,0));SZ=im.size;RT=WD-16;C=WD/2;text(im,24,22,'4:00',14,500,W)
    m=rmask(SZ,(0,TOP,WD,H_+60),28);im.paste(Image.new('RGB',SZ,BL),(0,0),m);im.paste(Image.new('RGB',SZ,OUT),(0,0),ImageChops.subtract(m,rmask(SZ,(1,TOP+1,WD-1,H_+60),27)))
    y=TOP+16;text(im,16,y+24,'Waning crescent',24,500,W);rrect(im,(RT-48,y,RT,y+48),24,GL,OUT);icon(im,'close',RT-36,y+12,24,W);text(im,16,y+56,'Friday, January 1',16,400,W);y+=68+24+48+24
    d=round(WD*.75);p=moonpic.draw(px(d),night=NIGHT,**geo);im.paste(p,(px(C-d/2),px(y)),p);y+=d+24;st=WD/7;AL=[1,.85,.7,.55]
    for i in range(-14,15):
        x=C+i*st/4;k=abs(i)/4;a=1-.45*min(1,k/3);big=i%4==0
        if i:q,h=(2,16) if big else(1,8);rrect(im,(x-q/2,y+44,x+q/2,y+44+h),q/2 if big else 0,mix(BL,W,a*(1 if big else .6)))
        if big:
            j=i//4;text(im,x,y+30,DAYS[j+3],14,500,P if j==0 else mix(BL,W,AL[abs(j)]),'mm')
            if j==-2:phase(im,x,y+8,16,-90)
    rrect(im,(C-2,y+44,C+2,y+76),2,W);y+=100
    b=types.SimpleNamespace(im=im);b.card=lambda x,y,w,h:rrect(im,(x,y,x+w,y+h),28,GL,OUT);F=WD-32;Hf=(F-8)/2
    c_clear(b,16,y,F);y+=160;c_path(b,16,y,F);y+=224;c_edge(b,16,y,Hf);c_bright(b,24+Hf,y,Hf);y+=240;ring(b,16,y,F);y+=208;bars(b,16,y,F);y+=168
    print('end',y);return im
def framed(im,w=1100):
    k=w/WD;h=int(HD*k);G=48;o=Image.new('RGB',(w+2*G,h+2*G),(0xF1,0xF1,0xEF));m=Image.new('L',(w*2,h*2),0);ImageDraw.Draw(m).rounded_rectangle((0,0,w*2-1,h*2-1),int(44*k*2),fill=255)
    o.paste(im.resize((w,h),Image.LANCZOS),(G,G),m.resize((w,h),Image.LANCZOS));return o
def save(im,name,scale=1): im.resize((round(im.width*scale),round(im.height*scale)),Image.LANCZOS).save(os.path.join(DOCS,'references',name),quality=88,optimize=True)
if __name__=='__main__':
    if 'options' in sys.argv: save(one(),'options/moon-cards-1.jpg',.6);save(two(),'options/moon-cards-2.jpg',.6)
    else:
        im=whole(1704);save(im,'moon-scrolled.jpg',.6);f=im.crop((0,0,im.width,px(915)));rrect(f,(WD/2-54,903,WD/2+54,907),2,W);save(framed(f),'moon.jpg')
