/* DelShare experience layer + landing + Taman Berbagi: diambil dari skrip index.html (prototipe). */
(()=>{if(window.__dsFx)return;window.__dsFx=1;try{
const IMG=(k,s='')=>`<img src="${({logo:'/icons/logo.png',s1:'/landing/s1.webp',s2:'/landing/s2.webp',s3:'/landing/s3.webp',s4:'/landing/s4.webp'})[k]}" alt="" style="${s}">`;
const $=(s,r=document)=>r.querySelector(s),$$=(s,r=document)=>[...r.querySelectorAll(s)],cl=(v,a,b)=>Math.min(b,Math.max(a,v)),lp=(a,b,t)=>a+(b-a)*t,es=t=>t<.5?4*t*t*t:1-Math.pow(-2*t+2,3)/2;
const rnd=(i,k)=>{const x=Math.sin(i*127.1+k*311.7)*43758.5;return x-Math.floor(x)};
const lite=()=>document.documentElement.classList.contains("lite");const ai=()=>document.body.classList.contains("appin");const fine=matchMedia('(pointer:fine)').matches,calm=matchMedia('(prefers-reduced-motion:reduce)').matches;
let mx=innerWidth/2,my=innerHeight/2,sy=scrollY,pulse=0,snd=false,AC,gvis=false;const K={};
/* ---- sound (generative blips) ---- */
const blip=(f=520,d=.14,t='sine',v=.05)=>{pulse=Math.max(pulse,.8);if(!snd)return;try{AC=AC||new(window.AudioContext||window.webkitAudioContext)();const o=AC.createOscillator(),g=AC.createGain(),n=AC.currentTime;o.type=t;o.frequency.value=f;g.gain.setValueAtTime(v,n);g.gain.exponentialRampToValueAtTime(1e-4,n+d);o.connect(g);g.connect(AC.destination);o.start();o.stop(n+d)}catch(e){}};
document.body.insertAdjacentHTML('beforeend','<div id="prog" aria-hidden="true"></div><canvas id="fx" aria-hidden="true"></canvas><aside class="dctl" aria-label="Kontrol tampilan"><button id="lite" aria-label="Mode ringan" title="Mode ringan"><svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M13 2 4 14h7l-1 8 9-12h-7z"/></svg></button><button id="snd" aria-label="Suara"><svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M4 9v6h4l5 4V5L8 9zM17 9l5 6M22 9l-5 6"/></svg></button></aside>'+(fine?'<div class="dring" aria-hidden="true"></div>':''));

let pref=null;try{pref=localStorage.getItem('dslite')}catch(e){}
const setLite=(v,save)=>{document.documentElement.classList.toggle('lite',!!v);const b=$('#lite');b.innerHTML=v?'<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M20 4C11 4 6 9 6 18M4 20l9-9M9 15h6c3-2 5-6 5-11"/></svg>':'<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M13 2 4 14h7l-1 8 9-12h-7z"/></svg>';b.title=v?'Mode ringan aktif':'Mode penuh';if(save)try{localStorage.setItem('dslite',v?1:0)}catch(e){}};if(pref=='1')setLite(1);
$('#lite').onclick=()=>{setLite(!lite(),1);blip(500,.1)};
const thmNow=()=>document.documentElement.dataset.theme==='dark'?'dark':'light';
const setThm=(v,sv)=>{document.documentElement.dataset.theme=v;if(sv)try{localStorage.setItem('dstheme',v)}catch(e){}};
let sth=null;try{sth=localStorage.getItem('dstheme')}catch(e){}setThm(sth==='dark'?'dark':'light');
document.addEventListener('click',e=>{if(e.target.closest&&e.target.closest('[data-theme-toggle]')){setThm(thmNow()=='dark'?'light':'dark',1);blip(520,.08)}});
/* ---- soundtrack: Pixel Time (loop), hanya menyala saat tombol suara aktif ---- */
let BGM=null;
const bgmInit=()=>{if(BGM)return BGM;try{BGM=new Audio('/audio/bgm.m4a');BGM.loop=true;BGM.volume=.45;BGM.preload='auto';BGM.addEventListener('ended',()=>{if(snd){BGM.currentTime=0;BGM.play().catch(()=>{})}})}catch(e){BGM=null}return BGM};
const bgmSync=()=>{const a=snd?bgmInit():BGM;if(!a)return;if(snd&&!document.hidden){const p=a.play();if(p&&p.catch)p.catch(()=>{})}else a.pause()};
document.addEventListener('visibilitychange',bgmSync);
$('#snd').onclick=()=>{snd=!snd;$('#snd').innerHTML=snd?'<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M4 9v6h4l5 4V5L8 9zM17 9a4 4 0 0 1 0 6M19.500 6.500a8 8 0 0 1 0 11"/></svg>':'<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M4 9v6h4l5 4V5L8 9zM17 9l5 6M22 9l-5 6"/></svg>';$('#snd').title=snd?'Matikan suara':'Nyalakan suara';bgmSync();blip(660,.2,'triangle',.06)};
/* ---- creative coding: particle overlay (trail + click bursts) ---- */
const fx=$('#fx'),fc=fx.getContext('2d'),P=[];
const rsz=()=>{fx.width=innerWidth;fx.height=innerHeight};rsz();addEventListener('resize',rsz);
const burst=(x,y,n=18)=>{for(let i=0;i<n;i++){const a=Math.random()*6.28,s=1+Math.random()*4;P.push({x,y,vx:Math.cos(a)*s,vy:Math.sin(a)*s-1.5,l:1,r:2+Math.random()*3,c:['#E54D37','#FFD273','#6EE7A0','#F9F3EE'][i%4],g:.12})}};
let fr=0,t0=0,dirty=0;(function f(){requestAnimationFrame(f);pulse*=.94;if(fr<150){fr++;if(fr==30)t0=performance.now();if(fr==150&&pref===null&&120000/(performance.now()-t0)<45)setLite(1)}if(!P.length){if(dirty){fc.clearRect(0,0,fx.width,fx.height);dirty=0}return}dirty=1;fc.clearRect(0,0,fx.width,fx.height);for(let i=P.length-1;i>=0;i--){const p=P[i];p.x+=p.vx;p.y+=p.vy;p.vy+=p.g;p.vx*=.98;p.l-=.02;if(p.l<=0){P.splice(i,1);continue}fc.globalAlpha=p.l;fc.fillStyle=p.c;fc.beginPath();fc.arc(p.x,p.y,p.r*p.l+.5,0,6.28);fc.fill()}})();
/* ---- cursor, tilt, magnetic, ripple ---- */
const ring=$('.dring');let rx=mx,ry=my,rs=1,lab='',tl=0,tEl=null,mEl=null;
const TS='.ic,.stat,.g3>.cd,.g4>.cd,.ds-hero .c img';
function hov(e){const t=e.target;if(!t.closest)return;
rs=t.closest('input,textarea,select')?.5:t.closest('a,button,.btn,.chip,[onclick],.li,.ic,.bk,.dchip')?1.6:1;lab=t.closest('.ic')?'Buka':'';
const c=t.closest(TS);if(tEl&&tEl!==c){tEl.style.transform='';tEl=null}
if(c&&!calm&&!lite()&&!ai()&&e.pointerType=='mouse'){const r=c.getBoundingClientRect(),x=(e.clientX-r.left)/r.width,y=(e.clientY-r.top)/r.height;c.style.transform=`perspective(700px) rotateX(${(.5-y)*10}deg) rotateY(${(x-.5)*12}deg) scale(1.02)`;c.style.setProperty('--gx',x*100+'%');c.style.setProperty('--gy',y*100+'%');tEl=c}
const b=t.closest('.btn');if(mEl&&mEl!==b){mEl.style.translate='';mEl=null}
if(b&&!calm&&!ai()){const r=b.getBoundingClientRect();b.style.translate=`${(e.clientX-r.left-r.width/2)*.18}px ${(e.clientY-r.top-r.height/2)*.28}px`;mEl=b}}
let lE=null;addEventListener('pointermove',e=>{mx=e.clientX;my=e.clientY;lE=e;kick()},{passive:true});
document.addEventListener('mouseleave',()=>{if(tEl)tEl.style.transform='';if(mEl)mEl.style.translate=''});
addEventListener('scroll',()=>{sy=scrollY;document.body.classList.toggle('scrl',sy>8);const m=document.documentElement.scrollHeight-innerHeight;$('#prog').style.transform=`scaleX(${m>0?sy/m:0})`},{passive:true});
addEventListener('pointerdown',e=>{const b=e.target.closest&&e.target.closest('.btn');if(b){const r=b.getBoundingClientRect(),s=Math.max(r.width,r.height)*2.2,i=document.createElement('i');i.className='drp';i.style.cssText=`width:${s}px;height:${s}px;left:${e.clientX-r.left-s/2}px;top:${e.clientY-r.top-s/2}px`;b.appendChild(i);setTimeout(()=>i.remove(),700)}if(b&&!ai())burst(e.clientX,e.clientY,12);blip(b?680:440,.1)});
let raf=0;const rl=()=>{raf=0;if(lE){hov(lE);lE=null}rx=lp(rx,mx,.3);ry=lp(ry,my,.3);ring.style.transform=`translate3d(${rx}px,${ry}px,0) scale(${rs})`;if(Math.abs(rx-mx)+Math.abs(ry-my)>.5)raf=requestAnimationFrame(rl)};
const kick=()=>{if(fine&&!raf)raf=requestAnimationFrame(rl)};
/* keyboard + touch pad for the game (registered once) */
let gAct=null,gKey=null;addEventListener('keydown',e=>{if(!gvis)return;let eat=0;if(gKey&&!e.repeat)eat=gKey(e);if(/^Arrow|^ $|^Enter$/.test(e.key))e.preventDefault();K[e.key]=1;if(!e.repeat&&/^(e|E|Enter)$/.test(e.key)&&gAct&&!eat)gAct()});addEventListener('keyup',e=>K[e.key]=0);
addEventListener('pointerup',()=>['ArrowLeft','ArrowRight','ArrowUp'].forEach(k=>K[k]=0));
/* ---- scroll reveal on every route ---- */
const io=new IntersectionObserver(a=>a.forEach(x=>{if(x.isIntersecting){const t=x.target;t.classList.add('dvi');io.unobserve(t);setTimeout(()=>t.classList.remove('drv','dvi'),1500)}}),{threshold:.1});
function rev(){let n=0;$$('main.wrap .cd,main.wrap .stat,main.wrap .hd,main.wrap h3,main.wrap .g4>*,main.wrap .g3>*').forEach(el=>{if(el.dataset.r||el.closest('.dstory,.dgame,.ds-hero,.nofx'))return;el.dataset.r=1;el.classList.add('drv');el.style.setProperty('--d',n++%8);io.observe(el)});setTimeout(()=>$$('.drv:not(.dvi)').forEach(e=>e.classList.add('dvi')),3000)}
/* ---- landing: markup ---- */
const SC=[['01 · Menganggur','Barang diam di rak, setiap hari.','Buku, charger, dan jaket yang tak terpakai menumpuk di kamar asrama, sementara teman satu kampus justru sedang mencarinya.'],['02 · Terhubung','Satu ketukan, dua mahasiswa bertemu.','Pemilik dan peminjam terhubung lewat katalog dan AI Search, lalu permintaan disetujui dalam satu alur.'],['03 · Terverifikasi','QR menjaga setiap serah-terima.','Pindai, foto kondisi barang, selesai. Tidak ada lagi tebak-tebakan siapa memegang apa.'],['04 · Tumbuh','Kontribusi yang tumbuh menjadi poin.','Poin datang dari siapa yang kamu bantu, bukan dari harga barang. Kampus pun ikut menghijau.']];
const STORY=`<section class="dstory" id="story"><div class="dstk"><div class="dsct">${SC.map(a=>`<div><span class="dsk">${a[0]}</span><h2>${a[1]}</h2><p>${a[2]}</p></div>`).join('')}</div><div class="dsviz">${['Kamar asrama dengan barang yang menganggur','Dua mahasiswa terhubung lewat DelShare','Serah-terima barang dengan pindai QR','Berbagi sekotak buku di tepi kolam kampus'].map((t,k)=>IMG('s'+(k+1)).replace('<img','<img data-s="'+k+'" aria-label="'+t+'"')).join('')}<canvas id="mp"></canvas></div><div class="dpbar">${SC.map(()=>'<i><b></b></i>').join('')}</div></div></section>`;
const GAME=`<section class="dgame" id="game"><span class="dsk">Mode eksplor · Misi kemanusiaan</span><h2>Taman Berbagi</h2><p>Teman-temanmu terkunci dan sangat membutuhkan barang. Kumpulkan yang mereka perlukan, hindari musuh, jaga nyawamu, lalu bebaskan mereka satu per satu. Level tanpa batas, makin jauh makin sulit.</p><div class="dchar"><b class="dsk">Pilih karakter</b><span>Foto di atas, tampilan di game di bawah. Ganti karakter memulai ulang level; skill terbuka lewat Kotak Donasi.</span></div><div class="dcg" id="gcg"></div><div class="dcd" id="gcd"></div><div class="dlvs"></div><div class="dtop"><div><span class="dsk" id="glt"></span><b id="gln"></b></div><div class="dlf" id="glf"></div><div class="dtm" id="gtm">⏱ 0:00</div></div><div class="dgw"><canvas id="gc"></canvas><div class="dov" id="gov" hidden></div><div class="dpad"><div><span data-k="ArrowLeft">◀</span><span data-k="ArrowRight">▶</span></div><div><span data-k="act">🤝</span><span data-k="ArrowUp">⤒</span></div></div></div><div class="dhint" id="ghint"></div><div class="dskb" id="gsk"></div><div class="dbag"><b class="dsk" id="gbl">Tas</b><div class="dchips"></div><span class="dtip">Klik item di tas untuk menjatuhkannya</span></div><div class="dhud"><span>Level XP <b id="glv">1</b></span><div class="dxp"><i id="gxp"></i></div><span>Teman bebas <b id="gtt">0</b></span><span>Musuh <b id="gen">0</b></span><span>Nyawa maks <b id="glm">3</b></span></div><ul class="dq"></ul><details class="dhow"><summary>Aturan main</summary><ul><li>❤️ Nyawa awal 3, bertambah lewat Level XP (maks 5). Berkurang jika terkena musuh, pecahan kaca, jatuh ke selokan, atau waktu habis. Nyawa habis, level diulang.</li><li>🎒 Tas terbatas dan membesar seiring Level XP. Tas penuh barang yang belum dibutuhkan: klik item untuk menjatuhkannya. Penuh barang yang dibutuhkan: antar dulu ke teman.</li><li>🎲 Barang jatuh acak tetapi stoknya mengikuti kebutuhan teman, jadi tidak bisa ditimbun tanpa batas. Barang pengecoh dan power-up ❤️ ⏳ 🛡️ 🧲 👟 (tidak memakai slot tas) ikut jatuh.</li><li>📦 Kotak Donasi (mulai Level 2) meminta 1–3 barang donasi langka (🥤 🥫 🍌); makin sulit levelnya, makin banyak. Bawa ke kotak lalu tekan E: skill berikutnya milik karaktermu terbuka permanen dan kotaknya hilang. Skill dipakai dengan tombol 1, 2, 3 (ada cooldown). Setelah ketiganya terbuka, donasi memberi power acak.</li><li>🧙 Tiap karakter punya atribut berbeda (nyawa, kecepatan, tas, serangan). Level 12 ke atas ada musuh tambahan.</li><li>👹 Injak musuh dari atas untuk mengalahkannya. Setiap 5 level ada bos yang memegang gembok. Terkena serangan melontarkan satu barang dari tasmu.</li><li>⭐ Bintang dihitung dari waktu dan nyawa. Tombol P untuk jeda.</li></ul></details></section>`;
const FOOT=`<footer class="dfoot"><div class="dfin"><div class="dfb"><span class="lg">${IMG('logo')}</span><h3>Share More. Waste Less.</h3><p>Platform berbagi dan meminjamkan barang tak terpakai guna membangun kepedulian &amp; mengurangi pemborosan sumber daya.</p></div><div><b class="dsk">Jelajahi</b><ul><li><a data-scroll="story">Cara kerja</a></li><li><a data-scroll="game">Taman Berbagi</a></li></ul></div><div><b class="dsk">Akun</b><ul><li><a data-go="login">Masuk</a></li><li><a data-go="login">Coba akun demo</a></li></ul></div></div><div class="dfcp">© DelShare · Platform Mahasiswa Institut Teknologi Del · Prototipe web — data tersimpan di browser Anda.</div></footer>`;
function landing(){const h=$('.hero');if(!h||h.dataset.e)return;h.dataset.e=1;h.classList.add('ds-hero');
h.insertAdjacentHTML('afterbegin','<div class="dsbg" aria-hidden="true"></div><canvas id="gl"></canvas><div class="dcue">GULIR ↓</div>');
const t=$('h1',h);t.innerHTML=t.innerHTML.split(/<br\s*\/?>/).map((l,k)=>`<span class="dln">${[...l.trim()].map((c,i)=>`<i style="--i:${i+k*9}">${c==' '?'&nbsp;':c}</i>`).join('')}</span>`).join('<br>');
const O='<div class="dorn" aria-hidden="true"></div>',F=$('#fitur'),Lk=$('#langkah');h.insertAdjacentHTML('afterend',O);F.insertAdjacentHTML('afterend',O+STORY+O);$('#story').nextElementSibling.after(Lk);Lk.insertAdjacentHTML('afterend',O+GAME+O);h.closest('main').insertAdjacentHTML('beforeend',FOOT);
const hh=()=>{const t=$('.top');if(t)document.documentElement.style.setProperty('--hh',t.offsetHeight+'px')};hh();addEventListener('resize',hh);three(()=>gl(h));story();game()}
function three(cb){if(window.THREE)return cb();const s=document.createElement('script');s.src='https://cdnjs.cloudflare.com/ajax/libs/three.js/r128/three.min.js';s.onload=cb;document.head.appendChild(s)}
/* ---- level 4+6: 3D scene with shader particles ---- */
function gl(h){const cv=$('#gl',h);if(!cv||!window.THREE)return;const T=THREE;
const r=new T.WebGLRenderer({canvas:cv,alpha:true,antialias:true});r.setPixelRatio(Math.min(devicePixelRatio,lite()?1:2));
const sc=new T.Scene();sc.fog=new T.FogExp2(0x0F1914,.045);const cam=new T.PerspectiveCamera(55,1,.1,100);cam.position.z=9;


const N=1000,pos=new Float32Array(N*3),sd=new Float32Array(N);for(let i=0;i<N;i++){pos.set([(rnd(i,6)-.5)*26,(rnd(i,7)-.5)*14,(rnd(i,8)-.5)*16],i*3);sd[i]=rnd(i,9)}
const geo=new T.BufferGeometry();geo.setAttribute('position',new T.BufferAttribute(pos,3));geo.setAttribute('sd',new T.BufferAttribute(sd,1));
const U={t:{value:0},m:{value:new T.Vector2()},k:{value:0}};
sc.add(new T.Points(geo,new T.ShaderMaterial({uniforms:U,transparent:true,depthWrite:false,blending:T.AdditiveBlending,
vertexShader:'uniform float t,k;uniform vec2 m;attribute float sd;varying float a;void main(){vec3 p=position;p.y=mod(p.y+t*(.2+sd*.5)+7.,14.)-7.+sin(t*.6+sd*40.)*.4;p.x+=cos(t*.4+sd*30.)*.5;vec2 d=p.xy-m*vec2(9.,5.);float f=smoothstep(3.,0.,length(d));p.xy+=normalize(d+.001)*f*1.3;vec4 mv=modelViewMatrix*vec4(p,1.);a=.3+f*.7+k*.5;gl_PointSize=(2.+sd*5.+f*6.+k*8.)*(12./-mv.z);gl_Position=projectionMatrix*mv;}',
fragmentShader:'varying float a;void main(){float d=length(gl_PointCoord-.5);if(d>.5)discard;gl_FragColor=vec4(.8,.91,1.,a*(1.-d*2.));}'})));
const sz=()=>{const b=h.getBoundingClientRect();r.setSize(b.width,b.height,false);cam.aspect=b.width/b.height;cam.updateProjectionMatrix()};sz();addEventListener('resize',sz);

const ck=new T.Clock(),tg=new T.Vector2();
(function f(){if(!document.contains(cv)){r.dispose();return}requestAnimationFrame(f);if(sy>innerHeight*1.4)return;const t=ck.getElapsedTime();U.t.value=t;U.k.value=pulse;
const nx=mx/innerWidth*2-1,ny=-(my/innerHeight*2-1),s=cl(sy/innerHeight,0,1.2);U.m.value.lerp(tg.set(nx,ny),.08);
cam.position.x+=(nx*1.2-cam.position.x)*.05;cam.position.y+=(ny*.6-s*2-cam.position.y)*.05;cam.position.z=9-s*4;cam.lookAt(0,-s*1.5,0);
r.render(sc,cam)})()}
/* ---- level 3: scrollytelling with morphing particles ---- */
function story(){const s=$('#story'),cv=$('#mp'),c=cv.getContext('2d'),N=420,Ds=$$('.dsct>div',s),Bs=$$('.dpbar b',s),dpr=Math.min(devicePixelRatio,2);let W,Hh;
const rz=()=>{const b=cv.getBoundingClientRect();W=b.width;Hh=b.height;cv.width=W*dpr;cv.height=Hh*dpr};rz();addEventListener('resize',rz);
const rsm=L=>Array.from({length:N},(_,i)=>L[Math.floor(i*L.length/N)]);
/* QR: finder, timing, alignment, data acak */
const cells=[],fin=[[3,3],[21,3],[3,21]];for(let y=0;y<25;y++)for(let x=0;x<25;x++){let d=99;for(const[a,b]of fin)d=Math.min(d,Math.max(Math.abs(x-a),Math.abs(y-b)));let on;
if(d<=4)on=d<=3?(d==3||d<=1):false;else if(y==6)on=x%2==0;else if(x==6)on=y%2==0;else{const ad=Math.max(Math.abs(x-18),Math.abs(y-18));on=ad<=2?ad!=1:rnd(x,y)>.5}
if(on)cells.push([(x/12-1)*.8,(y/12-1)*.8])}
/* Buku terbuka tampak depan */
const BK=[],bkT=u=>-.34-.2*Math.sin(Math.PI*u*.8),bkB=u=>bkT(u)+.98,bkY=-.08;
for(const sg of[-1,1]){const X=u=>sg*(.035+.9*u);
for(let k=0;k<=34;k++){const u=k/34;BK.push([X(u),bkT(u)+bkY],[X(u),bkB(u)+bkY],[X(u),bkB(u)+.07+bkY])}
for(let k=1;k<12;k++)BK.push([X(1),bkT(1)+(bkB(1)-bkT(1))*k/12+bkY]);
for(let r=0;r<6;r++){const v=.16+r*.135;for(let k=0;k<=15;k++){const u=.12+.72*(k/15)*(r==5?.6:1);BK.push([X(u),bkT(u)+(bkB(u)-bkT(u))*v+bkY])}}}
for(let k=0;k<=14;k++)BK.push([0,bkT(0)+(bkB(0)-bkT(0))*k/14+bkY]);
/* Bintang lima titik, kontur berlapis */
const ST=[],SV=[];for(let k=0;k<10;k++){const a=-Math.PI/2+k*Math.PI/5,r=(k%2?.4:1)*.95;SV.push([Math.cos(a)*r,Math.sin(a)*r+.08])}
for(const f of[1,.7,.42,.16]){const pe=Math.max(2,Math.round(f*18));for(let k=0;k<10;k++){const a=SV[k],b=SV[(k+1)%10];for(let j=0;j<pe;j++){const t=j/pe;ST.push([(a[0]+(b[0]-a[0])*t)*f,((a[1]-.08)+((b[1]-.08)-(a[1]-.08))*t)*f+.08])}}}
const Ls=[rsm(BK),
Array.from({length:N},(_,i)=>{const a=rnd(i,3)*6.28,r=Math.sqrt(rnd(i,4))*.34,q=i%2?1:-1;return[q*.55+Math.cos(a)*r,Math.sin(a)*r*1.1]}),
rsm(cells),
rsm(ST)];
const pal=['#FFD273','#E54D37','#6EE7A0','#F9F3EE'],XS=new Float32Array(N),YS=new Float32Array(N);let cs=-1;const Im=$$('.dsviz img',s);
const K2=$('.dstk',s),sm=(a,b,v)=>{const q=cl((v-a)/(b-a),0,1);return q*q*(3-2*q)};let ps=null;
(function f(t){if(!document.contains(cv))return;requestAnimationFrame(f);const r=s.getBoundingClientRect();if(r.bottom<0||r.top>innerHeight){ps=null;return}
const top=parseFloat(getComputedStyle(K2).top)||0,tp=cl((top-r.top)/(r.height-K2.offsetHeight),0,1);ps=ps===null||calm?tp:lp(ps,tp,.2);
const x=ps*4,i=Math.min(3,Math.floor(x)),q=x-i;
if(i!=cs){cs=i;Ds.forEach((d,j)=>d.classList.toggle('on',j==i))}Bs.forEach((b,j)=>b.style.width=cl(x-j,0,1)*100+'%');
const out=sm(.40,.52,q),da=(i?sm(0,.10,q):1)*(1-out),ia=sm(.52,.68,q)*(i<3?1-sm(.90,1,q):1);
Im.forEach((m,j)=>{const a=j==i?ia:0;m.style.opacity=a;m.style.visibility=a>.001?'visible':'hidden';m.style.transform=`scale(${.9+.1*a})`;m.style.clipPath=`circle(${a*75}% at 50% 50%)`});
cv.style.opacity=da;if(da<.001)return;
const b=cv.getBoundingClientRect();if(b.width!=W||b.height!=Hh)rz();
const mt=i?es(cl(q/.3,0,1)):1,A=Ls[i?i-1:0],Bq=Ls[i],cx=W/2,cy=Hh/2,sc=Math.min(W,Hh)/2*.9,mu=mx-b.left-cx,mv=my-b.top-cy;
c.setTransform(dpr,0,0,dpr,0,0);c.clearRect(0,0,W,Hh);c.save();c.translate(cx,cy);const z=1-.5*out;c.scale(z,z);
const pa=i==2?sm(.3,.6,mt):i==3?1-sm(0,.35,mt):0,jt=i==1?3:1.1*(1-pa),pq=.8/12*sc*.42;
for(let n=0;n<N;n++){let px=lp(A[n][0],Bq[n][0],mt)*sc+Math.sin(t/700+n*.7)*jt,py=lp(A[n][1],Bq[n][1],mt)*sc+Math.cos(t/800+n)*jt-Math.sin(mt*Math.PI)*60*(rnd(n,5)-.5);
const dx=px-mu,dy=py-mv,d=Math.hypot(dx,dy);if(d<90&&d>0){const k=(90-d)/90*28*(1-.8*pa);px+=dx/d*k;py+=dy/d*k}
XS[n]=px;YS[n]=py;c.fillStyle=pal[n%4];const g0=1.7+rnd(n,6)*1.7+pulse*1.5,g=pa>.002?lp(g0,pq,pa):g0;if(pa>.3)c.fillRect(px-g,py-g,g*2,g*2);else{c.beginPath();c.arc(px,py,g,0,6.28);c.fill()}}
const la=i==1?mt:i==2?1-mt:0;if(la>0){c.strokeStyle='#EFE4D4';c.globalAlpha=la*.35;c.beginPath();for(let n=0;n<90;n+=2){c.moveTo(XS[n],YS[n]);c.quadraticCurveTo((XS[n]+XS[n+1])/2,(YS[n]+YS[n+1])/2-50,XS[n+1],YS[n+1])}c.stroke();c.globalAlpha=1}c.restore()})(0)}
/* ---- Taman Berbagi v3: data & generator level tanpa batas (deterministik per level) ---- */
const GOODS=[['📖',1],['👕',2],['🔌',3],['🍱',4],['🩹',7],['🔦',10],['🧥',13],['🎧',16]],DON=['🥤','🥫','🍌'],isD=e=>DON.includes(e);
const TH=[['Perpustakaan Kampus',220,'📚'],['Asrama Putra & Putri',270,'🛏️'],['Kantin Tengah',28,'🍜'],['Laboratorium',170,'🔬'],['Taman Berbagi',140,'🌳'],['Gedung Olahraga',8,'⚽'],['Aula Utama',330,'🎤'],['Area Parkir',200,'🚗'],['Atap Gedung',250,'🌇'],['Gerbang Kampus',45,'🏫']];
const NM=[['Rani','👩‍🎓'],['Budi','👨'],['Sari','👩'],['Dina','👩‍🍳'],['Maya','👧'],['Reza','🧑'],['Tono','👨‍🔧'],['Wulan','👩‍🔬'],['Kiki','🧒'],['Ayu','👩‍🎓'],['Bima','🧑‍🎓'],['Citra','👩'],['Dewa','👨'],['Eka','🧑'],['Fajar','👦'],['Gita','👩'],['Hana','👧'],['Indra','👨'],['Joko','👨'],['Lina','👩']];
const TIERS=[320,250,180,120];
const INTRO={1:'Gerak ← → (atau A/D) · Lompat ↑ / W / Spasi · Aksi E atau tombol 🤝 · Jeda P. Tangkap 📖 yang jatuh, dekati Rani, lalu tekan E.',
2:'📦 Kotak Donasi muncul! Bawa barang donasi langka 🥤 🥫 🍌 yang diminta lalu tekan E: skill karaktermu terbuka (tekan 1, 2, 3 untuk memakainya). Kotak hanya bisa dipakai sekali.',
3:'Muncul 🐀 tikus got. Lompati, atau injak dari atas untuk mengalahkannya. Sentuhan samping mengurangi nyawa dan melontarkan satu barang dari tasmu.',
4:'Barang yang belum dibutuhkan siapa pun akan ikut jatuh. Klik item di tas untuk menjatuhkannya. Power-up ⏳ 🛡️ tidak memakai slot tas.',
5:'BOSS! 👹 Raja Sampah memegang kunci gembok. Injak dia dari atas beberapa kali, dan lompati 🧪 limbah yang ia tembakkan.',
6:'Platform kini bergerak, 🐦 gagak terbang berpatroli, dan 🧲 magnet akan menarik semua barang di sekitarmu, termasuk barang donasi.',
7:'⚠️ Pecahan kaca di lantai tidak bisa diinjak. Lompati, jangan disentuh.',
8:'Ada selokan di lantai dasar. Jatuh ke dalamnya mengurangi satu nyawa. Barang di tasmu tetap aman.',
9:'🪳 Kecoa berlari lebih cepat dan sesekali berbalik arah mendadak.',
10:'Boss kedua lebih tangguh. Tas dan nyawa maksimummu naik seiring Level XP.'};
const TIPS=['Rencanakan rute: antar barang ke teman yang terdekat dulu supaya tas cepat kosong.','Jangan serakah: tas yang penuh barang tidak terpakai membuatmu tak bisa menangkap barang yang benar-benar dibutuhkan.','Stok barang terbatas dan mengikuti kebutuhan. Kalau satu barang hilang, barang pengganti akan jatuh lagi.','Injak musuh dari atas, mereka kadang menjatuhkan barang yang kamu butuhkan.','Nyawa tinggal sedikit? Tunggu ❤️ jatuh, atau tahan diri dan jangan menyerbu musuh.','Waktu menipis? Cari ⏳. Kalau waktu habis, kamu kehilangan satu nyawa.','Kotak Donasi hanya bisa dipakai sekali. Kumpulkan 🥤 🥫 🍌 yang diminta untuk mendapat power acak yang membantu di level sulit.'];
const mk=a=>()=>{a|=0;a=a+0x6D2B79F5|0;let t=Math.imul(a^a>>>15,1|a);t=t+Math.imul(t^t>>>7,61|t)^t;return((t^t>>>14)>>>0)/4294967296};
const pf=(x,y,w,mx=0,my=0,sp=1,ph=0)=>({x,y,w,ox:x,oy:y,mx,my,sp,ph,dx:0,mv:!!(mx||my)});
function genLevel(lv){
const R=mk(lv*7919+13),ri=(a,b)=>a+Math.floor(R()*(b-a+1)),pick=a=>a[Math.floor(R()*a.length)],shuf=a=>a.map(v=>[R(),v]).sort((p,q)=>p[0]-q[0]).map(p=>p[1]);
const W=960,stage=(lv-1)%5+1,boss=stage==5,th=TH[Math.floor((lv-1)/5)%TH.length],round=Math.floor((lv-1)/50);
const maxT=lv<3?2:lv<10?3:4,wMin=cl(118-Math.floor(lv/2),96,118),mov=cl((lv-5)*.07,0,.5);
/* lantai dasar, dengan selokan mulai level 8 */
const nP=boss||lv<8?0:cl(Math.floor((lv-6)/4),1,3),pits=[];
for(let k=0;k<nP;k++){const sl=640/nP,w=ri(64,Math.min(104,88+Math.floor(lv/3)));pits.push([cl(190+sl*(k+.5)+ri(-12,12)-w/2,170,W-190-w),w])}
pits.sort((a,b)=>a[0]-b[0]);let gx=0;const G=[];pits.forEach(([x,w])=>{G.push(pf(gx,390,x-gx));gx=x+w});G.push(pf(gx,390,W-gx));
/* rantai platform utama: selalu bisa dijangkau (selisih tingkat maks 1, celah maks 112px) */
const P=[],prim=[];let t=0;
for(let i=0;i<5;i++){if(i>0)t=cl(t+ri(-1,1),0,maxT-1);
const w=ri(wMin,wMin+34);let x=cl(192*i+96+ri(-18,18)-w/2,10,W-w-10);
if(i>0){const q=prim[i-1],e=q.x+q.w;x=Math.max(x,e+20);x=Math.min(x,e+112);x=Math.min(x,W-w-10)}
const p=pf(x,TIERS[t],w);p.t=t;prim.push(p);P.push(p)}
const has=(x,w,y)=>P.some(p=>p.oy==y&&x<p.x+p.w+12&&x+w>p.x-12);
const addSec=i=>{const q=prim[i];const ts=q.t+(q.t<maxT-1&&(q.t==0||R()<.6)?1:-1);if(ts<0||ts>=maxT)return false;const w=ri(wMin-8,wMin+20),x=cl(q.x+ri(-30,30)+(q.w-w)/2,10,W-w-10),y=TIERS[ts];if(has(x,w,y))return false;const p=pf(x,y,w);p.t=ts;P.push(p);return true};
for(let i=0;i<5;i++)if(R()<.5+lv*.012)addSec(i);
/* platform bergerak */
P.forEach(p=>{if(R()<mov&&p.w<=150){const isP=prim.includes(p);if(isP||R()<.5){const A=Math.min(ri(30,60),p.x-6,W-p.w-6-p.x);if(A>=20){p.mx=A;p.sp=.7+R()*.6;p.ph=R()*6.28;p.mv=true}}else{p.my=28;p.sp=.8+R()*.5;p.ph=R()*6.28;p.mv=true}}});
/* jumlah teman & tempat berpijak yang cukup */
let nN=cl(1+Math.floor((lv-1)/2),1,6);const needPads=nN+2,stat=()=>[...G,...P].filter(p=>!p.mv&&p.w>=86);
let g=0;while(stat().length<needPads&&g++<24){const m=P.find(p=>p.mv);if(m){m.mx=m.my=0;m.mv=false}else addSec(ri(0,4))}
nN=Math.max(1,Math.min(nN,stat().length-2));
/* kebutuhan teman */
const pool=GOODS.filter(q=>lv>=q[1]).map(q=>q[0]),types=shuf(pool).slice(0,cl(1+Math.floor((lv-1)/3),1,pool.length));
const names=shuf(NM).slice(0,nN),qMax=cl(2+Math.floor(lv/5),2,4);
const need=names.map(()=>{const o={},nt=Math.min(types.length,1+(lv>=4&&R()<.5?1:0)+(lv>=12&&R()<.4?1:0));shuf(types).slice(0,nt).forEach(k=>o[k]=ri(1,qMax));return o});
const tot=()=>need.reduce((a,o)=>a+Object.values(o).reduce((x,y)=>x+y,0),0),mt=cl(3+Math.floor(lv*1.1),3,24);
g=0;while(tot()>mt&&g++<200){const o=pick(need),k=pick(Object.keys(o));if(o[k]>1)o[k]--;else if(Object.keys(o).length>1)delete o[k]}
while(tot()<2){const o=need[0],k=Object.keys(o)[0];o[k]++}
/* penempatan teman, tong sampah, kotak donasi */
const hasDon=lv>=2;
const byH=stat().map(p=>[p.y+R()*160,p]).sort((a,b)=>a[0]-b[0]).map(a=>a[1]),npcPads=byH.slice(0,nN),rest=shuf(byH.slice(nN));
const at=p=>p.x+p.w*(.3+R()*.4),N=names.map((nm,i)=>({n:nm[0],e:nm[1],x:at(npcPads[i]),y:npcPads[i].y,need:need[i]}));
const B=[],used=new Set(npcPads);
if(hasDon){const p=rest.find(p=>p.y==390)||rest[0];if(p){rest.splice(rest.indexOf(p),1);used.add(p);const rq=mk(lv*104729+7),dn=cl(1+Math.floor((lv-2)/6),1,3),dk=[...DON].sort(()=>rq()-.5).slice(0,Math.min(dn,1+(lv>=10&&rq()<.5?1:0))),dneed={};dk.forEach((k,i)=>dneed[k]=i==0?dn-(dk.length-1):1);B.push({k:'d',x:at(p),y:p.y,need:dneed,have:{},st:0,n:dn,ft:1200})}}
/* bahaya statis (pecahan kaca) */
const H=[],nH=lv>=7?cl(Math.floor((lv-4)/3),1,4):0,fix=[...N,...B];
for(let q=0;q<nH;q++){for(let tries=0;tries<30;tries++){const p=pick(stat().filter(p=>p.w>=100));if(!p)break;const x=p.x+16+R()*(p.w-32);if(p===G[0]&&x<150)continue;if(fix.some(f=>f.y==p.y&&Math.abs(f.x-x)<58)||H.some(h=>h.pad===p&&Math.abs(h.x-x)<50))continue;H.push({x,y:p.y,pad:p});break}}
/* musuh */
const nEw=cl(Math.floor((lv-1)/2)+(lv>=12?1:0),0,7),nE=boss?Math.floor(nEw/2):nEw,kinds=['rat'];if(lv>=6)kinds.push('crow','rat');if(lv>=9)kinds.push('roach');
const E=[];
for(let q=0;q<nE;q++){const kd=pick(kinds);
if(kd=='crow'){const d=R()<.5?-1:1;E.push({t:'crow',x:ri(100,860),ya:ri(170,300),y:200,vx:d*cl(1.1+lv*.025,1.1,2.4),ph:R()*6,hw:15,h:24,alive:1,rs:-1,sx:300})}
else{const fr=stat().filter(p=>!used.has(p)),p=pick(fr.length?fr:stat());let x=p.x+14+R()*Math.max(1,p.w-28);if(p===G[0])x=Math.min(Math.max(x,220),p.x+p.w-14);const sp=kd=='rat'?cl(.8+lv*.03,.8,2):cl(1.7+lv*.04,1.7,3.1);
E.push({t:kd,x,y:p.y,pad:p,vx:(R()<.5?-1:1)*sp,hw:13,h:26,alive:1,rs:-1,sx:x})}}
if(boss)E.push({t:'boss',x:720,y:390,hp:3+Math.floor(lv/10),mhp:3+Math.floor(lv/10),vx:-cl(1.1+lv*.01,1.1,2),hw:34,h:64,shoot:2400,inv:0,alive:1,rs:-1,sx:720});
/* waktu & teks */
const T0=tot(),par=20+T0*7+nN*6+(boss?35:0),lim=Math.ceil(par*2.4)+20;
const join=a=>a.length<=1?a[0]:a.length==2?a.join(' dan '):a.length<=4?a.slice(0,-1).join(', ')+', dan '+a[a.length-1]:a.length+' teman';
const nm=th[0]+(round?' · Putaran '+(round+1):'');
const story=`${join(names.map(q=>q[0]))} terkunci di ${th[0]} dan membutuhkan ${T0} barang.${boss?' Raja Sampah menjaga gembok mereka!':''}`;
return{lv,n:nm,th,stage,boss,P:[...G,...P],N,B,H,E,par,lim,sp:lv>=4?pool:types,pI:cl(1150+lv*10,1150,1700),s:story,tip:INTRO[lv]||TIPS[lv%TIPS.length],don:hasDon,T0}}

const PORT={"raven": "/landing/port/raven.jpg", "luna": "/landing/port/luna.jpg", "sylphia": "/landing/port/sylphia.jpg", "darius": "/landing/port/darius.jpg", "elise": "/landing/port/elise.jpg", "cael": "/landing/port/cael.jpg"};
const CH=[
{id:'raven',n:'Raven',t:'The Brave Swordsman',g:'m',hp:0,spd:1,bag:0,atk:2,per:'Brave, confident, protective.',his:'Sejak kecil, Raven bermimpi menjadi pelindung bagi orang-orang di desanya. Ketika kekuatan misterius mengancam tempat tinggalnya, ia berpetualang dengan keberanian dan pedangnya untuk melindungi mereka yang membutuhkan pertolongan.',col:{hair:'#2A1D14',hs:'s',top:'#26262C',bot:'#2B2B33',back:'cape',cape:'#C0392B'},sk:[{n:'Slash Strike',d:'Menyerang musuh dengan tebasan kuat.',k:'aoe',v:110,f:1,cd:8000,i:'⚔️'},{n:'Dash Attack',d:'Bergerak cepat sambil menyerang.',k:'dash',v:1,cd:7000,i:'💨'},{n:"Warrior's Resolve",d:'Meningkatkan ATK sementara (menyentuh musuh = mengalahkannya).',k:'rage',v:0,cd:28000,i:'🔥'}]},
{id:'luna',n:'Luna',t:'The Kind Helper',g:'f',hp:0,spd:1,bag:1,atk:1,per:'Kind, helpful, optimistic.',his:'Luna percaya tidak seorang pun pantas kehilangan kebebasannya. Ia menjelajahi berbagai tempat untuk mengumpulkan dan memberikan benda penting kepada orang yang terjebak. Baginya, sebuah kunci kecil bisa menjadi awal kebebasan seseorang.',col:{hair:'#5A2E1B',hs:'s',top:'#F2B84B',bot:'#6B4A3A',back:'pack',pk:'#C0392B',hat:'pin'},sk:[{n:'Helping Hand',d:'Memberikan item yang dibutuhkan ke sekitarmu.',k:'give',v:1,cd:12000,i:'🤝'},{n:'Healing Gift',d:'Memulihkan 1 nyawa.',k:'heal',v:1,cd:35000,i:'💛'},{n:'Safe Haven',d:'Memberikan perisai pelindung.',k:'shield',v:1,cd:30000,i:'🛡️'}]},
{id:'sylphia',n:'Sylphia',t:'The Arcane Witch',g:'f',hp:0,spd:.95,bag:0,atk:1,per:'Intelligent, mysterious, curious.',his:'Sylphia penyihir muda yang mempelajari rahasia sihir kuno. Mengetahui ada kekuatan gelap yang mengurung banyak orang, ia mencari mantra dan artefak untuk melawannya. Terlihat misterius dan pendiam, tetapi ia sangat peduli pada orang lain.',col:{hair:'#3B1F5C',hs:'l',top:'#4B2A7A',bot:'#3A2260',back:'cape',cape:'#2E1A52',hat:'witch',hatc:'#3A2260',skirt:1,sk2:'#5B3A94'},sk:[{n:'Arcane Bolt',d:'Menembakkan bola sihir ke musuh terdekat di depan.',k:'bolt',v:1,cd:6000,i:'🔮'},{n:'Mana Barrier',d:'Membuat perisai magis.',k:'shield',v:1,cd:28000,i:'✨'},{n:'Meteor Fall',d:'Menyerang area luas dengan meteor.',k:'aoe',v:230,f:0,cd:16000,i:'☄️'}]},
{id:'darius',n:'Darius',t:'The Mighty Warrior',g:'m',hp:1,spd:.92,bag:0,atk:2,big:1,per:'Strong, loyal, determined.',his:'Darius petarung tangguh yang menghabiskan hidupnya melatih kekuatan dan ketahanan. Dahulu ia gagal melindungi orang yang dipercayainya, dan berjanji tidak akan membiarkannya terulang. Kini kekuatannya melindungi mereka yang tidak mampu melawan.',col:{hair:'#1E1E24',hs:'s',top:'#2A2A2E',bot:'#4A3A2A',fur:1},sk:[{n:'Power Strike',d:'Menghantam tanah dengan kekuatan besar.',k:'aoe',v:100,f:0,cd:8000,i:'👊'},{n:'Defensive Stance',d:'Mengurangi damage: perisai pelindung.',k:'shield',v:1,cd:26000,i:'🛡️'},{n:'Berserker Rage',d:'Meningkatkan ATK & DEF sementara.',k:'rage',v:1,cd:30000,i:'🔥'}]},
{id:'elise',n:'Elise',t:'The Adventurer',g:'f',hp:0,spd:1.1,bag:1,atk:1,per:'Curious, cheerful, resourceful.',his:'Elise penjelajah yang tertarik pada tempat misterius dan benda langka. Dalam perjalanannya ia menemukan banyak petunjuk tentang asal kekuatan yang mengancam dunia. Ia percaya setiap teka-teki pasti punya jawaban.',col:{hair:'#C9CFE8',hs:'l',top:'#F4F1F7',bot:'#243C7A',back:'pack',pk:'#8A5A32',hat:'beret',hatc:'#243C7A',skirt:1,sk2:'#243C7A'},sk:[{n:'Crystal Shot',d:'Menembakkan kristal energi ke musuh di depan.',k:'bolt',v:1,cd:6000,i:'💎'},{n:'Quick Step',d:'Bergerak cepat ke arah hadap.',k:'dash',v:0,cd:5000,i:'👣'},{n:'Treasure Finder',d:'Menemukan 2 item yang dibutuhkan.',k:'give',v:2,cd:18000,i:'🧭'}]},
{id:'cael',n:'Cael',t:'The Forest Archer',g:'m',hp:0,spd:1.05,bag:0,atk:1,per:'Calm, observant, independent.',his:'Cael tumbuh di tengah hutan dan belajar memahami alam sejak kecil. Ia pemanah luar biasa dan peka menemukan jalan tersembunyi. Mengetahui banyak orang butuh bantuan, ia meninggalkan hutan untuk menjadi penjaga dan penunjuk jalan.',col:{hair:'#3A2E22',hs:'s',top:'#5B7F3A',bot:'#6B5A44',back:'quiver',cape:'#3E5A28'},sk:[{n:'Arrow Shot',d:'Menembakkan anak panah ke musuh di depan.',k:'bolt',v:1,cd:5000,i:'🏹'},{n:'Multi Arrow',d:'Menembakkan beberapa panah sekaligus (3 musuh).',k:'bolt',v:3,cd:11000,i:'🎯'},{n:"Nature's Wind",d:'Meningkatkan kecepatan gerak.',k:'speed',v:1,cd:24000,i:'🍃'}]}
];
function game(){const s=$('#game'),cv=$('#gc'),c=cv.getContext('2d'),W=960,H=420,gov=$('#gov'),hint=$('#ghint');cv.width=W;cv.height=H;
const sv={u:1,s:{},xp:0,ch:'raven',un:{}};try{Object.assign(sv,JSON.parse(localStorage.getItem('dsg2')||'{}'))}catch(e){}
const save=()=>{try{localStorage.setItem('dsg2',JSON.stringify(sv))}catch(e){}};
const cid=()=>{const i=CH.findIndex(c=>c.id==sv.ch);return i<0?(sv.ch=='f'?1:0):i};
const xl=()=>1+Math.floor(sv.xp/100),capF=()=>4+CH[cid()].bag+[3,6,10,15].filter(v=>xl()>=v).length,lifeF=()=>3+CH[cid()].hp+[5,12].filter(v=>xl()>=v).length;
const PUS=['❤️','⏳','🛡️','🧲','👟'],isP=e=>PUS.includes(e);
const pl={x:40,y:340,w:26,h:40,vx:0,vy:0,g:0,f:1,on:null};
let L,lvI=0,plats=[],NP=[],BN=[],HZ=[],EN=[],PJ=[],it=[],bag=[],T=0,lim=0,run=false,spT=0,last=0,hS='',hT=0,fin=0,fullT=0,freed=0,lives=3,inv=0,coy=0,safe=null,hits=0,page=0,paused=0,cd=[0,0,0],buf={sh:0,sp:0,mg:0,at:0};
const sp=(x,y)=>{const b=cv.getBoundingClientRect();return[b.left+x*b.width/W,b.top+y*b.height/H]};
const msg=t=>{hS=t;hT=3400};const star=n=>'★'.repeat(n)+'☆'.repeat(3-n);
const mmss=n=>{n=Math.max(0,Math.ceil(n));return Math.floor(n/60)+':'+String(n%60).padStart(2,'0')};
const near=(o,r=70)=>Math.abs(o.x-pl.x-13)<r&&Math.abs(o.y-pl.y-pl.h)<50;
const done=n=>Object.keys(n.need).every(k=>(n.have[k]||0)>=n.need[k]);
const miss=n=>Object.entries(n.need).filter(([k,v])=>(n.have[k]||0)<v);
const bossAlive=()=>EN.some(e=>e.t=='boss'&&e.alive);
function outs(){const o={};NP.forEach(n=>{if(n.st<2)for(const k in n.need){const m=n.need[k]-(n.have[k]||0);if(m>0)o[k]=(o[k]||0)+m}});return o}
function dOuts(){const b=BN.find(b=>b.k=='d'&&!b.st),o={};if(b)for(const k in b.need){const m=b.need[k]-(b.have[k]||0);if(m>0)o[k]=m}return o}
function donReward(){const ch=CH[cid()],n=sv.un[ch.id]||0;if(n<3){sv.un[ch.id]=n+1;save();skR();charR();const k=ch.sk[n];return `skill ${k.i} ${k.n} (tekan ${n+1})`}const p=PUS.filter((e,i)=>i>0||lives<lifeF()),e=p[Math.floor(Math.random()*p.length)];usePU(e);return 'power '+e+' (semua skill sudah terbuka)'}
function dnLi(){const b=BN.find(b=>b.k=='d');if(!b)return'';const tot=b.n,got=b.st?tot:Object.keys(b.need).reduce((a,k)=>a+Math.min(b.have[k]||0,b.need[k]),0);return `<li class="dn ${b.st?'ok':''}"><span><b>📦 Kotak Donasi · 🎁 Buka skill</b><em>${Object.entries(b.need).map(([k,v])=>{const h=b.st?v:(b.have[k]||0);return `<span class="${h>=v?'ok':''}">${k} ${h}/${v}${h>=v?' ✓':''}</span>`}).join('')}</em></span><b>${b.st?'✅ Sudah dipakai':'Sekali pakai'}</b><i style="width:${got/tot*100}%"></i></li>`}
function killE(e,dmg){if(!e.alive)return;if(e.t=='boss'){if(e.inv>0)return;e.hp-=dmg;e.inv=1400;burst(...sp(e.x,e.y-40),24);if(e.hp<=0){e.alive=0;gain(60);msg('👹 Raja Sampah kalah! Bebaskan temanmu');hud()}else msg(`Kena! Boss tersisa ${e.hp} nyawa`);return}e.alive=0;gain(8);burst(...sp(e.x,e.y-12),18);blip(660,.12,'square',.05)}
function foes(r,front,n){return EN.filter(e=>e.alive&&Math.abs(e.x-pl.x-13)<r&&Math.abs(e.y-pl.y-20)<120&&(!front||(e.x-pl.x-13)*pl.f>=-10)).sort((a,b)=>Math.abs(a.x-pl.x)-Math.abs(b.x-pl.x)).slice(0,n||9)}
function cast(i){if(!run||fin>0)return;const ch=CH[cid()],k=ch.sk[i];if(!k)return;if((sv.un[ch.id]||0)<=i){msg('🔒 '+k.n+' terkunci. Penuhi Kotak Donasi untuk membukanya');return}if(cd[i]>0){msg(`${k.n} cooldown ${Math.ceil(cd[i]/1000)}s`);return}
const at=ch.atk,v=k.v;let ok=1;
if(k.k=='aoe'){foes(v,k.f).forEach(e=>killE(e,at));burst(...sp(pl.x+13,pl.y+20),26)}
else if(k.k=='bolt'){const l=foes(380,1,v);if(!l.length){msg('Tidak ada musuh di depan');ok=0}else l.forEach(e=>killE(e,at))}
else if(k.k=='dash'){pl.vx=pl.f*15;inv=Math.max(inv,800);if(v)foes(130,1).forEach(e=>killE(e,at));burst(...sp(pl.x+13,pl.y+30),14)}
else if(k.k=='shield')buf.sh=20000;else if(k.k=='speed')buf.sp=10000;
else if(k.k=='rage'){buf.at=8000;if(v)buf.sh=20000}
else if(k.k=='heal'){if(lives<lifeF()){lives++;lifeR()}else gain(10)}
else if(k.k=='give'){const pool=[...Object.keys(outs()),...Object.keys(dOuts())];if(!pool.length)gain(10);else for(let n=0;n<v;n++)dropIt(pl.x+13+pl.f*30+n*14,pl.y-20,pool[Math.floor(Math.random()*pool.length)])}
if(!ok)return;cd[i]=k.cd;blip(740,.15,'triangle',.06);msg(`${k.i} ${k.n}!`)}
function skR(){const ch=CH[cid()],n=sv.un[ch.id]||0;$('#gsk').innerHTML=ch.sk.map((k,i)=>`<button class="dsb ${i<n?'':'lk'}" data-s="${i}"><b>${i+1}</b>${i<n?k.i:'🔒'}<span>${k.n}</span>${cd[i]>0?`<em>${Math.ceil(cd[i]/1000)}s</em>`:''}</button>`).join('')}
function hero(c,ch,f,t,w){const p=ch.col,sw=w?Math.sin(t/70)*3:0,fm=ch.g=='f',bw=ch.big?1.14:1;c.save();if(f<0)c.scale(-1,1);
if(p.back=='cape'){c.fillStyle=p.cape;c.beginPath();c.moveTo(-6,-29);c.lineTo(-18,-5);c.lineTo(-5,-8);c.fill()}
else if(p.back=='pack'){c.fillStyle=p.pk;c.beginPath();c.roundRect(-16,-27,7,16,3);c.fill()}
else if(p.back=='quiver'){c.fillStyle='#6B4A2B';c.fillRect(-15,-34,5,20);c.fillStyle='#E8DCC0';for(let i=0;i<3;i++)c.fillRect(-14+i*1.7,-38,1.2,5);c.fillStyle=p.cape;c.beginPath();c.moveTo(-6,-29);c.lineTo(-13,-4);c.lineTo(-4,-8);c.fill()}
if(p.hs=='l'){c.fillStyle=p.hair;c.beginPath();c.roundRect(-11,-41,19,fm?27:22,8);c.fill()}
c.fillStyle=p.bot;c.fillRect(-6+sw,-9,5,9);c.fillRect(2-sw,-9,5,9);
c.fillStyle=p.top;c.beginPath();c.roundRect(-9*bw,-29,18*bw,21,5);c.fill();
if(p.skirt){c.fillStyle=p.sk2;c.beginPath();c.moveTo(-8,-16);c.lineTo(8,-16);c.lineTo(12,-6);c.lineTo(-12,-6);c.closePath();c.fill()}
if(p.fur){c.fillStyle='#E4DCCB';c.beginPath();c.roundRect(-11,-30,22,6,3);c.fill()}
c.fillStyle='#F2D2B6';c.beginPath();c.arc(0,-33,8,0,6.283);c.fill();
c.fillStyle=p.hair;c.beginPath();c.arc(0,-34,8.8,Math.PI,0);c.fill();if(p.hs=='s')c.fillRect(-8.8,-34,3,5);
if(p.hat=='witch'){c.fillStyle=p.hatc;c.beginPath();c.ellipse(0,-39,13,3.5,0,0,6.283);c.fill();c.beginPath();c.moveTo(-7,-39);c.lineTo(1,-56);c.lineTo(8,-39);c.fill();c.fillStyle='#F2B84B';c.fillRect(-7,-42,15,2.5)}
else if(p.hat=='beret'){c.fillStyle=p.hatc;c.beginPath();c.ellipse(1,-41,10,4,-.15,0,6.283);c.fill()}
else if(p.hat=='pin'){c.fillStyle='#E54D37';c.beginPath();c.arc(-6,-39,3,0,6.283);c.fill()}
c.fillStyle='#1E3127';c.fillRect(2.5,-34,3,3.2);c.restore()}
function charR(){const cur=cid(),ch=CH[cur];
$('#gcg').innerHTML=CH.map((q,i)=>`<button class="dcc ${i==cur?'on':''}" data-i="${i}"><img src="${PORT[q.id]}" alt="${q.n}" width="115" height="115"><canvas width="56" height="66"></canvas><b>${q.n}</b><small>${q.t}</small></button>`).join('');
s.querySelectorAll('.dcc canvas').forEach((k,i)=>{const x=k.getContext('2d');x.translate(28,62);hero(x,CH[i],1,0,0)});
const n=sv.un[ch.id]||0,bar=(l,v,tx)=>`<div class="dbr"><span>${l}</span><div><i style="width:${Math.min(1,v)*100}%"></i></div><b>${tx}</b></div>`;
$('#gcd').innerHTML=`<img src="${PORT[ch.id]}" alt="${ch.n}" width="150" height="150"><div><h3>${ch.n} <small>${ch.t}</small></h3><p>${ch.his}</p><p><b>Kepribadian:</b> ${ch.per}</p>${bar('Nyawa',(3+ch.hp)/5,3+ch.hp)}${bar('Kecepatan',ch.spd/1.2,Math.round(ch.spd*100)+'%')}${bar('Tas',(4+ch.bag)/6,4+ch.bag)}${bar('Serangan',ch.atk/2,ch.atk)}<ul class="dsl">${ch.sk.map((k,i)=>`<li class="${i<n?'':'lk'}"><b>${i<n?k.i:'🔒'} ${k.n}</b><span>${k.d} · CD ${k.cd/1000}s · tombol ${i+1}</span><em>${i<n?'Terbuka':'Donasi ke-'+(i+1)}</em></li>`).join('')}</ul></div>`}
function bst(){const o=outs(),seen={};let dn=0,su=0,nd=0;bag.forEach(e=>{if(isD(e))dn++;else{seen[e]=(seen[e]||0)+1;if(seen[e]>(o[e]||0))su++;else nd++}});return{dn,su,nd}}
function fullMsg(){const{dn,su,nd}=bst();return'Tas penuh! '+(dn?`${dn} barang donasi: antar ke 📦 Kotak Donasi. `:'')+(su?`${su} barang belum dibutuhkan: klik item untuk menjatuhkan. `:'')+(nd?`${nd} barang siap diantar ke teman.`:'')}
function ov(html,label,fn){gov.innerHTML=html+`<button class="btn bb" id="gbtn">${label} <small style="opacity:.8;font-weight:600">↵ Enter</small></button>`;gov.hidden=false;$('#gbtn').onclick=()=>{gov.hidden=true;fn?fn():run=true}}
function gain(n){const a=capF(),b=lifeF();if(n<0)sv.xp=Math.max(Math.floor(sv.xp/100)*100,sv.xp+n);else sv.xp+=n;save();
if(capF()>a){msg(`Level XP ${xl()}! Tasmu naik jadi ${capF()} slot 🎒`);bagR()}
if(lifeF()>b){lives=Math.min(lifeF(),lives+1);msg(`Level XP ${xl()}! Nyawa maksimum jadi ${lifeF()} ❤️`);lifeR()}
xpR()}
function xpR(){$('#glv').textContent=xl();$('#gxp').style.width=sv.xp%100+'%';$('#glm').textContent=lifeF()}
function lifeR(){$('#glf').innerHTML=Array.from({length:lifeF()},(_,i)=>i<lives?'❤️':'🖤').join('')}
function lvR(){const a=page*8;let h=`<button class="dlvb" data-pg="-1" ${page<1?'disabled':''}>‹</button>`;for(let i=a;i<a+8;i++){const lk=i>=sv.u;h+=`<button class="dlvb ${i==lvI?'on':''}" data-i="${i}" ${lk?'disabled':''}>${i+1} ${lk?'🔒':star(sv.s[i]||0)}</button>`}
h+=`<button class="dlvb" data-pg="1" ${a+8>=sv.u?'disabled':''}>›</button><button class="dlvb" data-pg="cur">▶ Level ${sv.u}</button>`;$('.dlvs',s).innerHTML=h}
function hud(){$('.dq',s).innerHTML=NP.map(n=>{const tot=Object.values(n.need).reduce((a,b)=>a+b,0),got=n.st==2?tot:Object.keys(n.need).reduce((a,k)=>a+Math.min(n.have[k]||0,n.need[k]),0);
return `<li class="${n.st==2?'ok':n.st==1?'rd':''}"><span><b>${n.e} ${n.n}</b><em>${Object.entries(n.need).map(([k,v])=>{const h=n.have[k]||0;return `<span class="${h>=v?'ok':''}">${k} ${h}/${v}${h>=v?' ✓':''}</span>`}).join('')}</em></span><b>${n.st==1&&bossAlive()?'👹 Dijaga bos':['🔒 Terkunci','✅ Siap dibebaskan','🎉 Bebas'][n.st]}</b><i style="width:${got/tot*100}%"></i></li>`}).join('')+dnLi();
$('#glt').textContent=`Level ${lvI+1} · Tahap ${L.stage}/5${L.boss?' · BOSS':''}`;$('#gln').textContent=L.n;$('#gtt').textContent=freed+'/'+NP.length;xpR();lvR()}
function bagR(){$('#gbl').textContent=`Tas ${bag.length}/${capF()}`;$('.dchips',s).innerHTML=Array.from({length:capF()},(_,i)=>`<div class="dchip ${bag[i]?'f':''}" data-i="${i}" title="${bag[i]?'Klik untuk menjatuhkan':''}">${bag[i]||''}</div>`).join('')}
function load(i){lvI=i;L=genLevel(i+1);plats=L.P;NP=L.N.map(n=>({...n,have:{},st:0}));BN=L.B;HZ=L.H;EN=L.E;PJ=[];it=[];bag=[];T=0;lim=L.lim;spT=600;run=false;paused=0;fin=0;freed=0;hT=0;lives=lifeF();inv=2000;hits=0;coy=0;safe=null;buf={sh:0,sp:0,mg:0,at:0};cd=[0,0,0];
Object.assign(pl,{x:40,y:340,vx:0,vy:0,g:0,on:null});page=Math.floor(i/8);hud();bagR();lifeR();skR();
ov(`<span class="dsk">Level ${i+1} · Tahap ${L.stage}/5${L.boss?' · BOSS':''}</span><h3>${L.n}</h3><p>${L.s}</p><p class="dtip">${L.tip}</p><p class="dtip">⏱ Batas ${mmss(L.lim)} · ❤️ ${lives} nyawa · 🎒 Tas ${capF()} slot</p>`,'Mulai')}
function complete(){run=false;const t=T/1000,st0=t<=L.par?3:t<=L.par*1.6?2:1,st=Math.max(1,st0-(hits>=5?1:0)),xp=30+st*10+Math.min(40,(lvI+1)*2);
sv.s[lvI]=Math.max(sv.s[lvI]||0,st);sv.u=Math.max(sv.u,lvI+2);gain(xp);hud();blip(988,.5,'triangle',.07);
ov(`<span class="dsk">Level ${lvI+1} selesai</span><h3>Mereka bebas! 🎉</h3><div class="dstars">${star(st)}</div><p>Waktu ${mmss(t)} (target ${mmss(L.par)}) · Nyawa sisa ${lives} · +${xp} XP</p><p class="dtip">${hits>=5?'Terlalu sering terkena serangan: −1 bintang. ':''}${st==3?'Sempurna!':'Coba lagi untuk 3 bintang.'}</p>`,`Lanjut ke Level ${lvI+2}`,()=>load(lvI+1))}
function over(r){run=false;fin=0;blip(120,.6,'sawtooth',.07);ov(`<span class="dsk">Nyawa habis</span><h3>Misi gagal 💔</h3><p>${r}</p><p class="dtip">Level diulang dengan nyawa penuh. Barang di tasmu tidak dibawa.</p>`,'Coba lagi',()=>load(lvI))}
function respawn(){const p=safe||plats[0];pl.x=p.x+p.w/2-13;pl.y=p.y-pl.h-2;pl.vx=pl.vy=0;pl.on=null;pl.g=0}
function loseLife(r){lives--;hits++;lifeR();blip(150,.4,'sawtooth',.07);if(lives<=0){over(r+' Nyawa habis.');return}msg(r+' −1 nyawa');respawn();inv=2200}
function hurt(dir){if(inv>0||!run||fin>0)return;
if(buf.sh>0){buf.sh=0;inv=1100;burst(...sp(pl.x+13,pl.y+10),22);blip(520,.2,'triangle',.06);msg('🛡️ Perisai menahan serangan!');return}
lives--;hits++;inv=1900;pl.vx=(dir||1)*6;pl.vy=-7;pl.g=0;pl.on=null;burst(...sp(pl.x+13,pl.y+20),26);blip(160,.35,'sawtooth',.07);
if(bag.length){const i=Math.floor(Math.random()*bag.length),e=bag.splice(i,1)[0];it.push({x:pl.x+13,y:pl.y,vy:-6,vx:Math.random()<.5?-2:2,e,b:0,r:15,age:0,cool:1500,keep:0});msg(`Aduh! ${e} terpental dari tasmu`);bagR()}else msg('Aduh! Nyawa berkurang');
lifeR();if(lives<=0)over('Kamu terkena serangan terakhir.')}
function usePU(e){if(e=='❤️'){if(lives<lifeF()){lives++;lifeR();msg('❤️ +1 nyawa')}else{gain(10);msg('❤️ Nyawa sudah penuh, jadi +10 XP')}}
else if(e=='⏳'){lim+=15;msg('⏳ +15 detik')}else if(e=='🛡️'){buf.sh=20000;msg('🛡️ Perisai aktif: menahan 1 serangan')}else if(e=='🧲'){buf.mg=12000;msg('🧲 Magnet barang aktif 12 detik')}else if(e=='👟'){buf.sp=10000;msg('👟 Lari kilat 10 detik')}}
function pickItem(){const lv=lvI+1,nd=outs(),sup=k=>bag.filter(e=>e==k).length+it.filter(o=>o.e==k).length;
const def=Object.keys(nd).filter(k=>nd[k]-sup(k)>0),r=Math.random(),pu=[];
if(lv>=3)pu.push('👟');if(lv>=4)pu.push('⏳','🛡️');if(lv>=6)pu.push('🧲');
if(lv>=2&&lives<lifeF()&&r<.04&&!it.some(x=>x.e=='❤️'))return'❤️';
if(pu.length&&r<.11){let p=pu[Math.floor(Math.random()*pu.length)];if(pu.includes('⏳')&&lim-T/1000<30&&Math.random()<.6)p='⏳';return p}
const dd=dOuts(),dk=Object.keys(dd).filter(k=>dd[k]-sup(k)>0);if(dk.length&&r>=.11&&r<.2)return dk[Math.floor(Math.random()*dk.length)];
if(def.length&&Math.random()<Math.max(.5,.78-lv*.005)){const wl=[];def.forEach(k=>{for(let q=0;q<nd[k]-sup(k);q++)wl.push(k)});return wl[Math.floor(Math.random()*wl.length)]}
const dec=L.sp.filter(k=>sup(k)<(nd[k]?nd[k]+1:2));return dec.length?dec[Math.floor(Math.random()*dec.length)]:null}
function spawn(){if(it.filter(o=>!o.keep).length>=9)return;const e=pickItem();if(!e)return;let x=0;for(let i=0;i<8;i++){x=40+Math.random()*880;if(plats.some(p=>p.oy==390&&x>p.x&&x<p.x+p.w))break}
it.push({x,y:-20,vy:0,vx:0,e,b:Math.random()*6,r:15,age:0,cool:0,keep:0})}
function dropIt(x,y,e){it.push({x,y,vy:-5,vx:Math.random()*4-2,e,b:0,r:15,age:0,cool:300,keep:0})}
function stomp(e){pl.vy=-9.5;pl.g=0;inv=Math.max(inv,500);
if(e.t=='boss'){if(e.inv>0){blip(300,.08,'square',.04);return}e.hp--;e.inv=1400;e.vx*=1.15;burst(...sp(e.x,e.y-40),30);blip(200,.3,'sawtooth',.07);
if(e.hp<=0){e.alive=0;gain(60);msg('👹 Raja Sampah kalah! Gembok terlepas, bebaskan temanmu');hud();for(let q=0;q<3;q++){const d=pickItem();if(d)dropIt(e.x+q*30-30,e.y-60,d)}}else msg(`Kena! Raja Sampah tersisa ${e.hp} nyawa`);return}
e.alive=0;e.rs=lvI+1>=10?16000:-1;gain(8);burst(...sp(e.x,e.y-12),18);blip(660,.12,'square',.05);
if(Math.random()<.35){const d=pickItem();if(d)dropIt(e.x,e.y-20,d)}}
function act(){if(!run)return;const n=NP.find(n=>n.st<2&&near(n));
if(n){if(n.st==1){if(bossAlive()){msg('Kalahkan 👹 Raja Sampah dulu, dia memegang kunci gembok');return}n.st=2;freed++;gain(25);burst(...sp(n.x,n.y-30),34);blip(880,.3,'triangle',.07);msg(`${n.n} bebas! +25 XP`);hud();if(NP.every(n=>n.st==2))fin=1100;return}
let g=0;for(const[k,v]of miss(n)){let m=v-(n.have[k]||0);while(m>0&&bag.includes(k)){bag.splice(bag.indexOf(k),1);n.have[k]=(n.have[k]||0)+1;m--;g++}}
if(g){burst(...sp(n.x,n.y-50),16);blip(700,.15,'triangle',.06);if(done(n)){n.st=1;msg(bossAlive()?`Kebutuhan ${n.n} lengkap, tapi gembok dijaga bos`:`Kebutuhan ${n.n} lengkap! Tekan E lagi untuk membebaskan`);blip(990,.3,'triangle',.07)}bagR();hud()}else msg(`${n.n} butuh ${miss(n).map(([k,v])=>k+'×'+(v-(n.have[k]||0))).join(' ')}`);return}
const b=BN.find(b=>!b.st&&near(b,60));if(!b)return;
let g=0;for(const k in b.need){let m=b.need[k]-(b.have[k]||0);while(m>0&&bag.includes(k)){bag.splice(bag.indexOf(k),1);b.have[k]=(b.have[k]||0)+1;m--;g++}}
const lack=()=>Object.entries(b.need).filter(([k,v])=>(b.have[k]||0)<v).map(([k,v])=>k+'×'+(v-(b.have[k]||0))).join(' ');
if(!g){msg(`Kotak Donasi butuh ${lack()}`);return}
burst(...sp(b.x,b.y-20),16);blip(600,.15,'triangle',.05);gain(5*g);bagR();
if(!lack()){b.st=1;b.ft=1200;const e=donReward();burst(...sp(b.x,b.y-30),40);blip(988,.4,'triangle',.07);msg(`🎁 Donasi terpenuhi! Kamu dapat ${e}. Kotak Donasi habis dipakai`)}else msg(`Donasi diterima +${5*g} XP. Masih butuh ${lack()}`);
hud()}
gAct=act;
gKey=e=>{if(!gvis)return;if(e.key=='Enter'&&!gov.hidden){const b=$('#gbtn');if(b){b.click();return 1}}if(/^[123]$/.test(e.key)){cast(+e.key-1);return}if(!/^(p|P|Escape)$/.test(e.key))return;if(paused){$('#gbtn')&&$('#gbtn').click();return}if(!run)return;run=false;paused=1;ov('<span class="dsk">Dijeda</span><h3>Istirahat sebentar ☕</h3>','Lanjutkan',()=>{run=true;paused=0})};
s.addEventListener('pointerdown',e=>{const k=e.target.dataset&&e.target.dataset.k;if(k=='act'){act();return}if(k)K[k]=1});
cv.addEventListener('pointerdown',()=>act());
$('.dchips',s).addEventListener('click',e=>{const ch=e.target.closest('.dchip.f');if(!ch||!run)return;const i=+ch.dataset.i,em=bag[i];
bag.splice(i,1);it.push({x:pl.x+13,y:pl.y,vy:-5,vx:0,e:em,b:0,r:15,age:0,cool:1200,keep:0});
msg(`${em} dijatuhkan. Bisa diambil lagi sebelum menghilang`);bagR();blip(300,.08,'square',.03)});
$('.dlvs',s).addEventListener('click',e=>{const b=e.target.closest('.dlvb');if(!b||b.disabled)return;const g=b.dataset.pg;if(g=='cur'){load(sv.u-1)}else if(g){page+=+g;lvR()}else load(+b.dataset.i)});
new IntersectionObserver(a=>gvis=a[0].isIntersecting,{threshold:.35}).observe($('.dgw',s));
function step(dt){const k=cl(dt/16.67,0,2.5),lv=lvI+1;T+=dt;hT-=dt;fullT-=dt;inv-=dt;coy-=dt;['sh','sp','mg','at'].forEach(b=>buf[b]=Math.max(0,buf[b]-dt));cd=cd.map(v=>Math.max(0,v-dt));
plats.forEach(p=>{if(p.mv){const q=Math.sin(T/1000*p.sp+p.ph),nx=p.ox+q*p.mx;p.dx=nx-p.x;p.x=nx;p.y=p.oy+q*p.my}});
if(pl.g&&pl.on){pl.x+=pl.on.dx;pl.y=pl.on.y-pl.h}
const Lf=K.ArrowLeft||K.a||K.A,Rt=K.ArrowRight||K.d||K.D,dir=(Rt?1:0)-(Lf?1:0),spd=(buf.sp>0?5.6:4.2)*CH[cid()].spd;
pl.vx+=(dir*spd-pl.vx)*.2*k;if(dir)pl.f=dir;
if((K.ArrowUp||K.w||K.W||K[' '])&&(pl.g||coy>0)){pl.vy=-12.5;pl.g=0;coy=0;blip(520,.1,'square',.03)}
pl.vy+=.6*k;pl.x=cl(pl.x+pl.vx*k,0,W-pl.w);pl.y+=pl.vy*k;pl.g=0;pl.on=null;
const pb=pl.y+pl.h-pl.vy*k;
for(const p of plats)if(pl.x+pl.w>p.x&&pl.x<p.x+p.w&&pl.vy>=0&&pl.y+pl.h>=p.y&&pb<=p.y+4){pl.y=p.y-pl.h;pl.vy=0;pl.g=1;pl.on=p}
if(pl.g){coy=90;if(pl.x>pl.on.x+10&&pl.x+pl.w<pl.on.x+pl.on.w-10)safe=pl.on}
if(pl.y>H+50&&fin<=0){loseLife('Jatuh ke selokan!');return}
if(fin<=0&&lim-T/1000<=0){lim+=20;lives--;hits++;lifeR();blip(150,.4,'sawtooth',.07);if(lives<=0){over('Waktu habis dan nyawa habis.');return}msg('⏰ Waktu habis! −1 nyawa, +20 detik')}
spT-=dt;if(spT<=0){spT=L.pI;spawn()}
it.forEach(o=>{o.age+=dt;o.cool-=dt;if(!o.keep&&o.age>18000)o.d=1;if(o.y>H+40)o.d=1;
if(buf.mg>0){const dx=pl.x+13-o.x,dy=pl.y+20-o.y,d=Math.hypot(dx,dy);if(d<190&&d>1){o.x+=dx/d*3.2*k;o.y+=dy/d*3.2*k;o.vy=0}}
o.vx=o.vx||0;o.x=cl(o.x+o.vx*k,12,W-12);o.vx*=.96;o.vy+=.35*k;o.y+=o.vy*k;
for(const p of plats)if(o.x>p.x&&o.x<p.x+p.w&&o.vy>0&&o.y+o.r>=p.y&&o.y+o.r-o.vy*k<=p.y+4){if(!o.ld){o.ld=1;o.age=0}o.y=p.y-o.r;o.vy*=-.45;o.vx*=.6;if(Math.abs(o.vy)<1)o.vy=0}
if(!o.d&&o.cool<=0&&Math.abs(o.x-pl.x-13)<26&&Math.abs(o.y-pl.y-20)<32){
if(isP(o.e)){o.d=1;burst(...sp(o.x,o.y),12);blip(900,.12,'triangle',.05);usePU(o.e)}
else if(bag.length<capF()){o.d=1;bag.push(o.e);burst(...sp(o.x,o.y),10);blip(780,.1,'triangle',.05);bagR()}
else if(fullT<=0){fullT=2500;msg(fullMsg())}}});it=it.filter(o=>!o.d);
EN.forEach(e=>{
if(!e.alive){if(e.rs>0){e.rs-=dt;if(e.rs<=0){e.alive=1;e.x=e.sx}}return}
if(e.t=='crow'){e.x+=e.vx*k;if(e.x<40||e.x>W-40)e.vx*=-1;e.y=e.ya+Math.sin(T/450+e.ph)*34}
else if(e.t=='boss'){e.inv-=dt;e.x+=e.vx*k;if(e.x<80||e.x>W-80)e.vx*=-1;e.shoot-=dt;if(e.shoot<=0){e.shoot=cl(2900-lv*25,1500,2900);PJ.push({x:e.x,y:368,vx:(pl.x>e.x?1:-1)*(3+Math.min(lv/12,2)),r:11});blip(240,.2,'sawtooth',.05)}}
else{e.x+=e.vx*k;const p=e.pad;if(e.x<p.x+14){e.x=p.x+14;e.vx=Math.abs(e.vx)}if(e.x>p.x+p.w-14){e.x=p.x+p.w-14;e.vx=-Math.abs(e.vx)}e.y=p.y;if(e.t=='roach'&&Math.random()<.004*k)e.vx*=-1}
if(fin>0)return;const l=e.x-e.hw,r=e.x+e.hw,t2=e.y-e.h;
if(pl.x+pl.w>l&&pl.x<r&&pl.y+pl.h>t2&&pl.y<e.y){if(pl.vy>0&&pb<=t2+14)stomp(e);else if(buf.at>0)killE(e,CH[cid()].atk);else hurt(pl.x+13<e.x?-1:1)}});
PJ=PJ.filter(p=>{p.x+=p.vx*k;if(p.x<-20||p.x>W+20)return false;if(fin<=0&&Math.hypot(p.x-(pl.x+13),p.y-(pl.y+20))<p.r+16){hurt(p.vx>0?1:-1);return false}return true});
HZ.forEach(h=>{if(fin<=0&&pl.x+pl.w>h.x-12&&pl.x<h.x+12&&pl.y+pl.h>h.y-14&&pl.y<h.y)hurt(pl.x+13<h.x?-1:1)});
BN.forEach(b=>{if(b.st&&b.ft>0)b.ft-=dt});if(fin>0){fin-=dt;if(fin<=0)complete()}}
function auto(){const n=NP.find(n=>n.st<2&&near(n));
if(n){if(n.st==1)return bossAlive()?'Kalahkan 👹 Raja Sampah dulu, dia memegang kunci gembok':`Tekan E atau 🤝 untuk membebaskan ${n.n}`;const can=miss(n).filter(([k])=>bag.includes(k)).map(([k])=>k);return can.length?`Tekan E untuk memberi ${can.join(' ')} ke ${n.n}`:`${n.n} masih butuh ${miss(n).map(([k,v])=>k+'×'+(v-(n.have[k]||0))).join(' ')}`}
const b=BN.find(b=>!b.st&&near(b,60));if(b){const can=Object.keys(b.need).filter(k=>(b.have[k]||0)<b.need[k]&&bag.includes(k));return can.length?`Tekan E untuk memasukkan ${can.join(' ')} ke 📦 Kotak Donasi`:`Kotak Donasi butuh ${Object.entries(b.need).filter(([k,v])=>(b.have[k]||0)<v).map(([k,v])=>k+'×'+(v-(b.have[k]||0))).join(' ')} (barang donasi langka)`}
if(bag.length>=capF())return fullMsg();
const t=NP.find(n=>n.st==0);if(t)return`Kumpulkan untuk ${t.n}: ${miss(t).map(([k,v])=>k+'×'+(v-(t.have[k]||0))).join(' ')}`;
return bossAlive()?'Injak 👹 Raja Sampah dari atas!':'Dekati temanmu yang sudah lengkap lalu tekan E'}
function bub(n,t){const lock=n.st==1&&bossAlive(),E=n.st==2?[['❤️ Bebas!',1]]:lock?[['👹 Dijaga bos',0]]:n.st==1?[['✅ Lengkap!',1]]:Object.entries(n.need).map(([k,v])=>{const h=n.have[k]||0;return[`${k} ${h}/${v}${h>=v?' ✓':''}`,h>=v]});
c.font='700 13px Ubuntu,system-ui,sans-serif';const ws=E.map(e=>c.measureText(e[0]).width+16),tw=ws.reduce((a,b)=>a+b,0)+6*(E.length-1)+12,x0=cl(n.x-tw/2,4,W-tw-4),y0=n.y-112+Math.sin(t/400+n.x)*2;
c.fillStyle='#F9F3EE';c.beginPath();c.roundRect(x0,y0,tw,28,14);c.fill();c.beginPath();c.moveTo(n.x-6,y0+28);c.lineTo(n.x,y0+35);c.lineTo(n.x+6,y0+28);c.fill();
let x=x0+6;E.forEach((e,i)=>{if(e[1]){c.fillStyle='#EFE4D4';c.beginPath();c.roundRect(x,y0+3,ws[i],22,11);c.fill()}c.fillStyle='#1E3127';c.textAlign='left';c.fillText(e[0],x+8,y0+19);x+=ws[i]+6})}
function pill(x,y,w,t){c.font='700 12px Ubuntu,system-ui,sans-serif';c.fillStyle='#E54D37';c.beginPath();c.roundRect(x-w/2,y,w,20,10);c.fill();c.fillStyle='#F9F3EE';c.textAlign='center';c.fillText(t,x,y+14)}
function draw(t){const h=Math.round(118+L.th[1]*.18),g=c.createLinearGradient(0,0,0,H);g.addColorStop(0,`hsl(${h} 45% 9%)`);g.addColorStop(1,`hsl(${h} 38% 24%)`);c.fillStyle=g;c.fillRect(0,0,W,H);
for(let l=0;l<3;l++){c.fillStyle=`hsl(${h} 70% ${21+l*5}%)`;c.beginPath();c.moveTo(0,H);for(let x=0;x<=W;x+=24)c.lineTo(x,290-l*40+Math.sin((x-pl.x*(.1+l*.12))/(70+l*30)+l)*(30+l*10));c.lineTo(W,H);c.fill()}
c.globalAlpha=.12;c.font='46px serif';c.textAlign='center';for(let i=0;i<6;i++)c.fillText(L.th[2],rnd(i,L.lv)*W-pl.x*.05,70+rnd(i,L.lv+9)*150);c.globalAlpha=1;
plats.forEach(p=>{c.fillStyle=`hsl(${h} 38% 24%)`;c.fillRect(p.x,p.y,p.w,p.y>380?30:14);c.fillStyle=p.mv?'#EFE4D4':`#6EE7A0`;c.fillRect(p.x,p.y,p.w,5)});
HZ.forEach(z=>{c.fillStyle='#E54D37';for(let i=0;i<2;i++){c.beginPath();c.moveTo(z.x-13+i*13,z.y);c.lineTo(z.x-6.5+i*13,z.y-16);c.lineTo(z.x+i*13,z.y);c.fill()}});
c.textAlign='center';BN.forEach(b=>{if(b.st&&b.ft<=0)return;const al=b.st?Math.max(0,b.ft/1200):1;c.globalAlpha=al;c.font='30px serif';c.fillStyle='#fff';c.fillText('📦',b.x,b.y-4-(b.st?(1-al)*30:0));c.font='700 10px Ubuntu,system-ui,sans-serif';c.fillStyle='#EFE4D4';c.fillText('DONASI',b.x,b.y-38);if(!b.st)bub({...b,y:b.y+22},t);c.globalAlpha=1;if(run&&!b.st&&near(b,60))pill(b.x,b.y+6,72,'E · Donasi')});
NP.forEach(n=>{c.font='34px serif';c.textAlign='center';c.fillStyle='#fff';c.fillText(n.st==2?'😊':n.e,n.x,n.y-8-(n.st==2?Math.abs(Math.sin(t/200))*6:0));
if(n.st<2){c.strokeStyle=n.st?'#EFE4D4':'#9AB0A1';c.lineWidth=2.5;c.beginPath();for(let i=-3;i<=3;i++){c.moveTo(n.x+i*8,n.y);c.lineTo(n.x+i*8,n.y-52)}c.moveTo(n.x-26,n.y-52);c.lineTo(n.x+26,n.y-52);c.stroke();c.font='18px serif';c.fillText(n.st?'🔓':'🔒',n.x,n.y-58)}
bub(n,t);if(run&&n.st<2&&near(n))pill(n.x,n.y+4,68,n.st?'E · Bebaskan':'E · Beri')});
c.textAlign='center';EN.forEach(e=>{if(!e.alive)return;const bs=e.t=='boss';if(bs&&e.inv>0&&Math.floor(t/90)%2)return;
c.font=(bs?64:e.t=='crow'?26:26)+'px serif';c.save();c.fillStyle='#fff';c.translate(e.x,e.y-(bs?10:6));if(e.vx>0)c.scale(-1,1);c.fillText(bs?'👹':e.t=='rat'?'🐀':e.t=='crow'?'🐦':'🪳',0,0);c.restore();
if(bs){c.fillStyle='#ffffff30';c.fillRect(e.x-30,e.y-e.h-12,60,6);c.fillStyle='#E54D37';c.fillRect(e.x-30,e.y-e.h-12,60*e.hp/e.mhp,6)}});
c.font='22px serif';c.fillStyle='#fff';PJ.forEach(p=>c.fillText('🧪',p.x,p.y+8));
c.font='28px serif';c.textAlign='center';it.forEach(o=>{const wn=!o.keep&&o.ld&&o.age>14000;{let al=1;if(wn){const pr=Math.min(1,(o.age-14000)/4000);al=1-.7*pr;if(Math.floor(o.age/(o.age>16500?90:180))%2)al*=.5}c.globalAlpha=al}if(isP(o.e)||isD(o.e)){c.fillStyle=isP(o.e)?'#EFE4D433':'#F2B84B44';c.beginPath();c.arc(o.x,o.y+2,isD(o.e)?21:18,0,6.28);c.fill();if(isD(o.e)){c.strokeStyle='#F2B84B';c.lineWidth=2;c.stroke()}}c.font='28px serif';c.fillStyle='#fff';c.fillText(o.e,o.x,o.y+10+Math.sin(t/300+o.b)*2);c.globalAlpha=1});
if(!(inv>0&&Math.floor(t/100)%2)){const a=1+Math.min(Math.abs(pl.vy),9)*-.012,b=1+Math.min(Math.abs(pl.vy),9)*.02;c.save();c.translate(pl.x+13,pl.y+40);c.scale(a,b);hero(c,CH[cid()],pl.f,t,Math.abs(pl.vx)>.6&&pl.g);c.restore()}
if(buf.at>0){c.strokeStyle='#E54D37';c.lineWidth=3;c.beginPath();c.arc(pl.x+13,pl.y+20,34+Math.sin(t/80)*3,0,6.28);c.stroke()}if(buf.sh>0){c.strokeStyle='#EFE4D4';c.lineWidth=2.5;c.beginPath();c.arc(pl.x+13,pl.y+20,30,0,6.28);c.stroke()}
if(bag.length){c.font='13px serif';c.textAlign='center';c.fillStyle='#fff';bag.slice(0,6).forEach((e,i)=>c.fillText(e,pl.x+13+(i-(Math.min(bag.length,6)-1)/2)*14,pl.y-6))}
let bx=W-10;c.textAlign='right';c.font='700 13px Ubuntu,system-ui,sans-serif';[['🛡️',buf.sh],['🧲',buf.mg],['👟',buf.sp],['🔥',buf.at]].forEach(([i,v])=>{if(v>0){c.fillStyle='#EFE4D4';c.fillText(`${i} ${Math.ceil(v/1000)}s`,bx,22);bx-=64}})}
charR();skR();$('#gsk').addEventListener('pointerdown',e=>{const b=e.target.closest('.dsb');if(b)cast(+b.dataset.s)});$('#gcg').addEventListener('click',e=>{const b=e.target.closest('.dcc');if(!b)return;sv.ch=CH[+b.dataset.i].id;save();charR();load(lvI);msg('Karakter: '+CH[cid()].n+'. Level dimulai ulang')});load(0);let tm=0;
(function f(t){if(!document.contains(cv))return;requestAnimationFrame(f);const dt=Math.min(t-last,50);last=t;if(!gvis)return;if(run)step(dt);draw(t);
if(t-tm>250){tm=t;const rem=lim-T/1000,e=$('#gtm');e.textContent='⏱ '+mmss(rem);e.classList.toggle('lo',rem<15&&run);$('#gen').textContent=EN.filter(x=>x.alive).length;skR();const hh=hT>0?hS:run?auto():'';if(hint.textContent!=hh)hint.textContent=hh}})(0)}
/* ---- boot: re-run on every route render ---- */
function appin(){document.body.classList.toggle('appin',!PUB.includes(cur.r));document.body.classList.toggle('scrl',scrollY>8)}
addEventListener('scroll',()=>document.body.classList.toggle('scrl',scrollY>8),{passive:true});
/* ---- boot: efek tiap halaman Vaadin; landing aktif bila ada .hero ---- */
addEventListener('click',e=>{const g=e.target.closest&&e.target.closest('[data-go],[data-scroll]');if(!g)return;if(g.dataset.go){e.preventDefault();location.href='/'+g.dataset.go;return}const t=document.getElementById(g.dataset.scroll);if(t){e.preventDefault();t.scrollIntoView({behavior:'smooth'})}});
let q=0;new MutationObserver(()=>{cancelAnimationFrame(q);q=requestAnimationFrame(()=>{rev();landing();document.body.classList.toggle('scrl',scrollY>8)})}).observe(document.body,{childList:true,subtree:true});rev();landing();
}catch(e){console.warn('DelShare layer',e)}})();
