"""The sun sheet: glass on the day's sky, with five cards and no big sun.

    python3 sheet.py <folder of app/src/main/res> <forecast_mexico_city.json> <picture.png>

Tijuana, January 2 2027, at noon. Sun times and day lengths are real. UV and the weather are samples. It is a drawing, not the design.
"""
import sys,os
HERE=os.path.dirname(os.path.abspath(__file__));sys.path[:0]=[os.path.join(HERE,'..','hourly'),os.path.join(HERE,'..','moon')]
import hours as HR
from hours import *
import rough as R
SKY='Clear day';S=SK[SKY];LP=(.5,.25);HR.IK=IK=S['ink'];HR.NT=False;HR.EDGE=.5
HR.PAGE=skyimg(SKY,WD,HD,LP).resize((px(WD),px(HD)),Image.BICUBIC)
HR.SOFT=Image.blend(skyimg(SKY,WD,HD,LP,None).resize((px(WD),px(HD)),Image.BICUBIC).filter(ImageFilter.GaussianBlur(px(24))),Image.new('RGB',HR.PAGE.size,S['col'][0]),.75)
HR.CARD=Image.blend(HR.SOFT,Image.new('RGB',HR.SOFT.size,WT),.30);BASE=tuple(int(v) for v in np.array(HR.CARD.resize((8,8))).mean((0,1)));HR.ink=ink=lambda a:mix(S['col'][0],IK,a)
def hero(im):
    c=WD/2
    for y,s,z,w in((120,'Tijuana',24,500),(150,'Baja California',14,400),(222,'17°',114,300),(300,'Sunny',20,500),(330,'Actual 18°C',14,400)):text(im,c,y,s,z,w,IK,'mm')
HR.hero=hero
class Glass:
    """the theme rough.py's cards draw with"""
    dark=False;ink=IK;bg=BASE;sec=mix(BASE,IK,.85);out=mix(BASE,WT,.5)
    def __init__(s,sh):s.sh=sh
    faint=staticmethod(lambda a:mix(BASE,IK,a))
    def card(s,im,x,y,w,h):s.sh.card(y,h,x,w)
def strongest(im,t,x,y,w):
    """card 1, without the UV line the header already has"""
    t.card(im,x,y,w,116);text(im,x+16,y+28,'The sun will be strongest until 1 PM',16,500,t.ink);X0,X1=x+16,x+w-16;n=px(X1-X0);f=Image.new('RGB',im.size,t.bg);c=np.zeros((px(36),n,3),'uint8')
    for i in range(n):c[:,i]=mix(t.faint(.06),R.OR,min(1,R.UV(R.RI+(R.SE-R.RI)*i/n)/3.3)**1.5)
    f.paste(Image.fromarray(c),(px(X0),px(y+44)));rrect(im,(X0,y+44,X1,y+80),18,f,t.out)
    for h,l in((8,'8 AM'),(10,'10'),(12,'12 PM'),(14,'2'),(16,'4')):text(im,X0+(X1-X0)*((R.D0+timedelta(hours=h)-R.RI)/(R.SE-R.RI)),y+98,l,12,500 if h==12 else 400,t.ink if h==12 else t.sec,'mm')
def sheet(large):
    s=Sh(not large,915 if not large else 1000,585);im=s.im;t=Glass(s);s.head('Wear sunscreen until 1 PM','UV 3, moderate');F=WD-32;Hf=(F-8)/2;w=(F-4)/2
    for i,l in enumerate(('Sun','Moon')):x=16+i*(w+4);rrect(im,(x,s.y,x+w,s.y+48),24 if i==0 else 12,IK if i==0 else t.faint(.12));text(im,x+w/2,s.y+24,l,14,500,BASE if i==0 else IK,'mm')
    y=s.y+64;strongest(im,t,16,y,F);y+=124
    if large:R.ring_(im,t,16,y,Hf);R.dots(im,t,24+Hf,y,Hf);y+=192;R.golden(im,t,16,y,F);y+=124;R.year(im,t,16,y,F);y+=152
    print('end',y);return im if not large else im.crop((0,0,im.width,px(y+16)))
if __name__=='__main__':
    print('orange on the card',round(float(cr(np.array([R.OR]),BASE).min()),1),'secondary text',round(float(cr(np.array([Glass.sec]),BASE).min()),1))
    F_=[(sheet(False),'Opened halfway'),(sheet(True),'Pulled up')];w=560;G=40;hs=[round(i.height*w/i.width) for i,_ in F_];o=Image.new('RGB',(2*(w+G)+G,max(hs)+2*G+44),(0xF1,0xF1,0xEF));d=ImageDraw.Draw(o)
    for k,((i,n),h_) in enumerate(zip(F_,hs)):
        x=G+k*(w+G);m=Image.new('L',(w*2,h_*2),0);ImageDraw.Draw(m).rounded_rectangle((0,0,w*2-1,h_*2-1),118,fill=255);d.text((x+8,G+10),n,font=font(7.5,500),fill=(17,19,20),anchor='lm');o.paste(i.resize((w,h_),Image.LANCZOS),(x,G+44),m.resize((w,h_),Image.LANCZOS))
    o.save(sys.argv[3])
