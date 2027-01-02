"""Three clips of the moving sky, for docs/SLICE_11.md. Needs ffmpeg, and gsf.ttf here: the app's Google Sans Flex.
python3 clips.py day|wind|change out.mp4, or with a second at the end for one picture."""
import sys,subprocess,datetime as D
from sky import *
from sun import pos
from PIL import Image,ImageDraw,ImageFont
FPS=30; M=24; TOP=64
Xs,Ys=grid(4)
rng=np.random.default_rng(17); G=rng.uniform(-1,1,(H,W,1)).astype(np.float32)*3**.5*255
def font(size,wt=400):
    f=ImageFont.truetype('gsf.ttf',size)
    try:
        ax=f.get_variation_axes(); f.set_variation_by_axes([{b'Weight':wt}.get(a['name'],a['default']) if isinstance(a['name'],bytes) else a['default'] for a in ax])
    except Exception: pass
    return f
F_={k:font(*k) for k in((18,500),(92,300),(20,500),(16,500),(14,400),(22,500))}
STARS=[(rng.random()*.18,rng.random()) for _ in range(34)]
STARS=[((x if i%2 else 1-x)*W,y*.5*H,.25+.45*rng.random(),4+5*rng.random(),rng.random()*6.28) for i,(x,y) in enumerate(STARS)]
ease=lambda t:(1-np.cos(np.pi*min(max(t,0),1)))/2
def mixs(a,b,k): return dict(c=a['c']*(1-k)+b['c']*k,st=a['st']*(1-k)+b['st']*k,sz=a['sz']*(1-k)+b['sz']*k)
def drift(phase,amp=.25):
    # a flat figure of eight through the approved spot; the three fields take 1, 1.25 and 1.5 loops
    o=[]
    for m in(1.25,1,1.5):
        p=phase/m; o.append((amp*W*np.sin(p),amp/4*W*np.sin(2*p)))
    return o
def loop(wind): return None if wind<1 else 90+(40-90)*min((wind-1)/49,1)
def phone(s,lights,off,ink,night,stars,t,lines,card):
    im=draw(s['c'],lights,Xs,Ys,off).astype(np.float32)
    im=np.stack([np.asarray(Image.fromarray(im[...,i]).resize((W,H),Image.BICUBIC)) for i in range(3)],-1)
    flat=im.copy(); im=im+G*(.03+.03*night)
    if stars>0:
        for x,y,a,T,p in STARS:
            k=a*stars*(1-.3*(1+np.sin(2*np.pi*t/T+p))/2); x,y=int(x),int(y); im[y:y+2,x:x+2]=im[y:y+2,x:x+2]*(1-k)+255*k
    col=(17,19,20) if ink=='d' else (255,255,255)
    # glass card: the sky without grain, 30% white or Base, as in GLASS_AND_CARDS.md
    g=np.array([255,255,255.]) if lum(s['c'][0])>=.5 else s['c'][0]
    x0,y0,x1,y1=16,560,W-16,668
    mask=Image.new('L',(W,H)); ImageDraw.Draw(mask).rounded_rectangle((x0,y0,x1,y1),28,fill=255)
    m=(np.asarray(mask)/255.)[...,None]; im=im*(1-m)+(flat*.7+g*.3)*m
    p=Image.fromarray(np.clip(im,0,255).astype(np.uint8)); d=ImageDraw.Draw(p,'RGBA')
    d.rounded_rectangle((x0,y0,x1,y1),28,outline=(255,255,255,128 if ink=='d' else 64))
    place,temp,cond=lines
    d.text((W/2,104),place,col,F_[18,500],anchor='mm'); d.text((W/2+12,188),temp,col,F_[92,300],anchor='mm'); d.text((W/2,264),cond,col,F_[20,500],anchor='mm')
    d.text((36,592),card[0],col,F_[16,500],anchor='lm'); d.text((36,628),card[1],col,F_[14,400],anchor='lm')
    r=Image.new('L',(W,H)); ImageDraw.Draw(r).rounded_rectangle((0,0,W,H),36,fill=255)
    return p,r
def sheet(ph,caps):
    n=len(ph); w=M+(W+M)*n; w+=w%2; o=Image.new('RGB',(w,H+TOP+M+(H+TOP+M)%2),(250,250,247)); d=ImageDraw.Draw(o)
    for i,((p,r),c) in enumerate(zip(ph,caps)):
        o.paste(p,(M+i*(W+M),TOP),r); d.text((M+i*(W+M)+W/2,TOP/2),c,(30,30,30),F_[22,500],anchor='mm')
    return o
def choose(e,rising,day,night):
    g='Sunrise' if rising else 'Sunset'
    if e>=6: return day,day,0
    if e>0: return day,g,(6-e)/6
    if e>-4: return g,g,0
    if e>=-6: return 'Twilight','Twilight',0
    if e>-12: return 'Twilight',night,(-6-e)/6
    return night,night,0
def day(t,T):
    """Jan 1 2027 in Tijuana, 05:00 to 05:00, clear."""
    t0=D.datetime(2027,1,1,13,tzinfo=D.timezone.utc).timestamp()*1e3
    SR,SS=6*60+50-300,16*60+54-300   # minutes after 05:00, from sun.py
    mn=t/T*1440; e,r=pos(t0+mn*6e4,32.51,-117.04)
    a,b,k=choose(e,r,'ClearDay','ClearNight'); A,B=S[a],S[b]; s=mixs(A,B,k); ink=A['ink']
    # the step at -4 degrees, blended over 0.4 s of film so the eye sees it as a blend
    from functools import lru_cache
    hgt=lambda q:.5-.5*np.sin(np.radians(max(q,0)))
    if SR<=mn<=SS: L=[(s['c'][4],s['st'],(mn-SR)/(SS-SR),hgt(e),s['sz'])]
    else:
        nl=1440-(SS-SR); pr=((mn-SS)%1440)/nl; x=0 if r else 1; h_=np.clip((-6-e)/6,0,1)
        L=[(A['c'][4],A['st']*(1-h_),x,.5,A['sz']),(B['c'][4],B['st']*h_,pr,hgt(-e),B['sz'])] if h_>0 else [(s['c'][4],s['st'],x,.5,s['sz'])]
    nt=lambda n:float(n in('Twilight','ClearNight')); st=lambda n:float(n=='ClearNight')
    m=int(mn+300)%1440; clock='%d:%02d %s'%((m//60-1)%12+1,m%60,'AM' if m<720 else 'PM')
    return [dict(s=s,L=L,ink=ink,night=nt(a)*(1-k)+nt(b)*k,stars=st(a)*(1-k)+st(b)*k,clock=clock)]
def main(kind,out,only=None):
    T={'day':24,'wind':30,'change':12}[kind]; prev=None; pipe=None; hist=[]
    N=T*FPS if only is None else 1
    for i in range(N) if only is None else [int(only*FPS)]:
        t=i/FPS
        if kind=='day':
            # cross-fade the one step over 8 frames
            q=day(t,T)[0]; w=[day(max(t+(j-4)/FPS,0),T)[0] for j in range(9)]
            c=np.mean([x['s']['c'] for x in w],0); q['s']=dict(q['s'],c=c)
            off=drift(2*np.pi*t/8)
            ph=[phone(q['s'],q['L'],drift(2*np.pi*t/12,.25),q['ink'],q['night'],q['stars'],t,('Tijuana','16°',q['clock']),('The light follows the sun','A day in 24 seconds, clear sky'))]; caps=['Day and night, sped up']
        elif kind=='wind':
            ph=[];caps=[]
            for w,n,cn in((0,'FogDay','Fog'),(15,'PartlyCloudyDay','Partly cloudy'),(50,'StormNight','Storm')):
                s=S[n]; l=loop(w); p=0 if l is None else 2*np.pi*t/l; k=0
                st,sz=s['st'],s['sz']
                if n=='PartlyCloudyDay': k=(1-np.cos(p))/2; st,sz=st+(.25-st)*k,sz+(1.5-sz)*k
                ph.append(phone(s,[(s['c'][4],st,.5,.22,sz)],drift(p),s['ink'],float('Night' in n),0,t,('Tijuana','16°',cn),
                  ('Calm, so the sky is still' if w==0 else 'Wind at %d km/h'%w,'Real speed'))); caps.append({0:'No wind',15:'15 km/h',50:'50 km/h'}[w])
        else:
            A,B=S['ClearDay'],S['RainDay']; u=(t-2)/3 if t<7 else 1-(t-7)/3; k=ease(u); s=mixs(A,B,k); rain=k>.5+.12
            p=2*np.pi*t/loop(20)
            ph=[phone(s,[(s['c'][4],s['st'],.5,.22,s['sz'])],drift(p),'l' if rain else 'd',0,0,t,('Tijuana','16°','Rain' if rain else 'Clear'),
               ('Take an umbrella' if rain else 'Dry for now','Real speed, 3 seconds'))]; caps=['The weather changes']
        f=sheet(ph,caps)
        if only is not None: f.save(out); return
        if pipe is None:
            pipe=subprocess.Popen(['ffmpeg','-y','-loglevel','error','-f','rawvideo','-pix_fmt','rgb24','-s','%dx%d'%f.size,'-r',str(FPS),'-i','-','-c:v','libx264','-crf','20','-preset','fast','-pix_fmt','yuv420p','-movflags','+faststart',out],stdin=subprocess.PIPE)
        pipe.stdin.write(f.tobytes())
    pipe.stdin.close(); pipe.wait()
if __name__=='__main__': main(sys.argv[1],sys.argv[2],float(sys.argv[3]) if len(sys.argv)>3 else None)
