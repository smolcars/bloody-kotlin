#!/usr/bin/env python3
"""Replaces the numbered callbacks (`rt.Func.of(N, env)` and `gen.call_SIG`) by closures.

Run it in the root of a checkout that has no garbage collector lines any more
(drop_gc.py comes first). A second run changes nothing. It prints what it left.
"""
import os
import subprocess
import sys
import tempfile

KEEP = ["keepv=check.StubRunPtr_semiFixIn:like", "keep=check.allCalls", "keep=check.allCalls_inspect"]
STEPS = [
    ["cbpre", "context"],
    ["cbpre", "copies"],
    ["cbpre", "slots"],
    ["cbpre", "slots"],
    ["cbpre", "slots"],
    ["cbs", *KEEP],
    ["cbs", *KEEP],
    ["cbpre", "factories"],
    ["cbs", *KEEP],
    ["cbpre", "factories"],
    ["cbs", *KEEP],
    ["cbpre", "dead"],
    ["cbpre", "dead"],
    ["hand", "cbfix"],
    ["cbpre", "dead"],
    ["cbnils"],
    ["hand", "cbhand"],
    ["cbs", *KEEP],
    ["cbpre", "factories"],
    ["cbs", *KEEP],
    ["cbpre", "dead"],
    ["tidy"],
    ["cbrec"],
    ["cbpre", "dead"],
    ["cbname"],
    ["hand", "cbend"],
    ["cbs", *KEEP],
    ["cbpre", "context"],
    ["cbpre", "copies"],
    ["cbs", *KEEP],
    ["cbpre", "dead"],
]


def main():
    if not os.path.exists("compiler/gen/call.blood"):
        sys.exit("callbacks.py: run it in the root of a checkout that has compiler/gen/call.blood")
    with tempfile.TemporaryDirectory(prefix="callbacks-") as tools:
        os.mkdir(tools + "/log")
        for name, text in FILES.items():
            with open(f"{tools}/{name}.py", "w") as f:
                f.write(text)
        for name, *args in STEPS:
            run = subprocess.run([sys.executable, "-B", f"{tools}/{name}.py", *args], capture_output=True, text=True, env=dict(os.environ, PYTHONHASHSEED="0"))
            if run.returncode:
                sys.exit(f"callbacks.py: the step {name} {' '.join(args)} failed:\n{run.stderr[-2000:]}")
            if name == "hand":
                print(run.stdout, end="")
    print(subprocess.run(["git", "diff", "--shortstat"], capture_output=True, text=True).stdout.strip() or "nothing to change")


FILES = {}
FILES['fnmap'] = '''\
"""Which numbered callbacks exist, and how the local variables that hold them are used."""
import re,glob,sys,collections
def match(t,i):
    """index after the bracket that closes t[i]"""
    o={'(':')','[':']','{':'}'}; st=[]; q=False
    while i<len(t):
        c=t[i]
        if q:
            if c=='\\\\': i+=1
            elif c=='"': q=False
        elif c=='"': q=True
        elif c=='/' and t[i+1:i+2]=='/': i=t.index('\\n',i)
        elif c=="'" and (m:=re.match(r"'(\\\\.|[^\\\\'])'",t[i:i+4])): i+=m.end()-1
        elif c in o: st.append(o[c])
        elif c in ')]}':
            assert st.pop()==c,(t[max(0,i-200):i+20])
            if not st: return i+1
        i+=1
    raise Exception('open')
def split(s):
    out=[];d=0;a=0;q=False;i=0;g=0
    while i<len(s):
        c=s[i]
        if q:
            if c=='\\\\': i+=1
            elif c=='"': q=False
        elif c=='"': q=True
        elif c=="'" and (m:=re.match(r"'(\\\\.|[^\\\\'])'",s[i:])): i+=m.end()-1
        elif c in '([{': d+=1
        elif c in ')]}': d-=1
        elif c=='<' and re.search(r'[\\w>]$',s[:i]) and not s[i:i+2] in('<=','<<') and s[i+1:i+2]!=' ': g+=1
        elif c=='>' and g and s[i-1]!='-': g-=1
        elif c==',' and d==0 and g==0: out.append(s[a:i].strip()); a=i+1
        i+=1
    if s[a:].strip(): out.append(s[a:].strip())
    return out
def dispatchers(root):
    t=open(root+'/compiler/gen/call.blood').read(); D={}
    case={}
    for m in re.finditer(r'^priv fn (call\\w*_case\\d+)\\((.*?)\\)(?: -> (.*?))? needs \\{ rt\\.Go \\} \\{ (.*) \\}$',t,re.M): case[m[1]]=m[4]
    for m in re.finditer(r'^pub fn (call\\w*)\\((.*?)\\)(?: -> (.*?))? needs \\{ rt\\.Go \\} \\{\\n(.*?)^\\}',t,re.M|re.S):
        ids={}
        for c in re.finditer(r'^        (\\d+)((?: if compiler\\.TESTS)?) => \\{ (.*) \\}$',m[4],re.M):
            b=c[3]; k=re.match(r'(call\\w*_case\\d+)\\(',b)
            ids[int(c[1])]=case.get(k[1],"?"+b) if k else b
        D[m[1]]=dict(args=split(m[2]),ret=m[3],ids=ids)
    return D
def functions(t):
    """(start, end, header, name) of each function"""
    for m in re.finditer(r'^(?:pub |priv )?fn ([\\w#.]+)',t,re.M):
        # the body starts at the first { after the parameters that is not of needs
        i=t.index('(',m.end()); 
        lt=t.find('<',m.end(),i)
        j=match(t,i); k=j
        while True:
            b=t.index('{',k)
            if re.search(r'(needs|fails)\\s*$',t[k:b]): k=match(t,b); continue
            break
        yield m.start(),match(t,b),b,m[1]
'''
FILES['cbs'] = '''\
"""cbs.py [why] [dry]: numbered callbacks become closures, over the whole program at once.
A parameter (or captured value) that holds a callback becomes a closure unless it's kept somewhere, returned or compared.
    f(x, rt.Func.of(81, rt.Ptr.at<(A, B)>(frame_.at, (c, d)).h))  ->  f(x, { n => check.F(c, d, n) })
Where a number is still needed, a wrapper with the old name unpacks the values and calls the function."""
import re,sys,os,subprocess,collections,bisect
P=os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0,P)
from fnmap import dispatchers,split
KEEP=re.compile(r'compiler/(classpath|classfile|javasrc|kmeta|archive|psi|infer|syntax|lower|driver|cmd|bench|harness|files|host|environment|schedule|parallel)/|test|compiler/(main|entry)')
KEEPFN=set(a[5:] for a in sys.argv if a.startswith('keep='))
KEEPV=[a[6:] for a in sys.argv if a.startswith('keepv=')]
fs=[f for f in subprocess.run(['git','ls-files','compiler'],capture_output=True,text=True).stdout.split() if f.endswith('.blood') and '/gen/' not in f and os.path.exists(f)]
src={f:open(f).read() for f in fs}; CB='compiler/gen/call.blood'
D=dispatchers('.')
NAME=r'(?:r#)?[A-Za-z_]\\w*'
def ident(n): return r'(?<![\\w.#])'+re.escape(n)+r'(?![\\w#])'
why=collections.Counter(); whyx=[]
def ns(f): return f[9:].rsplit('/',1)[0].replace('/','.')
def pairs(t):
    """open bracket -> close, and the strings and comments as spans"""
    o={'(':')','[':']','{':'}'}; st=[]; r={}; dead=[]; i=0; n=len(t)
    for m in re.finditer(r'"""|"(?:\\\\.|[^"\\\\])*"|//[^\\n]*|\\'(?:\\\\.|[^\\\\\\'])\\'|[()\\[\\]{}]',t):
        c=m[0]
        if m.start()<i: continue
        if c=='"""': e=t.find('"""',m.end())+3 or n; e=e if e>2 else n; dead.append((m.start(),e)); i=e
        elif len(c)>1: dead.append(m.span())
        elif c in o: st.append((c,m.start()))
        else:
            if not st: break
            b,p=st.pop()
            if o[b]!=c: break
            r[p]=m.start()
    return r,dead
class Fn: pass
FN=re.compile(r'(?m)^(?:@\\w+(?:\\([^)\\n]*\\))?\\n)*(?:pub |priv )?fn ([\\w.#]+)(?:<[^>\\n]*>)?\\(')
fns={}; byfile={}; meth=collections.defaultdict(list)
for f in fs:
    s=src[f]; L=[]; ms=list(FN.finditer(s)); n=ns(f); m0=re.search(r'(?m)^namespace (\\S+)',s); n=m0[1] if m0 else n
    for i,m in enumerate(ms):
        e=ms[i+1].start() if i+1<len(ms) else len(s)
        x=Fn(); x.file=f; x.a=m.start(); x.e=e; x.t=s[x.a:e]; x.name=n+'.'+m[1]; x.short=m[1]; x.ns=n; x.nspan=(m.start(1)-x.a,m.end(1)-x.a)
        x.pairs,x.dead=pairs(x.t); x.po=m.end()-1-x.a
        if x.po not in x.pairs or not re.search(r'\\{',x.t) or max(x.pairs.values())<x.t.rfind('}')-2 and re.search(r'rt\\.Func',x.t)==None: continue
        x.pc=x.pairs[x.po]
        # parameters with their places
        x.params=[]; q=x.po+1
        for p in split(x.t[x.po+1:x.pc]):
            q=x.t.index(p,q); k=re.match(r'((?:mut )?'+NAME+r'): (.*)',p,re.S); x.params.append((k[1] if k else p,k[2] if k else '',q)); q+=len(p)
        # the body
        q=x.pc
        while True:
            b=x.t.index('{',q)
            if re.search(r'(needs|fails)\\s*$',x.t[q:b]) and b in x.pairs: q=x.pairs[b]; continue
            break
        if b not in x.pairs: print('skipped',x.name); continue
        x.bo=b; x.be=x.pairs[b]; r=re.match(r'\\) -> (.*?) (?:needs|fails|\\{)',x.t[x.pc:b+1],re.S); x.ret=r[1] if r else None
        x.over='@overflow(wrap)' in x.t[:x.nspan[0]]
        L.append(x); 
        if x.name in fns: fns[x.name].dup=True
        else: x.dup=False; fns[x.name]=x
        if '.' in m[1]: meth[m[1].rsplit('.',1)[1]].append(x)
    byfile[f]=L
words=collections.Counter(); 
for s in src.values(): words.update(re.findall(r'\\w+',s))
def args_of(x,o):
    """arguments of the call whose bracket opens at o, with their places"""
    r=[]; q=o+1
    for a in split(x.t[o+1:x.pairs[o]]): q=x.t.index(a,q); r.append((a,q)); q+=len(a)
    return r
def inner(x,p,also=None):
    """the innermost bracket around p"""
    if not hasattr(x,'opens'): x.opens=sorted(x.pairs)
    i=bisect.bisect_left(x.opens,p)-1
    while i>=0:
        if x.pairs[x.opens[i]]>=p: return x.opens[i]
        i-=1
def scope_end(x,p):
    o=inner(x,p)
    while o is not None and x.t[o]!='{': o=inner(x,o)
    return x.pairs[o] if o is not None else x.be
def dead_at(x,p): return any(a<=p<b for a,b in x.dead)
# literals: rt.Func.of(N, env)
class Lit: pass
class Var: pass
def env_parts(env):
    """[(type, value)] and the way it is packed, or None"""
    if env=='0': return [],'none'
    if re.fullmatch(NAME+r'(?:\\.\\w+\\(\\))*\\.h',env): return [(None,env[:-2])],'handle'
    m=re.match(r'rt\\.Ptr\\.(?:at|new)<',env)
    if m:
        d=1;i=m.end()
        while d: d+=(env[i]=='<')-(env[i]=='>' and env[i-1]!='-'); i+=1
        ty=env[m.end():i-1]; r=re.fullmatch(r'\\((.*)\\)\\.h',env[i:],re.S)
        if not r: return None
        a=split(r[1]); 
        if m[0].startswith('rt.Ptr.at'): 
            if len(a)!=2: return None
            a=a[1:]
        if len(a)!=1: return None
        if ty.startswith('('): 
            if not a[0].startswith('('): return None
            t=split(ty[1:-1]); v=split(a[0][1:-1])
            return (list(zip(t,v)),'tuple') if len(t)==len(v) else None
        return [(ty,a[0])],'cell'
    return None
lits=[]
for L in byfile.values():
    for x in L:
        x.lits=[]
        for m in re.finditer(r'rt\\.Func\\.of\\(',x.t):
            if dead_at(x,m.start()): continue
            l=Lit(); l.fn=x; l.a=m.start(); l.e=x.pairs[m.end()-1]+1; g=split(x.t[m.end():l.e-1]); l.num=int(g[0]) if len(g)==2 and g[0].isdigit() else None
            l.env=env_parts(g[1]) if len(g)==2 else None; l.sig=None; l.var=None; l.ok=True; l.why=''; l.tgt=None
            x.lits.append(l); lits.append(l)
def innermost_lit(x,p): 
    r=None
    for l in x.lits:
        if l.a<p<l.e and (r is None or l.a>r.a): r=l
    return r
# variables that hold a callback
def uses(x,v,a,b):
    return [m.start() for m in re.finditer(ident(v),x.t[a:b]) for _ in (0,) if not dead_at(x,a+m.start())] and [a+m.start() for m in re.finditer(ident(v),x.t[a:b]) if not dead_at(x,a+m.start())]
def mkvar(x,name,kind,a,b):
    v=Var(); v.fn=x; v.tx=name+('.get()' if 'slot' in kind else ''); v.name=name; v.kind=kind; v.uses=[]; v.sig=None; v.ok=True; v.why=''; v.lit=None; v.a=a; v.b=b; x.vars.append(v); return v
def bad(o,w):
    if o.ok: o.ok=False; o.why=w; return True
for L in byfile.values():
    for x in L:
        x.vars=[]; x.pv={}; x.ev={}
        for i,(n,t,q) in enumerate(x.params):
            if t=='rt.Func': x.pv[i]=mkvar(x,n,'param',x.bo,x.be)
        # captured values
        x.unpack=None; p0=x.params[0][0:2] if x.params else None
        eu=uses(x,'env',x.bo,x.be) if p0==('env','u32') else []; body=x.t
        if p0==('env','u32'):
            if not eu: x.unpack=('none',[],None)
            elif len(eu)==1:
                l0=x.t.rfind('\\n',0,eu[0])+1; l1=x.t.index('\\n',eu[0])+1; line=x.t[l0:l1].strip()
                m=re.fullmatch(r'let \\(([^()]*)\\) = \\(rt\\.Ptr<\\((.*)\\)> \\{ h: env \\}\\)\\.get\\(\\)',line)
                if m and len(split(m[1]))==len(split(m[2])): x.unpack=('tuple',list(zip(split(m[1]),split(m[2]))),(l0,l1))
                m=re.fullmatch(r'let ('+NAME+r') = \\(rt\\.Ptr<(.*)> \\{ h: env \\}\\)\\.get\\(\\)',line)
                if m: x.unpack=('cell',[(m[1],m[2])],(l0,l1))
                m=re.fullmatch(r'let ('+NAME+r') = ([\\w.]+(?:<.*>)?) \\{ h: env \\}',line)
                if m: x.unpack=('handle',[(m[1],m[2])],(l0,l1))
        elif p0 and p0[0]=='captured':
            cu=uses(x,'captured',x.bo,x.be)
            if len(cu)==1:
                l0=x.t.rfind('\\n',0,cu[0])+1; l1=x.t.index('\\n',cu[0])+1; line=x.t[l0:l1].strip()
                m=re.fullmatch(r'let \\(([^()]*)\\) = captured',line)
                if m and p0[1].startswith('('): x.unpack=('tuple',list(zip(split(m[1]),split(p0[1][1:-1]))),(l0,l1))
        if x.unpack:
            for k,(n,t) in enumerate(x.unpack[1]):
                if t=='rt.Func': x.ev[k]=mkvar(x,n,'env',x.unpack[2][1],x.be)
                elif t=='rt.Ptr<rt.Func>' or t=='rt.Func' and x.unpack[0]=='handle': x.ev[k]=mkvar(x,n,'eslot',x.unpack[2][1],x.be)
        for m in re.finditer(r'\\n[ ]*let ('+NAME+r') = rt\\.Ptr\\.(?:at|new)<rt\\.Func>\\((?:frame_\\.at(?: \\+ \\d+)?, )?rt\\.Func \\{\\}\\)(?=\\n)',x.t):
            v=mkvar(x,m[1],'slot',m.end(),scope_end(x,m.start()+1)); v.line=(m.start()+1,m.end()+1)
        # let x = rt.Func.of(...), alone on its line
        for l in x.lits:
            ls=x.t.rfind('\\n',0,l.a)+1; m=re.fullmatch(r'[ ]*let ('+NAME+r')(?:: rt\\.Func)? = ',x.t[ls:l.a])
            if m and x.t[l.e]=='\\n':
                e=scope_end(x,l.a); v=mkvar(x,m[1],'let',l.e,e); v.lit=l; l.var=v; v.line=(ls,l.e+1)
                if re.search(r'let (?:\\([^)=\\n]*)?'+ident(m[1]),x.t[l.e:e]): bad(v,'name made again'); 
                if re.search(ident(m[1])+r' = ',x.t[l.e:e]): bad(v,'assigned again')
# targets of the numbers
def sigparts(T):
    d=D[T]; return [a.split(': ',1)[1] for a in d['args'][1:]],d['ret']
def ctype(T): 
    a,r=sigparts(T); return '('+', '.join(a)+') -> '+(r or '()')
def target(T,num):
    """(fn, env given) or ('method', type, name) or ('text', body)"""
    b=D[T]['ids'].get(num)
    if b is None: return None
    n=len(D[T]['args'])-1; A=[f'a{i}' for i in range(n)]
    m=re.fullmatch(r'([\\w.#]+)\\((.*)\\)',b,re.S)
    if m and m[1] in fns:
        g=split(m[2])
        if g and 'f.env()' in g[0] and g[1:]==A: return ('fn',fns[m[1]])
        if g==A: return ('plain',m[1])
    m=re.fullmatch(r'\\(([\\w.]+(?:<.*>)?) \\{ h: f\\.env\\(\\) \\}\\)\\.([\\w#]+)\\((.*)\\)',b)
    if m and split(m[3])==A: return ('method',m[2])
    m=re.fullmatch(r'rt\\.load<(.*)>\\(rt\\.addr\\(f\\.env\\(\\)\\)\\)\\.([\\w#]+)\\((.*)\\)',b)
    if m and split(m[3])==A: return ('method',m[2],m[1])
    if 'f.env()' not in b and not b.startswith('?'): return ('text',b)
    return None
# what happens to each variable
def resolve(x,o,p):
    """the parameter that the argument at p of the call at o becomes: [(fn, index)]"""
    ar=args_of(x,o); i=next((i for i,(a,q) in enumerate(ar) if q<=p<q+len(a)),None)
    m=re.search(r'((?:[\\w#]+\\.)*[\\w#]+)$',x.t[:o]); 
    if not m or i is None: return None
    full=x.t[m.start()-1:m.start()] not in ('.',)
    if full and m[1] in fns: return [(fns[m[1]],i)],ar[i]
    n=m[1].rsplit('.',1)[-1]
    if not full or '.' in m[1]:
        c=[(g,i+1) for g in meth.get(n,[]) if len(g.params)==len(ar)+1 and g.params[i+1][1]=='rt.Func']
        if c: return c,ar[i]
    return None
gcall=re.compile(r'gen\\.(call\\w*)\\($')
for L in byfile.values():
    for x in L:
        for v in x.vars:
            for p in uses(x,v.name,v.a,v.b):
                e=p+len(v.name); l=innermost_lit(x,p)
                if v.lit is l and l is not None: continue
                if l is not None:
                    k=next((k for k,(t,w) in enumerate(l.env[0]) if w==v.name and (t=='rt.Func' if 'slot' not in v.kind else t in('rt.Ptr<rt.Func>',None))),None) if l.env else None
                    v.uses.append(('capture',l,k) if k is not None else ('other','in the captured values',p)); continue
                if 'slot' in v.kind and x.t[e:e+6]!='.get()': v.uses.append(('other','slot',p)); continue
                if gcall.search(x.t[:p]):
                    T=gcall.search(x.t[:p])[1]; o=inner(x,p); a=args_of(x,o); v.uses.append(('call',T,p,o)); v.sig=T; continue
                o=inner(x,p)
                r=resolve(x,o,p) if o is not None and x.t[o]=='(' else None
                if r and r[1][0]==v.tx: v.uses.append(('pass',r[0],p)); continue
                v.uses.append(('other',x.t[x.t.rfind('\\n',0,p)+1:x.t.index('\\n',p)].strip()[:120],p))
        for l in x.lits:
            if l.var: continue
            o=inner(x,l.a); r=resolve(x,o,l.a) if o is not None and x.t[o]=='(' else None
            pre=gcall.search(x.t[:l.a])
            if pre: l.sig=pre[1]; l.ctx=('call',pre[1],l.a,o)
            elif r and r[1][1]==l.a and r[1][0]==x.t[l.a:l.e]: l.ctx=('pass',r[0],l.a)
            else: l.ctx=('other',x.t[x.t.rfind('\\n',0,l.a)+1:l.a].strip()[:60])
def findvar(x,name,p):
    c=[v for v in x.vars if v.name==name and v.a<=p<=v.b]; return max(c,key=lambda v:v.a) if c else None
# a number names functions of the function it is written in, so few are possible
bynum=collections.defaultdict(list)
for T_,d_ in D.items():
    for i_ in d_['ids']:
        t_=target(T_,i_)
        if t_ and t_[0]=='fn' and t_[1].unpack: bynum[i_].append((T_,t_[1]))
def outer(n): return re.sub(r'_with\\d+_\\d+','',re.sub(r'_(?:f|go)\\d+$|_direct$','',n)).replace('.','_').replace('r#','')
def within(l,g): return g.ns==l.fn.ns and (not re.search(r'_(?:f|go)\\d+$|_direct$',g.short) or (outer(l.fn.short)+'_').startswith(outer(g.short)+'_'))
def shape_fits(l,g):
    if g.unpack is None or l.env is None: return True
    return g.unpack[0]=='none' or g.unpack[0]==l.env[1] and (l.env[1]=='handle' or [t for t,_ in l.env[0]]==[t for _,t in g.unpack[1]])
def guess(l):
    if l.num is None or l.env is None: return None
    c=[(T_,g) for T_,g in bynum[l.num] if g.ns==l.fn.ns and shape_fits(l,g)]
    for near in (lambda g:within(l,g), lambda g:g.file==l.fn.file, lambda g:True):
        s={T_ for T_,g in c if near(g)}
        if s:
            l.near=any(within(l,g) for _,g in c); return min(s) if len(s)==1 else None
    return None
def maybe(l,g):
    """a literal whose signature isn't known may mean this function"""
    return not l.sig and g.ns==l.fn.ns and shape_fits(l,g)
P_=lambda g,i:g.pv.get(i)
# signatures travel from the calls to the parameters that are passed on
ch=True
while ch:
    ch=False
    for L in byfile.values():
        for x in L:
            for v in x.vars:
                if v.sig: continue
                for u in v.uses:
                    if u[0]=='pass':
                        s=next((P_(g,i).sig for g,i in u[1] if P_(g,i) and P_(g,i).sig),None)
                    elif u[0]=='capture':
                        s=None
                        if u[1].tgt and u[1].tgt[0]=='fn' and u[1].tgt[1].unpack: w=u[1].tgt[1].ev.get(u[2]); s=w and w.sig
                    else: s=None
                    if s: v.sig=s; ch=True; break
            for l in x.lits:
                if not l.sig:
                    if l.var: l.sig=l.var.sig
                    elif l.ctx[0]=='pass': l.sig=next((P_(g,i).sig for g,i in l.ctx[1] if P_(g,i) and P_(g,i).sig),None)
                if not l.sig and not l.var:
                    m=re.search(r'(?<![\\w.#])('+NAME+r')\\.set\\($',x.t[max(0,l.a-60):l.a]); w=m and findvar(x,m[1],l.a)
                    if w and w.kind=='slot': l.sig=w.sig; l.slot=w
                if l.sig and l.tgt is None and l.num is not None:
                    l.tgt=target(l.sig,l.num) or ('none',); ch=True
for l in lits:
    if not l.sig:
        l.sig=guess(l)
        if l.sig: l.tgt=target(l.sig,l.num) or ('none',); l.guessed=True
CONST=re.compile(r'-?\\d[\\w.]*|"[^"]*"|true|false|rt\\.text\\("[^"]*"\\)|[\\w.]+ \\{\\}|(?:[a-z]\\w*\\.)+[A-Z]\\w*')
def changes(x,n,a,b):
    t=x.t[a:b]; w=ident(n)
    return bool(re.search(w+r'\\s*(?:[-+*/|&%]|<<|>>)?=(?!=)',t) or re.search(r'let '+w+r'\\s*[:=]',t) or re.search(r'let \\([^=\\n]*'+w+r'[^=\\n]*\\) =',t) or re.search(r'for [^\\n]*'+w+r'[^\\n]* in ',t) or re.search(r'\\.(?:Some|Ok)\\([^=\\n]*'+w+r'[^=\\n]*\\)',t) )
CONSTS=CONST
# the targets' values must match what the literal packs
def fits(l):
    if l.sig is None: return 'signature unknown'
    if l.num is None or l.env is None: return 'packed in another way'
    k=l.tgt[0]
    if k=='none': return 'case of another shape'
    if k in('plain','text'): return None
    if k=='method': return None if l.env[1]==('cell' if len(l.tgt)>2 else 'handle') and (len(l.tgt)<3 or l.env[0][0][0]==l.tgt[2]) else 'method of something else'
    g=l.tgt[1]
    if g.dup: return 'two functions of this name'
    if KEEP.search(g.file) : return 'function in a package that others rewrite'
    if not g.unpack: return 'unpacked in another way'
    if g.unpack[0]=='none': return None
    if g.unpack[0]!=l.env[1]: return f'packed as {l.env[1]}, unpacked as {g.unpack[0]}'
    if l.env[1]=='tuple' and [t for t,_ in l.env[0]]!=[t for _,t in g.unpack[1]]: return 'types differ'
    own=[n for n,_ in g.unpack[1] if n!='_']
    if set(own)&{n for n,_,_ in g.params[1:]}: return 'parameter and captured value share a name'
    return None
for l in lits:
    w=fits(l)
    if not w and l.tgt[0] in('fn','method'):
        own=l.tgt[1].unpack[1] if l.tgt[0]=='fn' else [('x','')]
        for (n,_),(_,v) in zip(own,l.env[0]) if l.tgt[0]=='method' or l.tgt[1].unpack[0]!='none' else ():
            if n=='_' or CONST.fullmatch(v): continue
            if not re.fullmatch(NAME,v): w='captured value is an expression' if not re.fullmatch(NAME+r'(?:\\.\\w+\\(\\))+',v) or l.var else None
            elif l.var and changes(l.fn,v,l.e,l.var.b): w='captured name changes later'
            if w: whyx.append((w,l.fn.name,v)); break
    if w: bad(l,w)
# parameters that callers of kept packages use, and what is kept, spoil a closure
for L in byfile.values():
    for x in L:
        for i,v in x.pv.items():
            if KEEP.search(x.file) or x.name in KEEPFN: bad(v,'package that others rewrite')
            if x.name.endswith('defer_call'): bad(v,'deferred')
            if not v.sig: bad(v,'signature unknown')
        for v in x.vars:
            if 'slot' in v.kind: bad(v,'slot')
            if any(x.name.startswith(q.split(':')[0]) and v.name==q.split(':')[1] for q in KEEPV): bad(v,'asked to keep')
            if v.kind!='let' and any(u[0]=='other' for u in v.uses): bad(v,'kept: '+next(u[1] for u in v.uses if u[0]=='other'))
            if v.kind=='env' and KEEP.search(x.file): bad(v,'package that others rewrite')
            if v.kind!='let' and len({u[1] for u in v.uses if u[0]=='call'})>1: bad(v,'two signatures')
FACT=re.compile(r'\\{\\n(?:\\s*//[^\\n]*\\n)*\\s*(?:return )?rt\\.Func\\.of\\([^\\n]*\\)\\n\\}')
def factory(e):
    m=re.match(r'((?:[\\w#]+\\.)*[\\w#]+)\\(',e)
    if not m: return None
    g=fns.get(m[1]) or next(iter([q for q in meth.get(m[1].rsplit('.',1)[-1],[])]),None)
    return g if g and g.ret=='rt.Func' and FACT.fullmatch(g.t[g.bo:g.be+1]) else None
want=collections.defaultdict(list)
for L in byfile.values():
    for x in L:
        for i,v in x.pv.items(): want[x.short.rsplit('.',1)[-1]].append(x)
given=[]
for L in byfile.values():
    for x in L:
        for m in re.finditer(r'([\\w#]+)\\(',x.t):
            if m[1] not in want or dead_at(x,m.start()) or m.end()-1==x.po: continue
            o=m.end()-1
            for a,q in args_of(x,o):
                r_=resolve(x,o,q)
                if not r_: continue
                tg=[(g,i) for g,i in r_[0] if P_(g,i)]
                if not tg: continue
                w=findvar(x,a.replace('.get()',''),q)
                if w and w.tx==a or a.startswith('rt.Func.of(') or a.startswith('{ ') and '=>' in a: continue
                if re.fullmatch(NAME+r'(?:\\.get\\(\\))?',a): given.append((x,tg,a,q,'name')); continue
                ls=x.t.rfind('\\n',0,q)+1; pre=x.t[ls:q]
                if factory(a) and re.match(r'\\s*(?!\\}|else|while)[\\w({]',pre) and not innermost_lit(x,q): given.append((x,tg,a,q,'hoist')); continue
                for g,i in tg: bad(P_(g,i),'given a computed value: '+a[:60])
# a function whose address is taken as a value by dispatch (methods of interfaces) keeps its type
for l in lits:
    if l.tgt and l.tgt[0]=='plain' and l.tgt[1] in fns:
        for v in fns[l.tgt[1]].pv.values(): bad(v,'named function behind a number')
for T_,d_ in D.items():
    if not any(a.endswith(': rt.Func') for a in d_['args'][1:]): continue
    for i_ in d_['ids']:
        t_=target(T_,i_)
        for g in ([t_[1]] if t_ and t_[0]=='fn' else [fns[t_[1]]] if t_ and t_[0]=='plain' and t_[1] in fns else meth.get(t_[1],[]) if t_ and t_[0]=='method' else []):
            for v in g.pv.values(): bad(v,'given by a table')
gt=open(CB).read()
for g in 'call','method','start','test','tests':
    q=f'compiler/gen/{g}.blood'
    if not os.path.exists(q): continue
    s=open(q).read()
    for m in re.finditer(r'((?:[\\w#]+\\.)*[\\w#]+)\\(',s):
        n=m[1]
        for x in ([fns[n]] if n in fns else [g_ for g_ in meth.get(n.rsplit('.',1)[-1],[])] if '}).' in s[max(0,m.start()-4):m.end()] or s[m.start()-1]=='.' else []):
            if x.unpack and x.params[0][1]=='u32' or x.params and x.params[0][0]=='captured': continue
            for v in x.pv.values(): bad(v,'called by '+g+'.blood')
ch=True
while ch:
    ch=False
    for L in byfile.values():
        for x in L:
            for v in x.vars:
                if not v.ok or v.kind=='let': continue
                for u in v.uses:
                    w=None
                    if u[0]=='pass':
                        for g,i in u[1]:
                            if not P_(g,i) or not P_(g,i).ok: w='passed to '+g.name+(': '+P_(g,i).why if P_(g,i) else '')
                    elif u[0]=='capture':
                        l=u[1]
                        if not l.ok: w='captured, '+l.why
                        elif l.var and not l.var.ok: w='captured by one that is '+l.var.why
                        elif l.tgt[0]=='fn' and l.tgt[1].unpack[0]!='none' and not l.tgt[1].ev[u[2]].ok: w='captured, then '+l.tgt[1].ev[u[2]].why
                        elif l.var and any(q[0]=='other' or q[0]=='pass' and any(not P_(g,i) or not P_(g,i).ok for g,i in q[1]) or q[0]=='capture' for q in l.var.uses): w='captured by one that is kept'
                        elif not l.var and (l.ctx[0]=='other' or l.ctx[0]=='pass' and any(not P_(g,i) or not P_(g,i).ok for g,i in l.ctx[1])): w='captured by one that is kept'
                    if w: ch|=bool(bad(v,w)); break
# methods of one name are one case: all or none
ch=False
def stats():
    c=collections.Counter(); 
    for L in byfile.values():
        for x in L:
            for v in x.vars: c[(v.kind,v.ok)]+=1
    print(c); print('literals',collections.Counter(l.ok for l in lits),'direct',collections.Counter((l.ctx[0] if not l.var else 'let') for l in lits))
    w=collections.Counter(re.sub(r':.*','',l.why) for l in lits if not l.ok); print(w.most_common(20))
    w=collections.Counter(re.sub(r'(passed to|captured, then|captured by one).*?(kept|package|$)',r'\\1..\\2',v.why)[:70] for L in byfile.values() for x in L for v in x.vars if not v.ok and v.kind!='let'); print(w.most_common(60))
if 'dry' in sys.argv: stats(); sys.exit()
if 'dry2' in sys.argv:
    stats()
    for L in byfile.values():
        for x in L:
            for v in x.vars:
                if v.kind!='let' and v.why=='signature unknown': print('U',x.name,v.name,v.kind,[u[0]+':'+(u[1][0][0].name if u[0]=='pass' else str(u[1]) if u[0]!='capture' else u[1].why+' '+str(u[1].num)) for u in v.uses][:4])
    c=collections.Counter()
    for l in lits:
        if not l.var and l.ctx[0]=='other' and 'defer_call' not in l.ctx[1] and not KEEP.search(l.fn.file):
            k=re.sub(r'\\b\\w+\\.set\\($','X.set(',l.ctx[1]); k=re.sub(r'let \\w+ = ','let X = ',k); c[k]+=1
    for k,n in c.most_common(40): print(n,k)
    sys.exit()
# ---- the edits
def P_ok(g,i): v=P_(g,i); return bool(v and v.ok)
def alle(u): return all(P_ok(g,i) for g,i in u[1])
def lit_live(l):
    """the places where this literal becomes a closure or a direct call"""
    if not l.ok: return []
    if l.var:
        if not l.var.ok: return []
        return [u for u in l.var.uses if u[0]=='call' or u[0]=='pass' and alle(u) or u[0]=='capture' and u[1] in LIVE and not letkept(u[1]) and u[1].tgt[0]=='fn' and (u[1].tgt[1].unpack[0]=='none' or u[1].tgt[1].ev[u[2]].ok)]
    return [l.ctx] if l.ctx[0]=='call' or l.ctx[0]=='pass' and alle(l.ctx) else []
def letkept(l): return l.var is not None and (not l.var.ok or len(lit_live(l))<len(l.var.uses))
LIVE=set()
while True:
    n=len(LIVE)
    for l in lits:
        if l not in LIVE and lit_live(l): LIVE.add(l)
    if n==len(LIVE): break
conv={}   # function -> its literals that go
for l in LIVE:
    if l.tgt[0]=='fn': conv.setdefault(l.tgt[1].name,[]).append(l)
ONLY=next((int(a[2:]) for a in sys.argv if a.startswith('n=')),None)
RX=[]; RN=collections.Counter(); need=set()  # functions whose old form stays
open_nums=collections.Counter(l.num for l in lits if l not in LIVE and not (l.tgt and l.tgt[0]!='none'))
direct=collections.Counter(re.findall(r'[\\w#]+',''.join(src.values())))
casenum=collections.defaultdict(set)
for T,d in D.items():
    for i in d['ids']:
        t=target(T,i)
        if t and t[0]=='fn': casenum[t[1].name].add((T,i))
for g in conv:
    x=fns[g]; mine=[l for l in lits if l.tgt and l.tgt[0]=='fn' and l.tgt[1] is x]
    if any(l not in LIVE or letkept(l) for l in mine): need.add(g); RN['own literal stays: '+str([(l.why, l.ctx if not l.var else l.var.uses and [u[0] for u in l.var.uses]) for l in mine if l not in LIVE or letkept(l)])[:0]]+=1
    env_=[l.env for l in mine]
    for l in lits:
        if l in LIVE or l.tgt and l.tgt[0]!='none': continue
        if any(i==l.num for _,i in casenum[g]) and maybe(l,x):
            # the same number of another table: other values mean another function
            a=l.env and l.env[0]; b=mine[0].env and mine[0].env[0]
            if a and b and a[0][0] and b[0][0] and [t for t,_ in a]!=[t for t,_ in b]: continue
            if l.env and mine[0].env and l.env[1]!=mine[0].env[1]: continue
            RN['unresolved']+=g not in need; need.add(g); RX.append((g,l.fn.name,l.num))
    n=x.short.rsplit('.',1)[-1]
    if direct[n]>1: RN['name']+=g not in need; need.add(g); RX.append((g,n))  # called by name as well
newname={}; taken=set()
def free(n): return words[n.replace('r#','')]==0 and n not in taken
for g,ls in conv.items():
    x=fns[g]; base=re.sub(r'_f\\d+$','',x.short); hint=None
    l=min(ls,key=lambda l:(l.fn.file,l.fn.a,l.a))
    if l.var: hint=l.var.name
    elif l.ctx[0]=='pass': h=l.ctx[1][0]; hint=h[0].params[h[1]][0]
    hint=(hint or 'step').replace('r#','').strip('_')
    if re.fullmatch(r't\\d+|p\\d+|f|fn',hint): hint='test' if D[l.sig]['ret']=='bool' else 'step' if not D[l.sig]['ret'] else 'of'
    if not re.search(r'_f\\d+$',x.short): c=x.short if g not in need else x.short+'_direct'
    else:
        c=f'{base}_{hint}'; k=2
        while not free(c) and k<4: c=f'{base}_{hint}{k}'; k+=1
        if not free(c): c=x.short if g not in need else x.short+'_direct'
    taken.add(c); newname[g]=c
def argn(g,l,vals):
    n=len(sigparts(l.sig)[0]); ps=[p[0].replace('mut ','') for p in g.params[1:]] if g else []
    if len(ps)!=n: ps=DEF(l.sig)
    used=set(re.findall(NAME,' '.join(vals))); out=[]
    for p in ps:
        if p in('_',) or re.fullmatch(r'p\\d+_|_\\w*',p): p='_'+p.strip('_') if False else {0:'a',1:'b',2:'d',3:'e',4:'h',5:'k'}[len(out)]
        while p in used or p in out: p=p+'_'
        out.append(p)
    return out
HINT=[('types.Type','t'),('rt.Str','s'),('rt.Iface','n'),('types.ClassSymPtr','cls'),('types.FunSymPtr','f'),('types.VarSymPtr','v'),('i64','i'),('bool','on'),('syntax.Expr','e'),('codegen.LabelPtr','l'),('rt.Slice','items'),('syntax.Pos','p')]
def DEF(T):
    out=[]
    for i,t in enumerate(sigparts(T)[0]):
        h=next((h for a,h in HINT if t.startswith(a)),'x'); k=2; q=h
        while q in out: q=f'{h}{k}'; k+=1
        out.append(q)
    return out
def lam(ps,call): return f'{{ {", ".join(ps)} => {call} }}' if ps else f'{{ => {call} }}'
def wrapper(T,v):
    ps=DEF(T); ps=[p+'_' if p==v else p for p in ps]; return lam(ps,f'gen.{T}('+', '.join([v]+ps)+')')
def values(l):
    """the values the function gets, as text at the place of the literal"""
    g=l.tgt[1]; x=l.fn; r=[]
    if g.unpack[0]=='none': return r
    for k,((n,t),(_,v)) in enumerate(zip(g.unpack[1],l.env[0])):
        if n=='_': continue
        if t=='rt.Func' and g.ev[k].ok:
            w=findvar(x,v,l.a)
            if v=='rt.Func {}' or not w: r.append(wrapper(g.ev[k].sig,v)); continue
            if w.kind=='let': r.append(closure(w.lit) if w.lit in LIVE else wrapper(g.ev[k].sig,v))
            else: r.append(v if w.ok and active(w) else wrapper(g.ev[k].sig,v))
        else: r.append(v)
    return r
def active(v): return v.ok and (v.kind=='param' or v.kind=='env' and v.fn.name in conv)
again={}
def call_text(l,ps):
    k=l.tgt[0]
    if k=='fn':
        g=l.tgt[1]; vs=values(l); nm=newname[g.name]
        if INSIDE is g and ps is not None and not DIRECT: again[g.name]=nm+'_again'; nm+='_again'
        return f'{g.ns}.{nm}',vs
    if k=='plain': return l.tgt[1],[]
    if k=='method': return f'{l.env[0][0][1]}.{l.tgt[1]}',[]
    return None,[]
INSIDE=None; DIRECT=False
def closure(l):
    global DIRECT
    DIRECT=False; f,vs=call_text(l,[])
    if f is None:
        ps=DEF(l.sig); return lam(ps,re.sub(r'\\ba(\\d+)\\b',lambda m:ps[int(m[1])],l.tgt[1]))
    ps=argn(l.tgt[1] if l.tgt[0]=='fn' else None,l,vs+([l.env[0][0][1]] if l.tgt[0]=='method' else [])); return lam(ps,f+'('+', '.join(vs+ps)+')')
edits=collections.defaultdict(list); stat=collections.Counter()
def direct_call(x,l,p,o):
    """gen.call_T(l, args) at p, whose bracket is at o"""
    global DIRECT
    a=args_of(x,o); st=x.t.rfind('gen.',0,o); rest=a[1:]
    en=rest[0][1] if rest else x.pairs[o]
    if l.tgt[0]=='text':
        ar=[t for t,_ in rest]; return (st,x.pairs[o]+1,re.sub(r'\\ba(\\d+)\\b',lambda m:ar[int(m[1])],l.tgt[1])) if all(re.fullmatch(NAME,t) for t in ar) else None
    DIRECT=True; f,vs=call_text(l,None); DIRECT=False
    return (st,en,f+'('+', '.join(vs)+(', ' if vs and rest else ''))
gone=set(); HN=set()
for L in byfile.values():
    for x in L:
        INSIDE=x; E=edits[x.name]
        for i,v in x.pv.items():
            if v.ok: q=x.params[i][2]; E.append((q,q+len(v.name)+len(': rt.Func'),f'{v.name}: {ctype(v.sig)}')); stat['parameters']+=1
        for v in x.vars:
            for u in v.uses:
                if v.kind=='let':
                    if v.lit not in LIVE: 
                        if u[0]=='pass' and alle(u): E.append((u[2],u[2]+len(v.tx),wrapper(P_(*u[1][0]).sig,v.tx))); stat['wrapped']+=1
                        continue
                    if u[0]=='call': 
                        d=direct_call(x,v.lit,u[2],u[3])
                        if d: E.append(d); stat['called directly']+=1
                    elif u[0]=='pass' and alle(u): E.append((u[2],u[2]+len(v.name),closure(v.lit))); stat['closures']+=1
                elif active(v):
                    if u[0]=='call':
                        a=args_of(x,u[3]); st=x.t.rfind('gen.',0,u[3]); en=a[1][1] if len(a)>1 else x.pairs[u[3]]; E.append((st,en,v.name+'('))
                elif u[0]=='pass' and alle(u): E.append((u[2],u[2]+len(v.tx),wrapper(P_(*u[1][0]).sig,v.tx))); stat['wrapped']+=1
            if v.kind=='let' and v.lit in LIVE and not letkept(v.lit): E.append((v.line[0],v.line[1],''))
        for l in x.lits:
            if l.var: continue
            if l in LIVE:
                if l.ctx[0]=='call':
                    d=direct_call(x,l,l.a,l.ctx[3])
                    if d: E.append(d); stat['called directly']+=1
                else: E.append((l.a,l.e,closure(l))); stat['closures']+=1
            elif l.ctx[0]=='pass' and alle(l.ctx):  # a number for a parameter that is a closure now: make it first
                T=P_(*l.ctx[1][0]).sig; ls=x.t.rfind('\\n',0,l.a)+1; ind=re.match(' *',x.t[ls:])[0]
                l.hoist=True; vn='made'
                while re.search(ident(vn),x.t) or (x.name,vn) in HN: vn+='_'
                HN.add((x.name,vn)); E.append((ls,ls,f'{ind}let {vn} = {x.t[l.a:l.e]}\\n')); E.append((l.a,l.e,wrapper(T,vn))); stat['made first']+=1; print('look:',x.name,l.why)
        # another value for a closure parameter: anything that isn't a variable or a literal
for g in conv:
    x=fns[g]; E=edits[g]; nm=newname[g]; k,own,line=x.unpack
    ps=[f'{n}: {ctype(x.ev[i].sig) if t=="rt.Func" and x.ev[i].ok else t}' for i,(n,t) in enumerate(own) if n!='_']
    E.append((x.nspan[0],x.nspan[1],nm)); p0=x.params[0]; en=x.params[1][2] if len(x.params)>1 else x.pc
    E.append((p0[2],en,', '.join(ps)+(', ' if ps and len(x.params)>1 else '')))
    if line: E.append((line[0],line[1],''))
    extra=''
    rest=[(n.replace('mut ',''),t) for n,t,_ in x.params[1:]]; r=f' -> {x.ret}' if x.ret else ''; at=''.join(re.findall(r'(?m)^@\\w+(?:\\([^)\\n]*\\))?\\n',x.t[:x.nspan[0]]))
    if g in again:
        extra+=f'\\n/// The same, for the closures in it: Blood refuses one that calls the function around it.\\npub fn {nm}_again('+', '.join(ps+[f'{n}: {t}' for n,t in rest])+f'){r} needs {{ rt.Go }} {{ {x.ns}.{nm}('+', '.join([n for n,_ in own if n!='_']+[n for n,_ in rest])+') }\\n'
    if g in need:
        vals=[wrapper(x.ev[i].sig,n) if t=='rt.Func' and x.ev[i].ok else n for i,(n,t) in enumerate(own) if n!='_']; ln=x.t[line[0]:line[1]] if line else ''
        extra+=f'\\npub fn {x.short}({p0[0]}: {p0[1]}'+''.join(f', {n}: {t}' for n,t in rest)+f'){r} needs {{ rt.Go }} {{\\n{ln}    {x.ns}.{nm}('+', '.join(vals+[n for n,_ in rest])+')\\n}\\n'
        stat['kept with a number too']+=1
    else: gone|=casenum[g]
    if extra: E.append((x.be+1,x.be+1,'\\n'+extra.rstrip('\\n')))
for x,tg,a,q,k in given:
    if not all(P_ok(g,i) for g,i in tg): continue
    T=P_(*tg[0]).sig; E=edits[x.name]
    if k=='name': E.append((q,q+len(a),wrapper(T,a))); stat['wrapped']+=1
    else:
        ls=x.t.rfind('\\n',0,q)+1; ind=re.match(' *',x.t[ls:])[0]; vn='made'
        while re.search(ident(vn),x.t) or (x.name,vn) in HN: vn+='_'
        HN.add((x.name,vn)); E.append((ls,ls,f'{ind}let {vn} = {a}\\n')); E.append((q,q+len(a),wrapper(T,vn))); stat['made first']+=1
stat['functions']=len(conv)
def apply(t,E):
    E=sorted(set(E)); out='';i=0; last=-1
    for a,b,n in E:
        if a<i: 
            if b<=i: continue  # inside something that is replaced as a whole
            raise Exception(('overlap',t[a-60:b+30],n))
        out+=t[i:a]+n; i=b
    return out+t[i:]
for f,L in byfile.items():
    s=src[f]; o=''; i=0
    for x in L:
        t=apply(x.t,edits.get(x.name,[])) if not x.dup or edits.get(x.name) and fns[x.name] is x else x.t
        m=re.search(r'\\n    let frame_ = rt\\.frame\\(\\d+\\)\\n    defer \\{ rt\\.unframe\\(frame_\\) \\}(?=\\n)',t)
        if m and t!=x.t and len(re.findall(r'\\bframe_\\b',t))==2: t=t[:m.start()]+t[m.end():]; stat['empty frames']+=1
        o+=s[i:x.a]+t; i=x.e
    o+=s[i:]
    if o!=s: open(f,'w').write(o)
c=open(CB).read()
for T,i in gone:
    def cut(m): return ''
    h=re.search(r'(?m)^pub fn '+T+r'\\(.*\\{\\n(?:.*\\n)*?\\}\\n',c); b=re.sub(r'(?m)^        '+str(i)+r'(?: if compiler\\.TESTS)? => \\{.*\\}\\n','',h[0]); c=c[:h.start()]+b+c[h.end():]
    c=re.sub(r'(?m)^(?:@\\w+(?:\\([^)\\n]*\\))?\\n)*priv fn '+T+'_case'+str(i)+r'\\([^\\n]*\\n\\n?','',c)
# tables that nobody calls any more
al=''.join(open(f).read() for f in fs)+''.join(open('compiler/gen/'+q).read() for q in os.listdir('compiler/gen') if q.endswith('.blood') and q!='call.blood' and not q.startswith(('data','text')))
called=set(re.findall(r'\\bcall\\w*',al)); n0=len(D); k=0
for T in D:
    if T in called or len(re.findall(r'\\b'+T+r'\\b',c))>1: continue
    c=re.sub(r'(?m)^(?:///.*\\n)*(?:@\\w+(?:\\([^)\\n]*\\))?\\n)*pub fn '+T+r'\\(.*\\{\\n(?:.*\\n)*?\\}\\n\\n?','',c); c=re.sub(r'(?m)^(?:@\\w+(?:\\([^)\\n]*\\))?\\n)*priv fn '+T+r'_case\\d+\\([^\\n]*\\n\\n?','',c); k+=1
open(CB,'w').write(c)
print(RN,RX[::25]); print([(l.fn.name,l.num) for l in lits if l.tgt and l.tgt[0]=='none' or l.num is None][:20]); print('UNKNOWN',[(l.fn.name,l.num,l.sig) for l in lits if not l.tgt and 'test' not in l.fn.file and not KEEP.search(l.fn.file)]); print('RISK',[(g,l.fn.name,l.num,l.sig) for g in conv if g not in need for l in lits if l not in LIVE and getattr(l,'guessed',0) and not l.near and l.tgt[1] is not fns[g] and any(i==l.num for _,i in casenum[g]) and g.rsplit('.',1)[0]==l.fn.ns and shape_fits(l,fns[g])]); print(sum(1 for l in lits if not l.tgt),'literals without a target; ',dict(stat),'cases gone',len(gone),'tables gone',k,'again',len(again))
'''
FILES['cbpre'] = '''\
"""cbpre.py: before cbs.py. Copies of a function for one callback become calls of the one function, values packed for a closure
become its captures, and a slot that holds one callback (so that it can call itself) goes."""
import sys,os
P=os.path.dirname(os.path.abspath(__file__)); code=open(P+'/cbs.py').read()
front=code[:code.index("# the targets' values must match")]; exec(front,globals())
exec(code[code.index('HINT=[('):code.index('def lam(ps,call)')],globals())
E_=collections.defaultdict(list); why2=collections.Counter(); done=collections.Counter()
def ed(x,a,b,t): E_[x.name].append((a,b,t))
def uses_of(short): return words[short.rsplit('.',1)[-1].replace('r#','')]
gentext=''.join(open('compiler/gen/'+q).read() for q in os.listdir('compiler/gen') if q.endswith('.blood') and not q.startswith(('data','text')))
def write():
    for f,L in byfile.items():
        s=src[f]; o=''; i=0
        for x in L:
            t=x.t
            if fns[x.name] is x and E_.get(x.name):
                t='';j=0
                for a,b,n in sorted(set(E_[x.name])):
                    if b<=j and a<j: continue
                    assert a>=j,(x.name,n); t+=x.t[j:a]+n; j=b
                t+=x.t[j:]
            o+=s[i:x.a]+t; i=x.e
        o+=s[i:]
        if o!=s: open(f,'w').write(o)
STEP=sys.argv[1]
if STEP=='context':
    for L in byfile.values():
        for x in L:
            for m in re.finditer(r'\\{ let values_ = ',x.t):
                if dead_at(x,m.start()): continue
                e=x.pairs[m.start()]; b=x.t[m.end():e]
                k=b.find('; let context_ = ')
                if k<0 or '\\n' in b: why2['no context']+=1; continue
                V=b[:k]; r=b[k+17:]; q=re.fullmatch(r'(\\(.*?\\)|[\\w.#()]+); values_\\.(\\w+)\\(\\{ ([\\w, ]+) => ([\\w.#]+)\\(context_, ([\\w, ]+)\\) \\}\\) ',r)
                if not q or 'values_' in V: why2['another shape: '+r[:100]]+=1; continue
                g=fns.get(q[4])
                if not g or q[5]!=q[3] or not g.unpack or g.params[0][0]!='captured': why2['unpacked in another way '+q[4]]+=1; continue
                n=len(re.findall(re.escape(q[4])+r'\\(',''.join(src.values()))); 
                if n!=1 or uses_of(g.short)!=2 or re.search(re.escape(q[4])+r'\\b',gentext): why2['used elsewhere']+=1; continue
                if not q[1].startswith('('): why2['a tuple from elsewhere']+=1; continue
                vals=split(q[1][1:-1]); own=g.unpack[1]
                if len(vals)!=len(own) or not all(CONSTS.fullmatch(v) or re.fullmatch(NAME,v) for v in vals): why2['values '+q[1]]+=1; continue
                if {n for n,_ in own if n!='_'}&{p[0] for p in g.params[1:]}: why2['names']+=1; continue
                ps=split(q[3]); ps2=[p if p not in vals else p+'_' for p in ps]
                top=re.sub(r'\\([^()]*\\)','',V)
                while top!=re.sub(r'\\([^()]*\\)','',top): top=re.sub(r'\\([^()]*\\)','',top)
                if re.search(r' (?!\\{\\})',top) or V[0] in '!-{&*': V=f'({V})'
                keep=[(n,t,v) for (n,t),v in zip(own,vals) if n!='_']
                ed(x,m.start(),e+1,f'{V}.{q[2]}({{ {", ".join(ps2)} => {q[4]}({", ".join([v for *_,v in keep]+ps2)}) }})')
                ed(g,g.params[0][2],g.params[1][2],''.join(f'{n}: {t}, ' for n,t,_ in keep)); ed(g,*g.unpack[2],''); done['contexts']+=1
elif STEP=='copies':
    back={}
    for T,d in D.items():
        for i in d['ids']:
            t=target(T,i); 
            if t and t[0] in('fn','method'): back.setdefault(t[1].name if t[0]=='fn' else t[1],set()).add((T,i))
    tmp={}
    def dflt(r):
        one=lambda t:{'bool':'false','i64':'0i64','u32':'0u32','u64':'0u64'}.get(t) or t+' {}'
        return '' if not r else '; ('+(', '.join(one(t) for t in split(r[1:-1])) if r[0]=='(' else one(r))+')'
    copies=[x for x in fns.values() if re.search(r'_with\\d+_\\d+$',x.name)]; new={}
    def norm(t):
        t=re.sub(r'rt\\.Func\\.of\\(\\d+, ','rt.Func.of(#, ',re.sub(r'_with\\d+_\\d+_','_',t)); n={}; return re.sub(r'\\bt(\\d+)_',lambda m:n.setdefault(m[0],f't{len(n)}_'),t)
    for x in copies:
        t=re.sub(r'rt\\.Func\\.of\\(\\d+, ('+NAME+r')\\.env\\(\\)\\)\\.is_nil\\(\\)',r'\\1.is_nil()',x.t); ok=True
        cb=[p[0] for p in x.params if p[1]=='rt.Func']; T=None
        while True:
            m=re.search(r'\\{ (?:let \\w+: [^;]*?; )*(?:([\\w.#]+)\\(('+NAME+r')\\.env\\(\\)|\\(([\\w.]+) \\{ h: ('+NAME+r')\\.env\\(\\) \\}\\)\\.([\\w#]+)\\(|rt\\.load<([\\w.]+)>\\(rt\\.addr\\(('+NAME+r')\\.env\\(\\)\\)\\)\\.([\\w#]+)\\()',t)
            if not m: break
            pr,_=pairs(t); e=pr[m.start()]; body=t[m.start()+2:e]; v=m[2] or m[4] or m[7]; key=m[1] or m[5] or m[8]
            lets=dict(re.findall(r'let (t\\d+_): [^;]*? = (.*?);(?= )',body)); c=split(body[body.index('(',m.end()-1-m.start()-2 if m[5] or m[8] else body.index(m[1])):].rstrip()[1:-1])
            args=[lets.get(a,a) for a in (c[1:] if m[1] else c)]
            Ts={T_ for T_,i in back.get(key,()) if len(D[T_]['args'])==len(args)+1}
            if not Ts and v in cb:
                g=fns.get(m[1]) if m[1] else next((q for q in fns.values() if q.name==f'{m[3][:-3] if m[3].endswith("Ptr") else m[3]}Ptr.{m[5]}'),None)
                if g:
                    i=next(i for i,p in enumerate(x.params) if p[0]==v); num=None
                    for l in lits:
                        for u in ([l.ctx] if not l.var else l.var.uses):
                            if u[0]=='pass' and any(h is x and j==i for h,j in u[1]): num=l.num; site=l
                    if num is not None:
                        ty=tuple(p[1] for p in g.params[1:]); sg=(ty,g.ret); T_=tmp.setdefault(sg,[f'call_tmp{len(tmp)}',{}]); B=(f'{g.name}(f.env()' if m[1] else f'({m[3]} {{ h: f.env() }}).{m[5]}(')+(', ' if ty and m[1] else '')+', '.join(f'a{j}' for j in range(len(ty)))+')'
                        if T_[1].setdefault(num,B)==B: Ts={T_[0]}
                        else: why2['number taken twice in a new table']+=1
            if len(Ts)!=1 or v not in cb or any(re.search(r'\\bt\\d+_\\b',a) and a in lets for a in args): ok=False; why2[f'copy {x.name}: {key} {Ts}']+=1; break
            T=min(Ts); t=t[:m.start()]+f'gen.{T}('+', '.join([v]+args)+')'+t[e+1:]
        if not ok: continue
        if '.env()' in t: why2['copy still unpacks '+x.name]+=1; continue
        base=re.sub(r'_with\\d+_\\d+$','',x.name); sb=re.sub(r'_with\\d+_\\d+$','',x.short); t=t.replace(x.short,sb)
        new.setdefault(base,[]).append((x,norm(t),t))
    if tmp:
        s=open(CB).read()
        for (ty,ret),(T,ids) in tmp.items():
            s+=f'\\n@overflow(wrap)\\npub fn {T}(f: rt.Func'+''.join(f', a{i}: {y}' for i,y in enumerate(ty))+')'+(f' -> {ret}' if ret else '')+' needs { rt.Go } {\\n    match f.id() {\\n'+''.join(f'        {n} => {{ {b} }}\\n' for n,b in sorted(ids.items()))+f'        _ => {{ nil_call(){dflt(ret)} }}\\n    }}\\n}}\\n'
        open(CB,'w').write(s); done['new tables']=len(tmp)
    ren={}; drop=[]
    for base,L in new.items():
        old=fns.get(base); ref=norm(old.t) if old else None
        strip=lambda s:re.sub(r'(?m)^\\s*//[^\\n]*\\n','',s).strip()
        for x,n,t in L:
            if ref is None: ed(x,0,len(x.t),t); ref=n; ren[x.name]=base; done['renamed']+=1; continue
            if strip(n)==strip(ref): ed(x,0,len(x.t),''); ren[x.name]=base; done['copies gone']+=1
            else:
                import difflib; why2['differs from the base: '+x.name+' '+' | '.join(l[:150] for l in difflib.unified_diff(strip(ref).split('\\n'),strip(n).split('\\n'),lineterm='',n=0) if l[:3] not in('+++','---'))[:600]]+=1
    write()
    for f in fs:
        s=o=open(f).read()
        for a,b in ren.items(): s=re.sub(re.escape(a.rsplit('.',1)[1])+r'\\b',b.rsplit('.',1)[1],s)
        if s!=o: open(f,'w').write(s)
    E_.clear()
elif STEP=='slots':
    touched=set()
    class No(Exception): pass
    for l in lits:
        s=getattr(l,'slot',None); x=l.fn
        if not s or KEEP.search(x.file): 
            if re.search(r'\\.set\\($',x.t[max(0,l.a-6):l.a]): why2['a set of something else' if not s else 'package']+=1
            continue
        plan=[]; seen=set()
        try:
            if not l.sig: raise No('no signature')
            if l.tgt[0]!='fn': raise No('no function')
            G=l.tgt[1]; sets=re.findall(ident(s.name)+r'\\.set\\(',x.t[s.a:s.b])
            if len(sets)!=1: raise No('set more than once')
            ls=x.t.rfind('\\n',0,l.a)+1; end=x.pairs[x.t.index('(',x.t.index('.set',ls))]+1
            if not re.fullmatch(r' *'+re.escape(s.name)+r'\\.set\\(',x.t[ls:l.a]) or x.t[end]!='\\n' or scope_end(x,ls)!=s.b: raise No('set in another place')
            def sites(g): return [k for k in lits if k.tgt and k.tgt[0]=='fn' and k.tgt[1] is g]
            def pack(num,caps):
                if not caps: return f'rt.Func.of({num}, 0)'
                if len(caps)==1: return f'rt.Func.of({num}, rt.Ptr.new<{caps[0][0]}>({caps[0][1]}).h)'
                return f'rt.Func.of({num}, rt.Ptr.new<('+', '.join(t for t,_ in caps)+')>(('+', '.join(v for _,v in caps)+')).h)'
            def types(k):  # the values that a literal packs: (type, value, name in the function)
                g=k.tgt[1]
                if k.env is None or not g.unpack or g.unpack[0]!='none' and g.unpack[0]!=k.env[1]: raise No('packed in another way')
                if len(sites(g))!=1 or uses_of(g.short)!=1: raise No('made or used elsewhere')
                if KEEP.search(g.file) or g.dup: raise No('package')
                if g.unpack[0]=='none': return []
                return [(t or n[1],v,n[0]) for (t,v),n in zip(k.env[0],g.unpack[1])]
            def unpackline(caps,g):
                if not caps: return ''
                if len(caps)==1: return f'    let {caps[0][2]} = (rt.Ptr<{caps[0][0]}> {{ h: env }}).get()\\n'
                return '    let ('+', '.join(n for *_,n in caps)+') = (rt.Ptr<('+', '.join(t for t,*_ in caps)+')> { h: env }).get()\\n'
            Gv=types(l); slotk=[k for k,(t,v,n) in enumerate(Gv) if v==s.name]
            gcaps=[c for k,c in enumerate(Gv) if k not in slotk and c[2]!='_']
            for t,v,n in gcaps:
                if CONSTS.fullmatch(v): continue
                if not re.fullmatch(NAME,v): raise No('value is an expression: '+v)
                if changes(x,v,end,s.b): raise No('value changes later')
            if G in touched or x in touched: raise No('next round')
            def elim(X,v,known,fr):
                """v in X is the slot; known: the values of G in the names of X"""
                if X in seen and X is not x: raise No('visited twice')
                seen.add(X)
                for u in v.uses:
                    if u[0]=='call' or u[0]=='pass': plan.append((X,u[2],u[2]+len(v.tx),pack(l.num,known)))
                    elif u[0]=='capture':
                        k=u[1]
                        if k is l: continue
                        if not k.tgt or k.tgt[0]!='fn': raise No('captured by an unknown one')
                        H=k.tgt[1]
                        if X is x and k.var and any(k.var.name==val for _,val in known): raise No('two that make each other')
                        if H in touched: raise No('next round')
                        cs=types(k); own=[c for c in cs if c[1]!=v.name and c[2]!='_']; hv=next(H.ev[i] for i,c in enumerate(cs) if c[1]==v.name) if any(c[1]==v.name and c[2]!='_' for c in cs) else None
                        hk=[]
                        if hv:
                            for (t,val) in known:
                                if CONSTS.fullmatch(val): hk.append((t,val)); continue
                                c=next((c for c in own if c[1]==val),None)
                                if c and changes(H,c[2],H.unpack[2][1],H.be): raise No('value changes in the other')
                                if not c:
                                    n=val
                                    while re.search(ident(n),H.t): n+='_'
                                    c=(t,val,n); own.append(c)
                                    if k.var and changes(X,val,k.e,k.var.b): raise No('value changes later')
                                hk.append((t,c[2]))
                        plan.append((X,k.a,k.e,pack(k.num,[c[:2] for c in own]))); plan.append((H,H.unpack[2][0],H.unpack[2][1],unpackline(own,H)))
                        if hv: elim(H,hv,hk,None)
                    elif u[0]=='other' and X is x and ls<=u[2]<end: continue
                    else: raise No('used in another way: '+u[1])
            if any(u[0]!='capture' and u[2]<ls for u in s.uses if u[0]!='other'): raise No('read before it is set')
            elim(x,s,[(t,v) for t,v,_ in gcaps],None)
            plan.append((G,*G.unpack[2],unpackline(gcaps,G))) if G.unpack[2] else None
            for k in slotk:
                if Gv[k][2]!='_':
                    if any(changes(G,n,G.unpack[2][1],G.be) for *_,n in gcaps): raise No('value changes in itself')
                    seen.discard(G); elim(G,G.ev[k],[(t,n) for t,_,n in gcaps],None)
            plan.append((x,ls,end+1,'')); plan.append((x,*s.line,''))
        except No as e: why2[str(e)]+=1; continue
        if {p[0] for p in plan}&touched: why2['next round']+=1; continue
        # a literal that was packed here and has another edit inside it
        for p in plan: ed(*p); touched.add(p[0])
        done['slots']+=1
elif STEP=='factories':
    FACT=re.compile(r'\\{\\n(?:\\s*//[^\\n]*\\n)*\\s*(?:return )?rt\\.Func\\.of\\([^\\n]*\\)\\n\\}')
    ren=dict(a.split('=') for a in sys.argv[2:]); rm=[]
    for F in list(fns.values()):
        if F.ret!='rt.Func' or KEEP.search(F.file) or not FACT.fullmatch(F.t[F.bo:F.be+1]) or len(F.lits)!=1: continue
        l=F.lits[0]; T=l.sig; short=F.short.rsplit('.',1)[-1]
        if T and l.tgt and l.tgt[0]=='method' and l.env:
            G=Fn(); tys,ret=sigparts(T); G.short=G.name='*'; G.ret=ret; G.params=[('env','u32',0)]+[(n,t,0) for n,t in zip(DEF(T),tys)]; G.unpack=('m',[('m','',0)][:0],None); G.bo=0; v=l.env[0][0][1]
            G.t='{\\n    '+v+'.'+l.tgt[1]+'('+', '.join(p[0] for p in G.params[1:])+')\\n}'; G.be=len(G.t)-1; l.tgt=('fn',G); G.unpack=('none',[],None)
        if not T or not l.tgt or l.tgt[0]!='fn' or l.env is None: why2[f'{F.name}: no target']+=1; continue
        G=l.tgt[1]
        if len([k for k in lits if k.tgt and k.tgt[0]=='fn' and k.tgt[1] is G])!=1 or G.short!='*' and uses_of(G.short)!=1 or not G.unpack or G.unpack[0] not in('none',l.env[1]): why2[f'{F.name}: target used elsewhere or packed in another way']+=1; continue
        own=[] if G.unpack[0]=='none' else [(n,t,v) for (n,t),(_,v) in zip(G.unpack[1],l.env[0]) if n!='_']; ps=[p[0] for p in F.params]; bad_=None; new=[]; pre=''
        byv={v:n for n,_,v in own}
        for n,ty,v in own:
            if v not in ps:
                if CONSTS.fullmatch(v) or re.fullmatch(r'[\\w.()]+',v): pre+=f'    let {n} = {v}\\n'
                else: bad_='a value that is not a parameter: '+v
        for p,ty,_ in F.params: new.append(f'{byv.get(p,p)}: {ty}')
        gp=[(n,ty) for n,ty,_ in G.params[1:]]
        if {n for n,_ in gp}&{n.split(':')[0] for n in new}: bad_='names meet'
        eds=[]; n=0
        for x in fns.values():
            for m in re.finditer(r'(?<![\\w#])'+re.escape(short)+r'\\(',x.t):
                if dead_at(x,m.start()) or m.end()-1==x.po: continue
                q=re.search(r'((?:[\\w#]+(?:\\(\\))?\\.)*)$',x.t[:m.start()]); full=q[1]+short; st=q.start()
                if full in fns and fns[full] is not F: continue
                if full not in fns and '.' not in F.short: continue
                o=m.end()-1; e=x.pairs[o]; n+=1; ar=args_of(x,o)
                g=re.search(r'gen\\.(call\\w*)\\($',x.t[:st])
                if g:
                    if g[1]!=T: bad_='another table'; continue
                    a=args_of(x,st-1); eds.append((x,g.start(),st,'')); rest=a[1:]
                    eds.append((x,e,rest[0][1],', ' if ar else '') if rest else (x,e,e+1,'')); continue
                ls=x.t.rfind('\\n',0,st)+1; d=re.fullmatch(r'( *)let ('+NAME+r') = ',x.t[ls:st])
                if not d or x.t[e+1]!='\\n': bad_=bad_ or 'used: '+x.t[ls:x.t.index('\\n',st)].strip()[:110]; continue
                E=scope_end(x,ls); us=uses(x,d[2],e+1,E); h=''; vals=[]
                recv=q[1]
                for (a,_),(pn,_,_) in zip(ar,F.params[1 if full not in fns else 0:]):
                    if re.fullmatch(NAME,a) and not changes(x,a,e+1,E) or CONSTS.fullmatch(a): vals.append(a)
                    else:
                        w=byv.get(pn,pn)
                        while re.search(ident(w),x.t) or w in h: w+='_'
                        h+=f'{d[1]}let {w} = {a}\\n'; vals.append(w)
                if recv and full not in fns and (not re.fullmatch(NAME+r'\\.',recv) or changes(x,recv[:-1],e+1,E)): bad_='receiver'; continue
                for u in us:
                    g=re.search(r'gen\\.(call\\w*)\\($',x.t[:u])
                    if not g: bad_='kept: '+x.t[x.t.rfind('\\n',0,u)+1:x.t.index('\\n',u)].strip()[:110]; break
                    a=args_of(x,u-1); en=a[1][1] if len(a)>1 else x.pairs[u-1]; eds.append((x,g.start(),en,f'{recv}{short}('+', '.join(vals)+(', ' if vals and len(a)>1 else '')))
                eds.append((x,ls,e+2,h))
        if not n: bad_='no uses'
        if bad_: why2[f'{F.name}: {bad_}']+=1; continue
        if any(x is G for x,*_ in eds): why2[f'{F.name}: used in itself']+=1; continue
        for q in eds: ed(*q)
        b=G.t[G.bo:G.be+1]
        if G.unpack[2]: a_,b_=G.unpack[2]; b=G.t[G.bo:a_]+pre+G.t[b_:G.be+1]
        head=F.t[:F.po]+'('+', '.join(new+[f'{n}: {t}' for n,t in gp])+')'+(f' -> {G.ret}' if G.ret else '')+' needs { rt.Go } '
        ed(F,0,F.be+1,head+b); G.short!='*' and ed(G,0,len(G.t),''); rm.append((T,l.num)); done['factories']+=1; print('  ',F.name,n)
    write(); E_.clear(); c=open(CB).read()
    for T,i in rm:
        h=re.search(r'(?m)^pub fn '+T+r'\\(.*\\{\\n(?:.*\\n)*?\\}\\n',c); b=re.sub(r'(?m)^        '+str(i)+r'(?: if compiler\\.TESTS)? => \\{.*\\}\\n','',h[0]); c=c[:h.start()]+b+c[h.end():]
        c=re.sub(r'(?m)^(?:@\\w+(?:\\([^)\\n]*\\))?\\n)*priv fn '+T+'_case'+str(i)+r'\\([^\\n]*\\n\\n?','',c)
    open(CB,'w').write(c)
elif STEP=='dead':
    UNPACK=re.compile(r'rt\\.Ptr<\\((.*?)\\)> \\{ h: (?:f\\.env\\(\\)|env) \\}'); MADE=re.compile(r'rt\\.Func\\.of\\(\\d+, rt\\.Ptr\\.\\w+<\\((.*?)\\)>\\(')
    def same_values(l,g,T,i,c):
        """what the literal stores is what the function unpacks"""
        m=re.search(r'(?m)^priv fn '+T+'_case'+str(i)+r'\\(.*',c); u=UNPACK.search((m[0] if m else '')+g.t); k=MADE.match(l.fn.t[l.a:l.e])
        if not k: return g.ns==l.fn.ns and not re.match(r'rt\\.Func\\.of\\(\\d+, 0(?:u32)?\\)',l.fn.t[l.a:l.e])  # an address the function made before: can't be compared
        return g.ns==l.fn.ns and bool(u) and re.sub(r'\\s','',u[1])==re.sub(r'\\s','',k[1])
    other=set(int(n) for n in re.findall(r'Func\\.of\\((\\d+)',gentext+''.join(open('rt/'+q).read() for q in os.listdir('rt') if q.endswith('.blood'))))
    fsall=''.join(open(f).read() for f in fs); c=open(CB).read(); gf=[]
    for T,d in D.items():
        for i in d['ids']:
            if i in other: continue
            t=target(T,i); g=t[1] if t and t[0]=='fn' else None
            if g is not None and KEEP.search(g.file): continue
            if any(l.num==i and (l.sig==T or l.sig is None and (g is None or maybe(l,g) or same_values(l,g,T,i,c))) or l.num is None and l.fn.file.startswith('compiler/'+('x' if g is None else g.file.split('/')[1])) for l in lits): continue
            if g is None: done['cases that nothing makes, not of a function: '+T+' '+str(i)+' '+str(t)[:80]]+=1; continue
            h=re.search(r'(?m)^pub fn '+T+r'\\(.*\\{\\n(?:.*\\n)*?\\}\\n',c); b=re.sub(r'(?m)^        '+str(i)+r'(?: if compiler\\.TESTS)? => \\{.*\\}\\n','',h[0]); c=c[:h.start()]+b+c[h.end():]
            c=re.sub(r'(?m)^(?:@\\w+(?:\\([^)\\n]*\\))?\\n)*priv fn '+T+'_case'+str(i)+r'\\([^\\n]*\\n\\n?','',c); done['dead cases']+=1; gf.append(g)
    open(CB,'w').write(c); allt=re.findall(r'[\\w#]+',fsall+c+''.join(open('compiler/gen/'+q).read() for q in os.listdir('compiler/gen') if q.endswith('.blood') and q!='call.blood' and not q.startswith(('data','text')))); W2=collections.Counter(allt)
    for g in gf:
        if W2[g.short.rsplit('.',1)[-1]]==1: ed(g,0,len(g.t),''); done['dead functions']+=1; print('  gone',g.name)
        else: print('  still named',g.name,W2[g.short.rsplit('.',1)[-1]])
if E_: write()
print(dict(done))
for w,n in why2.most_common(40): print(n,w)
'''
FILES['cbnils'] = '''\
"""cbnils.py: a callback parameter that may be nil gets a callback that does nothing instead"""
import re,glob,os
NILS=[ # function, parameter, dispatcher, what the callback does
 ('CheckerPtr.expansionBounds','skip','Type__bool','false'),('CheckerPtr.refBounds','skip','Type__bool','false'),
 ('CheckerPtr_expansionBounds_f1','skip','Type__bool','false'),
 ('CheckerPtr.argBounds','skip','Type__bool','false'),
 ('SystemPtr.resolveCLAtomsIf','ok','ClAtom_int__bool','true'),
 ('GenPtr.indexLoop','labels','LabelPtr_LabelPtr',''),('GenPtr.inRange','eval','',''),
 ('GenPtr.fillDefaultsCont','prologue','',''),('GenPtr.inlineWith','preset','InlinerPtr',''),
 ('versionWrappers','more','int__Slice_Annotation','rt.Slice<syntax.Annotation> {}'),('GenPtr.ctorVersionOverloads','more','int__Slice_Annotation','rt.Slice<syntax.Annotation> {}')]
fs=[f for f in glob.glob('compiler/**/*.blood',recursive=True) if '/gen/' not in f]
src={f:open(f).read() for f in fs}; CB='compiler/gen/call.blood'; c=open(CB).read(); num={}
def args(s,i):
    """spans of the arguments of the call whose ( is at i"""
    d=0;j=i;a=i+1;out=[];q=False
    while True:
        k=s[j]
        if q:
            if k=='\\\\': j+=1
            elif k=='"': q=False
        elif k=='"': q=True
        elif k in '([{' or k=='<' and s[j-1:j+1]!=' <': d+=1
        elif k in ')]}' or k=='>' and s[j-1] not in ' =-' and d>1:
            d-=1
            if d==0: return out+[(a,j)] if s[a:j].strip() else out,j
        elif k==',' and d==1: out.append((a,j)); a=j+1
        j+=1
def case(sig,body):
    global c
    if (sig,body) not in num:
        n=num[sig,body]=9001+len(num); m=re.search(r'(?m)^pub fn call'+('_' if sig else '')+sig+r'\\(.*\\n(?:.*\\n)*?        _ => ',c); assert m,sig
        e=m.end()-len('        _ => '); c=c[:e]+f'        {n} => {{ {body or "()"} }}\\n'+c[e:]
    return num[sig,body]
for F,P,S,B in NILS:
    f=next((f for f in fs if re.search(r'(?m)^(?:pub |priv )?fn '+re.escape(F)+r'\\(',src[f])),None)
    if not f: continue
    s=src[f]
    m=re.search(r'(?m)^(?:pub |priv )?fn '+re.escape(F)+r'\\(',s); e=s.index('\\n}\\n',m.end())+3; t=s[m.start():e]; o=t
    def flat(x): return re.sub(r'(?m)^    ','',x[2])
    if not B: t=re.sub(r'(?m)^( *)if !'+P+r'\\.is_nil\\(\\) \\{\\n((?:.*\\n)*?)\\1\\}\\n',flat,t)
    t=re.sub(r'\\(!'+P+r'\\.is_nil\\(\\) && (gen\\.call\\w*\\([^()]*\\))\\)',r'\\1',t); t=t.replace(f'!{P}.is_nil() && ','').replace(f'(!ok) && !{P}.is_nil()','!ok')
    A,_=args(t,t.index('(')); ps=[t[a:b].strip().split(':')[0] for a,b in A]
    if P in ps and not re.search(r'[(, ]'+re.escape(P)+r': rt\\.Func\\b',t[:t.index('{\\n')]): continue
    if P in ps: idx=ps.index(P)-(ps[0] in('c','s','g') and '.' in F)
    else: idx=None
    assert f'{P}.is_nil()' not in t,(F,P); print(F,P,idx,'body changed' if t!=o else ''); src[f]=s[:m.start()]+t+s[e:]
    if idx is None: continue
    for f in fs:
        s=src[f]; name=F.split('.')[-1]; pos=[m for m in re.finditer(r'(?<![\\w])'+re.escape(name)+r'\\(',s) if not re.search(r'fn [\\w.]*$',s[:m.start()][-60:])]
        for m in reversed(pos):
            A,_=args(s,m.end()-1)
            if len(A)<=idx: print('  ??',f,s[m.start():m.start()+90]); continue
            a,b=A[idx]; v=s[a:b].strip()
            if v=='rt.Func {}': s=s[:a]+(' ' if s[a]==' ' else '')+f'rt.Func.of({case(S,B)}, 0)'+s[b:]
            elif not v.startswith('rt.Func.of('): print('  passes',v)
        src[f]=s
for f in fs:
    if src[f]!=open(f).read(): open(f,'w').write(src[f])
open(CB,'w').write(c)
'''
FILES['cbrec'] = '''\
"""cbrec.py [NAME]: local functions that call themselves or each other through slots become plain functions that take what they use"""
import sys,os
P=os.path.dirname(os.path.abspath(__file__)); code=open(P+'/cbs.py').read()
exec(code[:code.index("# the targets' values must match")],globals()); exec(code[code.index('HINT=[('):code.index('def lam(ps,call)')],globals())
ONLY=sys.argv[1:]; why2=collections.Counter(); T={}; NAMES={}; GO=[]; touched=set(); done=[]
class No(Exception): pass
W=lambda n:r'(?<![\\w.#])'+re.escape(n)+r'(?![\\w#])'
def close(t,i):
    d=0;q=False
    while True:
        c=t[i]
        if q:
            if c=='\\\\': i+=1
            elif c=='"': q=False
        elif c=='"': q=True
        elif c in '([{': d+=1
        elif c in ')]}':
            d-=1
            if d==0: return i
        i+=1
def top(s):
    """the arguments in s"""
    r=[];d=0;a=0;q=False;i=0
    while i<len(s):
        c=s[i]
        if q:
            if c=='\\\\': i+=1
            elif c=='"': q=False
        elif c=='"': q=True
        elif c in '([{' or c=='<' and (s[i-1].isalnum()): d+=1
        elif c in ')]}' or c=='>' and s[i-1] not in ' =-': d-=1
        elif c==',' and d==0: r.append(s[a:i].strip()); a=i+1
        i+=1
    if s[a:].strip(): r.append(s[a:].strip())
    return r
text=lambda g:T.get(g.name,g.t)
bysite=collections.defaultdict(list)
for l in lits: bysite[l.fn.name].append(l)
for X in list(fns.values()):
    if KEEP.search(X.file) or ONLY and not any(o in X.name for o in ONLY): continue
    S=[l for l in bysite[X.name] if getattr(l,'slot',None)]
    if not S or X.name in touched: continue
    undo=dict(T)
    try:
        K={}
        for l in bysite[X.name]:
            n=l.slot.name if getattr(l,'slot',None) else l.var.name if l.var else None
            if not n: continue
            if n in K: raise No('set twice')
            if not l.tgt or l.tgt[0]!='fn' or not l.sig: 
                if getattr(l,'slot',None): raise No('no function')
                continue
            g=l.tgt[1]
            caps=[] if l.env is None else [(t or n_[1],v,n_[0]) for (t,v),n_ in zip(l.env[0],g.unpack[1])] if g.unpack and g.unpack[0]!='none' else []
            K[n]=dict(l=l,g=g,caps=caps,sig=l.sig,slot=bool(getattr(l,'slot',None)))
        names={n for n in K if K[n]['slot']}
        while True:   # the ones that use a slot
            more={n for n in K if n not in names and any(v in names for _,v,_ in K[n]['caps'])}|{v for n in names for _,v,_ in K[n]['caps'] if v in K and v not in names}
            if not more: break
            names|=more
        K={n:K[n] for n in names}
        fam=[X]+[g for g in byfile[X.file] if g is not X and g.ns==X.ns and g.short.startswith(X.short.replace('.','_')+'_')]
        types={}
        for n,k in K.items():
            if k['g'] not in fam: raise No('another function '+k['g'].name)
            if sum(1 for l in lits if l.tgt and l.tgt[0]=='fn' and l.tgt[1] is k['g'])!=1: raise No('made elsewhere')
            for t,v,_ in k['caps']:
                if v in K: continue
                if t=='rt.Func' : raise No('takes another callback '+v)
                if not re.fullmatch(NAME,v): raise No('a value '+v)
                types[v]=t
        def prims(n,seen=()):
            r=[]
            for t,v,_ in K[n]['caps']:
                for p in (prims(v,seen+(n,)) if v in K and v not in seen+(n,) else [] if v in K else [v]):
                    if p not in r: r.append(p)
            return r
        need={n:prims(n) for n in K}
        for _ in K:   # those of functions that call each other are the same
            for n in K:
                for t,v,_ in K[n]['caps']:
                    if v in K: need[n]+=[p for p in need[v] if p not in need[n]]
        H={}  # function -> (its callbacks, its names of the values)
        for n,k in K.items():
            H[k['g'].name]=({c:v for t,v,c in k['caps'] if v in K},{v:c for t,v,c in k['caps'] if v not in K and c!='_'})
        H[X.name]=({n:n for n in K},{p:p for n in K for p in need[n]})
        # what the others in the family get
        sites=[]; change=True
        def short(g): return g.short.split('.')[-1]
        calls=lambda t,g:[m for m in re.finditer(r'(?<![\\w#])'+re.escape(short(g))+r'\\(',t) if not re.search(r'fn [\\w.]*$',t[max(0,m.start()-60):m.start()])]
        while change:
            change=False
            for c in fam:
                if c.name not in H: continue
                cb,vals=H[c.name]
                for g in fam:
                    if g is X or any(g is k['g'] for k in K.values()): continue
                    for m in calls(c.t,g):
                        A=top(c.t[m.end():close(c.t,m.end()-1)])
                        if len(A)!=len(g.params): raise No('a call of another shape '+g.name)
                        for a,p in zip(A,g.params):
                            if a in cb:
                                h=H.setdefault(g.name,({},{}))
                                if h[0].setdefault(p[0],cb[a])!=cb[a]: raise No('two callbacks')
                                else: change|=(g.name,p[0]) not in sites; sites.append((g.name,p[0]))
        for c in fam*3:
            if c.name not in H: continue
            cb,vals=H[c.name]
            for g in fam:
                if g.name not in H or g is X or any(g is k['g'] for k in K.values()): continue
                for m in calls(c.t,g):
                    A=top(c.t[m.end():close(c.t,m.end()-1)])
                    for a,p in zip(A,g.params):
                        v=next((v for v,n in vals.items() if n==a),None)
                        if v and p[0] not in H[g.name][0]: H[g.name][1].setdefault(v,p[0])
        lack=lambda g,v:v not in H[g.name][1]
        extra={g.name:[] for g in fam}
        def need_of(g): 
            r=[]
            for n in H[g.name][0].values(): r+=[p for p in need[n] if p not in r]
            return r
        for g in fam:
            if g.name not in H or g is X: continue
            nd=list(need_of(g))
            for n,k in K.items():
                if k['g'] is g: nd+=[p for p in need[n] if p not in nd]
            for p in nd:
                if lack(g,p):
                    if re.search(W(p),g.t): raise No(f'name {p} in {g.name}')
                    extra[g.name].append(p)
                    H[g.name][1][p]=p
        for g in fam:
            if g.name not in H: continue
            vals=H[g.name][1]; b=g.t[g.unpack[2][1] if g.unpack and g.unpack[0]!='none' and any(k['g'] is g for k in K.values()) else close(g.t,g.po):]; b=re.sub(r'//.*','',b)
            start=min(k['l'].a for k in K.values())
            for v,n in vals.items():
                w=W(n); c=b
                if g is X:
                    if re.search(r'(?m)^ *'+w+r' (?:[-+*/|&]?=) ',g.t[start:]): raise No(f'{n} changes later')
                    c=g.t[start:]
                elif re.search(r'(?m)^ *'+w+r' (?:[-+*/|&]?=) ',b): raise No(f'{n} changes in {g.name}')
                if re.search(r'\\blet '+w+r'|\\blet \\([^()=]*'+w+r'[^()=]*\\)|\\bfor '+w+r'|\\bfor \\([^()]*'+w+r'|\\{ [\\w, #]*'+w+r'[\\w, #]*=>|\\.\\w+\\('+w+r'\\) =>|\\bis \\.\\w+\\('+w+r'\\)',c): raise No(f'{n} is hidden in {g.name}')
        # now the text
        def call(g,vals,rest):
            """the arguments for function g of the family"""
        fresh={}
        for g in fam:
            if g.name not in H: continue
            cb,vals=H[g.name]; t=g.t; isK=next((n for n,k in K.items() if k['g'] is g),None)
            head=g.po
            if g is X:
                for n,k in K.items():
                    l=k['l']
                    if k['slot']:
                        t,c1=re.subn(r'(?m)^ *let '+re.escape(n)+r' = rt\\.Ptr\\.(?:at|new)<rt\\.Func>\\(.*rt\\.Func \\{\\}\\)\\n','',t); t,c2=re.subn(r'(?m)^ *'+re.escape(n)+r'\\.set\\(rt\\.Func\\.of\\(.*\\)\\)\\n','',t)
                        if (c1,c2)!=(1,1): raise No(f'slot {n} of another shape {c1} {c2}')
                    else:
                        t,c1=re.subn(r'(?m)^ *let '+re.escape(n)+r' = rt\\.Func\\.of\\(.*\\)\\n','',t)
                        if c1!=1: raise No('let of another shape')
            # calls of the callbacks
            t=re.sub(r'\\{ let values_ = ([^;{}]*); let context_ = (\\w+)(?:\\.get\\(\\))?; values_\\.(\\w+)\\(\\{ (\\w+) => gen\\.(call\\w+)\\(context_, \\4\\) \\}\\) \\}',lambda m:m[0] if m[2] not in cb else f'({m[1]}).{m[3]}({{ {m[4]} => gen.{m[5]}({m[2]}, {m[4]}) }})' if ' ' in m[1] else f'{m[1]}.{m[3]}({{ {m[4]} => gen.{m[5]}({m[2]}, {m[4]}) }})',t)
            def direct(m):
                n=cb.get(m[1])
                if n is None: return m[0]
                k=K[n]; g2=k['g']; a=[vals[H[g2.name] and p] for p in order(n)]
                return qual(g2)+'('+', '.join(a)+(', ' if a and m[2]==', ' else '')+('' if m[2]==', ' else ')')
            def order(n):
                g2=K[n]['g']; base=[v for t_,v,c in K[n]['caps'] if v not in K and c!='_']
                return base+[p for p in extra[g2.name]]
            qual=lambda g2:g2.name
            t=re.sub(r'gen\\.call\\w*\\((\\w+)(?:\\.get\\(\\))?(, |\\))',direct,t)
            # calls of the others in the family
            for g2 in fam:
                if g2.name not in H or g2 is X or any(g2 is k['g'] for k in K.values()): continue
                for m in reversed(calls(t,g2)):
                    e=close(t,m.end()-1); A=top(t[m.end():e]); r=[]
                    for a,p in zip(A,g2.params):
                        if p[0] in H[g2.name][0]:
                            if a not in cb: raise No('passes something else')
                            continue
                        r.append(a)
                    t=t[:m.end()]+', '.join([vals[p] for p in extra[g2.name]]+r)+t[e:]
            # its parameters
            if g is not X:
                e=close(t,head); ps=top(t[head+1:e])
                if isK:
                    if not ps[0].startswith('env: '): raise No('no env')
                    m=re.search(r'(?m)^    let .* = .*\\{ h: env \\}\\)?(?:\\.get\\(\\))?\\n',t)
                    new=[f'{c}: {ty}' for ty,v,c in K[isK]['caps'] if v not in K and c!='_']
                    if g.unpack and g.unpack[0]!='none':
                        if not m: raise No('unpacks in another way')
                        t=t[:m.start()]+t[m.end():]; e=close(t,head)
                    ps=ps[1:]
                    ps=new+[f'{p}: {types[p]}' for p in extra[g.name]]+ps
                else: ps=[f'{p}: {types[p]}' for p in extra[g.name]]+[p for p in ps if p.split(':')[0] not in cb]
                t=t[:head+1]+', '.join(ps)+t[close(t,head):]
            left=[n for n in cb if re.search(W(n),re.sub(r'//.*','',t[close(t,g.po):]))]
            if left and not all(re.search(r'\\b'+n+r': ',t[:close(t,g.po)]) for n in left): raise No(f'still uses {left} in {g.name}: '+next(k.strip() for k in t.split('\\n') if re.search(W(left[0]),k) and '//' not in k)[:150])
            fresh[g.name]=t
        T.update(fresh); touched|=set(fresh); done.append(X.name); GO+=[(k['sig'],k['l'].num) for k in K.values()]
        for n,k in K.items(): NAMES[k['g'].name]=k['g'].name.rsplit('_f',1)[0]+'_'+n.replace('r#','').strip('_')
    except No as e: T=undo; why2[X.name+': '+str(e)]+=1
for f,L in byfile.items():
    s=src[f]; o='';i=0
    for x in L: o+=s[i:x.a]+(T.get(x.name,x.t) if fns[x.name] is x else x.t); i=x.e
    o+=s[i:]
    if o!=s: open(f,'w').write(o)
# names after the callbacks, and no function that only calls another
print(len(done),done)
for w in why2: print(' ',w)
import json; json.dump(NAMES,open(P+'/log/cbrec.json','w'))
p='compiler/gen/call.blood'; c=open(p).read()
for sig,i in GO:
    h=re.search(r'(?m)^pub fn '+sig+r'\\(.*\\{\\n(?:.*\\n)*?\\}\\n',c); b,k=re.subn(r'(?m)^        '+str(i)+r'(?: if compiler\\.TESTS)? => \\{.*\\}\\n','',h[0]); assert k==1,(sig,i); c=c[:h.start()]+b+c[h.end():]
    c=re.sub(r'(?m)^(?:@\\w+(?:\\([^)\\n]*\\))?\\n)*priv fn '+sig+'_case'+str(i)+r'\\([^\\n]*\\n\\n?','',c)
open(p,'w').write(c)
'''
FILES['cbname'] = '''\
"""cbname.py: names for what cbrec.py made; a function that only calls another goes"""
import re,glob,json,os
P=os.path.dirname(os.path.abspath(__file__)); N=json.load(open(P+'/log/cbrec.json')); fs=glob.glob('compiler/**/*.blood',recursive=True); S={f:open(f).read() for f in fs}; al='\\n'.join(S.values()); O=dict(S); left=[]
def every(a,b):
    for f in fs:
        if a in S[f]: S[f]=re.sub(re.escape(a)+r'(?!\\w)',b,S[f])
for o,n in N.items():
    so,sn=o.split('.',1)[1],n.split('.',1)[1]
    f,m=next(((f,m) for f in fs if '/check/' in f or '/codegen/' in f for m in [re.search(r'(?m)^((?:@\\w+(?:\\([^)\\n]*\\))?\\n)*)(?:pub |priv )?fn '+so+r'\\((.*?)\\)(?: -> .*?)? needs \\{ rt\\.Go \\} \\{\\n((?:.*\\n)*?)\\}\\n\\n?',S[f])] if m),(None,None))
    if not m or re.search(r'\\b'+so+r'\\(f\\.env',S['compiler/gen/call.blood']): left.append(o); continue
    ps=[q.split(': ')[0] for q in re.split(r', (?=(?:r#)?\\w+: )',m[2])]; c=re.fullmatch(r'    (?:return )?([\\w.]+)\\((.*)\\)\\n',m[3])
    if c and c[2]==', '.join(ps) and c[1]!=o:
        S[f]=S[f][:m.start()]+S[f][m.end():]; every(o,c[1]); continue
    if len(re.findall(r'(?<!\\w)'+so+r'(?!\\w)','\\n'.join(S.values())))==1: S[f]=S[f][:m.start()]+S[f][m.end():]; continue
    if re.search(r'fn '+sn+r'\\(',al): sn+='_one' if False else '_'+re.search(r'_f(\\d+)$',so)[1] if False else ''; 
    if re.search(r'fn '+sn+r'\\(','\\n'.join(S.values())): left.append(o); continue
    S[f]=S[f].replace('fn '+so+'(','fn '+sn+'('); every(o,n)
for f in fs:
    if S[f]!=O[f]: open(f,'w').write(S[f])
print('left',left)
'''
FILES['tidy'] = '''\
import re,glob
for f in glob.glob('compiler/**/*.blood',recursive=True):
    s=open(f).read(); t=re.sub(r'\\{ ([a-z]\\w*(?:, [a-z]\\w*)*) => (\\(\\)|true|false|rt\\.Slice<[\\w.]+> \\{\\}) \\}',lambda m:'{ '+', '.join('_' for _ in m[1].split(','))+' => '+m[2]+' }',s)
    if f.endswith('gen/call.blood'): t=re.sub(r'(?m)^        900\\d => .*\\n','',t)
    if t!=s: open(f,'w').write(t)
'''
FILES['hand'] = '''\
"""hand.py FILE: runs the edits of FILE one by one; an edit that doesn't apply changes nothing"""
import builtins,os,sys
text=open(os.path.dirname(os.path.abspath(__file__))+'/'+sys.argv[1]+'.py').read(); parts=text.split('\\n# ')
new={}; left=[]
class W:
    def __init__(s,p): s.p=p
    def write(s,t): new[s.p]=t
    def close(s): pass
class R:
    def __init__(s,p): s.p=p
    def read(s): return new[s.p]
def opened(p,mode='r'):
    p=os.path.normpath(p)
    if mode=='w': return W(p)
    return R(p) if p in new else builtins.open(p,mode)
sys.argv=[sys.argv[0],'.']; G={'open':opened}; exec(parts[0],G)
for part in parts[1:]:
    new={}
    try: exec('# '+part,G)
    except (AssertionError,TypeError,ValueError,IndexError,AttributeError,FileNotFoundError): left.append(part.split('\\n')[0]); continue
    for p,t in new.items(): builtins.open(p,'w').write(t)
if left and len(left)<len(parts)-1: print('edits by hand that found nothing to do (normal where main or the branch already has them):',*left,sep='\\n  ')
'''
FILES['cbfix'] = '''\
"""cbfix.py ROOT: the places that the converters can't do"""
import sys,re
R=sys.argv[1]
def sub(f,*ps):
    p=f'{R}/compiler/{f}'; s=open(p).read()
    for a,b,n in ps:
        assert s.count(a)==n,(f,a,s.count(a)); s=s.replace(a,b)
    open(p,'w').write(s)
# the variances of a call's arguments
p=f'{R}/compiler/check/call.blood'; s=open(p).read()
m=re.search(r'    c\\.javaVariances\\(x, best\\.get\\(\\), \\{ i => check\\.(CheckerPtr_resolvePlain_\\w+)\\(best, x, i\\) \\}\\)\\n',s); assert m
s=s[:m.start()]+'    check.CheckerPtr_resolvePlain_variances(c, x, best.get())\\n'+s[m.end():]
h='priv fn CheckerPtr_resolvePlain_variances(c: check.CheckerPtr, x: syntax.CallPtr, best: check.CalleePtr) needs { rt.Go } {\\n    c.javaVariances(x, best, { i => best.argType(i, x.Args()) })\\n}\\n'
s,k=re.subn(r'c\\.samArgs\\(x, ts, \\{ i => check\\.CheckerPtr_resolvePlain_\\w+\\(best, x, i\\) \\}\\)\\n','check.CheckerPtr_resolvePlain_sams(c, x, ts, best.get())\\n',s); assert k==2
h+='\\npriv fn CheckerPtr_resolvePlain_sams(c: check.CheckerPtr, x: syntax.CallPtr, ts: rt.Slice<types.Type>, best: check.CalleePtr) needs { rt.Go } {\\n    c.samArgs(x, ts, { i => best.argType(i, x.Args()) })\\n}\\n'
d=re.search(r'(?:@overflow\\(wrap\\)\\n)?pub fn '+m[1]+r'\\(.*\\n(?:.*\\n)*?\\}\\n',s); s=s[:d.start()]+(h if s.count(m[1]+'(')==1 else d[0]+'\\n'+h)+s[d.end():]; open(p,'w').write(s)
# the names that a class hides
sub('check/inlinefun.blood',
 ('            syntax.InspectClass(n.Decl(), { n => check.shadowedUses_step(callees, name, uses, n) })\\n        }\\n        _ => {}\\n    }\\n    return true\\n}\\n',
  '            check.shadowedUses_class(callees, name, uses, n.Decl())\\n        }\\n        _ => {}\\n    }\\n    return true\\n}\\n\\npriv fn shadowedUses_class(callees: rt.Map<syntax.IdentPtr, bool>, name: rt.Str, uses: rt.Map<syntax.IdentPtr, bool>, class: syntax.ClassDeclPtr) needs { rt.Go } {\\n    syntax.InspectClass(class, { n => check.shadowedUses_step(callees, name, uses, n) })\\n}\\n',1))
# the lambdas of an argument
p=f'{R}/compiler/check/lambda.blood'; s=open(p).read()
a=s.index('pub fn CheckerPtr_argLambda_step('); b=s.index('\\n}\\n',a)+3; f=s[a:b]
f=f.replace('mark: (syntax.BlockPtr) -> (), ','').replace('mark(','check.CheckerPtr_argLambda_mark(c, ')
f=f.replace('syntax.InspectClass(n.Decl(), { n => check.CheckerPtr_argLambda_step(c, mark, n) })','check.CheckerPtr_argLambda_class(c, n.Decl())')
assert 'mark,' not in f and f.count('_class(')==2
f+='\\npriv fn CheckerPtr_argLambda_class(c: check.CheckerPtr, class: syntax.ClassDeclPtr) needs { rt.Go } {\\n    syntax.InspectClass(class, { n => check.CheckerPtr_argLambda_step(c, n) })\\n}\\n'
s=s[:a]+f+s[b:]
o='check.CheckerPtr_argLambda_step(c, { b => check.CheckerPtr_argLambda_mark(c, b) }, n)'
assert s.count(o)>=1; s=s.replace(o,'check.CheckerPtr_argLambda_step(c, n)'); open(p,'w').write(s)
# a function that has callbacks can't call itself in a closure: that takes a second function
for f,F,what,helper,doc in(('check/inlinefun.blood','CheckerPtr_publicInline_step','syntax.InspectClass','CheckerPtr_publicInline_class','/// `CheckerPtr_publicInline_step` for each node of a class.\\n'),
 ('check/missingdep.blood','CheckerPtr_missingDependencies_step','syntax.Inspect','CheckerPtr_missingDependencies_each','/// `CheckerPtr_missingDependencies_step` for each node of `n`.\\n')):
    p=f'{R}/compiler/{f}'; s=open(p).read(); m=re.search(r'(?m)^pub fn '+F+r'\\((.*), n: rt\\.Iface\\) -> bool needs \\{ rt\\.Go \\} \\{\\n(?:.*\\n)*?\\}\\n',s); t=m[0]
    names=[q.split(': ')[0] for q in re.split(r', (?=(?:r#)?\\w+: )',m[1])]; A=', '.join(names); T=what=='syntax.InspectClass'
    q=re.compile(re.escape(what)+r'\\((.*?), \\{ n => check\\.'+F+r'\\('+re.escape(A)+r', n\\) \\}\\)'); assert len(q.findall(t))==1,(F,A)
    t=q.sub(lambda k:f'check.{helper}({A}, {k[1]})',t); n,ty=('class','syntax.ClassDeclPtr') if T else('n','rt.Iface')
    t+=f'\\n{doc}priv fn {helper}({m[1]}, {n}: {ty}) needs {{ rt.Go }} {{\\n    {what}({n}, {{ n => check.{F}({A}, n) }})\\n}}\\n'
    s=s[:m.start()]+t+s[m.end():]; open(p,'w').write(s)
'''
FILES['cbhand'] = '''\
"""cbhand.py: callbacks that may be nil, by hand; before cbs.py"""
import re
def sub(f,*ps):
    p='compiler/'+f; s=open(p).read()
    for q in ps:
        a,b,n=q if len(q)==3 else (*q,1)
        assert s.count(a)==n,(f,a[:120],s.count(a)); s=s.replace(a,b)
    open(p,'w').write(s)
def reg(f,a,b,n=1):
    p='compiler/'+f; s=open(p).read(); s,k=re.subn(a,b,s); assert k==n,(f,a,k); open(p,'w').write(s)
# the prologue of a function's default values
reg('codegen/gen.blood',r'    let prologue: rt\\.Func = rt\\.Func \\{\\}\\n','    let captures = syntax.ClassDeclPtr {}\\n')
reg('codegen/gen.blood',r'            prologue = (rt\\.Func\\.of\\(353, rt\\.Ptr\\.at<\\(codegen\\.GenPtr, syntax\\.ClassDeclPtr\\)>\\(frame_\\.at \\+ 1, \\()g, cd(\\)\\)\\.h\\))\\n        \\}\\n    \\}\\n',
 '            captures = cd\\n        }\\n    }\\n    let prologue = \\\\1g, captures\\\\2\\n')
p='compiler/codegen/gen.blood'; s=open(p).read(); m=re.search(r'pub fn GenPtr_defaults_f6\\(env: u32\\).*\\n    let \\(g, cd\\).*\\n',s); s=s[:m.end()]+'    if cd.is_nil() {\\n        return\\n    }\\n'+s[m.end():]; open(p,'w').write(s)
# the context arguments that a reference binds
for f,n,ind in(('lambda',304,'    '),('suspendlambda',307,'        ')):
    reg(f'codegen/{f}.blood',ind+r'let ctx: rt\\.Func = rt\\.Func \\{\\}\\n((?: *//.*\\n)*'+ind+r'let args = codegen\\.refContextArgs\\(x\\)\\n)'+ind+r'if args\\.len\\(\\) > 0 \\{\\n    '+ind+r'ctx = (rt\\.Func\\.of\\('+str(n)+r',.*\\n)'+ind+r'\\}\\n',r'\\1'+ind+r'let ctx = \\2')
p='compiler/codegen/lambda.blood'; s=open(p).read()
m=re.search(r'    let ctx: rt\\.Func = rt\\.Func \\{\\}\\n(    let args = codegen\\.refContextArgs\\(x\\)\\n)    if args\\.len\\(\\) > 0 \\{\\n        ctx = (rt\\.Func\\.of\\(296,.*)\\n    \\}\\n',s)
s=s[:m.start()]+m[1]+s[m.end():]
for a in('g.kpropInit(code, x, super, bound, ctx)','g.kfunInit(code, x, super, bound, ctx)'): assert s.count(a)==1; s=s.replace(a,a.replace('ctx',m[2]))
open(p,'w').write(s)
sub('codegen/delegated.blood',('    if !ctx.is_nil() {\\n        gen.call(ctx)\\n','    if codegen.refContextArgs(x).len() > 0 {\\n        gen.call(ctx)\\n',2),
 ('ctx: rt.Func, load: rt.Func) needs','ctx: rt.Func, bound: bool, load: rt.Func) needs'),('    if !load.is_nil() {\\n        gen.call(load)\\n','    if bound {\\n        gen.call(load)\\n'),
 ('g.kfunArgs(c, x, super, ctx, load)','g.kfunArgs(c, x, super, ctx, bound >= 0, load)'),
 ('// any, the receiver of x::f, which load pushes, then','// any, the receiver of x::f, which load pushes if it is bound, then'))
reg('codegen/delegated.blood',r'    let load: rt\\.Func = rt\\.Func \\{\\}\\n    if bound >= 0 \\{\\n        load = (.*\\n)    \\}\\n',r'    let load = \\1')
reg('codegen/lambda.blood',r'    let load: rt\\.Func = rt\\.Func \\{\\}\\n    let v = x\\.Ref\\(\\)\\.Bound\\(\\)\\n    if !v\\.is_nil\\(\\) \\{\\n        load = (.*\\n)    \\}\\n',r'    let v = x.Ref().Bound()\\n    let load = \\1')
sub('codegen/lambda.blood',('g.kfunArgs(g.code(), x, super, ctx, load)','g.kfunArgs(g.code(), x, super, ctx, !v.is_nil(), load)'))
# the boxed form of an exposed function
p='compiler/codegen/exposeboxed.blood'; s=open(p).read()
a=s.index('// exposedCall returns what calls f'); b=s.index('// exposedAccessorOf is exposedAccessor')
s=s[:a]+\'\'\'// exposedReceiver loads the receiver that the boxed form of a function
// calls it on, if it isn't this: comp, if not nil, is the companion whose
// @JvmStatic function the boxed form, a static method of its outer class,
// calls.
@overflow(wrap)
pub fn GenPtr.exposedReceiver(g: codegen.GenPtr, comp: types.ClassSymPtr) needs { rt.Go } {
    if !comp.is_nil() {
        g.objectRef(comp)
    }
}

// exposedCall calls f from its boxed form with the given access. comp is
// the companion of exposedReceiver.
@overflow(wrap)
pub fn GenPtr.exposedCall(g: codegen.GenPtr, f: types.FunSymPtr, access: u16, comp: types.ClassSymPtr) needs { rt.Go } {
    let name = f.JVM()
    let desc = codegen.funDesc(f)
    if !comp.is_nil() {
        g.code().Invoke(182, comp.Name(), name, desc)
    } else if (access & 8) != 0 {
        g.code().Invoke(184, g.cls().Name(), name, desc)
    } else {
        g.invokeVirtual(g.owner(), name, desc)
    }
}

\'\'\'+s[b:]
for acc,comp in(('access','comp'),('access','comp'),('1','types.ClassSymPtr {}')):
    m=re.search(r'    let \\(recv, call\\) = g\\.exposedCall\\(f, '+acc+', '+re.escape(comp)+r'\\)\\n',s); s=s[:m.start()]+s[m.end():]
    k=s.index('recv, { => gen.call(call) })',m.start()); k2=k+len('recv, { => gen.call(call) })')
    s=s[:k]+('{ => () }' if comp!='comp' else '{ => g.exposedReceiver(comp) }')+f', {{ => g.exposedCall(f, {acc}, {comp}) }})'+s[k2:]
s=s.replace('call: () -> ()) needs { rt.Go } {\\n    let access','call: () -> ()) needs { rt.Go } {\\n    let access',1).replace('annotate: (rt.Func) -> (), recv: rt.Func, call','annotate: (rt.Func) -> (), recv: () -> (), call',1)
s=s.replace('    if !recv.is_nil() {\\n        gen.call(recv)\\n    }\\n','    recv()\\n',1).replace("// recv, if not nil, loads the receiver, after","// recv loads the receiver, if there is another, after",1)
m=re.search(r'rt\\.Func\\.of\\(289, rt\\.Ptr\\.at<\\(codegen\\.GenPtr, types\\.ClassSymPtr, rt\\.Str\\)>\\(frame_\\.at \\+ 2, \\((.*?)\\)\\)\\.h\\)',s); s=s[:m.start()]+'{ => codegen.GenPtr_exposedValueMethod_unbox('+m[1]+') }'+s[m.end():]
s,k=re.subn(r'pub fn GenPtr_exposedValueMethod_f2\\(env: u32\\) needs \\{ rt\\.Go \\} \\{\\n    let \\((\\w+), (\\w+), (\\w+)\\) = .*\\n',r'pub fn GenPtr_exposedValueMethod_unbox(\\1: codegen.GenPtr, \\2: types.ClassSymPtr, \\3: rt.Str) needs { rt.Go } {\\n',s); assert k==1
open(p,'w').write(s)
# the class that has a companion block's field
reg('codegen/gen.blood',r'(fn GenPtr\\.topProps\\(.*fields: )rt\\.Func\\)',r'\\1(types.VarSymPtr) -> classfile.ClassPtr)')
sub('codegen/gen.blood',('if !fields.is_nil() && (!sym.Const()) {\\n                fc = gen.call_VarSymPtr__ClassPtr(fields, sym)','if !sym.Const() {\\n                fc = fields(sym)'),('g.topProps(c, props, 25, rt.Func {})','g.topProps(c, props, 25, { _ => c })'))
p='compiler/codegen/companion.blood'; s=open(p).read()
m=re.search(r'    let fields = rt\\.Func\\.of\\(1, rt\\.Ptr\\.at<\\(.*?\\)>\\(frame_\\.at \\+ 3, \\((.*?)\\)\\)\\.h\\)\\n',s); v=m[1]; s=s[:m.start()]+s[m.end():]
s=s.replace('g.topProps(c, props, acc, fields)','g.topProps(c, props, acc, { p => codegen.GenPtr_blockMembers_holder('+v+', p) })',1)
s,k=re.subn(r'pub fn GenPtr_blockMembers_f2\\(env: u32, p: types\\.VarSymPtr\\)(.*)\\n    let \\((.*?)\\) = \\(rt\\.Ptr<\\((.*)\\)> \\{ h: env \\}\\)\\.get\\(\\)\\n',
 lambda m:'pub fn GenPtr_blockMembers_holder('+', '.join(f'{n}: {t}' for n,t in zip(m[2].split(', '),['classfile.ClassPtr','rt.Map<rt.Str, classfile.ClassPtr>','codegen.GenPtr','rt.Ptr<rt.Slice<rt.Str>>']))+', p: types.VarSymPtr)'+m[1]+'\\n',s); assert k==1
open(p,'w').write(s)
# the receiver of a call's candidates
import glob
for f in glob.glob('compiler/**/*.blood',recursive=True):
    s=open(f).read(); t=re.sub(r'(check\\.methodCallees\\((?:[^()]|\\((?:[^()]|\\([^()]*\\))*\\))*?), rt\\.Func \\{\\}\\)',r'\\1)',s)
    t=re.sub(r'check\\.methodCallees\\(((?:[^()]|\\((?:[^()]|\\((?:[^()]|\\([^()]*\\))*\\))*\\))*?), rt\\.Func\\.of\\(',r'check.methodCalleesOf(\\1, rt.Func.of(',t)
    if s!=t: open(f,'w').write(t)
sub('check/call.blood',('pub fn methodCallees(fs: rt.Slice<types.FunSymPtr>, recv: rt.Func) ->','pub fn methodCallees(fs: rt.Slice<types.FunSymPtr>) ->'),
(\'\'\'        if !recv.is_nil() {
            Callee_recv.slot(out, i).set(gen.call_FunSymPtr__Subst(recv, f))
        }
    }
    return out
}
\'\'\',\'\'\'    }
    return out
}

/// The candidates `fs` of a call on a receiver, whose type arguments `recv` gives for each.
@overflow(wrap)
pub fn methodCalleesOf(fs: rt.Slice<types.FunSymPtr>, recv: rt.Func) -> rt.Slice<check.Callee> needs { rt.Go } {
    let out = check.methodCallees(fs)
    for i in 0i64..fs.len() {
        Callee_recv.slot(out, i).set(gen.call_FunSymPtr__Subst(recv, fs.at(i)))
    }
    return out
}
\'\'\'))
# a property without a serializer
reg('check/serialization.blood',r'c\\.noSerializer\\(pos, t, p\\.TypeRef\\(\\), rt\\.Func \\{\\}\\)','c.noSerializer(pos, t, p.TypeRef(), { => c.unwritableProperty(pos, t) })')
reg('check/serialization.blood',r'c\\.noSerializer\\(p\\.Param\\(\\)\\.P\\(\\), t, t5_, rt\\.Func \\{\\}\\)','c.noSerializer(p.Param().P(), t, t5_, { => c.unwritableProperty(p.Param().P(), t) })')
reg('check/serialization.blood',r'(fn CheckerPtr\\.noSerializer\\(.*other: )rt\\.Func\\)',r'\\1() -> ())')
reg('check/serialization.blood',r'        if !other\\.is_nil\\(\\) \\{\\n            gen\\.call\\(other\\)\\n        \\} else \\{\\n.*\\n        \\}\\n','        other()\\n')
s=open('compiler/check/serialization.blood').read(); a=s.index('// noSerializer reports that')
s=s[:a]+s[a:].replace("// (c.serialMissing), and else that kc doesn't\\n// support it, which other reports instead if set. It reports whether it\\n// reported kotlinc's error.\\n","// (c.serialMissing). Else other reports that kc doesn't support it. It\\n// reports whether it reported kotlinc's error.\\n",1)
s=s[:a]+\'\'\'/// Reports that a property of type `t` can't be written.
priv fn CheckerPtr.unwritableProperty(c: check.CheckerPtr, pos: syntax.Pos, t: types.Type) needs { rt.Go } {
    c.unsupported(pos, rt.text("serialization"), rt.text("serialization can't write a property of type %s"), rt.slice_of<rt.Iface>([bridge.kotlin_type(t)]))
}

\'\'\'+s[a:]
m=re.search(r'rt\\.Func\\.of\\(570, rt\\.Ptr\\.at<\\(check\\.CheckerPtr, syntax\\.Pos, types\\.ClassSymPtr, u32, types\\.Type\\)>\\(frame_\\.at \\+ 2, \\(c, pos, cls, 0u32, t\\)\\)\\.h\\)',s); s=s[:m.start()]+'{ => check.CheckerPtr_propSerializer_unsupported(c, pos, cls, t) }'+s[m.end():]
s,k=re.subn(r'pub fn CheckerPtr_propSerializer_f1\\(env: u32\\) needs \\{ rt\\.Go \\} \\{\\n((?:    let frame_ .*\\n    defer .*\\n)?)    let \\(.*\\n','pub fn CheckerPtr_propSerializer_unsupported(c: check.CheckerPtr, pos: syntax.Pos, cls: types.ClassSymPtr, t: types.Type) needs { rt.Go } {\\n\\\\1',s); assert k==1
open('compiler/check/serialization.blood','w').write(s)
# the extensions that can take a receiver
for f in('companion','java','kotlin','pcla','wrongrecv'):
    p=f'compiler/check/{f}.blood'; s=open(p).read(); s=re.sub(r'(pkgFunsWhere(?:In)?\\(.*?, |funLevels\\(name, ext, )rt\\.Func \\{\\}\\)',r'\\1.Any)',s)
    s=re.sub(r'(fn (?:ClassTablePtr\\.pkgFunsWhere(?:In)?|CheckerPtr\\.funLevels)\\(.*fits: )rt\\.Func\\)',r'\\1check.Receivers)',s); open(p,'w').write(s)
sub('check/kotlin.blood',('    if !fits.is_nil() {\\n    } else if','    if fits is .Taking(_, _) {\\n    } else if',2),('        if !fits.is_nil() && !e.f().Recv().is_nil() {\\n','        if fits is .Taking(c, receiver) && !e.f().Recv().is_nil() {\\n'),('(!gen.call_Type__bool(fits, e.recv()))','!c.recvFits(receiver, e.recv())'),
("of a kind. If fits isn't nil, it leaves out the\\n// extensions whose receiver type, without its type arguments, it rejects;\\n// it must reject only receivers that can't take the call's, as recvFits\\n// does, so","of a kind. fits may leave out the extensions whose\\n// receiver type, without its type arguments, can't take the call's\\n// receiver, so"),
('// pkgFunsWhere returns the top-level',\'\'\'/// Which extensions a lookup of functions returns.
@derive(Copy)
pub enum Receivers {
    Any
    /// Those that can take a receiver of this type, by `recvFits`.
    Taking(check.CheckerPtr, types.Type)
}

// pkgFunsWhere returns the top-level\'\'\'))
reg('check/java.blood',r'    let fits = rt\\.Func\\.of\\(162, .*\\n','    let fits = check.Receivers.Taking(c, rt_)\\n')
reg('check/java.blood',r'@overflow\\(wrap\\)\\npub fn CheckerPtr_extLevels_f1\\((?:.*\\n)*?\\}\\n\\n?','')
# the bounds of the arguments of an expanded typealias
reg('check/alias.blood',r'    let at = rt\\.Func\\.of\\(1, .*\\n    let warn: rt\\.Func = rt\\.Func \\{\\}\\n    if ref == c\\.ctorAliasRef\\(\\) \\{\\n        // (.*)\\n        // (.*)\\n.*\\n    \\}\\n',
 lambda m:'    // '+m[1]+'\\n    // '+m[2]+'\\n    let ctor = ref == c.ctorAliasRef()\\n')
reg('check/alias.blood',r'    let expanded = rt\\.Func\\.of\\(16, .*\\n','')
sub('check/alias.blood',('r#in, warn, expanded)','r#in, { i => ctor && check.CheckerPtr_expansionBounds_unwritten(t, a, ref, i) }, { i => check.CheckerPtr_expansionBounds_unwritten(t, a, ref, i) })'),
 ('types.AliasSymPtr {}, rt.Func {}, rt.Func {})','types.AliasSymPtr {}, { _ => false }, { _ => false })'),
 ('!warn.is_nil() && gen.call_int__bool(warn, i)','warn(i)'),('!expanded.is_nil() && gen.call_int__bool(expanded, i)','expanded(i)'),('warn: rt.Func, expanded: rt.Func)','warn: (i64) -> bool, expanded: (i64) -> bool)'))
reg('check/alias.blood',r'(?:@overflow\\(wrap\\)\\n)?pub fn CheckerPtr_expansionBounds_f[46]\\((?:.*\\n)*?\\}\\n\\n','',2)
reg('check/alias.blood',r'pub fn CheckerPtr_expansionBounds_f5\\((?:.*\\n)*?\\}\\n','/// Whether the use `ref` of the typealias `a` doesn\\'t write argument `i` of the type `t` in its expansion.\\npriv fn CheckerPtr_expansionBounds_unwritten(t: types.Type, a: types.AliasSymPtr, ref: syntax.TypeRefPtr, i: i64) -> bool needs { rt.Go } {\\n    return syntax.Pos.same(check.CheckerPtr_expansionBounds_at(t, a, ref, i), ref.P())\\n}\\n')
# dispatchers whose cases went
import subprocess
p='compiler/gen/call.blood'; s=open(p).read(); al=''.join(open(f).read() for f in glob.glob('compiler/**/*.blood',recursive=True) if not f.endswith('gen/call.blood'))
def there(t): return all(n.startswith(('f.','rt.')) or re.search(r'fn (?:[\\w.]+\\.)?'+re.escape(n.split('.')[-1])+r'[(<]',al) for n in re.findall(r'(?<![\\w.])([a-z][\\w.]*\\.\\w+)\\(',t))
for h in re.findall(r'(?m)^pub fn (call\\w*)\\(',s):
    for i in re.findall(r'(?m)^priv fn '+h+r'_case(\\d+)\\(',s):
        c=re.search(r'(?m)^(?:@\\w+(?:\\([^)\\n]*\\))?\\n)*priv fn '+h+'_case'+i+r'\\([^\\n]*\\{ (.*) \\}\\n\\n?',s)
        if not c or there(c[1]): continue
        s=s.replace(c[0],'',1); b=re.search(r'(?m)^pub fn '+h+r'\\(.*\\{\\n(?:.*\\n)*?\\}\\n',s); s=s[:b.start()]+re.sub(r'(?m)^        '+i+r' => .*\\n','',b[0])+s[b.end():]
    b=re.search(r'(?m)^pub fn '+h+r'\\(.*\\{\\n(?:.*\\n)*?\\}\\n',s); t=re.sub(r'(?m)^        \\d+ => (?!\\{ '+h+r'_case)(.*)\\n',lambda m:m[0] if there(m[1]) else '',b[0]); s=s[:b.start()]+t+s[b.end():]
open(p,'w').write(s)
'''
FILES['cbend'] = '''\
import re
# the bound of a suspend function
p='compiler/check/infer.blood'; s=open(p).read()
s=re.sub(r'(?:@overflow\\(wrap\\)\\n)?pub fn SystemPtr_suspendBoundHint_f1\\((?:.*\\n)*?\\}\\n\\n?','',s).replace('check.SystemPtr_suspendBoundHint_f1(s, fts, seen, u)','check.SystemPtr_suspendBoundHint_add(seen, s, fts, u)'); open(p,'w').write(s)
p='compiler/check/metroplan.blood'; s=open(p).read().replace('inferGraphTypeArgs_f2(','inferGraphTypeArgs_types('); open(p,'w').write(s)
# the type arguments of a graph

# the field of an adapter's receiver
p='compiler/codegen/lambda.blood'; s=open(p).read()
a='{ => codegen.GenPtr_funAdapter_load(g, c, field, v) }'; assert a in s
s=s.replace(a,'{ => codegen.GenPtr_funAdapter_load(g, c, bound, v) }').replace('    g.kfunArgs(g.code(), x, super, { => codegen.GenPtr_funAdapter_ctx(','    let bound = if v.is_nil() { rt.Str {} } else { field(v) }\\n    g.kfunArgs(g.code(), x, super, { => codegen.GenPtr_funAdapter_ctx(',1)
s,k=re.subn(r'(fn GenPtr_funAdapter_load\\(.*, )field: \\(types\\.VarSymPtr\\) -> rt\\.Str(, v: .*\\n.*\\n)    let t1_ = field\\(v\\)\\n(.*\\n)(.*), t1_, t2_\\)',r'\\1bound: rt.Str\\2\\3\\4, bound, t2_)',s); assert k==1; open(p,'w').write(s)
# the lower bounds of a call's type variable
p='compiler/check/call.blood'; s=open(p).read()
m=re.search(r'tv\\.lower\\(\\)\\.any_match\\(\\{ item => check\\.(CheckerPtr_resolve1_\\w+)\\(sys, c, want, item\\) \\}\\)',s); assert m
s=s[:m.start()]+'check.CheckerPtr_resolve1_lowerUnfit(sys, c, want, tv.lower())'+s[m.end():]
d=re.search(r'(?:@overflow\\(wrap\\)\\n)?pub fn '+m[1]+r'\\(',s)
s=s[:d.start()]+'priv fn CheckerPtr_resolve1_lowerUnfit(sys: rt.Ptr<check.SystemPtr>, c: check.CheckerPtr, want: types.Type, lower: rt.Slice<types.Type>) -> bool needs { rt.Go } {\\n    return lower.any_match({ l => check.'+m[1]+'(sys, c, want, l) })\\n}\\n\\n'+s[d.start():]; open(p,'w').write(s)
# a type whose lower bounds have types
p='compiler/check/call.blood'; s=open(p).read()
a='    return tv.lower().any_match({ item => check.CheckerPtr_varLowersOnly_typed(sys, c, busy, item) })\\n'; assert a in s
s=s.replace(a,\'\'\'    let lower = tv.lower()
    for i in 0i64..lower.len() {
        if check.CheckerPtr_varLowersOnly_typed(sys, c, busy, lower.at(i)) {
            return true
        }
    }
    return false
\'\'\'); open(p,'w').write(s)
# a binding that reaches its caller
p='compiler/check/metrograph.blood'; s=open(p).read()
a=\'\'\'    if gr.eager().get(x).any_match({ item => check.MGraphPtr_require_reaches(seen, path, caller, gr, item) }) {
        return true
    }
\'\'\'; assert a in s
s=s.replace(a,\'\'\'    let next = gr.eager().get(x)
    for i in 0i64..next.len() {
        if check.MGraphPtr_require_reaches(seen, path, caller, gr, next.at(i)) {
            return true
        }
    }
\'\'\'); open(p,'w').write(s)
'''


if __name__ == "__main__":
    main()
