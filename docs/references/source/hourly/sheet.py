"""The hourly sheet, idea 1: the coming skies, with each temperature written on the line at its hour.

    python3 sheet.py <folder of app/src/main/res> <forecast_mexico_city.json> <folder for the pictures> [rain]

Real forecast: Mexico City, Nov 29 2026, from 3 PM, or from 1 AM with "rain". It is a drawing, not the design.
"""
from hours import *
NUM=16;HHD=132                                                          # number size in sp, strip height in dp
def rng(t0,t1):return [H_[i]['f'] for i in range(len(H_)) if t0<=H_[i]['t']<=t1]
END=datetime(2026,12,1) if WET else datetime(2026,12,2);ALL=rng(T0,END);LO,HI=min(ALL),max(ALL)     # one scale for every strip on the sheet
def skies(s,y,t0,hrs,pts,ticks,slide=None):
    """pts = the hours that get a dot and a number. Nothing is written beside the strip, so there's no scale to read."""
    im=s.im;x,w=32,WD-64;t1=t0+timedelta(hours=hrs);rb=ribbon(w,HHD,t0,t1);arr=np.array(rb);f=Image.new('RGB',im.size);f.paste(rb,(px(x),px(y)));rrect(im,(x,y,x+w,y+HHD),18,f,WT,1,EDGE)
    fx=lambda t:x+w*(t-t0).total_seconds()/3600/hrs;fy=lambda v:y+42+42*(1-(v-LO)/(HI-LO))
    def ik(X):c=arr[px(10):px(80),min(arr.shape[1]-1,max(0,px(X-x)))].astype(float).mean(0);return INK if lum(c)>.18 else W
    layer=im.copy();curve(layer,x,x+w,t0,t1,fy,None,2.5,inkof=lambda u:ik(x+u*w));im.paste(layer,(0,0),rmask(im.size,(x+1,y+1,x+w-1,y+HHD-1),17))
    for ic,a,b in runs(t0,hrs):
        xa,xb=x+w*a/hrs,x+w*(b+1)/hrs
        if xb-xa<26:continue
        c=(xa+xb)/2;i0=int(at(t0));top=max(H_[i0+j]['p'] for j in range(a,b+1)) if ic=='rainy' else 0;l=f'{top}%' if top else '';k=(tw(l,12,500)+4)/2 if l and xb-xa>tw(l,12,500)+34 else 0;icon(im,ic,c-10-k,y+HHD-32,20,ik(c))
        if k:text(im,c-k+14,y+HHD-22,l,12,500,ik(c))
    dr=ImageDraw.Draw(im)
    for t in pts:
        X=min(max(fx(t),x+10),x+w-10);Y=fy(val(t));c=ik(X);near=slide and abs((t-slide).total_seconds())<5400
        if near:continue
        dr.ellipse([q*K for q in(X-4,Y-4,X+4,Y+4)],fill=c);l=f'{rnd(val(t))}°';hw=tw(l,NUM,500)/2;cx,c=place(rb,X-x+2,Y-16-y,hw,w);text(im,x+cx,Y-16,l,NUM,500,c,'mm')
    if slide:
        X=fx(slide);Y=fy(val(slide));c=ik(X);rrect(im,(X-1,y+1,X+1,y+HHD-1),0,c);dr.ellipse([q*K for q in(X-8,Y-8,X+8,Y+8)],fill=c)
    for t,l in ticks:hw=tw(l,12)/2;text(im,min(max(fx(t),x+hw),x+w-hw),y+HHD+16,l,12,400,SECI,'mm')
    return y+HHD+24
LOWEST=[]
def place(rb,cx,cy,hw,w):
    """a number beside a change of sky moves to the side where all of it can be read, by as little as it takes"""
    best=None
    for dx in sorted(range(-26,27,2),key=abs):
        c=min(max(cx+dx,hw+10),w-8-hw);a=np.array(rb.crop((px(c-hw-1),px(cy-8),px(c+hw+1),px(cy+8)))).reshape(-1,3)[::7]
        for i in(INK,W):
            k=float(cr(a,i).min())
            if best is None or k>best[0]:best=(k,c,i)
            if k>=4.5:LOWEST.append(k);return c,i
    LOWEST.append(best[0]);return best[1:]
def words(s,a,b):
    y=s.y;s.card(y,76);text(s.im,32,y+28,a,16,500,IK);text(s.im,32,y+50,b,14,400,SECI);s.y=y+84
T=lambda n:T0+timedelta(hours=n)
def first(s,slide=None):
    y=s.y;s.card(y,16+HHD+24+12);tk=[(T(n),'Now' if n==0 else (T(n).strftime('%-I %p') if n==3 or T(n).hour in(0,12) else T(n).strftime('%-I'))) for n in(0,3,6,9,12)];skies(s,y+16,T0,12,[T(n) for n in(0,3,6,9,12)],tk,slide);s.y=y+16+HHD+24+12+8
def day(s,title,d0):
    y=s.y;s.card(y,44+HHD+24+12);text(s.im,32,y+26,title,16,500,IK);hs=[q for q in H_ if d0<=q['t']<d0+timedelta(hours=24)];lo=min(hs,key=lambda q:q['f'])['t'];hi=max(hs,key=lambda q:q['f'])['t']
    skies(s,y+44,d0,24,[lo,hi],[(d0+timedelta(hours=n),['12 AM','6','12 PM','6','12 AM'][n//6]) for n in(0,6,12,18,24)]);s.y=y+44+HHD+24+12+8
def sheet(large=False,slide=None):
    s=Sh(not large,915 if not large else 1120,535);q=H_[int(at(slide))] if slide else None
    if q:s.head(f'{rnd(q["f"])}° at {slide.strftime("%-I %p")}',f'{"Rain" if likely(q) else NAME[kind(q["code"])]}. Wind {rnd(q["w"])} km/h, {q["p"]}% chance of rain.')
    else:s.head(*HEAD)
    first(s,slide)
    if large:
        day(s,'Tomorrow will be sunny, up to 19°',datetime(2026,11,30))
        if not WET:day(s,'Tuesday will start with fog and reach 21°',datetime(2026,12,1))
        words(s,*(('Rain from 3 to 8 AM','Up to 90% chance, about 3 mm in all') if WET else('There may be a little rain before 4 PM','40% chance now, under 10% from 6 PM')))
        q=max(H_[I0:I0+48],key=lambda q:q['w']);words(s,f'Light wind, strongest at {q["t"].strftime("%-I %p")}',f'{rnd(q["w"])} km/h, with gusts of {rnd(q["g"])}')
    return s
if __name__=='__main__':
    n='rain' if WET else 'dry';sheet().im.save(f'{OUTD}/h_{n}.png');a=sheet(True);a.im.crop((0,0,a.im.width,px(min(1120,a.y+16)))).save(f'{OUTD}/h_{n}_full.png')
    if not WET:sheet(slide=T(4)).im.save(f'{OUTD}/h_slide.png')
    print('lowest contrast of a number',round(min(LOWEST),1))
