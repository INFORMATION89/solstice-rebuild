"""The sun sheet with UV filling its card by level, and the daylight that's left.

    python3 cards.py <folder of app/src/main/res> <forecast_mexico_city.json> <picture.png>

Sun times are real for Tijuana on January 2 2027. UV and the weather are samples. It is a drawing, not the design.
"""
import sheet as SH
from sheet import *
YEL=h2('F7C56F');LV=[(0,'Low',None),(3,'Moderate',YEL),(6,'High',h2('F37420')),(8,'Very high',h2('CC1236')),(11,'Extreme',h2('6450A1'))]
lev=lambda v:[l for l in LV if round(v)>=l[0]][-1]
LOW=[]                                                                      # yellow: Yellow Orange + Sulpher Yellow 50%, Wada 151. Orange, Carmine and Blue Violet are Wada's too
def tint(t,c):return t.faint(.12) if c is None else mix(t.bg,c,.5)          # half color, half glass, as on the warning card
def uv(im,t,x,y,w,v):
    """the card fills from the bottom up to the text, and 11 fills all of it"""
    _,n,c=lev(v);h=184;t.card(im,x,y,w,h);base=im.copy();f=Image.new('RGB',im.size,tint(t,c));top=y if v>=11 else y+64+(h-64)*(1-v/11);m=rmask(im.size,(x+1,y+1,x+w-1,y+h-1),27);ImageDraw.Draw(m).rectangle((0,0,im.width,px(top)),fill=0);base.paste(f,(0,0),m)
    if c and top>y+4:l=rmask(im.size,(x+1,y+1,x+w-1,y+h-1),27);d=ImageDraw.Draw(l);d.rectangle((0,0,im.width,px(top)),fill=0);d.rectangle((0,px(top+2),im.width,im.height),fill=0);base.paste(Image.new('RGB',im.size,c),(0,0),l)
    im.paste(base);text(im,x+16,y+28,f'{n} UV',16,500,t.ink);text(im,x+16,y+50,f'{v} out of 11',14,400,t.ink)
    if c:LOW.append((n,round(float(cr(np.array([tint(t,c)]),t.ink).min()),1)))
def left(im,t,x,y,w,now):
    """the sun goes down behind the horizon as the light runs out"""
    t.card(im,x,y,w,184);day=R.RI<=now<R.SE;nxt=R.cross(R.D0+timedelta(days=1),-.833,True);u=(R.SE if day else nxt)-now;M=u.seconds//60
    text(im,x+16,y+28,f'{M//60} h {M%60} min' if M>=60 else f'{M} min',16,500,t.ink);text(im,x+16,y+50,'of light left' if day else 'until sunrise',14,400,t.sec)
    hy,D,cx=y+146,76,x+w/2;q=(R.SE-now)/(R.SE-R.RI) if day else 0;d=ImageDraw.Draw(im)
    if day:
        k=Image.new('RGB',im.size);k.paste(im);R.disc(k,cx,hy-D*q+D/2,D);m=Image.new('L',im.size,0);ImageDraw.Draw(m).rectangle((0,px(y+1),im.width,px(hy)),fill=255);im.paste(k,(0,0),m)
    rrect(im,(x+16,hy,x+w-16,hy+1.5),.75,t.faint(.45));text(im,cx,y+164,f'Sunset {R.SE.strftime("%-I:%M")}' if day else f'Sunrise {nxt.strftime("%-I:%M")}',12,400,t.sec,'mm')
def strip(im,t,x,y,w,peak,ttl,ri,se,el_,lab):
    """each hour in its level's color"""
    t.card(im,x,y,w,116);text(im,x+16,y+28,ttl,16,500,t.ink);X0,X1=x+16,x+w-16;n=px(X1-X0);f=Image.new('RGB',im.size,t.bg);pk=max(math.sin(math.radians(max(0,el_(ri+(se-ri)*i/200)))) for i in range(201));a=np.zeros((n,3))
    for i in range(n):v=peak*(math.sin(math.radians(max(0,el_(ri+(se-ri)*i/n))))/pk)**1.3;c=lev(v)[2];a[i]=t.faint(.10) if c is None else tint(t,c)
    k=np.ones(px(12))/px(12);a=np.stack([np.convolve(np.pad(a[:,z],px(6),'edge'),k,'same')[px(6):px(6)+n] for z in range(3)],1);f.paste(Image.fromarray(np.repeat(a[None].round().astype('uint8'),px(36),0)),(px(X0),px(y+44)));rrect(im,(X0,y+44,X1,y+80),18,f,t.out)
    for h,l in lab:text(im,X0+(X1-X0)*((ri.replace(hour=h,minute=0)-ri)/(se-ri)),y+98,l,12,400,t.sec,'mm')
JAN=lambda im,t,x,y,w:strip(im,t,x,y,w,2.8,'The sun will be strongest until 1 PM',R.RI,R.SE,R.el,((8,'8 AM'),(10,'10'),(12,'12 PM'),(14,'2'),(16,'4')))
def phone():
    s=Sh(False,1000,585);im=s.im;t=Glass(s);s.head('Wear sunscreen until 1 PM','UV 3, moderate');F=WD-32;Hf=(F-8)/2;w=(F-4)/2
    for i,l in enumerate(('Sun','Moon')):x=16+i*(w+4);rrect(im,(x,s.y,x+w,s.y+48),24 if i==0 else 12,IK if i==0 else t.faint(.12));text(im,x+w/2,s.y+24,l,14,500,BASE if i==0 else IK,'mm')
    y=s.y+64;JAN(im,t,16,y,F);y+=124;left(im,t,16,y,Hf,datetime(2027,1,2,12));uv(im,t,24+Hf,y,Hf,3);y+=192;R.golden(im,t,16,y,F);y+=124;R.year(im,t,16,y,F);y+=152;return im.crop((0,0,im.width,px(y+16)))
class Night(Glass):
    dark=True;bg=mix(SK['Clear night']['col'][0],BL,.1);ink=W;sec=mix(bg,W,.85);out=mix(bg,W,.25);faint=staticmethod(lambda a:mix(Night.bg,W,a))
    def __init__(s):pass
    def card(s,im,x,y,w,h):rrect(im,(x,y,x+w,y+h),28,s.bg,s.out)
def more():
    H=900;s=Sh.__new__(Sh);s.im=HR.SOFT.resize((px(WD),px(H)));s.cardsrc=HR.CARD.resize(s.im.size);im=s.im;t=Glass(s);F=WD-32;Hf=(F-8)/2;y=20
    def tag(l):text(im,16,y+8,l,14,500,IK)
    tag('UV on other days');y+=28;uv(im,t,16,y,Hf,1);uv(im,t,24+Hf,y,Hf,6);y+=192;uv(im,t,16,y,Hf,8);uv(im,t,24+Hf,y,Hf,11);y+=192+16
    tag('A summer day, hour by hour');y+=28;RJ=R.cross(datetime(2027,6,21),-.833,True);SJ=next(datetime(2027,6,21,18)+timedelta(minutes=m) for m in range(300) if R.el(datetime(2027,6,21,18)+timedelta(minutes=m))<-.833);O1=timedelta(hours=1);strip(im,t,16,y,F,11.2,'The sun will be strongest until 2 PM',RJ+O1,SJ+O1,lambda u:R.el(u-O1),((7,'7 AM'),(10,'10'),(13,'1 PM'),(16,'4'),(19,'7')));y+=124+16
    tag('Later the same day');y+=28;left(im,t,16,y,Hf,datetime(2027,1,2,16));left(im,Night(),24+Hf,y,Hf,datetime(2027,1,2,21));y+=192;return im.crop((0,0,im.width,px(y+12)))
if __name__=='__main__':
    F_=[(phone(),'Today, pulled up'),(more(),'The same cards at other times')];w=560;G=40;hs=[round(i.height*w/i.width) for i,_ in F_];o=Image.new('RGB',(2*(w+G)+G,max(hs)+2*G+44),(0xF1,0xF1,0xEF));d=ImageDraw.Draw(o)
    for k,((i,n),h_) in enumerate(zip(F_,hs)):
        x=G+k*(w+G);m=Image.new('L',(w*2,h_*2),0);ImageDraw.Draw(m).rounded_rectangle((0,0,w*2-1,h_*2-1),118,fill=255);d.text((x+8,G+10),n,font=font(7.5,500),fill=(17,19,20),anchor='lm');o.paste(i.resize((w,h_),Image.LANCZOS),(x,G+44),m.resize((w,h_),Image.LANCZOS))
    o.save(sys.argv[3]);print('text on each fill',sorted(set(LOW)))
