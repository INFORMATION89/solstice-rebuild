"""The numbers in docs/SLICE_11.md marked as worked out. A step is 1 of 255. Takes under a minute."""
import sys
from sky import *
def ease(t): return (1-np.cos(np.pi*t))/2
def drift(phase,amp=.25):
    return [(amp*W*np.sin(phase/m),amp/4*W*np.sin(2*phase/m)) for m in(1.25,1,1.5)]
def light(s,x=.5,y=.22,st=None,sz=None): return [(s['c'][4],st or s['st'],x,y,sz or s['sz'])]
def inside(X,Y): return (X>16)&(X<W-16)&(Y>16)&(Y<H-16)
X,Y=grid(6)
for amp in(.08,.25):
    avg=[];step=0
    for s in S.values():
        L=light(s); a,b=(draw(s['c'],L,X,Y,[(v*amp*W,0)]*3) for v in(-1,1)); avg.append(np.abs(a-b).max(-1).mean())
        for p in np.linspace(0,6*np.pi,60):
            step=max(step,np.abs(draw(s['c'],L,X,Y,drift(p,amp))-draw(s['c'],L,X,Y,drift(p+2*np.pi/400,amp))).max())
    print(f'float {amp:.0%}: the sky changes {np.mean(avg):.1f} steps on average from end to end, {step:.2f} at most in a tenth of a second')
day=['ClearDay','PartlyCloudyDay','CloudyDay','SnowDay','FogDay','Sunrise','Sunset']
pairs=[(a,b) for a in day for b in('RainDay','StormDay')]+[('Sunrise','Twilight'),('Sunset','Twilight')]+[(q+'Day',q+'Night') for q in('Cloudy','Snow','Fog')]
r=[]; I=inside(X,Y)
for a,b in pairs:
    A,B=S[a],S[b]; best=[]
    for t in np.linspace(0,1,61):
        k=ease(t); c=A['c']*(1-k)+B['c']*k; s=dict(c=c,st=A['st']*(1-k)+B['st']*k,sz=A['sz']*(1-k)+B['sz']*k)
        im=draw(c,light(s),X,Y); best.append(max(contrast(im,i)[I].min() for i in'dl'))
    best=np.array(best); r.append(((best<4.5).mean()*3,best.min(),best.argmin()/20))
print('blends that switch text: under 4.5 for %.2f s at most, lowest %.2f, switch from %.2f to %.2f s'%(max(q[0] for q in r),min(q[1] for q in r),min(q[2] for q in r),max(q[2] for q in r)))
X2,Y2=grid(12); I=inside(X2,Y2); worst=0
for n,s in S.items():
    looks=[(s['st'],s['sz'])]+([(.25,1.5)] if n=='PartlyCloudyDay' else [])
    def low(ps,sh): return min(contrast(draw(s['c'],light(s,x,y,*q),X2,Y2,drift(p),shift=(0,z)),s['ink'])[I].min() for p in ps for z in sh for q in looks for x in(0,.25,.5,.75,1) for y in(0,.25,.5))
    a,b=low([0],[0]),low(np.linspace(0,30*np.pi,30),[0,-40]); worst=max(worst,a-b)
    print(f'  {n}: contrast {a:.2f} still, {b:.2f} moving')
print('largest drop %.2f'%worst)
blur=rnd=0; X4,Y4=grid(4); k=np.exp(-np.arange(-18,19)**2/2/6**2); k/=k.sum()
for s in S.values():
    a=draw(s['c'],light(s),X4,Y4); b=a
    for ax in(0,1): b=np.apply_along_axis(lambda m:np.convolve(m,k,'same'),ax,b)
    blur=max(blur,np.abs(a-b)[20:-20,20:-20].max())
    im=np.round(np.broadcast_to(s['c'][0],a.shape))
    for (x,y,rx,ry),c,st in zip([(0,0,W,H*.75),(W,H*.5,W,H*.5),(0,H,W*1.25,H*.5),(.5*W,.22*H,s['sz']*W,s['sz']*W)],s['c'][1:],(1,1,1,s['st'])):
        d=np.minimum(((X4-x)/rx)**2+((Y4-y)/ry)**2,1); f=(np.round(st*(1-d)**2*255)/255)[...,None]; im=np.round(im*(1-f)+c*f)
    rnd=max(rnd,np.abs(im-a).max())
print('a 24 dp blur changes the sky by %.1f steps at most. Rounding after each shape: %.1f'%(blur,rnd))
