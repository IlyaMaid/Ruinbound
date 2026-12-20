const mirror=b=>b.map(r=>r.slice().reverse()),original=(n,d)=>base['enemies/'+n+'-idle'].map(r=>r.slice(d*40,d*40+40))
function vertical(i,walk,up){
 a=blank()
 let s=[1,0,-1,0][i],lift=[0,1,0,-1][i],y=walk?12-Math.abs(lift):[0,14,17,20,16,15][i]
 for(let d of [-1,1]){
 let foot=20+d*(walk?7+s*d:i>3?6:8+i),k=20+d*(walk?7:10),fy=walk?33-(d==s?4:d==lift?2:0):33
 part('x',2,20+d*4,y+9,k,fy-6);part('z',1,k,fy-6,foot,fy,foot+3*d,fy);line('Z',0,k,fy-6,foot,fy-1)}
 part('l',3,15,y+9,25,y+9);line('c',1,14,y+8,26,y+8)
 let phase=walk?s:i>3?(i==4?1:-1):0
 if(up){part('x',4,20,y-1,20,y+1);line('z',3,20,y-1,20,y);line('Z',0,18,y-3,22,y-3)}
 part('z',4,14,y+4,26,y+4)
 for(let d of [-1,1]){
 let p=phase*d,ex=20+d*(13-p),ey=y+1+p*3,wx=20+d*(13-p*2),wy=y+8+p*6
 part('x',2,20+d*7,y+3,ex,ey,wx,wy);line('z',1,20+d*7,y+2,ex,ey,wx,wy);line('Z',0,20+d*7,y+1,ex,ey-1)
 line('x',1,wx,wy,wx-d*2,wy+2)}
 if(up){line('x',0,20,y+2,20,y+7);line('Z',0,14,y+2,18,y+3);line('Z',0,22,y+3,26,y+2)}
 else{
 part('x',5,20,y+4,20,y+8)
 let o=idle('runner',true)
 for(let j=13;j<=24;j++)for(let x=15;x<=26;x++)if(o[j][x])pix(x,y+j-12,o[j][x])}
 return a
}
function side(i){
 a=blank()
 let y=i%2?19:20
 function limbs(j,c){
 let [k,l,x,t]=[[25,25,24,33],[24,25,19,33],[12,26,6,30],[19,23,9,26]][j]
 part(c,1,k,l,x,t,x+4,t);part(c,2,16,y+2,k,l)
 if(c=='z')line('Z',0,17,y+1,k,l-1)
 let [e,f,g,h]=[[12,13,4,20],[14,20,10,26],[27,24,35,26],[23,23,26,29]][j]
 part(c,2,21,y-4,e,f,g,h);line('x',1,g,h,g+1,h+2);if(c=='z')line('Z',0,20,y-5,e,f-1,g,h-1)
 }
 limbs((i+2)%4,'x')
 part('z',4,15,y-2,24,y-5);line('x',1,15,y,24,y-2);line('Z',1,16,y-5,23,y-8)
 limbs(i,'z');part('l',3,13,y+1,18,y+2);line('c',1,13,y,19,y+1)
 let o=idle('runner',false)
 part('x',4,28,y-6,28,y-4)
 for(let j=9;j<=22;j++)for(let x=22;x<=35;x++)if(o[j][x]&&x>=(j<14?22:j<20?24:28))pix(x,j+y-20,o[j][x])
 return a
}
function robe(d,i){
 let o=original('mage',d)
 a=blank()
 let m=[-3,0,3,0][i],h=[0,1,0,-1][i]
 for(let y=0;y<40;y++)for(let x=0;x<40;x++){
 let v=o[y][x];if(!v)continue
 let staff=x>=30||x>=27&&y<14
 let dx=staff?0:y>=25?Math.round(m*(y-24)/10):0
 let dy=staff?h:y<24?0:Math.round((y-24)/10*h*(x<16?1:x>21?-1:0))
 pix(x+dx,Math.min(35,y+dy),v)
 }
 return a
}
let sheets={}
for(let n of ['runner','mage'])for(let k=0;k<3;k++){
 let len=[4,3,2][k],name=(n=='runner'?['runner-walk','runner-dash-windup','runner-dash']:['mage-walk','mage-cast-windup','mage-cast-release'])[k]
 let dst=blank(len*40,160)
 for(let d=0;d<4;d++)for(let j=0;j<len;j++){
 let t=j+(k===1?1:4),s
 if(n=='runner')s=k?(d==3?vertical(t,false,true):runner(d==0,t)):(d==3||d==0?vertical(j,true,d==3):side(j))
 else s=k?mage(d==3?3:d===0,t):robe(d===1?2:d,j)
 if(d==1)s=mirror(s)
 a=dst;paste(s,j*40,d*40)
 }
 sheets[name]=dst
}
fs.writeFileSync('sheets.json',JSON.stringify(sheets))
for(let [n,b] of Object.entries(sheets)){
 let buf=Buffer.alloc(b[0].length*160*4)
 b.flat().forEach((v,i)=>buf.writeUInt32BE(v>>>0,i*4));fs.writeFileSync(n+'.argb',buf)
}


