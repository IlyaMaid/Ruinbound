function mage(f,i){
let o=idle('mage',f);if(!i)return o
a=blank()
for(let y=0;y<40;y++)for(let x=0;x<40;x++){
let c=o[y][x];if(!c||x>=30||x>=27&&y<14||x>=25&&y>=18&&y<=23)continue
let shift=i==4&&y<25?-1:i>=2&&i<=3&&y<18?-1:0
pix(x+shift,y,c)}
let [x,y,b,u]=[[0],[32,8,31,31],[32,7,30,29],[32,6,29,27],[33,16,19,29],[32,12,25,32]][i]
if(f&&i===4){x=28;y=24;b=25;u=12}
let gx=Math.round((x+b)/2),gy=Math.round((y+u)/2)
part('r',2,22,20,gx-1,gy);line('q',1,22,19,gx-1,gy-1)
part('h',1,x,y,b,u);line('G',0,x,y,gx,gy)
part('p',1,gx-1,gy,gx+1,gy);line('P',0,gx-1,gy-1,gx+1,gy-1)
if(i===4&&f){part('g',1,x-4,y-2,x,y-4,x+4,y-2)}
else if(i==4){part('g',1,x-4,y-2,x-3,y+3,x+2,y+4)}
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
let all=[runner,mage].map(fn=>[false,true].map(f=>Array.from({length:6},(_,i)=>fn(f,i))))
let result=[]
for(let n=0;n<2;n++){
let m=n?[.74,.72,.91]:[.57,.76,.67]
a=blank(384,112)
for(let y=0;y<112;y++)for(let x=0;x<384;x++){let c=base['tiles/floor_'+((Math.floor(x/32)+Math.floor(y/32))%4?'plain':'cracked')][y%32][x%32]
pix(x,y,[16,8,0].reduce((v,k,j)=>v+(Math.floor((c>>k&255)*m[j])<<k),0xff000000))}
all[n].forEach((row,j)=>row.forEach((s,i)=>{paste(s,12+64*i,8+56*j);let pts=s.flatMap((r,y)=>r.flatMap((c,x)=>c?[[x,y]]:[]));console.log(n,j,i,Math.min(...pts.map(p=>p[0])),Math.max(...pts.map(p=>p[0])),Math.max(...pts.map(p=>p[1]))) }))
let buf=Buffer.alloc(384*112*4);a.flat().forEach((c,i)=>buf.writeUInt32LE(c>>>0,i*4));fs.writeFileSync(n?'castle.raw':'crypt.raw',buf)
}

