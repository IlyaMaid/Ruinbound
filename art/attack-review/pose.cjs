let base=require('./base.json'),fs=require('fs')
let pal={},keys=' KdbhgGYnmMZzxRclijIrqpPW';'000000 201a20 383139 583c33 905338 ca883d ffcf65 fff7bc 39432e 68743b a4aa50 ced694 94a46d 596545 ff673e a83130 641f2f 9ba5ab 53566a e6e6db 38244c 613581 9d56ce e995ff fffaff'.split(' ').forEach((v,i)=>pal[keys[i]]=i?parseInt('ff'+v,16):0)
for(let n in base)base[n]=base[n].map(r=>r.match(/.{8}/g).map(s=>parseInt(s,16)))
let blank=(w=40,h=40)=>Array.from({length:h},()=>Array(w).fill(0)),a
function pix(x,y,c){x=Math.round(x);y=Math.round(y);if(a[y]&&x>=0&&x<a[0].length)a[y][x]=pal[c]??c}
function line(c,r,...p){for(let i=2;i<p.length;i+=2){let [x,y,u,v]=p.slice(i-2,i+2),n=Math.max(1,Math.abs(u-x),Math.abs(y-v))*2;for(let j=0;j<=n;j++)for(let dx=-r;dx<=r;dx++)for(let dy=-r;dy<=r;dy++)if(dx*dx+dy*dy<=r*r+.5)pix(x+(u-x)*j/n+dx,y+(v-y)*j/n+dy,c)}}
function part(c,r,...p){line('K',r+1,...p);line(c,r,...p)}
function paste(b,dx,dy){b.forEach((row,y)=>row.forEach((v,x)=>{if(v)pix(dx+x,dy+y,v)}))}
function idle(n,f){return base['enemies/'+n+'-idle'].map(r=>r.slice(f?0:80,f?40:120))}
function runner(f,i){
let o=idle('runner',f);if(!i)return o;a=blank()
let [hx,hy,tx,ty]=[[0],[14,21,24,16],[13,24,23,20],[13,27,24,23],[11,22,25,20],[12,21,25,18]][i]
if(!f){
let rear=[[0],[9,27,5,33],[8,27,6,33],[7,29,5,33],[6,25,3,27],[7,25,3,23]][i]
part('x',1,hx,hy+2,...rear);line('x',1,rear[2],rear[3],rear[2]+3,rear[3]);line('z',0,hx,hy+1,rear[0],rear[1]-1)
let arm=[[0],[29,23,32,28],[28,26,32,31],[29,28,34,32],[31,22,36,22],[31,22,36,25]][i]
part('x',2,tx,ty+1,arm[0],arm[1]);part('z',1,...arm);line('x',1,arm[2],arm[3],arm[2]-1,arm[3]+1)
part('z',4,hx+2,hy-2,tx,ty);line('Z',1,hx+1,hy-5,tx,ty-3);line('x',1,hx+3,hy,tx,ty+3)
let knee=[[0],[24,26,19,33],[23,28,18,33],[23,30,18,33],[18,26,12,33],[22,25,17,33]][i]
part('z',1,...knee);part('z',1,knee[2],33,knee[2]+5,33);line('Z',0,knee[2],32,knee[2]+4,32)
part('z',2,hx+3,hy+2,knee[0],knee[1]);line('Z',0,hx+4,hy+1,knee[0],knee[1]-1)
if(i==3){part('z',1,21,30,17,33,23,33);line('Z',0,17,32,22,32)};part('l',3,hx-1,hy+1,hx+4,hy+2);line('c',1,hx-2,hy,hx+4,hy+1)
let elbow=[[0],[12,13,5,20],[11,17,4,22],[10,20,4,24],[11,17,4,14],[11,16,5,21]][i]
part('z',2,tx-3,ty,...elbow);line('Z',0,tx-4,ty-1,elbow[0],elbow[1]-1,elbow[2],elbow[3]-1)
line('z',1,elbow[2],elbow[3],elbow[2]+2,elbow[3]+2);line('x',0,elbow[2],elbow[3],elbow[2],elbow[3]+2)
let [cx,cy]=[[0],[28,10],[29,14],[30,18],[31,14],[31,12]][i]
part('x',4,cx,cy+6,cx,cy+5);line('z',4,cx,cy+5,cx,cy+6)
for(let y=9;y<=22;y++)for(let x=22;x<=35;x++)if(o[y][x]&&y>=10&&x>=(y<14?22:y<20?24:28)&&!(x<25&&y>=13&&o[y][x]==pal.K))pix(cx+x-28,cy+y-9,o[y][x])
}else{
let low=[0,2,5,8,4,3][i],w=[0,9,10,12,9,9][i],y=12+low
for(let d of [-1,1]){
let foot=20+d*(i>3?(d==(i==4?1:-1)?5:9):w),k=20+d*(i>3?6:w+1)
part('x',2,20+d*4,y+9,k,27);part('z',1,k,27,foot,33,foot+3*d,33);line('Z',0,k,26,foot,32)}
part('l',3,15,y+9,25,y+9);line('c',1,14,y+8,26,y+8)
part('z',4,14,y+4,26,y+4)
for(let d of [-1,1]){
let lead=d==(i==4?1:-1),ex=20+d*(i>3&&lead?12:14),ey=y+(i>3?(lead?3:-2):0),wx=20+d*(i>3?(lead?9:15):15),wy=i>3?(lead?30:12):y+8
part('x',2,20+d*7,y+3,ex,ey,wx,wy);line('z',1,20+d*7,y+2,ex,ey,wx,wy);line('Z',0,20+d*7,y+1,ex,ey-1)
line('x',1,wx,wy,wx-d*2,wy+2)}
part('x',5,20,y+4,20,y+8)
for(let j=13;j<=24;j++)for(let x=15;x<=26;x++)if(o[j][x])pix(x,y+j-12,o[j][x])
}
return a}



