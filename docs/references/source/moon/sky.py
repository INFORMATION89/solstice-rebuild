"""Where the moon is, from ephem: rise, set, light, libration, and its tilt as seen from a place (zenith up)."""
import ephem,math
from datetime import datetime,timedelta
LAT,LON=32.5149,-117.0382; OFF=-8   # Tijuana, PST
def obs(t): o=ephem.Observer();o.lat,o.lon=str(LAT),str(LON);o.elevation=20;o.date=t;return o
def moon(local):
    t=ephem.Date(local-timedelta(hours=OFF));o=obs(t);m=ephem.Moon(o);s=ephem.Sun(o)
    dra=s.ra-m.ra;chi=math.atan2(math.cos(s.dec)*math.sin(dra),math.sin(s.dec)*math.cos(m.dec)-math.cos(s.dec)*math.sin(m.dec)*math.cos(dra)) # bright limb, from north through east
    ha=o.sidereal_time()-m.ra;q=math.atan2(math.sin(ha),math.tan(o.lat)*math.cos(m.dec)-math.sin(m.dec)*math.cos(ha))   # parallactic angle
    return dict(lit=m.moon_phase,limb=math.degrees(chi),q=math.degrees(q),blat=math.degrees(m.libration_lat),blon=math.degrees(m.libration_long),
      slon=90-math.degrees(m.colong),slat=math.degrees(m.subsolar_lat),alt=math.degrees(m.alt),az=math.degrees(m.az))
loc=lambda d:(ephem.Date(d).datetime()+timedelta(hours=OFF))
def riseset(day):
    o=obs(ephem.Date(day-timedelta(hours=OFF)));return loc(o.next_rising(ephem.Moon())),loc(o.next_setting(ephem.Moon())),loc(o.next_rising(ephem.Sun()))
if __name__=='__main__':
    d=datetime(2027,1,1,6,0);print(moon(d));print(*riseset(datetime(2027,1,1)),sep='\n')
    for f in(ephem.previous_last_quarter_moon,ephem.next_new_moon,ephem.next_first_quarter_moon,ephem.next_full_moon,ephem.next_last_quarter_moon):print(f.__name__,loc(f(ephem.Date(d-timedelta(hours=OFF)))))
