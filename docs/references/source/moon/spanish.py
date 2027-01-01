"""The moon cards' Spanish, as cards. python3 spanish.py <res> <out>"""
import states
from states import *
MES='enero febrero marzo'.split()
def t12e(t):return (t+timedelta(seconds=30)).strftime('%-I:%M ')+('a.m.' if (t+timedelta(seconds=30)).hour<12 else 'p.m.')
states.t12=t12e;_t=text
def es(im,x,yc,s,*a,**k):
    s={'Rises':'Sale','Sets':'Se mete','Today':'Hoy','Feb 1':'1 feb'}.get(s,s);s=re.sub(r'^(\d+) ([AP])M$',lambda m:m[1]+' '+m[2].lower()+'.m.',s);_t(im,x,yc,s,*a,**k)
states.text=es
DE=('Este','Sur','Oeste')
def col(h):
    s=Sheet.__new__(Sheet);s.im=Image.new('RGB',(px(WD),px(h)),BL);s.y=16;s.sc=1;return s
def a():
    n=Night(datetime(2027,1,12,19,0),CLEAR);s=col(1500);s.n=n;s.clouds(f'La luna se verá bien hasta las {t12e(n.set)}','El cielo seguirá despejado.').path('Mira hacia el suroeste para ver la luna',labels=DE)
    s.pair(('La luna está creciendo','24% iluminada, 43% el jueves'),('Poca luz de luna',f'{round(n.light())}% de la que da una luna llena'))
    s.nights(('Cuarto|creciente','el viernes'),(('Luna llena','22 de enero'),('Cuarto menguante','29 de enero'),('Luna nueva','6 de febrero')),(10,'La noche con más luz de luna será el 22 de enero'),((0,'Today'),(10,'22'),(20,'Feb 1'),(29,'10')));return s.done(8)
def b():
    n=Night(datetime(2027,1,22,20,0),FULL);s=col(1500);s.n=n;L=[round(v*100) for v in n.lit];s.clouds('Las nubes taparán la luna esta noche','Estará nublado hasta la mañana.').path('La luna está al este, detrás de las nubes',labels=DE)
    s.pair(('Hay luna llena',f'{L[0]}% iluminada, {L[2]}% el domingo'),('Mucha luz de luna sobre las nubes',f'{round(n.light())}% de la que da una luna llena'))
    n=Night(datetime(2027,1,1,20,0),CLEAR);s.n=n;s.path(f'La luna saldrá por el este a las {t12e(n.rise)}',labels=DE)
    n=Night(datetime(2027,1,16,20,0),today=datetime(2027,1,1,20,0));s.n=n;s.path(f'La luna estará en lo más alto a las {t12e(n.top)}',at=n.top,labels=DE);return s.done(8)
if __name__=='__main__':board([a(),b()],['Luna creciendo','Nublado, aún no sale y otra fecha'],'Moon 4, Spanish.png')
