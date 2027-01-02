"""Three ideas for the rain sheet, drawn with a day like Jan 1 2027 in Tijuana, opened at 8 AM.

    python3 ideas.py <folder of app/src/main/res> <forecast_mexico_city.json> <folder for the pictures>

The hours are made up. Mexico's official warning that day was real: extreme for Tijuana, 75 to 150 mm.
Uses the drawing tools of ../hourly/hours.py and ../moon/moon.py. It is a drawing, not the design.
"""
import sys,os
sys.path.insert(0,os.path.join(os.path.dirname(os.path.abspath(__file__)),'..','hourly'))
import hours as HR
from hours import *
SKY='Rain day';S=SK[SKY];HR.IK=IK=S['ink'];HR.NT=True;HR.EDGE=EDGE=.25
HR.PAGE=skyimg(SKY,WD,HD,(.3,.4)).resize((px(WD),px(HD)),Image.BICUBIC)
HR.SOFT=Image.blend(skyimg(SKY,WD,HD,(.3,.4),None).resize((px(WD),px(HD)),Image.BICUBIC).filter(ImageFilter.GaussianBlur(px(24))),Image.new('RGB',HR.PAGE.size,S['col'][0]),.75)
HR.CARD=Image.blend(HR.SOFT,Image.new('RGB',HR.SOFT.size,S['col'][0]),.30)
ink=HR.ink=lambda a:mix(S['col'][0],IK,a);SEC=ink(.85);RAIN=h2('A7D4E4');RED=h2('CC1236')                # rain card's blue, alerts' Carmine
MM=[1.3,1.6,2.0,2.4,2.5,9.5,12,8.2,5,3,1.5,.8,.3,.1,0,0];PC=[72,74,75,75,80,85,90,85,80,70,60,50,42,25,15,10]     # from 8 AM, one per hour
HEAVY=7.6;N=len(MM)
def hero(im):
    c=WD/2
    for y,s,z,w in((120,'Tijuana',24,500),(150,'Baja California',14,400),(222,'15°',114,300),(300,'Rain',20,500),(330,'Actual 16°C',14,400)):text(im,c,y,s,z,w,IK,'mm')
HR.hero=hero
def rise(mm):
    """height of an amount on the rain card's scale: light, medium and heavy fill a third each"""
    return 0 if mm<.2 else mm/2.5/3 if mm<=2.5 else (1+(mm-2.5)/5.1)/3 if mm<=7.6 else (2+min(1,(mm-7.6)/42.4))/3
LVL=[rise(m) for m in MM]
def lev(u):
    """smoothed between the middles of two hours, like the rain card"""
    q=min(max(u-.5,0),N-1);i=int(q);return LVL[i]*(1-q+i)+LVL[min(N-1,i+1)]*(q-i)
def warn(s):
    """the official warning, first, in the agency's own words"""
    y=s.y;im=s.im;a=im.copy();rrect(a,(16,y,WD-16,y+72),28,Image.blend(s.cardsrc,Image.new('RGB',im.size,RED),.5),WT,1,EDGE);im.paste(a);d=ImageDraw.Draw(im);X,Y=32,y+24
    d.polygon([(px(X+12),px(Y+2.5)),(px(X+23),px(Y+21.5)),(px(X+1),px(Y+21.5))],fill=W);bg=im.getpixel((px(X-6),px(Y+12)));d.rectangle((px(X+11),px(Y+9.5),px(X+13),px(Y+15)),fill=bg);d.rectangle((px(X+11),px(Y+16.5),px(X+13),px(Y+18.5)),fill=bg)
    text(im,72,y+26,'Aviso de Lluvias',16,500,W);text(im,72,y+48,'Extreme · SMN',14,400,W);s.y=y+80
def new(title,sub,top,official=True):
    """the advice first, one sentence to a line, as it wraps beside the close button"""
    s=Sh(True,915,top);im=s.im;rrect(im,(WD-64,s.y,WD-16,s.y+48),24,s.cardsrc,WT,1,EDGE);icon(im,'close',WD-52,s.y+12,24,IK);L=title.split('|')
    for i,l in enumerate(L):text(im,16,s.y+24+32*i,l,24,500,IK)
    s.y+=56+32*(len(L)-1)
    if sub:text(im,16,s.y+12,sub,16,400,IK);s.y+=40
    if official:warn(s)
    return s
def pills(s,x,y,w,hh,n,on=lambda u:True,dim=.45):
    im=s.im;st=w/60
    for i in range(60):
        u=(i+.5)/60*n;v=lev(u) if MM[int(u)]>=.2 and PC[int(u)]>=40 else 0;X=x+st*(i+.5);c=RAIN if on(u) else mix(S['col'][0],RAIN,dim)
        if v:rrect(im,(X-st/4,y+hh-max(4,hh*v),X+st/4,y+hh),st/4,c)
        else:ImageDraw.Draw(im).ellipse([q*K for q in(X-1.25,y+hh-2.5,X+1.25,y+hh)],fill=ink(.5))
def hrs(s,x,y,w,n,marks):
    for i,l in marks:hw=tw(l,12)/2;text(s.im,min(max(x+w*i/n,x+hw),x+w-hw),y,l,12,400,SEC,'mm')
TITLE='Take an umbrella.|Wear boots.';SUB='Heavy rain from 1 to 4 PM. 90% chance.'
def one():
    """the day as a stream going down: wider when it rains harder, with a sentence beside each part"""
    s=new(TITLE,None,439);y=s.y;rows=[(0,5,'Now','Light rain','Up to 80% chance, about 10 mm'),(5,8,'1 PM','Heavy rain','Up to 90% chance, about 30 mm'),(8,13,'4 PM','Lighter rain','Up to 80% chance, about 11 mm'),(13,14,'9 PM','Rain is less likely','25% chance')]
    RH=56;s.card(y,RH*4+16);im=s.im;cx=102;ys=[y+8+RH*i+RH/2 for i in range(4)];mids=[2.5,6.5,9.5,13.5];d=ImageDraw.Draw(im)
    Y=np.arange(y+18,ys[3]-14,.25);V=np.interp(Y,[y+18,ys[0]+16,ys[1]-12,ys[1]+12,ys[2]-14,ys[2]+10,ys[3]-14],[3.5,4.5,13,13,6,5,1.25]);g=np.exp(-.5*(np.arange(-80,81)/28)**2);V=np.convolve(np.pad(V,80,'edge'),g/g.sum(),'valid')
    L=[(px(cx-v),px(t)) for v,t in zip(V,Y)];R=[(px(cx+v),px(t)) for v,t in zip(V,Y)]
    d.polygon(L+R[::-1],fill=RAIN)
    for q in(-8,0,8):d.ellipse([v*K for v in(cx-1.25,ys[3]+q-1.25,cx+1.25,ys[3]+q+1.25)],fill=ink(.5))
    for (a,b,t,l,m),Y in zip(rows,ys):text(im,32,Y-10,t,14,500,IK);text(im,132,Y-10,l,16,500,IK);text(im,132,Y+12,m,14,400,SEC)
    return s
def two():
    """the rain card's thin lines for the whole day, with the words on the rain"""
    s=new(TITLE,SUB,427);y=s.y;s.card(y,196);x,w,n=32,WD-64,15;im=s.im;pills(s,x,y+40,w,116,n,lambda u:5<=u<8,.55)
    c=x+w*6.5/n;text(im,c,y+26,'Heavy',16,500,IK,'mm');text(im,c,y+46,'1 to 4 PM',12,500,SEC,'mm');text(im,x+w*2/n,y+100,'Light',14,500,IK,'mm');text(im,x+w*9.7/n,y+84,'Lighter until 9',14,500,IK)
    hrs(s,x,y+174,w,n,[(0,'Now'),(4,'12 PM'),(8,'4'),(12,'8'),(15,'11')]);return s
def three(a,b,title,sub,la,lb,official=True):
    """set when you'll be out, and the sheet answers for those hours"""
    s=new(title,sub,427 if official else 539,official);y=s.y;s.card(y,196);x,w,n=32,WD-64,15;im=s.im;text(im,x,y+26,f'Out from {la} to {lb}',16,500,IK);xa,xb=x+w*a/n,x+w*b/n;t=y+46;hh=104
    rrect(im,(xa,t,xb,t+hh),12,mix(S['col'][0],W,.16));pills(s,x,t+12,w,hh-20,n,lambda u:a<=u<b,.4)
    for X in(xa,xb):rrect(im,(X-1,t,X+1,t+hh),1,W);ImageDraw.Draw(im).ellipse([q*K for q in(X-10,t+hh/2-10,X+10,t+hh/2+10)],fill=W)
    hrs(s,x,y+174,w,n,[(0,'Now'),(4,'12 PM'),(8,'4'),(12,'8'),(15,'11')]);return s
if __name__=='__main__':
    p=[one(),two(),three(1,6,TITLE,'Heavy rain from 1 PM, while you’re out.','9 AM','2 PM'),three(1,3,'Take an umbrella.','Light rain while you’re out. 75% chance.','9 AM','11 AM',False)]
    for i,s in enumerate(p):s.im.save(f'{OUTD}/r_{i+1}.png')
    for n,c in(('warning',Image.blend(HR.CARD,Image.new('RGB',HR.CARD.size,RED),.5)),('card',HR.CARD)):print(n,'white text',round(float(cr(np.array(c.resize((60,120))).reshape(-1,3),W).min()),1))
