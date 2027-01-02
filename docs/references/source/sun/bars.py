"""The sun sheet with UV as a bar for each hour, beside the daylight that's left.

    python3 bars.py <folder of app/src/main/res> <forecast_mexico_city.json> <picture.png>

A full bar is UV 11. Sun times are real for Tijuana. UV is a sample. It is a drawing, not the design.
"""
import cards as C
from cards import *
O1=timedelta(hours=1)
ST=[(3,YEL),(6,LV[2][2]),(8,LV[3][2]),(11,LV[4][2])]
def grad(t,u,a):
    """the color of the scale at a height, from pale yellow at 0 to purple at 11"""
    P=[(0,mix(t.bg,YEL,.45))]+ST;c=tuple(float(np.interp(u,[q for q,_ in P],[k[z] for _,k in P])) for z in range(3));return mix(t.bg,c,a)
def uvbars(im,t,x,y,w,peak,ri,se,el_,now,sub):
    """eleven hours around the strongest one, so the bars are always the same width. A bar climbs through the colors of the scale"""
    t.card(im,x,y,w,184);f=lambda u:math.sin(math.radians(max(0,el_(u))));pk=max((ri+(se-ri)*i/400 for i in range(401)),key=f);top=f(pk)
    val=lambda u:peak*(f(u+O1/2)/top)**1.3;n=11;A=pk.replace(minute=0,second=0,microsecond=0)-O1*5;hr=[A+O1*i for i in range(n)];V=[val(u) for u in hr]
    nm=lev(peak)[1];text(im,x+16,y+28,nm+' UV',16,500,t.ink);text(im,x+16,y+50,sub,14,400,t.sec)
    X0,T,H,g=x+16,y+68,80,2;st=(w-32+g)/n;b=st-g;cur=hr.index(now) if now else None
    for i,v in enumerate(V):
        bx=X0+i*st;rrect(im,(bx,T,bx+b,T+H),b/2,t.faint(.10))
        if v<.05:continue
        h=max(b,H*min(v,11)/11);low=round(v)<3;N=px(h);F=Image.new('RGB',im.size);col=np.zeros((N,1,3),'uint8')
        for j in range(N):u=min(v,11)*(1-j/N);col[j,0]=t.faint(.14+.10*u) if low else grad(t,u,1 if i==cur or not now else .72)
        F.paste(Image.fromarray(col).resize((px(b)+4,N)),(px(bx)-1,px(T+H)-N));rrect(im,(bx,T+H-h,bx+b,T+H),b/2,F)
    mid=cur if now else V.index(max(V));l=lambda u:u.strftime('%-I %p')
    for i,an in((0,'lm'),(mid,'mm'),(n-1,'rm')):
        cx=X0+i*st+b/2;text(im,{'lm':X0,'mm':cx,'rm':x+w-16}[an],y+166,l(hr[i]),12,500 if i==cur else 400,t.ink if i==cur else t.sec,an)
    print(nm,l(hr[0]),l(hr[-1]),round(b,1),[round(v,1) for v in V])
TIJ=(R.RI,R.SE,R.el)
RJ=R.cross(datetime(2027,6,21),-.833,True);SJ=next(datetime(2027,6,21,18)+timedelta(minutes=m) for m in range(300) if R.el(datetime(2027,6,21,18)+timedelta(minutes=m))<-.833)
def phone():
    s=Sh(False,1000,585);im=s.im;t=Glass(s);s.head('Wear sunscreen until 1 PM','UV 3, moderate');F=WD-32;Hf=(F-8)/2;w=(F-4)/2
    for i,l in enumerate(('Sun','Moon')):x=16+i*(w+4);rrect(im,(x,s.y,x+w,s.y+48),24 if i==0 else 12,IK if i==0 else t.faint(.12));text(im,x+w/2,s.y+24,l,14,500,BASE if i==0 else IK,'mm')
    y=s.y+64;left(im,t,16,y,Hf,datetime(2027,1,2,12));uvbars(im,t,24+Hf,y,Hf,2.8,*TIJ,datetime(2027,1,2,12),'Strongest until 1 PM');y+=192;R.golden(im,t,16,y,F);y+=124;R.year(im,t,16,y,F);y+=152;return im.crop((0,0,im.width,px(y+16)))
def more():
    H=600;s=Sh.__new__(Sh);s.im=HR.SOFT.resize((px(WD),px(H)));s.cardsrc=HR.CARD.resize(s.im.size);im=s.im;t=Glass(s);F=WD-32;Hf=(F-8)/2;y=20
    def tag(l,x=16):text(im,x,y+8,l,14,500,IK)
    tag('A summer day, 1 PM');y+=28;u=datetime(2027,6,21,13);hj=SJ+O1-u;left0=R.SE
    R.SE,R.RI,R0=SJ+O1,RJ+O1,(R.SE,R.RI);left(im,t,16,y,Hf,u);R.SE,R.RI=R0
    uvbars(im,t,24+Hf,y,Hf,11.2,RJ+O1,SJ+O1,lambda v:R.el(v-O1),u,'Strongest until 2 PM');y+=192+16
    tag('Today, after sunset');y+=28;N=Night();left(im,N,16,y,Hf,datetime(2027,1,2,21));uvbars(im,N,24+Hf,y,Hf,2.8,*TIJ,None,'Tomorrow until 1 PM');y+=192;return im.crop((0,0,im.width,px(y+12)))
if __name__=='__main__':
    F_=[(phone(),'Today, pulled up'),(more(),'The same cards at other times')];w=560;G=40;hs=[round(i.height*w/i.width) for i,_ in F_];o=Image.new('RGB',(2*(w+G)+G,max(hs)+2*G+44),(0xF1,0xF1,0xEF));d=ImageDraw.Draw(o)
    for k,((i,n),h_) in enumerate(zip(F_,hs)):
        x=G+k*(w+G);m=Image.new('L',(w*2,h_*2),0);ImageDraw.Draw(m).rounded_rectangle((0,0,w*2-1,h_*2-1),118,fill=255);d.text((x+8,G+10),n,font=font(7.5,500),fill=(17,19,20),anchor='lm');o.paste(i.resize((w,h_),Image.LANCZOS),(x,G+44),m.resize((w,h_),Image.LANCZOS))
    o.save(sys.argv[3])
