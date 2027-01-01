"""Draws every picture of the moon sheet: the passed one, a growing moon, a full moon behind clouds, a moon that isn't up, another date and 200% text.

    python3 docs/references/source/moon/states.py <folder of app/src/main/res> <folder for the pictures> [0 1 2 3]

0 is the passed sheet, moon.jpg and moon-scrolled.jpg, with the path drawn the newer way. moon.py has the tools this uses, and the card ideas.

The moon is real for Tijuana, worked out by sky.py. The clouds are samples.
It is a drawing, not the design: build from docs/SHEETS_AND_MOON.md.
"""
import sys
from moon import *
OUTD=sys.argv[2]
L16,L14,L12=24,20,16
GEO=('blon','blat','slon','slat','limb','q')
DIR8=['north','northeast','east','southeast','south','southwest','west','northwest']
def t12(t):return (t+timedelta(seconds=30)).strftime('%-I:%M %p')
def wrap(s,sz,w,mx):
    o=[];c=''
    for k in s.split(' '):
        n=(c+' '+k).strip()
        if tw(n,sz,w)<=mx or not c:c=n
        else:o.append(c);c=k
    return o+[c]
FULLNIGHT=100                                                          # set below: the night of the full moon's own date counts as 100%
class Night:
    """One moment. today = the day the sheet was opened, when the dial sits on another date."""
    def __init__(s,now,cloud=None,today=None,sc=1):
        s.now=now;s.cloud=cloud;s.today=today or now;s.other=s.today.date()!=now.date();s.sc=sc;s.m=sky.moon(now)
        o=sky.obs(ephem.Date(now+timedelta(hours=8)));M=ephem.Moon;S=ephem.Sun
        s.up=s.m['alt']>0
        if s.other:                                                     # the pass that starts on that date
            o=sky.obs(ephem.Date(datetime(now.year,now.month,now.day)+timedelta(hours=8)));s.rise=sky.loc(o.next_rising(M()))
        else:s.rise=sky.loc(o.previous_rising(M()) if s.up else o.next_rising(M()))
        s.set=sky.loc(sky.obs(ephem.Date(s.rise+timedelta(hours=8,minutes=5))).next_setting(M()))
        mid=s.rise+(s.set-s.rise)/2;oo=sky.obs(ephem.Date(mid+timedelta(hours=8)))
        ts=[s.rise+timedelta(minutes=i) for i in range(int((s.set-s.rise).total_seconds()//60)+1)];al=[sky.moon(t)['alt'] for t in ts[::10]];s.top=ts[::10][int(np.argmax(al))];s.topalt=max(al)
        n0=datetime(now.year,now.month,now.day,12) if now.hour>=12 or s.other else datetime(now.year,now.month,now.day,12)-timedelta(days=1);q=sky.obs(ephem.Date(n0+timedelta(hours=8)))
        s.sunset=sky.loc(q.next_setting(S()));s.sunrise=sky.loc(q.next_rising(S()))
        s.lit=[sky.moon(now+timedelta(days=i))['lit'] for i in range(4)];s.lean=s.now if s.up and not s.other else s.top
        s.geo={k:sky.moon(s.now)[k] for k in GEO};lm=sky.moon(s.lean);s.geo['limb'],s.geo['q']=lm['limb'],lm['q']
        s.grow=s.lit[1]>s.lit[0]
    def light(s):
        """the brightest it gets while it's up in the dark"""
        t,e=max(s.rise,s.sunset),min(s.set,s.sunrise);o=0
        while t<=e:a=math.degrees(math.acos(min(1,max(-1,2*sky.moon(t)['lit']-1))));o=max(o,10**(-.4*(.026*a+4e-9*a**4))*100);t+=timedelta(minutes=20)
        return min(100,o/FULLNIGHT*100)
    def name(s):
        p=('Waxing','Waning')[not s.grow]
        for f,l in((ephem.next_new_moon,'New moon'),(ephem.next_first_quarter_moon,'First quarter'),(ephem.next_full_moon,'Full moon'),(ephem.next_last_quarter_moon,'Last quarter')):
            if sky.loc(f(ephem.Date(s.now-timedelta(days=2)))).date()==s.now.date():return l            # a main phase names its own date, here and on the dial
        return p+(' crescent' if s.lit[0]<.47 else ' gibbous')
FULLNIGHT=Night(datetime(2027,1,22,20,0)).light();print('a full moon night, of the formula peak',FULLNIGHT)
class Sheet:
    def __init__(s,n,h,hour=None,w=WD):
        s.n=n;s.im=Image.new('RGB',(px(w),px(h)),BL);s.y=0;s.sc=n.sc;s.hour=hour
    # text that wraps: returns the y under it
    def para(s,x,y,t,sz,w,col,lh,mx,an='lm'):
        z=sz*s.sc
        for l in(wrap(t,z,w,mx) if isinstance(t,str) else t):text(s.im,x,y+lh*s.sc/2,l,z,w,col,an);y+=lh*s.sc
        return y
    def card(s,x,y,w,h):rrect(s.im,(x,y,x+w,y+h),28,GL,OUT)
    def box(s,x,y,w,f):
        """draw once to measure, then draw the card and its content"""
        keep=s.im;s.im=Image.new('RGB',(px(WD),px(700)),BL);h=f(x,0,w)+16;s.im=keep;s.card(x,y,w,h);f(x,y,w);return h
    def moonat(s,cx,cy,d,g,fade=1,night=.02):
        p=moonpic.draw(px(d),night=night,**g)
        if fade<1:p=p.copy();p.putalpha(p.getchannel('A').point(lambda v:int(v*fade)))
        s.im.paste(p,(px(cx-d/2),px(cy-d/2)),p)
    def header(s):
        n=s.n;RT=WD-16;C=WD/2;im=s.im;H_=im.height/K;t=s.n.today
        im.paste(behind('Clear night' if not n.cloud or max(n.cloud[1])<.5 else 'Cloudy night').crop((0,0,px(WD),px(120))),(0,0))
        text(im,24,22,(t.strftime('%-I:%M')),14,500,W);m=rmask(im.size,(0,TOP,WD,H_+60),28);im.paste(Image.new('RGB',im.size,BL),(0,0),m);im.paste(Image.new('RGB',im.size,OUT),(0,0),ImageChops.subtract(m,rmask(im.size,(1,TOP+1,WD-1,H_+60),27)))
        y=TOP+16;rrect(im,(RT-48,y,RT,y+48),24,GL,OUT);icon(im,'close',RT-36,y+12,24,W)
        y=s.para(16,y+(8 if s.sc==1 else 0),n.name(),24,500,W,32,WD-32-56)+4;y=s.para(16,y,n.now.strftime('%A, %B %-d'),16,400,W,24,WD-32)+24+48+24
        d=round(WD*.75);s.moonat(C,y+d/2,d,n.geo);y+=d+24;st=WD/7;AL=[1,.85,.7,.55];sh=20*(s.sc-1)
        main=s.phases()
        for i in range(-14,15):
            x=C+i*st/4;k=abs(i)/4;a=1-.45*min(1,k/3);big=i%4==0
            if i:q,h=(2,16) if big else(1,8);rrect(im,(x-q/2,y+44+sh,x+q/2,y+44+h+sh),q/2 if big else 0,mix(BL,W,a*(1 if big else .6)))
            if big:
                j=i//4;D=n.now+timedelta(days=j);td=D.date()==n.today.date()
                if s.sc==1 or j%2==0:text(im,x,y+30+sh/2,'Today' if td else D.strftime('%a'),14*s.sc,500,mix(BL,P,AL[abs(j)]) if td else mix(BL,W,AL[abs(j)]),'mm')
                if D.date() in main:phase(im,x,y+8,16,main[D.date()])
        rrect(im,(C-2,y+44+sh,C+2,y+76+sh),2,W)
        if n.other and abs((n.now.date()-n.today.date()).days)>3:                                            # the way back to today, at the edge it lies beyond
            back=n.now.date()>n.today.date();x=8 if back else WD-48;rrect(im,(x,y+10,x+40,y+50),20,GL,OUT)
            cx=x+20;q=-1 if back else 1;d_=ImageDraw.Draw(im);pts=[(cx-q*3,y+23),(cx+q*4,y+30),(cx-q*3,y+37)];line(im,pts,2.25,P)
        s.y=y+100+sh;return s
    def phases(s):
        o={};t=ephem.Date(s.n.now-timedelta(days=12))
        for f,a in((ephem.next_new_moon,180),(ephem.next_first_quarter_moon,90),(ephem.next_full_moon,0),(ephem.next_last_quarter_moon,-90)):o[sky.loc(f(t)).date()]=a
        return o
    # ---- cards
    def clouds(s,title,detail,at=None):
        n=s.n;im=lambda:s.im;t0,t1=max(n.rise,n.sunset),min(n.set,n.sunrise)
        def f(x,y,w):
            y=s.para(x+16,y+16,title,16,500,W,L16,w-32);y=s.para(x+16,y+2,detail,14,400,SEC,L14,w-32)+10;x0,x1,h=x+16,x+w-16,36;T=(t1-t0).total_seconds();fx=lambda t:x0+(x1-x0)*(t-t0).total_seconds()/T;I=s.im
            N=(px(x1)-px(x0),px(h));cl=np.interp(np.linspace(0,1,N[0]),*n.cloud);rg=np.random.default_rng(4);A=sum(np.array(Image.fromarray((rg.random((3*2**i,14*2**i))*255).astype('uint8')).resize(N,Image.BICUBIC),float)/255*.5**i for i in range(4))/1.875
            a=np.clip((A-.62+cl[None]*.55)*2.6,0,1)*np.minimum(1,cl[None]*1.5);a=a*(.9 if min(n.cloud[1])>.5 else 1)
            band=Image.new('RGB',I.size,BL);tm=at or max(t0+(t1-t0)*.06,n.now);k=s.im;s.im=band;s.moonat(min(max(fx(tm),x0+18),x1-18),y+18,28,{**n.geo});s.im=k
            band.paste(Image.new('RGB',N,mix(BL,SK['Cloudy night']['col'][4],.9)),(px(x0),px(y)),Image.fromarray((a*255).astype('uint8')))
            I.paste(band,(0,0),rmask(I.size,(x0,y,x1,y+h),18));o=ImageChops.subtract(rmask(I.size,(x0,y,x1,y+h),18),rmask(I.size,(x0+1,y+1,x1-1,y+h-1),17)).point(lambda v:v//4);I.paste(Image.new('RGB',I.size,W),(0,0),o)
            hrs=[];t=(t0+timedelta(minutes=59)).replace(minute=0,second=0);step=(1 if T<6*3600 else 2)*(2 if s.sc>1 else 1)
            while t<=t1:hrs.append(t);t+=timedelta(hours=1)
            for i,t in enumerate([q for q in hrs if (q-hrs[0]).total_seconds()/3600%step==0]):
                X=fx(t);l=t.strftime('%-I %p') if i==0 or t.hour==0 else t.strftime('%-I');hw=tw(l,12*s.sc)/2
                if X+hw>x1+4:continue
                text(I,max(X,x0+hw),y+h+16+4*(s.sc-1),l,12*s.sc,400,SEC,'mm')
            return y+h+24*(1 if s.sc==1 else 1.5)
        s.y+=s.box(16,s.y,WD-32,f)+8;return s
    def path(s,title,at=None,dim=False,labels=('East','South','West')):
        n=s.n
        def f(x,y,w):
            I=s.im;y=s.para(x+16,y+16,title,16,500,W,L16,w-32);hm_=88;gy=y+hm_+28;half=(w-32)/2;cx=x+w/2
            def P2(t):m=sky.moon(t);a,z=math.radians(m['alt']),math.radians(m['az']);return cx-math.cos(a)*math.sin(z)*half,gy-max(0,math.sin(a))*hm_
            ts=[];t=n.rise
            while t<n.set:ts.append(t);t+=timedelta(minutes=5)
            ts.append(n.set);q=[(t,)+P2(t) for t in ts];here=at or n.now
            line(I,[(x+16,gy),(x+w-16,gy)],1,w_(.25));gone=[(a,b) for t,a,b in q if t<=n.now and not n.other and n.up];rest=[(a,b) for t,a,b in q if (t,a,b) and (n.other or not n.up or t>=n.now)]
            if len(rest)>1:line(I,rest,2,w_(.7))
            if len(gone)>1:line(I,gone,3,P)
            mx,my=P2(here) if n.up or n.other else P2(n.rise)
            if n.up or n.other:ImageDraw.Draw(I).ellipse([v*K for v in(mx-20,my-20,mx+20,my+20)],fill=GL);s.moonat(mx,my,32,n.geo)
            else:                                                       # waiting under the horizon, only its top showing
                mx=min(max(mx,x+34),x+w-34);ImageDraw.Draw(I).ellipse([v*K for v in(mx-20,my-20,mx+20,my+20)],fill=GL);p=moonpic.draw(px(32),night=.02,**n.geo);c=p.crop((0,0,p.width,p.height//2));I.paste(c,(px(mx-16),px(my-16)),c);line(I,[(mx-20,gy),(mx+20,gy)],1,w_(.25))
            yy=gy+6
            if s.sc==1:
                for (t,l) in((n.rise,'Rises'),(n.set,'Sets')):
                    X=P2(t)[0];hw=tw(t12(t),12,500)/2;X=min(max(X,x+16+hw),x+w-16-hw);text(I,X,yy+8,t12(t),12,500,W,'mm');text(I,X,yy+24,l,12,400,SEC,'mm')
                yy+=40
            else:
                for a,(t,l) in(('lm',(n.rise,'Rises')),('rm',(n.set,'Sets'))):
                    X=x+16 if a=='lm' else x+w-16;text(I,X,yy+16,t12(t),24,500,W,a);text(I,X,yy+48,l,24,400,SEC,a)
                yy+=72
            for X,l,a in((x+16,labels[0],'lm'),(cx,labels[1],'mm'),(x+w-16,labels[2],'rm')):text(I,X,yy+8*s.sc,l,12*s.sc,400,SEC,a)
            return yy+16*s.sc
        s.y+=s.box(16,s.y,WD-32,f)+8;return s
    def edge(s,x,y,w,title,detail,base=0):
        n=s.n;y=s.para(x+16,y+16,title,16,500,W,L16,w-32);y=max(y,base);y=s.para(x+16,y+2,detail,14,400,SEC,L14,w-32)+12;D=112;k=2;N=px(D)*k;yy,xx=np.mgrid[0:N,0:N];X=(xx+.5)/N*2-1;Y=1-(yy+.5)/N*2;r=X*X+Y*Y;rot=math.radians(n.geo['limb']-n.geo['q'])
        u=-X*math.sin(rot)+Y*math.cos(rot);v=X*math.cos(rot)+Y*math.sin(rot);e=np.sqrt(np.clip(1-v*v,0,1));cs=[1-2*l for l in n.lit];cnt=sum((u>c*e).astype(int) for c in cs);L=np.array([.09,.38,.58,.79,1.])[cnt]
        for c in cs:
            if c>-.995:L=np.where((np.abs(u-c*e)<.011)&(cnt>0),.03,L)
        A=np.clip((1-np.sqrt(r))*N/2,0,1);c=np.stack([GL[i]+(W[i]-GL[i])*L for i in range(3)],-1);o=Image.fromarray(np.dstack([c,A*255]).round().astype('uint8')).resize((px(D),)*2,Image.LANCZOS);s.im.paste(o,(px(x+w/2-D/2),px(y)),o);return y+D
    def dots(s,x,y,w,title,detail,base=0):
        n=s.n;v=round(n.light());y=s.para(x+16,y+16,title,16,500,W,L16,w-32);y=max(y,base);y=s.para(x+16,y+2,detail,14,400,SEC,L14,w-32)+12;g=11.2;x0=x+w/2-4.5*g;y0=y+56-4.5*g
        for i in range(100):
            cx,cy=x0+(i%10)*g,y0+(9-i//10)*g;r=3.2;ImageDraw.Draw(s.im).ellipse([q*K for q in(cx-r,cy-r,cx+r,cy+r)],fill=(0xFC,0xF8,0xEE) if i<v else w_(.16))
        return y+112
    def pair(s,a,b):
        if s.sc==1:
            w=(WD-40)/2;nl=max(len(wrap(t,16,500,w-32)) for t,_ in(a,b));base=16+nl*24;nd=max(len(wrap(d,14,400,w-32)) for _,d in(a,b))
            pad=lambda t,d:(wrap(t,16,500,w-32),wrap(d,14,400,w-32)+['']*(nd-len(wrap(d,14,400,w-32))))
            A,B=pad(*a),pad(*b);h=base+2+nd*20+12+112+16;y=s.y
            for x,f,(t,d) in((16,s.edge,A),(24+w,s.dots,B)):s.card(x,y,w,h);f(x,y,w,t,d,y+base)
            s.y+=h+8
        else:
            for f,(t,d) in((s.edge,a),(s.dots,b)):s.y+=s.box(16,s.y,WD-32,lambda x,y,w:f(x,y,w,t,d))+8
        return s
    def nights(s,mid,rest,best,bestlabel):
        """30 nights and Light per night, always from today"""
        T=s.n.today;inf=[sky.moon(T+timedelta(days=i)) for i in range(30)];[q.__setitem__('lit',max(sky.moon(datetime(T.year,T.month,T.day)+timedelta(days=i,hours=k))['lit'] for k in range(0,25,3))) for i,q in enumerate(inf)];sc=s.sc;F=WD-32;x=16
        def ring(x,y,w):
            cx=x+(100 if sc==1 else w/2);cy=y+(100 if sc==1 else 16+84*1.9);R_=76 if sc==1 else 76*1.9;d=13 if sc==1 else 22
            for i in range(30):
                a=math.radians(-90+i*12);X,Y=cx+R_*math.cos(a),cy+R_*math.sin(a);s.moonat(X,Y,d,dict(slon=round(inf[i]['slon'],1)),night=.035);o=Image.new('L',s.im.size,0);ImageDraw.Draw(o).ellipse((px(X-d/2),px(Y-d/2),px(X+d/2)-1,px(Y+d/2)-1),outline=int(255*.3),width=px(.75));s.im.paste(Image.new('RGB',s.im.size,W),(0,0),o)
            g=10 if sc==1 else 16;rrect(s.im,(cx-1.5,cy-R_+g,cx+1.5,cy-R_+g+10),1.5,P);ml=mid[0].split('|');k=12*sc*(len(ml)-1);[text(s.im,cx,cy-7*sc-k+24*sc*j,l,16*sc,500,W,'mm') for j,l in enumerate(ml)];text(s.im,cx,cy+14*sc+k,mid[1],14*sc,400,SEC,'mm')
            if sc==1:
                X=x+w-16-max(116,max(tw(a,14,500) for a,_ in rest))
                for i,(a,b) in enumerate(rest):yy=y+48+i*52;text(s.im,X,yy,a,14,500,W);text(s.im,X,yy+20,b,14,400,SEC)
                return y+184
            yy=cy+R_+d/2+16
            for a,b in rest:text(s.im,x+16,yy+20,a,28,500,W);text(s.im,x+w-16,yy+20,b,28,400,SEC,'rm');yy+=48
            return yy-8
        s.y+=s.box(x,s.y,F,ring)+8
        def bars(x,y,w):
            y=s.para(x+16,y+16,best[1],16,500,W,L16,w-32)+20;st=(w-32)/30;by=y+64
            for i in range(30):l=inf[i]['lit'];cx=x+16+st*(i+.5);h=max(4,64*l);rrect(s.im,(cx-2,by-h,cx+2,by),2,P if i==0 and i!=best[0] else W if i==best[0] else w_(.6))
            for i,l in bestlabel:
                X=x+16+st*(i+.5);z=12*sc;hw=tw(l,z)/2;X=min(max(X,x+16+hw),x+w-16-hw);text(s.im,X,by+18+4*(sc-1),l,z,400,P if i==0 and best[0]==0 else W if i==best[0] else SEC,'mm')
            return by+26+10*(sc-1)
        s.y+=s.box(x,s.y,F,bars)+8;return s
    def done(s,pad=16):return s.im.crop((0,0,s.im.width,px(s.y+pad)))
def board(ims,names,out,w=620):
    k=w/WD;G=40;hs=[round(i.height/K*k) for i in ims];H_=max(hs);o=Image.new('RGB',(len(ims)*(w+G)+G,H_+2*G+44),(0xF1,0xF1,0xEF));d=ImageDraw.Draw(o)
    for i,(im,l) in enumerate(zip(ims,names)):
        h=hs[i];x=G+i*(w+G);m=Image.new('L',(w*2,h*2),0);ImageDraw.Draw(m).rounded_rectangle((0,0,w*2-1,h*2-1),int(36*k*2),fill=255);d.text((x+8,G+12),l,font=font(7.5,500),fill=INK,anchor='lm');o.paste(im.resize((w,h),Image.LANCZOS),(x,G+44),m.resize((w,h),Image.LANCZOS))
    o.save(f'{OUTD}/{out}')
CLEAR=([0,1],[0,0]);FULL=([0,.3,.5,.8,1],[1.15,1.0,1.15,1.05,1.2])
def growing(sc=1):
    n=Night(datetime(2027,1,12,19,0),CLEAR,sc=sc);print('grow',n.m,n.rise,n.set,n.top,n.topalt,n.lit,n.light());v=round(n.light())
    s=Sheet(n,1900 if sc==1 else 3600).header();s.clouds(f'The moon will be easy to see until {t12(n.set)}','The sky will stay clear.').path('Look southwest to find the moon')
    s.pair(('The moon is growing',f'{round(n.lit[0]*100)}% lit, {round(n.lit[2]*100)}% on Thursday'),('Little moonlight',f'{v}% of a full moon’s')).nights(('First quarter','on Friday'),(('Full moon','Jan 22'),('Last quarter','Jan 29'),('New moon','Feb 6')),(10,'The moon will give the most light on Jan 22'),((0,'Today'),(10,'22'),(20,'Feb 1'),(29,'10')) if sc==1 else((0,'Today'),(10,'22'),(20,'Feb 1')));return s.done()
def full():
    n=Night(datetime(2027,1,22,20,0),FULL);print('full',n.m,n.rise,n.set,n.top,n.topalt,n.lit,n.light())
    s=Sheet(n,1900).header();s.clouds('Clouds will hide the moon tonight','The sky will stay cloudy until morning.').path('The moon is in the east, behind the clouds')
    s.pair(('The moon is full',f'{round(n.lit[0]*100)}% lit, {round(n.lit[2]*100)}% on Sunday'),('Bright moonlight above the clouds',f'{round(n.light())}% of a full moon’s')).nights(('Last quarter','on Jan 29'),(('New moon','Feb 6'),('First quarter','Feb 13'),('Full moon','Feb 20')),(0,'The moon gives the most light tonight'),((0,'Today'),(10,'Feb 1'),(17,'8'),(24,'15')));return s.done()
def down():
    n=Night(datetime(2027,1,1,20,0),([0,1],[0,0]));print('down',n.m,n.rise,n.set,sky.moon(n.rise)['az'],n.lit)
    s=Sheet(n,1900).header();s.clouds('The moon will be easy to see until sunrise','The sky will be clear.').path(f'The moon will rise in the east at {t12(n.rise)}');return s.done()
def other():
    n=Night(datetime(2027,1,16,20,0),today=datetime(2027,1,1,20,0));print('other',n.m,n.rise,n.set,n.top,n.topalt,n.lit)
    s=Sheet(n,1900).header();s.path(f'The moon will be highest at {t12(n.top)}',at=n.top);s.pair(('The moon is growing',f'{round(n.lit[0]*100)}% lit, {round(n.lit[2]*100)}% on Monday'),('Some moonlight',f'{round(n.light())}% of a full moon’s'));return s.done()
def passed():
    n=Night(NOW,([0,.2,.42,.6,.72,1],[.9,.8,.85,.45,.05,0]));print('passed',n.lit[0],n.light())
    s=Sheet(n,1900).header();s.clouds('The moon will be easiest to see after 5 AM','The sky will be clear by then.',at=datetime(2027,1,1,5,30)).path('Look southeast to find the moon')
    s.pair(('The moon is shrinking',f'{round(n.lit[0]*100)}% lit, {round(n.lit[2]*100)}% on Sunday'),('Little moonlight',f'{round(n.light())}% of a full moon’s')).nights(('New moon','on Thursday'),(('First quarter','Jan 15'),('Full moon','Jan 22'),('Last quarter','Jan 29')),(21,'The moon will give the most light on Jan 22'),((0,'Today'),(7,'Jan 8'),(14,'15'),(21,'22'),(28,'29')));return s.done()
if __name__=='__main__':
    os.makedirs(OUTD,exist_ok=True);a=sys.argv[3:] or['0','1','2','3']
    if '0' in a:
        im=passed();im.resize((round(im.width*.6),round(im.height*.6)),Image.LANCZOS).save(OUTD+'/moon-scrolled.jpg',quality=88);f=im.crop((0,0,im.width,px(HD)));rrect(f,(WD/2-54,903,WD/2+54,907),2,W);framed(f).save(OUTD+'/moon.jpg',quality=88)
    if '1' in a:board([growing(),full()],['Growing moon, Jan 12, 7 PM','Full moon on a cloudy night, Jan 22'],'Moon 1, growing and full.png')
    if '2' in a:board([down(),other()],['Not up yet, tonight at 8 PM','Another date on the dial'],'Moon 2, not up and another date.png')
    if '3' in a:
        b=growing(2);h=b.height//2;board([b.crop((0,0,b.width,h)),b.crop((0,h,b.width,b.height))],['Largest text, top half','Largest text, the rest'],'Moon 3, largest text.png')
