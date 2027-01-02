"""Contrast on the cards in Places while their colors float sideways, 120 and 280 dp tall, without grain."""
import sky as k
from sky import *
def drift(w,p): return [(.25*w*np.sin(p/m),0*w*np.sin(2*p/m)) for m in(1.25,1,1.5)]
worst=0;mx=0
for hh in(120,280):
    w=380; X,Y=np.meshgrid((np.arange(w//10)+.5)*10,(np.arange(hh//8)+.5)*8); I=(X>16)&(X<w-16)&(Y>16)&(Y<hh-16)
    for n,s in S.items():
        looks=[(s['st'],s['sz'])]+([(.25,1.5)] if n=='PartlyCloudyDay' else [])
        def im(p,x,y,q): return draw(s['c'],[(s['c'][4],q[0],x,y,q[1])],X,Y,drift(w,p),w,hh)
        def low(ps): return min(contrast(im(p,x,y,q),s['ink'])[I].min() for p in ps for q in looks for x in(0,.25,.5,.75,1) for y in(0,.25,.5))
        a,b=low([0]),low(np.linspace(0,30*np.pi,30)); worst=max(worst,a-b)
        for p in np.linspace(0,6*np.pi,40): mx=max(mx,np.abs(im(p,.5,.2,looks[0])-im(p+2*np.pi/400,.5,.2,looks[0])).max())
        if b<4.6: print(hh,n,round(a,2),round(b,2))
print('largest drop',round(worst,2),'max per tenth second',round(mx,2))
