"""Forecast's UV pill as tinted glass, in the colors of the UV bars.

    python3 pill.py <folder of app/src/main/res> <forecast_mexico_city.json> <picture.png>

Each level's color is mixed at 50% into the same glass as every card, as on the warning card.
Yellow on a sky with light text is mixed at 25%, because at 50% the words drop to 3.1:1 on rain.
Sun times are real for Tijuana on January 2 2027. UV and the weather are samples. It is a drawing, not the design.
"""
import cards as C
from cards import *
DAY=('Clear day','Partly cloudy day','Cloudy day','Rain day','Storm day','Snow day','Fog day','Sunrise','Sunset')
def view(n,h,light=(.5,.25)):
    """a sky and the glass over it: 24 dp blur, then 30% white on light skies or 30% of the sky's Base on dark ones"""
    k=SK[n];sz=(px(WD),px(h));im=skyimg(n,WD,h,light).resize(sz,Image.BICUBIC);soft=skyimg(n,WD,h,light,None).resize(sz,Image.BICUBIC).filter(ImageFilter.GaussianBlur(px(24)));dk=k['ink']==W
    return im,Image.blend(soft,Image.new('RGB',sz,k['col'][0] if dk else W),.3),k['ink'],.25 if dk else .5
def glass(im,g,b,r,e,c=None,a=.5):
    f=g if c is None else Image.blend(g,Image.new('RGB',im.size,c),a);rrect(im,b,r,f,W,1,e);return f
def pill(im,g,ink,e,cx,y,v):
    _,n,c=lev(v);s=f'UV {v}, {n.lower()}';w=tw(s,14,500)+32;b=(cx-w/2,y,cx+w/2,y+32);f=glass(im,g,b,16,e,c,.25 if c==YEL and ink==W else .5);text(im,cx,y+16,s,14,500,ink,'mm');return float(cr(np.array(f.crop([px(q) for q in b]).resize((40,8),Image.BOX),float),ink).min())
def phone():
    """the top of Forecast at noon"""
    now=datetime(2027,1,2,12);q=(now-R.RI)/(R.SE-R.RI);H=640;im,g,ink,e=view('Clear day',H,(q,.5-.5*math.sin(math.radians(R.el(now)))));cx=WD/2
    for y,s,z,w in((108,'Tijuana',24,500),(138,'Baja California',14,400),(209,'17°',114,300),(276,'Sunny',20,500),(304,'Actual 18°C',14,400)):text(im,cx,y,s,z,w,ink,'mm')
    y0,h,X0,w=338,76,16,WD-32;N=900;T=[R.RI+(R.SE-R.RI)*i/N for i in range(N+1)];P=[(X0+w*i/N,y0+h*(1-max(0,math.sin(math.radians(R.el(t)))))) for i,t in enumerate(T)];k=int(q*N);mx,my=P[k]
    f=Image.new('L',im.size,0);ImageDraw.Draw(f).polygon([(a*K,b*K) for a,b in P[:k+1]+[(mx,y0+h),(X0,y0+h)]],fill=255);ys=(np.arange(im.height)/K-y0)/h;ramp=(np.clip(1-ys,0,1)*.25*255)[:,None]*np.ones((1,im.width));fade=np.clip((np.arange(im.width)/K-X0)/(w*.16),0,1)[None]
    im.paste(Image.new('RGB',im.size,R.OR),(0,0),Image.fromarray((np.array(f)/255*ramp*fade).astype('uint8')))
    for rng,c,lw,a in((range(k,N),ink,2,.7),(range(k),R.OR,3,1)):
        l=Image.new('L',im.size,0);d=ImageDraw.Draw(l);r=lw/2
        for i in rng:
            x,y=P[i];o=min(1,(x-X0)/(w*.16),(X0+w-x)/(w*.16))*min(1,max(0,(math.hypot(x-mx,y-my)-10)/22))*a
            d.ellipse([v*K for v in(x-r,y-r,x+r,y+r)],fill=int(255*max(0,o)))
        im.paste(Image.new('RGB',im.size,c),(0,0),l)
    ImageDraw.Draw(im).ellipse([v*K for v in(mx-8,my-8,mx+8,my+8)],fill=R.OR);y=y0+h
    for x,t,l,an in((16,R.RI,'Sunrise','lm'),(WD-16,R.SE,'Sunset','rm')):text(im,x,y+12,t.strftime('%-I:%M'),16,400,ink,an);text(im,x,y+32,l,12,400,ink,an)
    pill(im,g,ink,e,cx,y+4,3);y+=40+24
    glass(im,g,(16,y,WD-16,y+76),28,e);ImageDraw.Draw(im).ellipse([v*K for v in(32,y+18,72,y+58)],fill=SK['Clear day']['col'][2]);icon(im,'sunny',40,y+26,24,ink);text(im,88,y+28,'Wear sunscreen until 1 PM',16,500,ink);text(im,88,y+50,'UV will be moderate around noon',14,400,mix(BASE,ink,.85));return im
def levels():
    o=Image.new('RGB',(px(WD),px(640)));y=0
    for n in('Clear day','Cloudy day','Rain day'):
        h=640/3;im,g,ink,e=view(n,h);text(im,16,28,{'Clear day':'Sunny','Cloudy day':'Cloudy','Rain day':'Rain'}[n],14,500,ink)
        for i,v in enumerate((1,3,6,8,11)):pill(im,g,ink,e,WD/2+(-88 if i%2==0 else 88)*(i<4),52+(i//2)*48,v)
        o.paste(im,(0,px(y)));y+=h
    return o
if __name__=='__main__':
    for n in DAY:
        im,g,ink,e=view(n,915);print(n.ljust(18),[round(min(pill(im,g,ink,e,WD/2,y,v) for y in(300,420,540)),1) for v in(1,3,6,8,11)])
    F_=[(phone(),'Forecast at noon, UV 3'),(levels(),'Every level, on three skies')];w=560;G=40;h_=round(640*w/WD);o=Image.new('RGB',(2*(w+G)+G,h_+2*G+44),(0xF1,0xF1,0xEF));d=ImageDraw.Draw(o)
    for k,(i,n) in enumerate(F_):
        x=G+k*(w+G);m=Image.new('L',(w*2,h_*2),0);ImageDraw.Draw(m).rounded_rectangle((0,0,w*2-1,h_*2-1),118,fill=255);d.text((x+8,G+10),n,font=font(7.5,500),fill=(17,19,20),anchor='lm');o.paste(i.resize((w,h_),Image.LANCZOS),(x,G+44),m.resize((w,h_),Image.LANCZOS))
    o.save(sys.argv[3])
