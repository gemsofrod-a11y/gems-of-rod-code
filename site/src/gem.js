// Refonte du 23/12/2026. Pierre calculée en direct : polyèdre = intersection de demi-espaces (un plan = une facette).
// Lancer de rayons par pixel : Snell, Fresnel, réflexion totale, absorption, dispersion à la sortie.
(() => {
const MAXP = 88; // 73 facettes + 14 faces du brut (au plus 224 vecteurs d'uniformes, le minimum garanti)
const rad = a => a * Math.PI / 180;
const norm = v => { const l = Math.hypot(...v); return v.map(x => x / l); };

// ---------- la taille : octogone allongé, couronne et pavillon brillantés ----------
const W = 0.76, L = 1.0, CUTC = 0.80;                    // demi-largeur (z), demi-longueur (x)
const sides = [];                                         // contour : 8 pans (normale, distance)
sides.push([0, L], [180, L], [90, W], [270, W]);
for (const a of [45, 135, 225, 315]) sides.push([a, (L + W) * Math.SQRT1_2 * CUTC]);
sides.sort((a, b) => a[0] - b[0]);
const dir = (az, el) => [Math.cos(rad(az)) * Math.sin(rad(el)), Math.cos(rad(el)), Math.sin(rad(az)) * Math.sin(rad(el))];
const support = az => {                                   // rayon du contour dans la direction az
  let best = 0;
  for (let i = 0; i < 8; i++) { const A = sides[i], B = sides[(i + 1) % 8], a = rad(A[0]), b = rad(B[0]);
    const det = Math.cos(a) * Math.sin(b) - Math.sin(a) * Math.cos(b);
    const x = (A[1] * Math.sin(b) - B[1] * Math.sin(a)) / det, z = (B[1] * Math.cos(a) - A[1] * Math.cos(b)) / det;
    best = Math.max(best, x * Math.cos(rad(az)) + z * Math.sin(rad(az))); }
  return best;
};
const g = 0.028, P = 0.74, T = 0.30;                      // rondiste, profondeur, hauteur de couronne
const tiers = { ebauche: [], pavillon: [], couronne: [], table: [] };
for (const [az, r] of sides) tiers.ebauche.push([...dir(az, 90), r]);
const pav = (az, el, r) => { const n = dir(az, el); return [n[0], -n[1], n[2], r * Math.sin(rad(el)) + g * Math.cos(rad(el))]; };
const crw = (az, el, r) => { const n = dir(az, el); return [n[0], n[1], n[2], r * Math.sin(rad(el)) + g * Math.cos(rad(el))]; };
for (const [az, r] of sides) tiers.pavillon.push(pav(az, 58, r));                    // premier degré, raide
for (let i = 0; i < 16; i++) { const az = i * 22.5 + 11.25, h = support(az); const el = Math.atan(P / h) * 180 / Math.PI;
  tiers.pavillon.push(pav(az, el + 3.2, h * 0.955)); }
for (let i = 0; i < 8; i++) { const az = i * 45, h = support(az), el = Math.atan(P * 0.93 / h) * 180 / Math.PI; const n = dir(az, el);
  tiers.pavillon.push([n[0], -n[1], n[2], P * 0.93 * Math.cos(rad(el))]); }
for (const [az, r] of sides) tiers.couronne.push(crw(az, 48, r));
for (let i = 0; i < 16; i++) { const az = i * 22.5 + 11.25; tiers.couronne.push(crw(az, 37, support(az) * 0.972)); }
for (let i = 0; i < 8; i++) { const az = i * 45, h = support(az); tiers.couronne.push(crw(az, 25, h * 0.86)); }
tiers.table.push([0, 1, 0, T]);
const cut = []; const order = ['ebauche', 'pavillon', 'couronne', 'table'];
order.forEach((k, t) => tiers[k].forEach((p, i) => cut.push({ p, t, i, n: tiers[k].length })));
const angleOf = p => Math.acos(Math.min(1, Math.abs(p[1]))) * 180 / Math.PI;

// ---------- le brut : cristal hexagonal irrégulier ----------
const raw = [];
[[4, 1.22], [58, 1.02], [121, 1.08], [183, 1.26], [238, 1.05], [301, 1.10]].forEach(([a, r], i) => raw.push([...dir(a, 90 + (i % 2 ? 3 : -4)), r]));
[[30, 38, 1.14], [150, 47, 1.10], [262, 41, 1.12]].forEach(([a, e, d]) => raw.push([...dir(a, e), d]));
[[70, 33, 1.08], [200, 44, 1.14], [318, 39, 1.10]].forEach(([a, e, d]) => { const n = dir(a, e); raw.push([n[0], -n[1], n[2], d]); });
raw.push([...norm([0.14, 1, 0.1]), 1.10], [...norm([-0.1, -1, 0.16]), 1.12]);
const verts = [];
for (let a = 0; a < raw.length; a++) for (let b = a + 1; b < raw.length; b++) for (let c = b + 1; c < raw.length; c++) {
  const [A, B, C] = [raw[a], raw[b], raw[c]];
  const bc = [B[1] * C[2] - B[2] * C[1], B[2] * C[0] - B[0] * C[2], B[0] * C[1] - B[1] * C[0]];
  const ca = [C[1] * A[2] - C[2] * A[1], C[2] * A[0] - C[0] * A[2], C[0] * A[1] - C[1] * A[0]];
  const ab = [A[1] * B[2] - A[2] * B[1], A[2] * B[0] - A[0] * B[2], A[0] * B[1] - A[1] * B[0]];
  const det = A[0] * bc[0] + A[1] * bc[1] + A[2] * bc[2]; if (Math.abs(det) < 1e-5) continue;
  const v = [0, 1, 2].map(i => (A[3] * bc[i] + B[3] * ca[i] + C[3] * ab[i]) / det);
  if (raw.every(q => q[0] * v[0] + q[1] * v[1] + q[2] * v[2] <= q[3] + 1e-4)) verts.push(v);
}
for (const c of cut) c.start = Math.max(...verts.map(v => v[0] * c.p[0] + v[1] * c.p[1] + v[2] * c.p[2])) + 0.01;

// ---------- éclairage de studio, peint une fois ----------
function envTexture(gl) {
  const w = 512, h = 256, d = new Float32Array(w * h * 4);
  // direction (x, y, z), demi-tailles, couleur, force. La caméra regarde depuis +z.
  const lights = [
    [[-0.62, 0.55, 0.62], 0.30, 0.20, [1, .97, .95], 7], [[0.66, 0.42, 0.66], 0.16, 0.34, [1, .96, .92], 6],
    [[0.05, 0.92, 0.35], 0.42, 0.14, [1, 1, 1], 6], [[-0.8, -0.28, 0.55], 0.10, 0.36, [1, .86, .92], 4],
    [[0.5, -0.62, 0.6], 0.26, 0.12, [1, .84, .66], 4.5], [[-0.24, -0.86, 0.42], 0.20, 0.10, [.86, .88, 1], 3.5],
    [[0.95, 0.05, -0.2], 0.08, 0.5, [1, .9, .9], 4], [[-0.96, 0.2, -0.2], 0.08, 0.5, [.9, .92, 1], 4],
    [[0.0, 0.3, -1], 0.5, 0.10, [1, .8, .86], 2.2], [[0.24, 0.30, 0.92], 0.05, 0.05, [1, 1, 1], 14], [[-0.34, 0.12, 0.93], 0.04, 0.04, [1, 1, 1], 12],
    [[0.30, -0.24, 0.92], 0.035, 0.035, [1, .95, .9], 14], [[-0.12, -0.42, 0.9], 0.04, 0.04, [1, .95, 1], 11], [[0.02, 0.52, 0.85], 0.045, 0.045, [1, 1, 1], 12],
    [[0.55, 0.02, 0.83], 0.03, 0.03, [1, 1, 1], 14], [[-0.56, -0.2, 0.8], 0.03, 0.03, [1, 1, 1], 13], [[-0.2, 0.7, 0.68], 0.03, 0.03, [1, 1, 1], 12], [[0.42, 0.66, 0.62], 0.03, 0.03, [1, 1, 1], 12],
  ].map(([v, a, b, c, k]) => { const n = norm(v), up = Math.abs(n[1]) > .9 ? [0, 0, 1] : [0, 1, 0];
    const x = norm([up[1] * n[2] - up[2] * n[1], up[2] * n[0] - up[0] * n[2], up[0] * n[1] - up[1] * n[0]]);
    const y = [n[1] * x[2] - n[2] * x[1], n[2] * x[0] - n[0] * x[2], n[0] * x[1] - n[1] * x[0]]; return { n, x, y, a, b, c, k }; });
  const ss = (a, b, x) => { x = Math.min(1, Math.max(0, (x - a) / (b - a))); return x * x * (3 - 2 * x); };
  for (let j = 0; j < h; j++) for (let i = 0; i < w; i++) {
    const v = (j + .5) / h * Math.PI, u = (i + .5) / w * 2 * Math.PI - Math.PI, q = [Math.sin(v) * Math.cos(u), Math.cos(v), Math.sin(v) * Math.sin(u)];
    const base = 0.05 + 0.16 * Math.max(0, q[1]) + 0.10 * Math.max(0, -q[2]) + 0.05 * ss(.0, .6, Math.hypot(q[0], q[1]));
    let r = base * 1.05, gg = base * .92, b = base;
    for (const l of lights) { const c = q[0] * l.n[0] + q[1] * l.n[1] + q[2] * l.n[2]; if (c <= .1) continue;
      const x = Math.abs(q[0] * l.x[0] + q[1] * l.x[1] + q[2] * l.x[2]) / c, y = Math.abs(q[0] * l.y[0] + q[1] * l.y[1] + q[2] * l.y[2]) / c;
      const e = Math.min(.05, l.a * .5), m = (1 - ss(l.a - e, l.a + e, x)) * (1 - ss(l.b - e, l.b + e, y)) * l.k; r += m * l.c[0]; gg += m * l.c[1]; b += m * l.c[2]; }
    const o = (j * w + i) * 4; d[o] = r; d[o + 1] = gg; d[o + 2] = b; d[o + 3] = 1;
  }
  const t = gl.createTexture(); gl.bindTexture(gl.TEXTURE_2D, t);
  gl.texImage2D(gl.TEXTURE_2D, 0, gl.RGBA16F, w, h, 0, gl.RGBA, gl.FLOAT, d);
  gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_MIN_FILTER, gl.LINEAR); gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_WRAP_T, gl.CLAMP_TO_EDGE);
  return t;
}

const VS = `#version 300 es
in vec2 a; out vec2 uv; void main(){ uv=a*.5+.5; gl_Position=vec4(a,0.,1.); }`;
const FS = `#version 300 es
precision highp float; precision highp int;
in vec2 uv; out vec4 o;
uniform vec2 res; uniform vec4 pl[${MAXP}]; uniform vec2 pk[${MAXP}]; uniform int nP;
uniform mat3 R; uniform vec3 C; uniform float S; uniform vec3 sigA, sigB; uniform float tint;
uniform sampler2D env, atlas; uniform vec3 bgA, bgB; uniform vec2 glow; uniform float glowK, line, photo, ring, time, fade, camZ;
const float N=1.62, SP=.030;
float h1(vec3 p){ return fract(sin(dot(p,vec3(12.98,78.23,37.71)))*43758.5453); }
float noise(vec3 p){ vec3 i=floor(p),f=fract(p); f=f*f*(3.-2.*f);
  return mix(mix(mix(h1(i),h1(i+vec3(1,0,0)),f.x),mix(h1(i+vec3(0,1,0)),h1(i+vec3(1,1,0)),f.x),f.y),mix(mix(h1(i+vec3(0,0,1)),h1(i+vec3(1,0,1)),f.x),mix(h1(i+vec3(0,1,1)),h1(i+vec3(1,1,1)),f.x),f.y),f.z); }
vec3 E(vec3 d){ return textureLod(env, vec2(atan(d.z,d.x)*.15915494+.5, acos(clamp(d.y,-1.,1.))*.31830989),0.).rgb; }
float fr(float ci,float ct,float a,float b){ float rs=(a*ci-b*ct)/(a*ci+b*ct), rp=(a*ct-b*ci)/(a*ct+b*ci); return .5*(rs*rs+rp*rp); }
vec3 sig(vec3 p){ return mix(sigA,sigB,smoothstep(-.42,.42,p.x+.12*p.z)); }
vec3 photoAt(vec3 d,int k){ int t=(k*5)%6; vec2 q=d.xy*vec2(1.05,-1.05)+.5; q=abs(fract(q*.5)*2.-1.)*.94+.03; q=(q+vec2(float(t%3),float(t/3)))/vec2(3.,2.); vec3 c=textureLod(atlas,q,0.).rgb; return c*c*1.35; }
// trajet dans la pierre
vec3 inside(vec3 p, vec3 d, int from, vec3 thr){
  vec3 acc=vec3(0.);
  for(int b=0;b<7;b++){
    float tm=1e9; int k=-1;
    for(int i=0;i<nP;i++){ if(i==from) continue; float den=dot(pl[i].xyz,d); if(den>1e-5){ float t=(pl[i].w-dot(pl[i].xyz,p))/den; if(t<tm){tm=t;k=i;} } }
    if(k<0) break; tm=max(tm,0.);
    thr*=exp(-sig(p+d*tm*.5)*tm*tint); p+=d*tm; vec3 n=pl[k].xyz; from=k;
    float c1=dot(d,n), s2=N*N*(1.-c1*c1);
    if(s2<1.){
      float c2=sqrt(1.-s2), F=fr(c1,c2,N,1.); vec3 e;
      vec3 dg=normalize(N*d+n*(c2-N*c1));
      float a=N-SP, z=N+SP, sa=a*a*(1.-c1*c1), sz=z*z*(1.-c1*c1);
      vec3 dr=normalize(a*d+n*(sqrt(max(0.,1.-sa))-a*c1)), db=normalize(z*d+n*(sqrt(max(0.,1.-sz))-z*c1));
      e=vec3(E(R*dr).r,E(R*dg).g,E(R*db).b);
      if(photo>0.) e=mix(e,photoAt(R*dg,k)+e*.05,photo);
      acc+=thr*(1.-F)*e; thr*=F;
    }
    if(max(thr.r,max(thr.g,thr.b))<.01) break;
    d=reflect(d,n);
  }
  return acc+thr*.07;
}
// anneau et griffes, or poli
float cap(vec3 p,vec3 a,vec3 b,float r){ vec3 q=p-a,c=b-a; return length(q-c*clamp(dot(q,c)/dot(c,c),0.,1.))-r; }
float smin(float a,float b,float k){ float h=max(k-abs(a-b),0.)/k; return min(a,b)-h*h*k*.25; }
const float RR=1.52;
float map(vec3 p){
  vec3 q=p-vec3(0.,-RR-.86,0.); float a=atan(q.x,q.y);
  float w=mix(.155,.085,smoothstep(.0,1.5,abs(a)));
  vec2 t=vec2(length(q.xy)-RR,q.z); vec2 bx=abs(t)-vec2(.052,w); float d=length(max(bx,0.))+min(max(bx.x,bx.y),0.)-.045;
  vec3 s=vec3(abs(p.x),p.y,abs(p.z));
  d=smin(d,cap(s,vec3(.16,-.92,.10),vec3(.66,-.30,.46),.050),.07);
  d=smin(d,cap(s,vec3(.66,-.30,.46),vec3(.815,.05,.585),.050),.05);
  d=smin(d,cap(s,vec3(.815,.05,.585),vec3(.715,.185,.50),.050),.04);
  // galerie : octogone de fil sous le rondiste
  vec2 oq=s.xz; float oc=max(max(oq.x/.70,oq.y/.50),(oq.x/.70+oq.y/.50)*.60); d=smin(d,length(vec2((oc-1.)*.52,p.y+.33))-.034,.04);
  return d;
}
void main(){
  vec2 asp=vec2(res.x/res.y,1.), q=(uv*2.-1.)*asp;
  vec3 ro=vec3(0.,0.,camZ), rd=normalize(vec3(q*.42,-1.));
  float dg=length((q-glow)*vec2(.8,1.));
  vec3 bg=mix(bgB,bgA,exp(-dg*dg*1.1)); bg+=bgA*glowK*exp(-dg*dg*3.2);
  bg*=1.-.32*dot(uv-.5,uv-.5)*2.;
  // sous la pierre, une nappe de lumière diffuse
  vec3 col=bg;
  mat3 Ri=transpose(R); vec3 lo=Ri*(ro-C)/S, ld=Ri*rd;
  float tr=1e9;
  if(ring>.001){
    vec3 mo=lo; mo.y+= (1.-ring)*3.2*0.; vec3 oc=lo+vec3(0.,1.9+(1.-ring)*8.,0.); float b=dot(oc,ld), c=dot(oc,oc)-5.7, dd=b*b-c;
    if(dd>0.){ float t=max(0.,-b-sqrt(dd)), te=-b+sqrt(dd); vec3 off=vec3(0.,(1.-ring)*8.,0.);
      for(int i=0;i<64;i++){ float d=map(lo+ld*t+off); if(d<.0012*t){tr=t;break;} t+=d*.9; if(t>te)break; }
      if(tr<1e8){ vec3 p=lo+ld*tr+off; vec2 e=vec2(.0015,0.); vec3 n=normalize(vec3(map(p+e.xyy)-map(p-e.xyy),map(p+e.yxy)-map(p-e.yxy),map(p+e.yyx)-map(p-e.yyx)));
        vec3 r=R*reflect(ld,n); float f=pow(1.-max(0.,dot(-ld,n)),5.);
        float ao=clamp(map(p+n*.12)/.12,0.,1.)*.6+.4;
        col=(E(r)*.62+E(R*n)*.35+.05)*mix(vec3(1.,.70,.36),vec3(1.),f)*ao; } }
  }
  float B=dot(lo,ld), D=B*B-dot(lo,lo)+2.9;
  if(D>0.||dot(lo,lo)<2.9){
    float tN=-1e9,tF=1e9; int k=-1; bool miss=false;
    for(int i=0;i<nP;i++){ float den=dot(pl[i].xyz,ld), num=pl[i].w-dot(pl[i].xyz,lo);
      if(den<0.){ float t=num/den; if(t>tN){tN=t;k=i;} } else if(den>0.) tF=min(tF,num/den); else if(num<0.) miss=true; }
    if(!miss&&tN<tF&&tF>0.&&max(tN,0.)<tr){
      vec3 g;
      if(tN<=0.){ g=inside(lo,ld,-1,vec3(1.)); }
      else {
        vec3 p=lo+ld*tN, n=pl[k].xyz, n0=n; float pol=pk[k].x;
        float e=1e9; for(int j=0;j<nP;j++){ if(j==k)continue; float c=dot(n0,pl[j].xyz); e=min(e,(pl[j].w-dot(pl[j].xyz,p))/sqrt(max(1e-4,1.-c*c))); }
        float rough=1.-pol, nz=0.;
        if(rough>0.){ vec3 s=p*vec3(5.,3.2,5.); nz=noise(s)*.5+noise(s*4.1)*.3+noise(s*13.)*.2;
          vec3 gr=vec3(noise(s*1.7+7.),noise(s*1.7+19.),noise(s*1.7+31.))-.5+.45*(vec3(noise(s*6.+3.),noise(s*6.+11.),noise(s*6.+23.))-.5);
          n=normalize(n+gr*rough*.62); if(dot(n,ld)>-.05) n=normalize(n-ld*(dot(n,ld)+.06)); }
        float ci=-dot(ld,n), ct=sqrt(max(0.,1.-(1.-ci*ci)/(N*N))), F=fr(ci,ct,1.,N);
        vec3 d2=normalize(ld/N+n*(ci/N-ct));
        vec3 inn=inside(p,d2,k,vec3(1.-F))*1.3;
        g=inn+E(R*reflect(ld,n))*F*(1.-rough*.6)*.15;
        if(rough>0.){ vec3 body=exp(-sig(p)*.75*tint); float df=.12+.55*max(0.,dot(R*n,normalize(vec3(-.5,.8,.6))))+.25*max(0.,dot(R*n,normalize(vec3(.8,-.1,.4))));
          vec3 frost=body*df*(.62+.75*nz)+pow(1.-ci,3.)*.22; g=mix(g,frost*1.1+inn*.14,rough*.86); }
        float px=(tN*S)*.42*2./res.y/S; float ln=1.-smoothstep(px*.5,px*1.7,e);
        g=mix(g,vec3(1.35,.98,.52),ln*line*.85);
        g+=vec3(1.4,.86,.36)*pk[k].y*(.10+.9*exp(-e*22.));
      }
      col=mix(col,g,fade);
    }
  }
  o=vec4(col,1.);
}`;
const FSblur = `#version 300 es
precision highp float; in vec2 uv; out vec4 o; uniform sampler2D t; uniform vec2 d; uniform float th;
void main(){ vec3 c=vec3(0.); float w=0.; for(int i=-6;i<=6;i++){ float k=exp(-float(i*i)/14.); vec3 s=textureLod(t,uv+d*float(i),0.).rgb; if(th>0.) s=min(max(s-th,0.),vec3(6.)); c+=s*k; w+=k; } o=vec4(c/w,1.); }`;
const FSout = `#version 300 es
precision highp float; in vec2 uv; out vec4 o; uniform sampler2D t,b1,b2; uniform vec2 res; uniform float time;
vec3 tm(vec3 x){ x*=.92; return clamp((x*(2.51*x+.03))/(x*(2.43*x+.59)+.14),0.,1.); }
vec3 S(vec2 u){ return tm(textureLod(t,u,0.).rgb); }
void main(){ vec2 p=1./res; vec3 c=S(uv),n=S(uv+vec2(0,p.y)),s=S(uv-vec2(0,p.y)),e=S(uv+vec2(p.x,0)),w=S(uv-vec2(p.x,0));
  vec3 L=vec3(.3,.6,.1); float lc=dot(c,L),mx=max(max(dot(n,L),dot(s,L)),max(dot(e,L),dot(w,L))),mn=min(min(dot(n,L),dot(s,L)),min(dot(e,L),dot(w,L))); float ct=max(mx,lc)-min(mn,lc);
  c=mix(c,(c*2.+n+s+e+w)/6.,smoothstep(.06,.35,ct)*.75);
  vec3 bl=textureLod(b1,uv,0.).rgb*.16+textureLod(b2,uv,0.).rgb*.13; c=1.-(1.-c)*(1.-clamp(bl,0.,1.));
  c=pow(c,vec3(1./2.2)); c+=(fract(sin(dot(gl_FragCoord.xy+fract(time)*61.,vec2(12.9898,78.233)))*43758.5453)-.5)*.016; o=vec4(c,1.); }`;

// Rend une promesse : null si le téléphone ne sait pas faire (l'image fixe reste alors affichée).
window.Gem = async function (canvas) {
  const gl = canvas.getContext('webgl2', { antialias: false, alpha: false, powerPreference: 'high-performance', failIfMajorPerformanceCaveat: !/[?&]3d/.test(location.search) }); if (!gl) return null;
  const okF = gl.getExtension('EXT_color_buffer_float') || gl.getExtension('EXT_color_buffer_half_float'); gl.getExtension('OES_texture_float_linear');
  const par = gl.getExtension('KHR_parallel_shader_compile');
  const start = fs => { const p = gl.createProgram(), sh = [[gl.VERTEX_SHADER, VS], [gl.FRAGMENT_SHADER, fs]].map(([k, s]) => { const x = gl.createShader(k); gl.shaderSource(x, s); gl.compileShader(x); gl.attachShader(p, x); return x; });
    gl.bindAttribLocation(p, 0, 'a'); gl.linkProgram(p); return { p, sh }; };
  const jobs = [FS, FSblur, FSout].map(start);
  // compilation en arrière-plan : la page reste fluide pendant ce temps
  if (par) while (!jobs.every(j => gl.getProgramParameter(j.p, par.COMPLETION_STATUS_KHR))) await new Promise(r => setTimeout(r, 40));
  const [main, blur, out] = jobs.map(({ p, sh }) => { if (!gl.getProgramParameter(p, gl.LINK_STATUS)) { console.warn(sh.map(x => gl.getShaderInfoLog(x)).join('')); return null; }
    const u = {}; for (let i = 0; i < gl.getProgramParameter(p, gl.ACTIVE_UNIFORMS); i++) { const n = gl.getActiveUniform(p, i).name.replace('[0]', ''); u[n] = gl.getUniformLocation(p, n); } return { p, u }; });
  if (!main || !blur || !out) return null;
  gl.bindBuffer(gl.ARRAY_BUFFER, gl.createBuffer()); gl.bufferData(gl.ARRAY_BUFFER, new Float32Array([-1, -1, 3, -1, -1, 3]), gl.STATIC_DRAW); gl.enableVertexAttribArray(0); gl.vertexAttribPointer(0, 2, gl.FLOAT, false, 0, 0);
  const env = envTexture(gl), atlas = gl.createTexture(); gl.bindTexture(gl.TEXTURE_2D, atlas); gl.texImage2D(gl.TEXTURE_2D, 0, gl.RGBA, 1, 1, 0, gl.RGBA, gl.UNSIGNED_BYTE, new Uint8Array([60, 20, 40, 255]));
  let fb = {}; const mk = (w, h) => { const t = gl.createTexture(), f = gl.createFramebuffer(); gl.bindTexture(gl.TEXTURE_2D, t); okF ? gl.texImage2D(gl.TEXTURE_2D, 0, gl.RGBA16F, w, h, 0, gl.RGBA, gl.HALF_FLOAT, null) : gl.texImage2D(gl.TEXTURE_2D, 0, gl.RGBA8, w, h, 0, gl.RGBA, gl.UNSIGNED_BYTE, null);
    for (const [k, v] of [[gl.TEXTURE_MIN_FILTER, gl.LINEAR], [gl.TEXTURE_MAG_FILTER, gl.LINEAR], [gl.TEXTURE_WRAP_S, gl.CLAMP_TO_EDGE], [gl.TEXTURE_WRAP_T, gl.CLAMP_TO_EDGE]]) gl.texParameteri(gl.TEXTURE_2D, k, v);
    gl.bindFramebuffer(gl.FRAMEBUFFER, f); gl.framebufferTexture2D(gl.FRAMEBUFFER, gl.COLOR_ATTACHMENT0, gl.TEXTURE_2D, t, 0); return { t, f, w, h }; };
  const size = (w, h) => { Object.values(fb).forEach(x => { gl.deleteTexture(x.t); gl.deleteFramebuffer(x.f); }); canvas.width = w; canvas.height = h; fb = { a: mk(w, h), b: mk(w >> 2, h >> 2), c: mk(w >> 2, h >> 2), d: mk(w >> 4, h >> 4), e: mk(w >> 4, h >> 4) }; };
  const PL = new Float32Array(MAXP * 4), PK = new Float32Array(MAXP * 2);
  const ease = x => x < 0 ? 0 : x > 1 ? 1 : x * x * (3 - 2 * x);
  // cutP : avancement 0..4 (un entier par étape). Renvoie le nombre de facettes posées et l'angle en cours.
  function planes(cutP) {
    let n = 0, done = 0, ang = null; const put = (p, d, pol, act) => { PL.set([p[0], p[1], p[2], d], n * 4); PK.set([pol, act], n * 2); n++; };
    if (cutP < 3.98) for (const r of raw) put(r, r[3], 0, 0);
    for (const c of cut) { const local = (cutP - c.t) * c.n, dur = Math.max(1, c.n * .16), k = ease((local - c.i * (c.n - dur) / Math.max(1, c.n - 1)) / dur);
      if (k <= 0) continue; if (k >= .98) done++; const act = k < 1 ? Math.sin(Math.PI * k) : 0; if (act > .5) ang = angleOf(c.p); put(c.p, c.start + (c.p[3] - c.start) * k, 1, act); }
    return { n, done, ang };
  }
  const rot = (rx, ry, rz) => { const [a, b, c] = [rx, ry, rz], ca = Math.cos(a), sa = Math.sin(a), cb = Math.cos(b), sb = Math.sin(b), cc = Math.cos(c), sc = Math.sin(c);
    // Rz * Rx * Ry, rangé en colonnes
    const m = [[cc * cb - sc * sa * sb, -sc * ca, cc * sb + sc * sa * cb], [sc * cb + cc * sa * sb, cc * ca, sc * sb - cc * sa * cb], [-ca * sb, sa, ca * cb]];
    return [m[0][0], m[1][0], m[2][0], m[0][1], m[1][1], m[2][1], m[0][2], m[1][2], m[2][2]]; };
  const draw = (pr, target, w, h, set) => { gl.useProgram(pr.p); gl.bindFramebuffer(gl.FRAMEBUFFER, target); gl.viewport(0, 0, w, h); set(pr.u); gl.drawArrays(gl.TRIANGLES, 0, 3); };
  const tex = (u, i, t) => { gl.activeTexture(gl.TEXTURE0 + i); gl.bindTexture(gl.TEXTURE_2D, t); gl.uniform1i(u, i); };
  return { size, total: cut.length, gl,
    atlas(img) { gl.bindTexture(gl.TEXTURE_2D, atlas); gl.texImage2D(gl.TEXTURE_2D, 0, gl.RGBA, gl.RGBA, gl.UNSIGNED_BYTE, img); gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_MIN_FILTER, gl.LINEAR); gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_WRAP_S, gl.CLAMP_TO_EDGE); gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_WRAP_T, gl.CLAMP_TO_EDGE); },
    render(s) {
      const info = planes(s.cut), w = canvas.width, h = canvas.height;
      draw(main, fb.a.f, w, h, u => {
        gl.uniform2f(u.res, w, h); gl.uniform4fv(u.pl, PL); gl.uniform2fv(u.pk, PK); gl.uniform1i(u.nP, info.n);
        gl.uniformMatrix3fv(u.R, false, rot(s.rx, s.ry, s.rz)); gl.uniform3f(u.C, s.x, s.y, s.z); gl.uniform1f(u.S, s.s);
        gl.uniform3fv(u.sigA, s.sigA); gl.uniform3fv(u.sigB, s.sigB); gl.uniform1f(u.tint, s.tint); gl.uniform3fv(u.bgA, s.bgA); gl.uniform3fv(u.bgB, s.bgB);
        gl.uniform2f(u.glow, s.gx, s.gy); gl.uniform1f(u.glowK, s.glow); gl.uniform1f(u.line, s.line); gl.uniform1f(u.photo, s.photo); gl.uniform1f(u.ring, s.ring); gl.uniform1f(u.fade, s.fade); gl.uniform1f(u.camZ, s.camZ);
        tex(u.env, 0, env); tex(u.atlas, 1, atlas);
      });
      const B = (src, dst, dx, dy, th) => draw(blur, dst.f, dst.w, dst.h, u => { tex(u.t, 0, src.t); gl.uniform2f(u.d, dx, dy); gl.uniform1f(u.th, th); });
      B(fb.a, fb.b, 4 / w, 0, 1.1); B(fb.b, fb.c, 0, 4 / h, 0); B(fb.c, fb.d, 16 / w, 0, 0); B(fb.d, fb.e, 0, 16 / h, 0);
      draw(out, null, w, h, u => { tex(u.t, 0, fb.a.t); tex(u.b1, 1, fb.c.t); tex(u.b2, 2, fb.e.t); gl.uniform2f(u.res, w, h); gl.uniform1f(u.time, s.time); });
      return info;
    } };
};
})();
