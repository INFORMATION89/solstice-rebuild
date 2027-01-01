"""Ideas for the hourly sheet, drawn with a real forecast: Mexico City, Nov 29 2026, 3 PM, as Open-Meteo gave it to Meridian's tests.

    python3 hours.py <folder of app/src/main/res> <forecast_mexico_city.json> <folder for the pictures>

Uses the drawing tools of ../moon/moon.py. It is a drawing, not the design.
"""
import sys,os,json
sys.path.insert(0,os.path.join(os.path.dirname(os.path.abspath(__file__)),'..','moon'))
JS,OUTD=sys.argv[2],sys.argv[3]
from moon import *
from datetime import timezone
d=json.load(open(JS));h=d['hourly'];Z=timezone(timedelta(seconds=d['utc_offset_seconds']));LAT,LON=d['latitude'],d['longitude']
rnd=lambda v:int(math.floor(v+.5))
H_=[dict(t=datetime.fromtimestamp(h['time'][i],Z).replace(tzinfo=None),f=h['apparent_temperature'][i],a=h['temperature_2m'][i],code=h['weather_code'][i],p=h['precipitation_probability'][i],mm=h['precipitation'][i],w=h['wind_speed_10m'][i]*3.6,g=h['wind_gusts_10m'][i]*3.6,day=h['is_day'][i]) for i in range(96)]
for a,b in zip(H_,H_[1:]):a['p'],a['mm']=b['p'],b['mm'];a['wetcode']=b['code'] if b['code']>50 else a['code']
H_=H_[:-1]
likely=lambda q:q['p']>=40 and q['mm']>=.2                                # the rain rule, docs/FORECAST.md
for q in H_:q['code']=q['wetcode'] if likely(q) and q['wetcode']>50 else 3 if q['code']>50 else q['code']      # D-052: a cloud when rain is unlikely
T0=datetime(2026,11,29,1 if 'rain' in sys.argv[4:] else 15);I0=[x['t'] for x in H_].index(T0)
at=lambda t:min(max((t-H_[0]['t']).total_seconds()/3600,0),95)
def val(t,k='f'):x=at(t);i=int(x);return H_[i][k]*(1-x+i)+H_[min(95,i+1)][k]*(x-i)
def kind(c):return 'clear' if c<2 else 'partly' if c==2 else 'cloudy' if c==3 else 'fog' if c<50 else 'rain'
el=lambda t:sun(LAT,LON,(t-timedelta(seconds=d['utc_offset_seconds'])).replace(tzinfo=timezone.utc))[0]
ICON={('clear',1):'sunny',('clear',0):'dark_mode',('partly',1):'partly_cloudy_day',('partly',0):'cloudy',('cloudy',1):'cloudy',('cloudy',0):'cloudy',('fog',1):'foggy',('fog',0):'foggy',('rain',1):'rainy',('rain',0):'rainy'}
NAME={'clear':'Clear','partly':'Partly cloudy','cloudy':'Cloudy','fog':'Fog','rain':'Rain'}
@functools.lru_cache(None)
def prof(n,hh): a=np.array(skyimg(n,60,hh,(.5,.25),None,res=2),float).mean(1);return a
def sky_at(t,hh):
    k=kind(H_[int(at(t))]['code']);e=el(t);N=NAME[k] if k!='clear' else 'Clear'
    if k in('clear','partly'):
        D,Nn=prof(N+' day',hh),prof(N+' night',hh);S=prof('Sunset' if t.hour>=12 else 'Sunrise',hh);W_=prof('Twilight',hh)
        st=[(-12,Nn),(-6,W_),(-4,W_),(-3.9,S),(0,S),(6,D)]
        if e>=6:return D
        if e<=-12:return Nn
        for (a,x),(b,y) in zip(st,st[1:]):
            if a<=e<=b:u=(e-a)/(b-a);return x*(1-u)+y*u
    D,Nn=prof(N+' day',hh),prof(N+' night',hh);u=min(1,max(0,(e+6)/6));return Nn*(1-u)+D*u
def ribbon(w,hh,t0,t1):
    """the sky of every hour, left to right, hour blending into hour"""
    n=px(w);m=px(hh);q=[t0+(t1-t0)*i/160 for i in range(161)];c=np.stack([sky_at(t,hh) for t in q],1);ker=np.ones(9)/9;c=np.stack([[np.convolve(np.pad(c[y,:,z],4,'edge'),ker,'valid') for y in range(c.shape[0])] for z in range(3)],-1)
    return Image.fromarray(c.round().clip(0,255).astype('uint8')).resize((n,m),Image.BICUBIC)
SUB='Mostly clear. There may be a little rain before 4 PM.';SKYN='Cloudy night' if 'rain' in sys.argv[4:] else 'Partly cloudy day';S_=SK[SKYN];IK=S_['ink'];WT=(255,255,255)
LX=lightpos(LAT,LON,(T0-timedelta(seconds=d['utc_offset_seconds'])).replace(tzinfo=timezone.utc))[0]
PAGE=skyimg(SKYN,WD,HD,LX).resize((px(WD),px(HD)),Image.BICUBIC)
SOFT=Image.blend(skyimg(SKYN,WD,HD,LX,None).resize((px(WD),px(HD)),Image.BICUBIC).filter(ImageFilter.GaussianBlur(px(24))),Image.new('RGB',PAGE.size,S_['col'][0]),.75)
NT=S_['ink']==W;CARD=Image.blend(SOFT,Image.new('RGB',SOFT.size,S_['col'][0] if NT else WT),.30);EDGE=.25 if NT else .5;RAIN=h2('A7D4E4') if NT else h2('00538A')
ink=lambda a:mix(S_['col'][0],IK,a);SECI=ink(.85);LINE=mix(S_['col'][0],WT,.5)
ORG,BLU=h2('F37420'),h2('97ACC8')
def fit(im,src):return src if im.size==src.size else src.resize(im.size)
class Sh:
    def __init__(s,medium,H,top=458):
        s.im=Image.new('RGB',(px(WD),px(H)));pg=Image.blend(PAGE,Image.new('RGB',PAGE.size,BL),.32);s.im.paste(pg,(0,0));s.H=H
        top=top if medium else 44;im=s.im
        if medium:hero(im);im.paste(Image.blend(im,Image.new('RGB',im.size,BL),.0))
        s.soft=SOFT.resize(im.size);s.cardsrc=CARD.resize(im.size);m=rmask(im.size,(0,top,WD,H+60),28);im.paste(s.soft,(0,0),m);o=ImageChops.subtract(m,rmask(im.size,(1,top+1,WD-1,H+60),27)).point(lambda v:int(v*EDGE));im.paste(Image.new('RGB',im.size,WT),(0,0),o)
        rrect(im,(WD/2-16,top+16,WD/2+16,top+20),2,ink(.75));s.y=top+36
    def head(s,title,sub):
        im=s.im;text(im,16,s.y+24,title,24,500,IK);rrect(im,(WD-64,s.y,WD-16,s.y+48),24,s.cardsrc,WT,1,EDGE);icon(im,'close',WD-52,s.y+12,24,IK);s.y+=56;text(im,16,s.y+12,sub,16,400,IK);s.y+=24+16
    def card(s,y,h,x=16,w=WD-32):rrect(s.im,(x,y,x+w,y+h),28,s.cardsrc,WT,1,EDGE)
def hero(im):
    dk=mix(IK,BL,.0);c=WD/2;text(im,c,120,'Mexico City',24,500,dk,'mm');text(im,c,150,'Mexico',14,400,dk,'mm');text(im,c,222,f'{rnd(H_[I0]["f"])}°',114,300,dk,'mm');text(im,c,300,NAME[kind(H_[I0]['code'])],20,500,dk,'mm');text(im,c,330,f'Actual {rnd(H_[I0]["a"])}°C',14,400,dk,'mm')
def hourlab(t,first):return t.strftime('%-I %p') if first or t.hour in(0,12) else t.strftime('%-I')
def runs(t0,n,step=1):
    o=[]
    for i in range(0,n):
        x=H_[int(at(t0))+i];ic=ICON[(kind(x['code']),x['day'])]
        if o and o[-1][0]==ic:o[-1][2]=i
        else:o.append([ic,i,i])
    return o
def curve(im,x0,x1,t0,t1,fy,col,wd=3,n=240,inkof=None):
    dr=ImageDraw.Draw(im);p=[(x0+(x1-x0)*i/n,fy(val(t0+(t1-t0)*i/n))) for i in range(n+1)]
    for i in range(n):
        c=col if inkof is None else inkof(i/n);a,b=p[i],p[i+1];dr.line([(a[0]*K,a[1]*K),(b[0]*K,b[1]*K)],fill=c,width=px(wd));r=wd*K/2;dr.ellipse((b[0]*K-r,b[1]*K-r,b[0]*K+r,b[1]*K+r),fill=c)
    return p
def strip(s,x,y,w,hh,t0,t1,lo,hi,icons=True,marks=(),now=None,radius=18):
    """Idea 1: the coming skies, with the temperature as a line across them"""
    im=s.im;rb=ribbon(w,hh,t0,t1);full=Image.new('RGB',im.size);full.paste(rb,(px(x),px(y)));rrect(im,(x,y,x+w,y+hh),radius,full,WT,1,EDGE);arr=np.array(rb);T=(t1-t0).total_seconds();fx=lambda t:x+w*(t-t0).total_seconds()/T
    fy=lambda v:y+14+(hh-14-(40 if icons else 14))*(1-(v-lo)/(hi-lo))
    def inkof(u,yy=None):
        c=arr[:,min(arr.shape[1]-1,int(u*arr.shape[1]))].astype(float).mean(0);return INK if lum(c)>.18 else W
    curve(im,x,x+w,t0,t1,fy,None,2.5,inkof=inkof) if False else None
    layer=Image.new('RGB',im.size);layer.paste(im);p=curve(layer,x,x+w,t0,t1,fy,None,2.5,inkof=inkof);im.paste(layer,(0,0),rmask(im.size,(x+1,y+1,x+w-1,y+hh-1),radius-1))
    if icons:
        n=int(T//3600)
        for ic,a,b in runs(t0,n):
            xa,xb=x+w*a/n,x+w*(b+1)/n
            if xb-xa<26:continue
            c=(xa+xb)/2;col=inkof((c-x)/w);top_=max(H_[int(at(t0))+j]['p'] for j in range(a,b+1)) if ic=='rainy' else 0;l=f'{top_}%' if top_ else '';k=(tw(l,12,500)+4)/2 if l and xb-xa>tw(l,12,500)+34 else 0;icon(im,ic,c-10-k,y+hh-30,20,col)
            if k:text(im,c-k+14,y+hh-20,l,12,500,col)
    if now is not None:
        X=fx(now);Y=fy(val(now));c=inkof((X-x)/w);rrect(im,(X-.75,y+1,X+.75,y+hh-1),0,mix(tuple(arr[arr.shape[0]//2,int((X-x)/w*arr.shape[1])]),c,.6));ImageDraw.Draw(im).ellipse([q*K for q in(X-7,Y-7,X+7,Y+7)],fill=c)
    return fx,fy
WET='rain' in sys.argv[4:];HEAD=('It will rise to 18° by 1 PM','Rain from 3 to 8 AM, then sunny.') if WET else ('It will drop to 6° by 3 AM',SUB)
def one(large):
    s=Sh(not large,915,519);im=s.im;s.head(*HEAD);t1=T0+timedelta(hours=12);x,w=32,WD-64;y=s.y;s.card(y,208)
    T=43200;fx=lambda t:x+w*(t-T0).total_seconds()/T
    for t in(0,3,6,9,12):
        q=T0+timedelta(hours=t);l=f'{rnd(val(q))}°';text(im,min(max(fx(q),x+tw(l,16,500)/2),x+w-tw(l,16,500)/2),y+28,l,16,500,IK,'mm')
    touch=T0+timedelta(hours=3 if WET else 4);strip(s,x,y+46,w,88,T0,t1,4,19,now=touch)
    for t in(0,3,6,9,12):
        q=T0+timedelta(hours=t);l='Now' if t==0 else hourlab(q,t==3 and WET);text(im,min(max(fx(q),x+tw(l,12)/2),x+w-tw(l,12)/2),y+150,l,12,400,SECI,'mm')
    q=H_[int(at(touch))];text(im,x,y+182,touch.strftime('%-I %p'),16,500,IK);text(im,x+56,y+182,f'{rnd(q["f"])}°, {"rain" if likely(q) else "cloudy"}. Wind {rnd(q["w"])} km/h, {q["p"]}% rain',14,400,SECI);s.y=y+216
    if large:
        for ttl,a,n in((('The rest of today will reach 18°',datetime(2026,11,29,12),12),) if False else ())+((('Tomorrow will be sunny, up to 19°',datetime(2026,11,30),24),)+(() if WET else (('Tuesday will start with fog and reach 21°',datetime(2026,12,1),24),))):
            y=s.y;s.card(y,166);text(im,x,y+28,ttl,16,500,IK);strip(s,x,y+48,w,80,a,a+timedelta(hours=n),3,22)
            for t in(0,6,12,18,24):l=['12 AM','6','12 PM','6','12 AM'][t//6];text(im,min(max(x+w*t/n,x+tw(l,12)/2),x+w-tw(l,12)/2),y+144,l,12,400,SECI,'mm')
            s.y+=174
        y=s.y;raincard(s,y,True);s.y=y+(168 if WET else 84);y=s.y;s.card(y,150);windcard(s,y)
    return s
def raincard(s,y,ticks=False):
    """Rain over 48 hours, drawn like the rain card's graph: height is the amount, dots are dry hours"""
    im=s.im;x,w=32,WD-64;s.card(y,160 if WET else 76)
    a,b=('Rain from 3 to 8 AM','Up to 90% chance, about 3 mm in all') if WET else('There may be a little rain before 4 PM','40% chance now, under 10% from 6 PM')
    text(im,x,y+28,a,16,500,IK);text(im,x,y+50,b,14,400,SECI)
    if not WET:return                                                   # no empty graph
    n=48;st=w/n;by=y+(122 if WET else 112);hm=48 if WET else 36
    for i in range(n):
        q=H_[I0+i];X=x+st*(i+.5)
        if likely(q):hh=max(6,hm*min(1,q['mm']/2.5));rrect(im,(X-1.5,by-hh,X+1.5,by),1.5,RAIN)
        else:ImageDraw.Draw(im).ellipse([v*K for v in(X-1.5,by-3,X+1.5,by)],fill=ink(.5))
    lab(im,x,w,st,by+18)
def lab(im,x,w,st,y):
    for i in range(48):
        t=T0+timedelta(hours=i);l='Now' if i==0 else t.strftime('%-I %p') if t.hour in(0,12) else None
        if l and (i==0 or i>5):X=x+st*(i+.5);text(im,min(max(X,x+tw(l,12)/2),x+w-tw(l,12)/2),y,l,12,400,SECI,'mm')
def windcard(s,y):
    im=s.im;x,w=32,WD-64;q=max(H_[I0:I0+48],key=lambda q:q['w']);text(im,x,y+28,f'Light wind, strongest at {q["t"].strftime("%-I %p")}',16,500,IK);text(im,x,y+50,f'{rnd(q["w"])} km/h, with gusts of {rnd(q["g"])}',14,400,SECI);n=48;st=w/n
    for i in range(n):q=H_[I0+i];hh=max(2,40*q['w']/20);X=x+st*(i+.5);rrect(im,(X-1.5,y+112-hh,X+1.5,y+112),1.5,ink(1 if i==0 else .6))
    lab(im,x,w,st,y+130)
def two(large):
    s=Sh(not large,915);im=s.im;s.head('It will drop to 6° by 3 AM',SUB);y=s.y;s.card(y,915-y+40);y+=12;rh=32;x=32;i=0;bx=124;bw=WD-32-bx-(96 if large else 40);lo,hi=2,22
    if large:text(im,WD-32-52,y+10,'Rain',12,400,SECI,'rm');text(im,WD-32,y+10,'km/h',12,400,SECI,'rm');y+=20
    rows=[];day=T0.date();yy=y
    while yy<915 and i<48:
        q=H_[I0+i]
        if q['t'].date()!=day:
            day=q['t'].date();text(im,x,yy+24,q['t'].strftime('%A'),16,500,IK);yy+=40
        rows.append((yy,q,i));yy+=rh;i+=1
    for yy,q,i in rows:
        c=yy+rh/2;text(im,x,c,'Now' if i==0 else q['t'].strftime('%-I %p'),14,500 if i==0 else 400,IK if i==0 else SECI);v=q['f'];L=max(14,bw*(v-lo)/(hi-lo));g=Image.new('RGB',(px(bw),1));[g.putpixel((k,0),mix(BLU,ORG,k/px(bw))) for k in range(px(bw))];f=Image.new('RGB',im.size);f.paste(g.resize((px(bw),px(14))),(px(bx),px(c-7)));rrect(im,(bx,c-7,bx+L,c+7),7,f);text(im,bx+L+8,c,f'{rnd(v)}°',16,500,IK)
        if large:text(im,WD-32-52,c,f'{q["p"]}%' if q['p']>=10 else '',14,400,SECI,'rm');text(im,WD-32,c,str(rnd(q['w'])),14,400,SECI,'rm')
    grp=[]
    for r in rows:
        ic=ICON[(kind(r[1]['code']),r[1]['day'])];
        if grp and grp[-1][0]==ic and r[0]-grp[-1][2]<=rh+1:grp[-1][2]=r[0]
        else:grp.append([ic,r[0],r[0]])
    for ic,a,b in grp:
        m=(a+b)/2+rh/2;icon(im,ic,96-10-4,m-10,20,IK)
        if b-a>=2*rh-1:
            for p,q_ in((a+8,m-14),(m+14,b+rh-8)):rrect(im,(91,p,93,q_),1,ink(.25))
    return s
def three(large):
    s=Sh(not large,915,503);im=s.im;s.head('It will drop to 6° by 3 AM',SUB);x,w=32,WD-64
    def graph(y,t0,hrs,hh,lo,hi,labs,ticks):
        t1=t0+timedelta(hours=hrs);fx=lambda t:x+w*(t-t0).total_seconds()/3600/hrs;fy=lambda v:y+hh*(1-(v-lo)/(hi-lo));p=[(x+w*i/240,fy(val(t0+(t1-t0)*i/240))) for i in range(241)]
        m=Image.new('L',im.size,0);ImageDraw.Draw(m).polygon([(a*K,b*K) for a,b in p]+[((x+w)*K,(y+hh+8)*K),(x*K,(y+hh+8)*K)],fill=255);g=np.zeros((im.size[1],im.size[0]));a,b=px(y),px(y+hh+8);g[a:b]=np.linspace(.3,0,b-a)[:,None];im.paste(Image.new('RGB',im.size,ORG),(0,0),Image.fromarray((np.array(m)/255*g*255).astype('uint8')))
        dr=ImageDraw.Draw(im)
        for i in range(240):
            c=mix(BLU,ORG,(val(t0+(t1-t0)*i/240)-lo)/(hi-lo));A,B=p[i],p[i+1];dr.line([(A[0]*K,A[1]*K),(B[0]*K,B[1]*K)],fill=c,width=px(3));dr.ellipse(((B[0]-1.5)*K,(B[1]-1.5)*K,(B[0]+1.5)*K,(B[1]+1.5)*K),fill=c)
        for t,up in labs:l=f'{rnd(val(t))}°';X=min(max(fx(t),x+tw(l,16,500)/2),x+w-tw(l,16,500)/2);text(im,X,fy(val(t))+(-18 if up else 20),l,16,500,IK,'mm')
        for t,l in ticks:text(im,min(max(fx(t),x+tw(l,12)/2),x+w-tw(l,12)/2),y+hh+(56 if hrs==12 else 40),l,12,400,SECI,'mm')
        if t0==T0:ImageDraw.Draw(im).ellipse([v*K for v in(x-1,fy(val(t0))-7,x+13,fy(val(t0))+7)],fill=ORG)
        if hrs==12:
            for ic,a,b in runs(t0,hrs):
                c=x+w*(a+b+1)/2/hrs;icon(im,ic,c-10,y+hh+16,20,IK)
                for p_,q_ in((x+w*a/hrs+6,c-16),(c+16,x+w*(b+1)/hrs-6)):
                    if q_-p_>6:rrect(im,(p_,y+hh+25,q_,y+hh+27),1,ink(.25))
    D=lambda d_,h_:datetime(2026,11,29)+timedelta(days=d_,hours=h_)
    y=s.y;s.card(y,224);graph(y+48,T0,12,100,5,18,[(D(0,15),True),(D(0,20),True),(D(1,3),True)],[(D(0,15),'Now'),(D(0,18),'6 PM'),(D(0,21),'9'),(D(1,0),'12 AM'),(D(1,3),'3')]);s.y=y+232
    if large:
        y=s.y;s.card(y,194);text(im,x,y+28,'The next two days will be warmer',16,500,IK);graph(y+70,T0,48,64,3,22,[(D(1,7),False),(D(1,14),True),(D(2,7),False),(D(2,14),True)],[(D(0,15),'Now'),(D(1,0),'Mon'),(D(1,12),'12 PM'),(D(2,0),'Tue'),(D(2,12),'12 PM')]);s.y+=202;y=s.y;s.card(y,150);windcard(s,y);s.y+=158;y=s.y
        raincard(s,y)
    return s
def board(ims,names,out,w=560):
    k=w/WD;G=36;h_=round(HD*k);o=Image.new('RGB',(len(ims)*(w+G)+G,h_+2*G+40),(0xF1,0xF1,0xEF));dr=ImageDraw.Draw(o)
    for i,(im,l) in enumerate(zip(ims,names)):
        x=G+i*(w+G);m=Image.new('L',(w*2,h_*2),0);ImageDraw.Draw(m).rounded_rectangle((0,0,w*2-1,h_*2-1),int(44*k*2),fill=255);dr.text((x+8,G+10),l,font=font(8,500),fill=INK,anchor='lm');o.paste(im.resize((w,h_),Image.LANCZOS),(x,G+40),m.resize((w,h_),Image.LANCZOS))
    o.save(f'{OUTD}/{out}')
if __name__=='__main__':
    a=sys.argv[4:] or['half','full']
    if 'rain' in a:board([one(False).im,one(True).im],['Idea 1 on a rainy day','Pulled up'],'Hourly 3, idea 1 on a rainy day.png')
    if 'half' in a:board([f(False).im for f in(one,two,three)],['1  The coming skies','2  Down the hours','3  One line'],'Hourly 1, opened halfway.png')
    if 'full' in a:board([f(True).im for f in(one,two,three)],['1  The coming skies','2  Down the hours','3  One line'],'Hourly 2, pulled up.png')
