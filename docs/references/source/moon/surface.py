"""A drawing of the moon: seas and big craters at their real places, small ones at random, lit from the sun's real angle.
Stands in for NASA's CGI Moon Kit, which the app will use. All written here; nothing copied."""
import numpy as np,math,functools,os,tempfile
from PIL import Image
CACHE=os.path.join(tempfile.gettempdir(),'solstice-moon')   # the surface takes about two minutes the first time
PPD=12; L0,B0=100,90                      # map: +-100 lon, +-90 lat, 12 px a degree
nx,ny=2*L0*PPD,2*B0*PPD
lon=np.radians((np.arange(nx)+.5)/PPD-L0);lat=np.radians(B0-(np.arange(ny)+.5)/PPD)
LO,LA=np.meshgrid(lon,lat);V=np.stack([np.cos(LA)*np.sin(LO),np.sin(LA),np.cos(LA)*np.cos(LO)],-1).astype('float32') # x east, y north, z to earth
def noise(f,seed):
    g=np.random.default_rng(seed).random((f*2+3,)*3).astype('float32');P=(V+1)*f;I=np.floor(P).astype(int);F=P-I;F=F*F*F*(F*(F*6-15)+10);o=0
    for a in(0,1):
        for b in(0,1):
            for c in(0,1):o=o+g[I[...,0]+a,I[...,1]+b,I[...,2]+c]*(F[...,0] if a else 1-F[...,0])*(F[...,1] if b else 1-F[...,1])*(F[...,2] if c else 1-F[...,2])
    return o*2-1
def fbm(f,n,seed,g=.5):
    import os;p=fCACHE+'/{f}_{n}_{seed}_{g}.npy'
    if os.path.exists(p):return np.load(p)
    o=sum(noise(f*2**i,seed+i)*g**i for i in range(n)).astype('float32');os.makedirs(CACHE,exist_ok=True);np.save(p,o);return o
# seas: lon, lat, half-width, half-height in degrees, darkness
SEAS=[(-57,18,17,24,.85),(-50,-4,13,13,.8),(-45,40,12,7,.6),(-16,33,19,17,1),(-28,32,8,10,.95),(17.5,28,11.5,10,1),(31,9,14,10.5,1),(36,1,8,8,.95),(51,-8,11.5,13,.9),(34,-15,6.5,7,.95),
 (59,17,8.5,6.8,1),(-39,-24,7,7,1),(-17,-21,12,9.5,.95),(-23,-10,10,7,.8),(-31,7,11,9,.8),(4,13,5,4,.85),(1,2.5,5,3.5,.65),(-5,57,17,3.6,.75),(22,56,17,3.6,.7),(-28,56,13,3.8,.7),(-31,45,7,4.5,.9),(-9.4,51.6,2,1.6,1),(-68.6,-5.5,3.6,2.4,1),(61,-21,2,2,.9),(87,-2,5,6,.7),(86,13,5,5,.7),(68,1,4,3,.6),(29,38,7,4,.55),(-92,-19,5,5,.8)]
# craters: lon, lat, diameter km, brightness of rays
BIG=[(-11.4,-43.3,86,1),(-20,9.6,96,.75),(-38,8.1,31,.6),(-47.5,23.7,40,.8),(-14.4,-58.4,225,0),(-1.9,-9.3,154,0),(-2.8,-13.4,108,0),(-1.9,-18.2,97,0),(26.4,-11.4,98,0),(24,-13.2,99,0),(23.6,-18,110,0),(61,-8.9,132,.15),(60.4,-25.1,177,0),(-39.9,-17.5,110,0),
 (17.4,50.2,90,.1),(16.3,44.3,67,0),(44.4,46.7,87,0),(39.1,53.6,125,0),(56.1,27.7,126,0),(46.8,16.1,28,.6),(-4,29.7,81,0),(-50,-51.5,227,0),(-55,-44.3,212,0),(-22.2,-49.5,145,0),(-6,-41.1,130,0),(-4.3,-50,163,0),(13.9,-41.1,126,0),(5.8,-25.5,128,0),(14,-41,114,0),(33.5,-29.7,88,0),(40.4,-44.4,190,0),(5.1,-11.2,129,0),(5.2,-5.5,150,0),(-11.3,14.5,58,0),(29.9,31.8,95,0),(-64,-5.2,173,0),(-68.3,-5.3,430*0+60,0),(-61,-2.2,115,0),(-67.4,2.2,1*56,.2),(-39.1,-49.6,71,0),(-63.3,-25,85,0),(-54.3,-24.9,80,0),(-46,-30,60,0),(-43.3,13,42*0+40,.5),(-74,47.5*0-21,70,.3),(-52,42,39,.1),(-77,8,64,.1),(-45,-8,20,.1),(-50.8,23.5,35,0),(-77.5,22,50,0),(-60,-35,70,0),(-69,-40,100,0),(-70,-50,110,0),(-57,-62,90,0),(-74,32,60,0),(-82,-6,110,0),(-79,-15,90,0)]
@functools.lru_cache(None)
def surface():
    import os
    if os.path.exists(CACHE+'/surf.npz'):z=np.load(CACHE+'/surf.npz');return z['a'],z['h']
    a,h=_surface();os.makedirs(CACHE,exist_ok=True);np.savez(CACHE+'/surf.npz',a=a,h=h);return a,h
def _surface():
    w0,w1=fbm(3,5,40),fbm(3,5,60);lo=np.degrees(LO)+w0*9/np.maximum(np.cos(LA),.35);la=np.degrees(LA)+w1*9
    f=np.zeros((ny,nx),'float32');cl=np.cos(LA)
    for a,b,rx,ry,k in SEAS:                                            # each sea is a soft hill; neighbours run together
        cb=math.cos(math.radians(b)) if rx>3 else 1;d2=((lo-a)*(cl if rx>3 else 1)/(rx*cb*1.0+.01))**2+((la-b)/ry)**2;f+=k*np.exp(-d2*1.05)
    f+=.10*fbm(5,5,70)+.05*fbm(7,6,80,.6);sea=np.clip((f-.20)/.34,0,1);sea=sea*sea*(3-2*sea)
    h=(1-sea)*(fbm(6,7,10,.56)*1.6)+sea*fbm(8,4,30)*.12;alb=1-sea*(.40+.13*fbm(5,5,70)+.10*np.clip(f-.6,0,.6))+.13*fbm(7,6,80,.6)*(1-.4*sea)
    rng=np.random.default_rng(11);C=[(a,b,d/30.3/2,r,1) for a,b,d,r in BIG]
    n=9000;r=.28*rng.random(n)**(-1/1.9);z=rng.uniform(-1,1,n);p=rng.uniform(-L0,L0,n)
    for a,b,q in zip(p,np.degrees(np.arcsin(z)),np.minimum(r,2.4)):
        i,j=int((B0-b)*PPD)%ny,min(nx-1,int((a+L0)*PPD))
        if rng.random()<1-.88*sea[i,j]:C.append((a,b,q,0,0))
    rng.shuffle(C[len(BIG):]);C=C[len(BIG):][::1]+C[:len(BIG)]
    for a,b,q,ray,big in C:
        e=3.2*q;cb=max(.06,math.cos(math.radians(b)));i0,i1=max(0,int((B0-b-e)*PPD)),min(ny,int((B0-b+e)*PPD)+2);j0,j1=max(0,int((a-e/cb+L0)*PPD)),min(nx,int((a+e/cb+L0)*PPD)+2)
        if i1<=i0 or j1<=j0:continue
        A,B=math.radians(a),math.radians(b);c=np.array([math.cos(B)*math.sin(A),math.sin(B),math.cos(B)*math.cos(A)],'float32');d=np.degrees(np.arccos(np.clip(V[i0:i1,j0:j1]@c,-1,1)))/q
        dep=.42*q if q<.5 else .21*q**.35*1.0;flo=.0 if q<.35 else .62
        prof=np.where(d<1,np.maximum(d*d,flo**2)*1.25-1,0)*dep;rim=np.where(d<1,np.clip((d-.72)/.28,0,1)**2,np.exp(-(d-1)*3.2))*dep*.30
        m=np.clip(1.15-d,0,1)/1.15;hh=h[i0:i1,j0:j1];k=np.clip((1.02-d)*6,0,1)*.75;h[i0:i1,j0:j1]=hh*(1-k)+hh.mean()*k+prof+rim
        if big and q>1:h[i0:i1,j0:j1]+=np.exp(-(d/.13)**2)*dep*.5
        if not big and q<.9 and rng.random()<.12:alb[i0:i1,j0:j1]+=.22*np.exp(-(d/1.3)**2)
    for a,b,q,ray,big in C:
        if not ray:continue
        A,B=math.radians(a),math.radians(b);c=np.array([math.cos(B)*math.sin(A),math.sin(B),math.cos(B)*math.cos(A)]);d=np.degrees(np.arccos(np.clip(V@c,-1,1)));e=np.cross([0,1,0],c);e/=np.linalg.norm(e);f=np.cross(c,e);t=np.arctan2(V@f,V@e)
        rg=np.random.default_rng(int(abs(a*10)));s=np.zeros_like(d);R=q*(22 if b<-40 else 7)
        for _ in range(17):
            o=rg.uniform(-math.pi,math.pi);wd=rg.uniform(.02,.06);ln=R*rg.uniform(.35,1);dt=np.angle(np.exp(1j*(t-o)));s=np.maximum(s,np.exp(-(dt/wd)**2)*np.clip(1-d/ln,0,1)**.8*rg.uniform(.5,1))
        alb+=ray*(.26*s*(.7+.5*noise(40,5))+.24*np.exp(-(d/(q*2.2))**2))
    return np.clip(alb,.3,1.35).astype('float32'),h.astype('float32')
@functools.lru_cache(None)
def normals():
    a,h=surface();s=.0125;dy=-np.gradient(h,axis=0)*PPD;dx=np.gradient(h,axis=1)*PPD/np.maximum(np.cos(LA),.08);return (dx*s*9).astype('float32'),(dy*s*9).astype('float32')
def samp(m,X,Y):
    x=np.clip(X,0,nx-1.001);y=np.clip(Y,0,ny-1.001);i=x.astype(int);j=y.astype(int);u=x-i;v=y-j;return m[j,i]*(1-u)*(1-v)+m[j,i+1]*u*(1-v)+m[j+1,i]*(1-u)*v+m[j+1,i+1]*u*v
def draw(d,**k):
    import os,hashlib;p=CACHE+'/m'+hashlib.md5(repr((d,sorted(k.items()))).encode()).hexdigest()[:10]+'.png'
    if not os.path.exists(p):_draw(d,**k).save(p)
    return Image.open(p).convert('RGBA')
def _draw(d,blon=0,blat=0,slon=0,slat=0,limb=None,q=0,night=.0,relief=1.):
    """d px across. night = luminance of the dark side when the moon is new; it follows the earth's own phase. Returns RGBA."""
    k=2;n=d*k;y,x=np.mgrid[0:n,0:n];X=(x+.5)/n*2-1;Y=1-(y+.5)/n*2;r2=X*X+Y*Y;Z=np.sqrt(np.clip(1-r2,0,1));rad=math.radians
    def dirv(lo,la):return np.array([math.cos(la)*math.sin(lo),math.sin(la),math.cos(la)*math.cos(lo)])
    f=dirv(rad(blon),rad(blat));e=np.cross([0,1,0],f);e/=np.linalg.norm(e);u=np.cross(f,e);S=dirv(rad(slon),rad(slat))
    sx,sy=S@e,S@u                                                       # sun in the picture, moon's north up
    rot=0
    if limb is not None: rot=rad(limb-q)-math.atan2(-sx,sy)             # turn so the bright limb points as in the sky, zenith up
    c,s=math.cos(rot),math.sin(rot);Xr=X*c+Y*s;Yr=-X*s+Y*c
    Nn=Xr[...,None]*e+Yr[...,None]*u+Z[...,None]*f;la=np.arcsin(np.clip(Nn[...,1],-1,1));lo=np.arctan2(Nn[...,0],Nn[...,2]);mx=(np.degrees(lo)+L0)*PPD-.5;my=(B0-np.degrees(la))*PPD-.5
    al,hh=surface();gx,gy=normals();A=samp(al,mx,my);gx=samp(gx,mx,my)*relief;gy=samp(gy,mx,my)*relief
    E=np.stack([np.cos(lo),0*lo,-np.sin(lo)],-1);N=np.stack([-np.sin(la)*np.sin(lo),np.cos(la),-np.sin(la)*np.cos(lo)],-1)
    M=Nn-gx[...,None]*E-gy[...,None]*N;M/=np.linalg.norm(M,axis=-1,keepdims=True);m0=Nn@S;m1=np.clip(M@S,0,1);mu=np.clip(Z,.02,1)
    day=2*m1/(np.maximum(m1,0)+mu*.9+.05)*np.clip((m0+.10)/.12,0,1);day=day/(1+.25*day)   # Lommel-Seeliger, the way dust reflects
    lit=(1+f@S)/2;ear=night*(1-lit)*A/.85*(.75+.25*Z)
    L=np.clip(day*A*.92,0,1)**1.12+ear;v=np.where(L<=.0031308,L*12.92,1.055*np.clip(L,1e-9,None)**(1/2.4)-.055)
    im=np.stack([v*1.0,v*.985,v*.955],-1);a=np.clip((1-np.sqrt(r2))*n/2,0,1)
    o=Image.fromarray((np.dstack([np.clip(im,0,1),a])*255).round().astype('uint8'));return o.resize((d,d),Image.LANCZOS)
