function mage(f,i){
let o=f===3?original('mage',3):idle('mage',f);if(!i)return o
a=blank()
for(let y=0;y<40;y++)for(let x=0;x<40;x++){
let c=o[y][x];if(!c||x>=30||x>=27&&y<14||x>=25&&y>=18&&y<=23)continue
let shift=i==4&&y<25?-1:i>=2&&i<=3&&y<18?-1:0
pix(x+shift,y,c)}
let [x,y,b,u]=[[0],[32,8,31,31],[32,7,30,29],[32,6,29,27],[33,16,19,29],[32,12,25,32]][i]
if(f===3&&i===4){x=28;y=8;b=31;u=30}else if(f&&i===4){x=28;y=24;b=25;u=12}
let gx=Math.round((x+b)/2),gy=Math.round((y+u)/2)
part('r',2,22,20,gx-1,gy);line('q',1,22,19,gx-1,gy-1)
part('h',1,x,y,b,u);line('G',0,x,y,gx,gy)
part('p',1,gx-1,gy,gx+1,gy);line('P',0,gx-1,gy-1,gx+1,gy-1)
if(i===4&&f===true){part('g',1,x-4,y-2,x,y-4,x+4,y-2)}
else if(i==4&&f!==3){part('g',1,x-4,y-2,x-3,y+3,x+2,y+4)}
else part('g',1,x-4,y+1,x,y+5,x+4,y+1)
let radius=[0,3,4,5,5,3][i]
for(let dy=-6;dy<=6;dy++)for(let dx=-6;dx<=6;dx++){
let r=Math.abs(dx)+Math.abs(dy)*.8
if(r<=radius)pix(x+dx,y+dy,r>radius-1?'q':r>radius-2?'p':r>radius-3?'P':'W')}
if(i==2||i==3||i==4){
let l=i==2?3:i==4?5:4;line('W',0,x-l,y,x+l,y);line('W',0,x,y-l,x,y+l)
for(let d of [-1,1]){pix(x+d*5,y-4,'P');pix(x-d*4,y+5,'P');if(i>=3)pix(x+d*4,y-4,'W')}
}
if(i===4){line('W',1,x-1,y,x+1,y);for(let d of [-1,1]){line('P',0,x-3,y-3*d,x-7,y-7*d);line('W',0,x-2,y-2*d,x-4,y-4*d)}}
return a}

