"""Very simple first ideas for the sun sheet, in the line of the moon sheet.

    python3 rough.py <folder of app/src/main/res> <picture.png>

Tijuana, January 2 2027, at noon. Sun times, heights and day lengths are real. UV is a sample. It is a drawing, not the design.
"""
import sys,os
sys.path.insert(0,os.path.join(os.path.dirname(os.path.abspath(__file__)),'..','moon'))
OUT_=sys.argv[2]
from moon import *
from datetime import timezone
LA,LO,TZ=32.525,-117.02,-8;OR=h2('F68C50');DK=h2('D96629')                 # Forecast's sun orange, and English Red for the edge
D0=datetime(2027,1,2)
el=lambda t:sun(LA,LO,(t-timedelta(hours=TZ)).replace(tzinfo=timezone.utc))[0]
def cross(day,h,rising):
    """the minute the sun passes a height"""
    T=[day+timedelta(minutes=m) for m in(range(240,720) if rising else range(720,1200))]
    return next(t for t in T if (el(t)>=h)==rising)
RI,SE,GO=cross(D0,-.833,True),cross(D0,-.833,False),cross(D0,6,False);LEN=lambda d:(cross(d,-.833,False)-cross(d,-.833,True)).seconds/60
c12=lambda t:t.strftime('%-I:%M %p');NOON=el(datetime(2027,1,2,12));SH=1/math.tan(math.radians(NOON))
UV=lambda t:max(0,3.3*math.sin(math.radians(max(0,el(t))))**1.3/math.sin(math.radians(34.5))**1.3)       # sample, peaks at 3
class Th:
    def __init__(s,dark):
        s.dark=dark
        if dark:s.ink,s.bg,s.sec,s.out,s.sun=W,BL,SEC,OUT,OR
        else:k=SK['Clear day'];s.ink,s.bg,s.sec,s.out,s.sun=k['ink'],k['col'][0],mix(k['col'][0],k['ink'],.85),mix(k['col'][0],W,.6),OR
        s.faint=lambda a:mix(GL if dark else mix(s.bg,W,.4),s.ink,a)
    def page(s,h):
        if s.dark:return Image.new('RGB',(px(WD),px(h)),BL)
        return skyimg('Clear day',WD,h,(.5,.3)).resize((px(WD),px(h)),Image.BICUBIC)
    def card(s,im,x,y,w,h):rrect(im,(x,y,x+w,y+h),28,GL if s.dark else Image.blend(im,Image.new('RGB',im.size,W),.4),s.out)
def disc(im,cx,cy,d):
    """a plain sun, a little darker at the edge, like the real one"""
    n=px(d);y,x=np.mgrid[0:n,0:n];r=np.hypot(x-n/2+.5,y-n/2+.5)/(n/2);mu=np.sqrt(np.clip(1-r*r,0,1))[...,None];a=np.array(OR)*mu**.5+np.array(DK)*(1-mu**.5);m=Image.fromarray((np.clip((1-r)*n/2,0,1)*255).astype('uint8'));im.paste(Image.fromarray(a.astype('uint8')),(px(cx-d/2),px(cy-d/2)),m)
def strongest(im,t,x,y,w):
    t.card(im,x,y,w,136);text(im,x+16,y+28,'The sun will be strongest until 1 PM',16,500,t.ink);text(im,x+16,y+50,'UV 3, moderate',14,400,t.sec);X0,X1=x+16,x+w-16;n=px(X1-X0);f=Image.new('RGB',im.size,t.bg);c=np.zeros((px(36),n,3),'uint8')
    for i in range(n):c[:,i]=mix(t.faint(.06),OR,min(1,UV(RI+(SE-RI)*i/n)/3.3)**1.5)
    f.paste(Image.fromarray(c),(px(X0),px(y+64)));rrect(im,(X0,y+64,X1,y+100),18,f,t.out)
    for h,l in((8,'8 AM'),(10,'10'),(12,'12 PM'),(14,'2'),(16,'4')):text(im,X0+(X1-X0)*((D0+timedelta(hours=h)-RI)/(SE-RI)),y+118,l,12,500 if h==12 else 400,t.ink if h==12 else t.sec,'mm')
def shadow(im,t,x,y,w):
    t.card(im,x,y,w,136);text(im,x+16,y+28,'Your shadow is',16,500,t.ink);text(im,x+16,y+50,'longer than you',16,500,t.ink);text(im,x+16,y+78,'When it’s shorter,',14,400,t.sec);text(im,x+16,y+98,'the sun burns faster',14,400,t.sec)
    H_=64;gx,gy=x+w-16-H_*SH-26,y+112;d=ImageDraw.Draw(im);d.ellipse([v*K for v in(gx-6,gy-H_,gx+6,gy-H_+12)],fill=t.ink);rrect(im,(gx-7,gy-H_+15,gx+7,gy),7,t.ink);rrect(im,(gx+7,gy-3,gx+7+H_*SH,gy),1.5,t.faint(.45));rrect(im,(gx-22,gy,x+w-16,gy+1),0,t.faint(.3))
def golden(im,t,x,y,w):
    t.card(im,x,y,w,116);text(im,x+16,y+28,f'Golden hour will start at {c12(GO)}',16,500,t.ink);X0,X1=x+16,x+w-16;n=px(X1-X0);A,B=D0+timedelta(hours=15),D0+timedelta(hours=18);S=lambda k:np.array(skyimg(k,40,36,(.5,.3),None),float).mean((0,1));st=[(8,S('Clear day')),(6,S('Sunset')),(0,S('Sunset')),(-4,S('Twilight')),(-10,S('Clear night'))]
    c=np.zeros((px(36),n,3),'uint8')
    for i in range(n):
        e=el(A+(B-A)*i/n);c[:,i]=[np.interp(-e,[-p for p,_ in st],[q[z] for _,q in st]) for z in range(3)]
    f=Image.new('RGB',im.size,t.bg);f.paste(Image.fromarray(c),(px(X0),px(y+44)));rrect(im,(X0,y+44,X1,y+80),18,f,t.out);X=lambda u:X0+(X1-X0)*((u-A)/(B-A));disc(im,X(GO+(SE-GO)/2),y+62,20)
    for u,l in((D0+timedelta(hours=15.35),'3 PM'),(GO,GO.strftime('%-I:%M')),(SE,SE.strftime('%-I:%M')),(D0+timedelta(hours=17.75),'6')):text(im,X(u),y+98,l,12,400,t.sec,'mm')
def ring_(im,t,x,y,w):
    t.card(im,x,y,w,184);cx,cy,R=x+w/2,y+92,68;d=ImageDraw.Draw(im);ang=lambda u:(u.hour+u.minute/60)*15+90;bx=[v*K for v in(cx-R,cy-R,cx+R,cy+R)];d.arc(bx,0,360,fill=t.faint(.15),width=px(10));d.arc(bx,ang(RI),ang(SE),fill=OR,width=px(10));L=round(LEN(D0))
    text(im,cx,cy-10,f'{L//60} h {L%60} min',16,500,t.ink,'mm');text(im,cx,cy+12,'of daylight',14,400,t.sec,'mm')
def dots(im,t,x,y,w):
    t.card(im,x,y,w,184);text(im,x+16,y+28,'Moderate UV',16,500,t.ink);text(im,x+16,y+50,'3 out of 11',14,400,t.sec);d=ImageDraw.Draw(im);g=(w-32-4*24)/3
    for i in range(11):
        cx,cy=x+28+(i%4)*(24+g),y+86+(i//4)*34;d.ellipse([v*K for v in(cx-12,cy-12,cx+12,cy+12)],fill=OR if i<3 else t.faint(.15))
def year(im,t,x,y,w):
    t.card(im,x,y,w,144);m=round((LEN(D0)-LEN(D0-timedelta(days=7))));text(im,x+16,y+28,'The days are getting longer',16,500,t.ink);text(im,x+16,y+50,f'{m} minutes more than a week ago',14,400,t.sec);st=(w-32)/12
    for i in range(12):
        L=LEN(datetime(2027,i+1,15));h=52*(L-480)/(880-480);cx=x+16+st*(i+.5);rrect(im,(cx-4,y+116-h,cx+4,y+116),4,OR if i==0 else t.faint(.45));text(im,cx,y+130,'JFMAMJJASOND'[i],12,500 if i==0 else 400,t.ink if i==0 else t.sec,'mm')
def phone(dark):
    t=Th(dark);im=t.page(HD);C=WD/2;RT=WD-16;y=60;text(im,24,22,'12:00',14,500,t.ink);text(im,16,y+24,'Wear sunscreen until 1 PM',24,500,t.ink);rrect(im,(RT-48,y,RT,y+48),24,GL if dark else mix(t.bg,W,.4),t.out);icon(im,'close',RT-36,y+12,24,t.ink);text(im,16,y+56,'UV 3, moderate',16,400,t.ink)
    y+=92;h=(WD-32-4)/2
    for i,l in enumerate(('Sun','Moon')):x=16+i*(h+4);rrect(im,(x,y,x+h,y+48),24 if i==0 else 12,t.ink if i==0 else t.faint(.14));text(im,x+h/2,y+24,l,14,500,t.bg if i==0 else t.ink,'mm')
    y+=72;d=round(WD*.75);disc(im,C,y+d/2,d);y+=d+24;st=WD/7
    for i in range(-14,15):
        x=C+i*st/4;a=1-.45*min(1,abs(i)/12);big=i%4==0
        if i:q,hh=(2,16) if big else(1,8);rrect(im,(x-q/2,y+30,x+q/2,y+30+hh),0,mix(t.bg,t.ink,a*(1 if big else .6)))
        if big:j=i//4;text(im,x,y+14,['9 AM','10','11','Now','1 PM','2','3'][j+3],14,500,mix(t.bg,t.ink,[1,.85,.7,.6][abs(j)]),'mm')
    rrect(im,(C-2,y+30,C+2,y+62),2,t.sun);y+=86;strongest(im,t,16,y,WD-32);return im
def cards():
    t=Th(True);F=WD-32;Hf=(F-8)/2;im=t.page(HD+80);y=24
    def tag(x,n,l):ImageDraw.Draw(im).ellipse([v*K for v in(x,y,x+24,y+24)],fill=W);text(im,x+12,y+12,str(n),14,600,BL,'mm');text(im,x+34,y+12,l,14,400,SEC)
    for n,l,f,h in((1,'How strong, hour by hour',strongest,136),(2,'Your shadow',shadow,136),(3,'Golden hour',golden,116)):tag(16,n,l);f(im,t,16,y+32,F);y+=32+h+16
    tag(16,4,'Daylight');ring_(im,t,16,y+32,Hf);tag(24+Hf,5,'UV, like moonlight');dots(im,t,24+Hf,y+32,Hf);y+=32+184+16;tag(16,6,'Longer days');year(im,t,16,y+32,F);y+=32+144+12;print('end',y);return im.crop((0,0,im.width,px(y)))
if __name__=='__main__':
    print(c12(RI),c12(SE),'golden',c12(GO),'noon',round(NOON,1),'shadow x',round(SH,2),'day',round(LEN(D0)))
    w=560;G=40;F_=[(phone(True),'A  Black, like the moon'),(phone(False),'B  On the day’s sky'),(cards(),'Cards to choose from')];hs=[round(i.height*w/i.width) for i,_ in F_];o=Image.new('RGB',(3*(w+G)+G,max(hs)+2*G+44),(0xF1,0xF1,0xEF));d=ImageDraw.Draw(o)
    for k,((i,n),h_) in enumerate(zip(F_,hs)):
        x=G+k*(w+G);m=Image.new('L',(w*2,h_*2),0);ImageDraw.Draw(m).rounded_rectangle((0,0,w*2-1,h_*2-1),118,fill=255);f=font(7,500) if 0 else font(7.5,500);d.text((x+8,G+10),n,font=f,fill=(17,19,20),anchor='lm');o.paste(i.resize((w,h_),Image.LANCZOS),(x,G+44),m.resize((w,h_),Image.LANCZOS))
    o.save(OUT_)
