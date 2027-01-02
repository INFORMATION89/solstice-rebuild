"""The UV pill on Forecast: text contrast on every level, over every sky it can show on.

    python3 pill_contrast.py <folder of app/src/main/res> <forecast_mexico_city.json> x

The pill is the card's glass with half of it in the level's color, as on warning cards.
Yellow is a quarter on skies with white text. pill.py draws it.
"""
import cards as C
from cards import *
DAY=['Clear day','Partly cloudy day','Cloudy day','Rain day','Storm day','Snow day','Fog day','Sunrise','Sunset']
LEV=[('Low',None),('Moderate',h2('F7C56F')),('High',h2('F37420')),('Very high',h2('CC1236')),('Extreme',h2('6450A1'))]
def pills():
    """lowest contrast anywhere behind the pill, with the light at 9 places across the day"""
    out={}
    for k in DAY:
        s=SK[k];ink=s['ink'];lo={n:99 for n,_ in LEV}
        for i in range(9):
            p=.1+.1*i;a=np.array(skyimg(k,WD,HD,(p,.5-.5*math.sin(math.pi*p)*.9),None,res=.25),float);h_=a.shape[0];w_=a.shape[1];z=a[int(h_*.42):int(h_*.66),int(w_*.25):int(w_*.75)].reshape(-1,3)
            g=z*.7+(np.array(s['col'][0]) if ink==W else 255)*.3
            for n,c in LEV:q=.25 if n=='Moderate' and ink==W else .5;lo[n]=min(lo[n],float(cr(g if c is None else g*(1-q)+np.array(c)*q,ink).min()))
        out[k]=lo
    return out
if __name__=='__main__':
    r=pills()
    for k,v in r.items():print(f'{k:18}',{n:round(x,1) for n,x in v.items()})
    print('lowest',{n:round(min(v[n] for v in r.values()),1) for n,_ in LEV})
