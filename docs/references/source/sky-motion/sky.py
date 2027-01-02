"""The 17 skies of docs/BACKGROUND.md in numpy, to check motion before anything is built."""
import numpy as np
T="""ClearDay CBD6E4 97ACC8 F9D695 FAF6E1 F8F1D1 75 100 d
PartlyCloudyDay E5EAF1 97ACC8 D5C0AA FAF6E1 FAF6E1 50 125 d
CloudyDay DBDFE0 A7B6C5 EDEFF0 AEBAC3 FFFFFF 25 150 d
RainDay 2D415A 17212D 446286 2D415A 88A1BA 25 150 l
StormDay 38393E 1C1D1F 5F386F 54565D 70727C 25 150 l
SnowDay EEF8F9 CBD6E4 FFFFFF B3D6DE FFFFFF 25 150 d
FogDay DBDFE0 C8CFD1 FFFBEB C8CFD1 FFFBEB 25 150 d
Sunrise FDC57E 97ACC8 F8B6BA F5ECC2 FDC57E 75 100 d
Sunset F6B981 A7A0C3 F68C50 F6B981 F3A257 75 100 d
Twilight 3B3065 282043 775A88 775A88 9F7489 50 100 l
ClearNight 282043 7B70A4 364186 080410 7B70A4 25 100 l
PartlyCloudyNight 0F0720 40456A 2F2A55 080410 70748F 25 125 l
CloudyNight 2A3956 313D54 313D54 051230 5E6979 25 150 l
RainNight 091B27 0E283B 375A6F 050D14 5C7F90 25 150 l
StormNight 16091B 000000 431C50 1C1D1F 38393E 25 150 l
SnowNight 2A3956 4E5F7C 5E6979 2A3956 5E6979 25 150 l
FogNight 2E3030 2E3030 5B6061 2E3030 5B6061 25 150 l"""
h=lambda s:np.array([int(s[i:i+2],16) for i in(0,2,4)],float)
S={}
for l in T.splitlines():
    n,b,u,s,lo,li,st,sz,ink=l.split()
    S[n]=dict(c=np.stack([h(x) for x in(b,u,s,lo,li)]),st=int(st)/100,sz=int(sz)/100,ink=ink)
W,H=412,915  # Pixel 7 in dp
def grid(n,w=W,hh=H):
    return np.meshgrid((np.arange(w//n)+.5)*n,(np.arange(hh//n)+.5)*n)
def draw(c,lights,X,Y,off=((0,0),)*3,w=W,hh=H,shift=(0,0)):
    """c: base, upper, side, low. lights: (color,strength,x,y,size). off: each field's drift in dp."""
    im=np.broadcast_to(c[0],X.shape+(3,)).copy()
    F=[(0,0,w,hh*.75),(w,hh*.5,w,hh*.5),(0,hh,w*1.25,hh*.5)]
    def f(im,col,a,x,y,rx,ry):
        d=np.minimum(((X-x-shift[0])/rx)**2+((Y-y-shift[1])/ry)**2,1); k=(a*(1-d)**2)[...,None]
        return im*(1-k)+col*k
    for (x,y,rx,ry),col,o in zip(F,c[1:4],off): im=f(im,col,1,x+o[0],y+o[1],rx,ry)
    for col,a,x,y,s in lights: im=f(im,np.asarray(col),a,x*w,y*hh,s*w,s*w)
    return im
def lum(a):
    a=a/255; a=np.where(a<=.04045,a/12.92,((a+.055)/1.055)**2.4); return a@[.2126,.7152,.0722]
INK={'d':lum(h('111314')),'l':1.0}
def contrast(im,ink):
    L=lum(im); k=INK[ink]; return (np.maximum(L,k)+.05)/(np.minimum(L,k)+.05)
