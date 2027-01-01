import numpy as np
from math import *
def pos(ms,lat,lon):
    d=ms/864e5+2440587.5-2451545; L=280.46+.9856474*d; g=radians(357.528+.9856003*d)
    e=radians(L+1.915*sin(g)+.02*sin(2*g)); o=radians(23.439-4e-7*d); ra=atan2(cos(o)*sin(e),cos(e)); dec=asin(sin(o)*sin(e))
    ha=radians((18.697374558+24.06570982441908*d)*15+lon)-ra; p=radians(lat)
    return degrees(asin(sin(p)*sin(dec)+cos(p)*cos(dec)*cos(ha))), sin(ha)<0
if __name__=='__main__':
    import datetime as D
    t0=D.datetime(2027,1,1,8,tzinfo=D.timezone.utc).timestamp()*1e3
    prev=None
    for m in range(1440):
        e,r=pos(t0+m*6e4,32.51,-117.04)
        if prev is not None:
            for k in(6,0,-.833,-4,-6,-12):
                if (prev-k)*(e-k)<=0: print('%02d:%02d'%divmod(m,60),k,'rising' if r else 'setting')
        prev=e
