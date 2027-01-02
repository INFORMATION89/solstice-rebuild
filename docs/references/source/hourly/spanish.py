"""The hourly sheet in Spanish, still proposed. Same arguments as sheet.py."""
import sheet as SHT,hours as HRS
from sheet import *
ES={'Mexico':'México','Mexico City':'Ciudad de México','Partly cloudy':'Medio nublado','Actual 19°C':'Real 19°C','Now':'Ahora',
'It will drop to 6° by 3 AM':'Bajará a 6° a las 3 AM','Mostly clear. There may be a little rain before 4 PM.':'Casi todo despejado. Puede que llueva un poco antes de las 4 PM.',
'11° at 7 PM':'11° a las 7 PM','Cloudy. Wind 12 km/h, 4% chance of rain.':'Nublado. Viento de 12 km/h y 4% de lluvia.',
'Tomorrow will be sunny, up to 19°':'Mañana hará sol, con hasta 19°','Tuesday will start with fog and reach 21°':'El martes empezará con niebla y llegará a 21°',
'There may be a little rain before 4 PM':'Puede que llueva un poco antes de las 4 PM','40% chance now, under 10% from 6 PM':'40% ahora, menos de 10% desde las 6 PM',
'Light wind, strongest at 8 PM':'Viento ligero, más fuerte a las 8 PM','14 km/h, with gusts of 33':'14 km/h, con ráfagas de 33'}
_t,_w=HRS.text,HRS.tw
def es(im,x,y,s,*a,**k):
    if any(c.isalpha() for c in s) and s not in ES and not s.endswith(('AM','PM')):print('missing',s)
    _t(im,x,y,ES.get(s,s),*a,**k)
HRS.text=SHT.text=es;HRS.tw=SHT.tw=lambda s,*a:_w(ES.get(s,s),*a)
def head(s,title,sub):
    """a long line wraps, and the sheet moves down by that line"""
    im=s.im;es(im,16,s.y+24,title,24,500,IK);rrect(im,(WD-64,s.y,WD-16,s.y+48),24,s.cardsrc,WT,1,EDGE);icon(im,'close',WD-52,s.y+12,24,IK);s.y+=56;L=[''];
    for w in ES[sub].split():
        if _w((L[-1]+' '+w).strip(),16)>WD-32:L.append('')
        L[-1]=(L[-1]+' '+w).strip()
    for i,l in enumerate(L):_t(im,16,s.y+12+24*i,l,16,400,IK)
    s.y+=40+24*(len(L)-1)
HRS.Sh.head=head
if __name__=='__main__':
    sheet().im.save(f'{OUTD}/h_es.png');sheet(slide=T(4)).im.save(f'{OUTD}/h_es_slide.png');a=sheet(True);a.im.crop((0,0,a.im.width,px(min(1120,a.y+16)))).save(f'{OUTD}/h_es_full.png')
