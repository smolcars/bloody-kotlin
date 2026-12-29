#!/usr/bin/env python3
"""Gives the functions, fields and variables that are still named as in Go names in Blood's style.

    python3 go_names.py            in a checkout: changes the files
    python3 go_names.py --dry      only says what it would do

It goes by what stands in the files, so it gives the same result for the same files, and a second run changes nothing.
What `compiler/codegen` and `compiler/classfile` define keeps its name, but what they use of the others is changed.
Types, variants of enums and constants keep their names, too.

A branch takes the change like this. RENAME is the commit of the renaming on the line, which holds nothing else:

    git merge RENAME^ && python3 go_names.py && git commit -am "Rename what Go had named" &&
        git merge -s ours RENAME

The last step may only run once the others have worked. Without the renaming on the branch, `-s ours` would take it back
on the line, too, and git would report no conflict.

`-s ours` is right here, as RENAME is what this script makes of RENAME^. It would drop everything else, so RENAME has to be
the commit with the renaming itself, never the merge commit of its pull request.

If two names would become one, it says so, changes no file and exits with 1. Then give one of the two another name on the branch,
commit that and run it again.
"""
import collections, re, subprocess, sys

sys.setrecursionlimit(20000)
THEIRS = ('compiler/codegen', 'compiler/classfile')
THEIR_SPACES = ('codegen', 'classfile')

# Names that would meet another one or a word of the language, or say too little.
CHOSEN = dict(l.split() for l in '''
resolveBounds resolve_parameter_bounds
declareAlias declare_type_alias
checkAliasBounds check_bounds_of_aliases
isLiteral is_bare_literal
annotationClass check_annotation_class
dropRepeatedErrors drop_second_errors
isUninferred is_uninferred_type
isTrue is_true_literal
callOf wanted_of_call
classBound has_class_bound
exposedName written_exposed_name
joinBranch join_branch_type
branchValue is_branch_value
isUnsigned is_unsigned_type
takeTypes any_takes_types
lambdaType type_of_lambda
isPlaceholder is_placeholder_type
typeAt type_at_parameter
simpleName simple_class_name
isFinal is_final_member
jvmName written_jvm_name
isNull is_null_value
constType can_be_constant
isInterface is_interface_type
qualifiedName qualified_name_of
mostSpecificClass most_specific_class_in
classOf class_of_type
declareClass declare_class_in
hasBody has_written_body
takesNothing call_takes_nothing
importedMember check_imported_member
hasStatic has_static_value
noteBuiltinNames note_builtin_names_of
hasErrorAt has_error_with
boundsOf bounds_of_parameter
mostSpecific is_most_specific
memberOf accessed_member
hiddenMethod hidden_java_method
shadowMember shadowed_member
usesField uses_backing_field
resolveUnion resolve_union_type
unusedValue type_if_used
checkBoundsOf check_first_bounds
hasLambda passes_lambda
isRaw is_raw_type
ArrayOf array_type
Get at
CheckOptions errors_of
annotTParams annot_tparams
AnonTParams anon_tparams
'''.strip().split('\n'))
# Methods whose name another function without an owner has with another meaning
CHOSEN_METHODS = dict(classBound='equality_bound_of')
CHOSEN_FIELDS = dict(Get='getter_call', Set='setter_call', ListLost='lists_lost', Else='otherwise', Enum='is_enum', In='is_in', Is='is_type', Loop='target_loop', Impl='is_impl', Const='is_const', Requires='required_version')
# Fields that hold something else than those of the same name in other records
CHOSEN_OF = {'KProp.Set': 'setter', 'Implies.Is': 'tested_type', 'Effect.Is': 'tested_type'}
# What Blood 0.0.26 refuses as the name of a field, a variable or a function without an owner, and what only as the last
KEYWORDS = set('''break const continue else ensures enum false fn for if let loop match move mut namespace priv recur
region requires return self struct test true while'''.split())
NO_FUNCTION = KEYWORDS | set('assert fail scope try'.split())
# Kotlin's and Java's names in comments and documents, which are no names of ours there
KEPT_IN_TEXT = set('''provideDelegate isInitialized enumEntries typeOf javaClass simpleName isInterface
KFunctionN JvmInline JvmName JvmStatic NoInfer ValueBased FunctionKeyMeta'''.split())


def snake(n):
    n = re.sub(r'([A-Z]{2,})s(?=[A-Z]|$|_)', lambda m: m.group(1)[0] + m.group(1)[1:].lower() + 's', n)
    n = re.sub(r'(?<=[a-z0-9])(?=[A-Z])|(?<=[A-Z])(?=[A-Z][a-z])', '_', n)
    n = re.sub('__+', '_', n).lower()
    return re.sub(r'\bk_(fun|function|prop|props|property)(?=_|$)', r'k\1', re.sub(r'_k_(fun|function|prop|props|property)(?=_|$)', r'_k\1', n))


def is_go(n): return re.search('[A-Z]', n) is not None
def new_name(n): return CHOSEN.get(n) or snake(n)
def new_method(n): return CHOSEN_METHODS.get(n) or new_name(n)
def new_field(n, owner=''): return CHOSEN_OF.get(owner.split('.')[-1] + '.' + n) or CHOSEN_FIELDS.get(n) or new_name(n)


# a type: ('n', full name, [args]) | ('f',[params],ret) | ('t',[parts]) | ('s',elem) | None
class Reader:
    def __init__(s,T,i,ns,world,tp=()): s.T,s.i,s.ns,s.w,s.tp=T,i,ns,world,tp
    def p(s): return s.T[s.i][1] if s.i<len(s.T) else ''
    def type(s):
        a=s.atom()
        if s.p()=='->':
            s.i+=1; r=s.type(); return ('f', a[1] if a and a[0]=='t' else [a], r)
        return a
    def atom(s):
        t=s.p()
        if t in('mut','move','view'): s.i+=1; return s.atom()
        if t=='(':
            s.i+=1; ps=[]
            while s.p()!=')' and s.p():
                ps.append(s.type())
                if s.p()==',': s.i+=1
                elif s.p()!=')': return None
            s.i+=1; return ('t',ps) if s.p()=='->' or len(ps)!=1 else ps[0]
        if t=='[':
            s.i+=1; e=s.type()
            while s.p() not in(']',''): s.i+=1
            s.i+=1; return ('s',e)
        if not s.T[s.i][0].startswith('id'): s.i+=1; return None
        path=[t]; s.i+=1
        while s.p()=='.' and s.T[s.i+1][0]=='id': path.append(s.T[s.i+1][1]); s.i+=2
        args=[]
        if s.p()=='<':
            s.i+=1
            while s.p()!='>' and s.p():
                args.append(s.type())
                if s.p()==',': s.i+=1
                elif s.p()!='>': return None
            s.i+=1
        n='.'.join(path)
        if n in s.tp: return ('v',n)
        return ('n',s.w.full(n,s.ns),args)

def subst(t,m):
    if t is None: return None
    if t[0]=='v': return m.get(t[1])
    if t[0]=='n': return ('n',t[1],[subst(a,m) for a in t[2]])
    if t[0]=='f': return ('f',[subst(a,m) for a in t[1]],subst(t[2],m))
    if t[0]=='t': return ('t',[subst(a,m) for a in t[1]])
    if t[0]=='s': return ('s',subst(t[1],m))
def unify(p,a,m):
    if p is None or a is None: return
    if p[0]=='v': m.setdefault(p[1],a); return
    if p[0]=='n' and a[0]=='n':
        if p[1]==a[1]:
            for x,y in zip(p[2],a[2]): unify(x,y,m)
        elif p[1]=='Vec' and len(p[2])==1 and a[2]: unify(p[2][0],a[2][0],m)
    if p[0]=='s':
        if a[0]=='s': unify(p[1],a[1],m)
        elif a[0]=='n' and a[2]: unify(p[1],a[2][0],m)
    if p[0]=='t' and a[0]=='t':
        for x,y in zip(p[1],a[1]): unify(x,y,m)

STD='''
Vec.get_view(x:Vec<T>)->Option<T>
Vec.get_cloned(x:Vec<T>)->Option<T>
Vec.pop(x:Vec<T>)->T
Vec.remove(x:Vec<T>)->T
Vec.last(x:Vec<T>)->Option<T>
Vec.first(x:Vec<T>)->Option<T>
Vec.view_of(x:Vec<T>)->[T]
Vec.clone(x:Vec<T>)->Vec<T>
Vec.slice(x:Vec<T>)->Vec<T>
Vec.filter(x:Vec<T>,f:T->bool)->Vec<T>
Vec.map(x:Vec<T>,f:T->U)->Vec<U>
Vec.any(x:Vec<T>,f:T->bool)->bool
Vec.all(x:Vec<T>,f:T->bool)->bool
Vec.find(x:Vec<T>,f:T->bool)->Option<T>
Vec.position(x:Vec<T>,f:T->bool)->Option<u64>
Vec.sort_by(x:Vec<T>,f:(T,T)->bool)->()
Vec.retain(x:Vec<T>,f:T->bool)->()
Vec.for_each(x:Vec<T>,f:T->())->()
Vec.into_iter(x:Vec<T>)->Vec<T>
Map.get(x:Map<K,V>,k:K)->V
Map.lookup(x:Map<K,V>,k:K)->Option<V>
Map.get_view(x:Map<K,V>,k:K)->Option<V>
Map.get_cloned(x:Map<K,V>,k:K)->Option<V>
Map.remove(x:Map<K,V>,k:K)->Option<V>
Map.keys_view(x:Map<K,V>)->[K]
Option.is_some(x:Option<T>)->bool
Option.is_none(x:Option<T>)->bool
Option.unwrap_or(x:Option<T>,y:T)->T
Option.map(x:Option<T>,f:T->U)->Option<U>
Option.clone(x:Option<T>)->Option<T>
'''
class World:
    def __init__(w,files,lex):
        w.types=set(); w.tparams={}; w.fields={}; w.variants={}; w.fns={}; w.consts={}; w.toks={}; w.byname=collections.defaultdict(set)
        w.nss=set(); w.kind={}; w.nl={}
        for f,s in files.items():
            T=[]; nl=set(); new=False
            for t in lex(s):
                if t[0]=='ws': new=new or '\n' in t[1]
                elif t[0]!='com':
                    if new: nl.add(len(T)); new=False
                    T.append(t)
            w.toks[f]=T; w.nl[id(T)]=nl
        for ph in(1,2):
            for f,T in w.toks.items(): w.scan(f,T,ph)
        for l in STD.split('\n'):
            if not l: continue
            T=[t for t in lex('fn '+l) if t[0]!='ws']; w.fn(T,0,'',('T','U','K','V'))
    def full(w,n,ns):
        a=ns
        if a+'.'+n in w.types: return a+'.'+n
        if n in w.types: return n
        return n
    def tps(w,T,j):
        """type parameters from <, returns the names and the index after >"""
        r=[]; d=0
        while 1:
            t=T[j][1]
            if t=='<': d+=1
            elif t=='>': d-=1
            elif d==1 and T[j-1][1] in('<',',') and T[j][0]=='id': r.append(t)
            j+=1
            if d==0: return r,j
    def fn(w,T,i,ns,extra=()):
        j=i+1; own=[]; tp=list(extra)
        while 1:
            name=T[j][1]; j+=1
            if T[j][1]=='<': q,j=w.tps(T,j); tp+=q
            if T[j][1]=='.': own.append(name); j+=1; continue
            break
        if T[j][1]!='(': return j
        j+=1; ps=[]; tp=[x.split('.')[-1] for x in tp]
        while T[j][1]!=')':
            while T[j][1] in('mut','move'): j+=1
            pn=T[j][1]; j+=1
            if T[j][1]!=':': return j
            r=Reader(T,j+1,ns,w,tp); t=r.type(); j=r.i
            while T[j][1] not in(',',')'): j+=1
            ps.append((pn,t))
            if T[j][1]==',': j+=1
        j+=1; ret=('t',[])
        if T[j][1]=='->' : r=Reader(T,j+1,ns,w,tp); ret=r.type(); j=r.i
        o='.'.join(own); o=w.full(o,ns) if o else ns
        w.fns[(o,name) ]=(ps,ret); return j
    def scan(w,f,T,ph):
        ns=''; i=0; n=len(T)
        while i<n:
            k,t=T[i]
            if k!='id': i+=1; continue
            if t=='namespace':
                j=i+1; ns=''
                while T[j][1]=='.' or T[j][0]=='id' and(j==i+1 or T[j-1][1]=='.'): ns+=T[j][1]; j+=1
                w.nss.add(ns); i=j; continue
            if t in('struct','enum','type','trait','service') and T[i+1][0]=='id' and T[i-1][1]!='.' and (t!='type' or T[i-1][1] in('pub','priv','}') ):
                j=i+2; full=ns+'.'+T[i+1][1]; tp=[]
                while T[j][1]=='.' : full+='.'+T[j+1][1]; j+=2
                if ph==1: w.types.add(full); w.kind[full]=t; w.byname[T[i+1][1]].add(ns)
                if T[j][1]=='<': tp,j=w.tps(T,j)
                w.tparams[full]=tp
                if ph==2 and t in('struct','enum'):
                    while T[j][1]!='{': j+=1
                    j+=1
                    if t=='struct': j=w.body(T,j,ns,tp,w.fields.setdefault(full,{}))
                    else: j=w.enum(T,j,ns,tp,full)
                i=j; continue
            if ph==2 and t=='fn' and T[i+1][0]=='id' : i=w.fn(T,i,ns); continue
            if ph==2 and t=='const' and T[i+2][1]==':':
                w.consts[ns+'.'+T[i+1][1]]=Reader(T,i+3,ns,w).type()
            i+=1
    def skip(w,T,j,ends):
        d=0
        while 1:
            t=T[j][1]
            if d==0 and t in ends and T[j][0]=='p': return j
            if T[j][0]=='p':
                if t in'({[': d+=1
                elif t in')}]': d-=1
            j+=1
    def body(w,T,j,ns,tp,out):
        while T[j][1]!='}':
            if T[j][1]=='@':
                j+=2
                if T[j][1]=='(': j=w.skip(T,j+1,(')',))+1
                continue
            if T[j][1] in('pub','priv',','): j+=1; continue
            nm=T[j][1]
            if T[j+1][1]!=':': j+=1; continue
            r=Reader(T,j+2,ns,w,tp); out[nm]=r.type(); j=r.i
            if T[j][1]=='=':
                # up to the comma or the next `name:` at this depth
                j+=1; d=0; ang=[]
                while 1:
                    t=T[j][1]
                    if T[j][0]=='p':
                        if d==0 and t in(',','}'): break
                        if t in'({[' or t=='<' and T[j-1][0]=='id' and T[j-1][1][0].isupper(): d+=1; ang.append(t)
                        elif t in')}]' or t=='>' and ang and ang[-1]=='<': d-=1; ang.pop()
                    elif d==0 and T[j][0]=='id' and (T[j+1][1]==':' or t in('pub','priv')) : break
                    j+=1
        return j+1
    def enum(w,T,j,ns,tp,full):
        V=w.variants.setdefault(full,{})
        while T[j][1]!='}':
            if T[j][0]!='id': j+=1; continue
            n=T[j][1]; j+=1; V[n]=[]
            if T[j][1]=='(':
                j+=1; k=0
                while T[j][1]!=')':
                    if T[j][0]=='id' and T[j+1][1]==':' : j+=2
                    r=Reader(T,j,ns,w,tp); t=r.type(); j=r.i; V[n].append((str(k),t)); k+=1
                    if T[j][1]==',': j+=1
                    elif T[j][1]!=')': break
                j=w.skip(T,j,(')',))+1
            elif T[j][1]=='{':
                o={}; j=w.body(T,j+1,ns,tp,o); V[n]=list(o.items())
        return j+1

class Function:
    """types inside one function: tokens from `fn` up to the next one"""
    def __init__(s,w,T,a,b,ns):
        s.w,s.T,s.a,s.b,s.ns=w,T,a,b,ns; s.busy=set(); s.memo={}
        s.nl=w.nl[id(T)]; s.match={}; st=[]
        for i in range(a,b):
            if T[i][0]=='p':
                if T[i][1] in'({[': st.append(i)
                elif T[i][1] in')}]' and st: o=st.pop(); s.match[o]=i; s.match[i]=o
            elif T[i][0]=='str':
                if T[i][1].startswith('}') and st and T[st[-1]][0]=='str': o=st.pop(); s.match[o]=i; s.match[i]=o
                if T[i][1].endswith('${'): st.append(i)
        s.tp=[]; s.params={}
        j=a+1
        while T[j][0]=='id':
            j+=1
            if T[j][1]=='<': q,j=w.tps(T,j); s.tp+=q
            if T[j][1]=='.': j+=1
            else: break
        if T[j][1]=='(' and j in s.match:
            e=s.match[j]; j+=1
            while j<e:
                while T[j][1] in('mut','move'): j+=1
                if T[j+1][1]!=':': break
                n=T[j][1]; r=Reader(T,j+2,ns,w,()) ; s.params[n]=r.type(); j=r.i
                while j<e and T[j][1]!=',': j+=1
                j+=1
    # ---- where a name comes from
    def enclosing(s,i):
        """the open brackets around i, innermost first"""
        r=[]; j=i-1
        while j>s.a:
            if j in s.match:
                if s.match[j]<j: j=s.match[j]-1; continue
                r.append(j)
            j-=1
        return r
    def var(s,name,i):
        key=(name,i)
        if key in s.memo: return s.memo[key]
        if key in s.busy or len(s.busy)>60: return None
        s.busy.add(key)
        try: r=s.var_(name,i)
        finally: s.busy.discard(key)
        s.memo[key]=r; return r
    def var_(s,name,i):
        T=s.T; j=i-1; enc=set(s.enclosing(i))
        # a comprehension binds after its use
        for o in s.enclosing(i):
            if T[o][1]=='[':
                e=s.match[o]; k=i
                while k<e:
                    if k in s.match and s.match[k]>k: k=s.match[k]
                    elif T[k]==('id','for') :
                        t=s.binder_for(k,name)
                        if t: return t
                    k+=1
        while j>s.a:
            if j in s.match and s.match[j]<j:
                # closed bracket: names in patterns in it still count, but not those of blocks
                if T[j][1]=='}' : 
                    o=s.match[j]
                    j=o-1; continue
            t=T[j]
            if t[0]=='id' and t[1]==name and T[j-1][1]!='.' and not(T[j+1][1]==':' and T[j-1][1] in'{,') or (t[0]=='id' and t[1]==name and T[j-1][1] in(':',) ):
                r=s.binding(j,name,enc,i)
                if r!='no': return r
            j-=1
        return s.params.get(name)
    def binder_for(s,k,name):
        T=s.T; j=k+1
        while T[j][1] in('mut','move','view'): j+=1
        if T[j][1]==name: return s.element(s.expr(j+2 if T[j+2][1] not in('mut','move') else j+3))
        if T[j][1]=='(':
            e=s.match[j]; names=[T[x][1] for x in range(j+1,e) if T[x][0]=='id']
            if name in names:
                t=s.element(s.expr(e+2))
                return t[1][names.index(name)] if t and t[0]=='t' and names.index(name)<len(t[1]) else None
    def element(s,t):
        if t is None: return None
        if t[0]=='s': return t[1]
        if t[0]=='n' and t[2]: return t[2][0] if len(t[2])==1 else ('t',t[2])
        if t[0]=='n':
            f=s.w.fns.get((t[1],'view')) or s.w.fns.get((t[1],'next'))
            if f and f[1] : return s.element(f[1])
    def binding(s,j,name,enc,use):
        """the type if token j binds the name, or 'no'"""
        T=s.T; b=T[j-1][1]; a=T[j+1][1]
        if b in('mut','move','view') and T[j-2][1] in('let','for'): b=T[j-2][1]
        if b=='let':
            if a==':': return Reader(T,j+2,s.ns,s.w,s.tp).type()
            if a=='=': return s.expr(j+2) if not(j+2<=use and s.inside(j+2,use)) else 'no'
            return None
        if b=='for': return s.binder_for(j-1 if T[j-1][1]=='for' else j-2,name)
        # in brackets of a pattern
        o=next(iter(s.enclosing(j)),None)
        if o is None: return 'no'
        # closure or its parameters:  { a, b =>    { (a, b) =>
        if T[o][1]=='{' or T[o][1]=='(' :
            q=o
            if T[o][1]=='(' and T[o-1][1]=='{' and T[s.match[o]+1][1]=='=>': q=o-1; deep=True
            else: deep=False
            if T[q][1]=='{':
                k=q+1; ok=True
                while T[k][1]!='=>':
                    if T[k][1] not in(',','(',')','mut','_','move') and T[k][0]!='id': ok=False;break
                    k+=1
                    if k>q+30: ok=False;break
                if ok and j<k and T[q+1][1]!='.':
                    if q not in enc: return 'no'
                    ps=s.closure(q)
                    names=[]; d=0; g=[]
                    for x in range(q+1,k):
                        if T[x][1]=='(' : d=1; g=[]
                        elif T[x][1]==')': d=0; names.append(g)
                        elif T[x][0]=='id' and T[x][1] not in('mut','move'): (g if d else names).append(T[x][1])
                    if not ps: return None
                    for x,nm in enumerate(names):
                        if x<len(ps):
                            if nm==name: return ps[x]
                            if isinstance(nm,list) and name in nm and ps[x] and ps[x][0]=='t' and nm.index(name)<len(ps[x][1]): return ps[x][1][nm.index(name)]
                    if len(ps)==1 and ps[0] and ps[0][0]=='t' and name in names and names.index(name)<len(ps[0][1]): return ps[0][1][names.index(name)]
                    return None
        # loop (i: T = ..)
        if T[o][1]=='(' and T[o-1][1]=='loop' and a in(':','='):
            return Reader(T,j+2,s.ns,s.w,s.tp).type() if a==':' else s.expr(j+2)
        # a pattern: go out to its outermost bracket
        path=[]; x=j; top=o
        while 1:
            if T[top][1]=='(':
                pos=0; d=0; k=top+1
                while k<x:
                    if k in s.match and s.match[k]>k: k=s.match[k]
                    elif T[k][1]==',': pos+=1
                    k+=1
                if T[top-1][0]=='id' and T[top-1][1][0].isupper(): 
                    path.append(('v',s.head(top-1),str(pos))); x=s.start(top-1)
                else: path.append(('t',pos)); x=top
            elif T[top][1]=='{' and T[top-1][0]=='id' and T[top-1][1][0].isupper():
                f=T[x-2][1] if T[x-1][1]==':' else T[x][1]
                if T[x-1][1] not in(':','{',','): return 'no'
                path.append(('v',s.head(top-1),f)); x=s.start(top-1)
            else: return 'no'
            # what stands before the pattern now?
            y=x-1
            while T[y][1]=='|':   # .A(x) | .B(x)
                y-=1
                if y in s.match and T[y][1] in')}': y=s.match[y]-1
                y=s.start(y)-1; x=y+1
            if T[y][1]=='let':
                k=s.match[top]+1
                src=s.expr(k+1) if T[k][1]=='=' else None; break
            if T[y][1]=='for': src=s.element(s.expr(s.match[top]+2)); break
            if T[y][1]=='is': src=s.before(y); break
            nxt=next(iter(s.enclosing(x)),None)
            if nxt is None: return 'no'
            if T[nxt][1]=='{' and s.arm(x,top):
                if nxt not in enc: return 'no'
                # in this arm?
                src=s.subject(nxt); 
                if src=='no': return 'no'
                break
            if T[nxt][1]=='(' or T[nxt][1]=='{': top=nxt; continue
            return 'no'
        for p in reversed(path):
            if src is None: return None
            if p[0]=='t': src=src[1][p[1]] if src[0]=='t' and p[1]<len(src[1]) else None
            else: src=s.payload(src,p[1],p[2])
        return src
    def inside(s,a,use): 
        # is `use` inside the initializer that begins at a? then the name is an older one
        return s.endof(a)>use
    def endof(s,a):
        """where the expression at a ends: a token on a new line that can't go on, or a bracket that closes"""
        T=s.T; k=a
        while k<s.b:
            if k>a and k in s.nl and T[k][1] not in('.','}',')',']','else','&&','||','?','??','+','-','|','catch') and T[k-1][1] not in('=','=>','&&','||','??','+','-','(','[','{',',','else','==','!=','in','is'): return k
            if k in s.match:
                if s.match[k]>k: k=s.match[k]+1; continue
                return k
            if k>a and T[k][1] in(',','let','while','for','return') : return k
            k+=1
        return k
    def arm(s,x,top):
        k=s.match[top]+1; T=s.T
        if k in s.nl and T[k][1]!='|': return False
        while T[k][1]=='|' or T[k][1]=='.' or T[k][0]=='id' and T[k][1][0].isupper() or k in s.match and s.match[k]>k and T[k-1][0]=='id' and T[k-1][1][0].isupper():
            k=s.match[k]+1 if k in s.match else k+1
        return T[k][1] in('=>','if')
    def subject(s,o):
        """what a match with its block at o looks at"""
        T=s.T; k=o-1
        while k>s.a:
            if k in s.match and s.match[k]<k: k=s.match[k]-1; continue
            if T[k][1]=='match': return s.expr(k+1)
            if T[k][1]=='catch' : return None
            if T[k][1] in('{','=>','let',';'): return 'no'
            k-=1
        return 'no'
    def head(s,i):
        a=s.start(i); return ''.join(s.T[k][1] for k in range(a,i+1))
    def start(s,i):
        while s.T[i-1][1]=='.' :
            if s.T[i-2][0]=='id' and i-2>s.a and s.T[i][0]=='id' and s.T[i-2][1] not in KEY and not(i-1 in s.nl and s.T[i][1][0].isupper()): i-=2
            else: return i-1
        return i
    def payload(s,t,variant,field):
        if t[0]!='n': return None
        v=variant.split('.')[-1]; n=t[1]
        if n=='Option': return t[2][0] if v=='Some' and t[2] else None
        if n=='Result': return t[2][0] if v=='Ok' and t[2] else (t[2][1] if len(t[2])>1 else None)
        m=dict(zip(s.w.tparams.get(n,[]),t[2]))
        V=s.w.variants.get(n)
        if V is None:
            r=s.w.fields.get(n,{}).get(field); return subst(r,m)
        for i,(f,ft) in enumerate(V.get(v,[])):
            if f==field or field.isdigit() and int(field)==i: return subst(ft,m)
    # ---- expressions
    def closure(s,q):
        """parameter types of the closure that opens at q"""
        T=s.T; k=q-1; pos=None
        if T[k][1] in('(',','):
            o=k if T[k][1]=='(' else next((e for e in s.enclosing(q)),None)
            if o is None or T[o][1]!='(' : return None
            pos=s.argno(o,q); callee=o-1
        else:
            pos=None; callee=k
            if T[k][1]==')':
                o=s.match[k]; pos=s.argno(o,k)+(0 if o+1==k else 1); callee=o-1
        if T[callee][0]!='id':
            if T[callee][1]=='>':
                d=0
                while 1:
                    d+=(T[callee][1]=='>')-(T[callee][1]=='<'); callee-=1
                    if d==0: break
            else: return None
        if T[callee][1]=='lend' and T[callee+1][1]=='<': return [Reader(T,callee+2,s.ns,s.w,s.tp).type()]
        sig=s.callee(callee)
        if not sig:
            # a function of std over a list: its closure takes elements
            if T[callee-1][1]!='.': return None
            r=s.before(callee-1,True)
            if r and r[0]=='ns' or r is None and T[callee-3][1]=='.' and T[callee-4][1]=='std':
                r=s.expr(callee+2) if T[callee+1][1]=='(' else None
            e=s.element(r) if r and r[0] in('s','n') else None
            return [e,e] if e else None
        ps,ret,m,shift=sig
        idx=(pos or 0)+shift if pos is not None else len(ps)-1
        if idx>=len(ps): return None
        # other arguments may say what the type parameters are
        t=ps[idx][1]
        if T[callee+1][1]=='(':
            o=callee+1; k=o+1; n=0
            while k<s.match[o]:
                if k!=q and n+shift<len(ps) and T[k][1]!='{': unify(ps[n+shift][1],s.expr(k),m)
                while k<s.match[o] and T[k][1]!=',': k=s.match[k]+1 if k in s.match and s.match[k]>k else k+1
                k+=1; n+=1
        t=subst(t,m)
        return t[1] if t and t[0]=='f' else None
    def argno(s,o,q):
        k=o+1; n=0
        while k<q:
            if k in s.match and s.match[k]>k: k=s.match[k]
            elif s.T[k][1]==',': n+=1
            k+=1
        return n
    def callee(s,i):
        """signature for the function named by the chain that ends at i: params, result, substitutions, 1 if the receiver was given"""
        T=s.T; name=T[i][1]
        if T[i-1][1]!='.':
            f=s.w.fns.get((s.ns,name))
            return (f[0],f[1],{},0) if f else None
        r=s.before(i-1,True)
        if r is None: return None
        if r[0]=='ns':
            f=s.w.fns.get((r[1],name)); return (f[0],f[1],{},0) if f else None
        if r[0]=='ty':
            f=s.w.fns.get((r[1][1],name)); m={}
            if f and r[1][2]:
                for a,b in zip(s.w.tparams.get(r[1][1],[]),r[1][2]): m[a]=b
            return (f[0],f[1],m,0) if f else None
        owner='Vec' if r[0]=='s' else r[1] if r[0]=='n' else None
        f=s.w.fns.get((owner,name)); m={}
        if not f and r[0]=='n' and r[2]: f=s.w.fns.get(('Vec',name)) if r[1] in('std.Vec',) else None
        if not f or not f[0]: return None
        unify(f[0][0][1],r if r[0]!='s' or f[0][0][1] and f[0][0][1][0]=='s' else ('n','Vec',[r[1]]),m)
        return f[0],f[1],m,1
    def before(s,d,ns_ok=False):
        """the type of what ends before token d (a dot or `is`)"""
        T=s.T; i=d-1
        # walk back over the chain
        while 1:
            t=T[i]
            if t[0]=='p' and t[1] in')]}' and i in s.match:
                o=s.match[i]
                p=T[o-1]
                if t[1]=='}' and p[1]==')': i=o-1; continue
                if t[1]=='}' and p[0]=='id' : i=o-1; continue
                if p[0]=='id' and p[1] not in KEY and T[o][1]!='{' : i=o-1; continue
                if p[1] in(')',']','?','}') and T[o][1]!='{' and not(p[1]=='}' ): i=o-1; continue
                if p[1]=='>' and T[o][1]=='(':
                    k=o-1; dd=0
                    while 1:
                        dd+=(T[k][1]=='>')-(T[k][1]=='<'); k-=1
                        if dd==0: break
                    i=k; continue
                i=o
            elif t[1]=='?': i-=1; continue
            elif t[1]=='>' :
                k=i; dd=0
                while 1:
                    dd+=(T[k][1]=='>')-(T[k][1]=='<'); k-=1
                    if dd==0 or k<s.a: break
                i=k; continue
            if T[i-1][1]=='.' and (T[i-2][0].startswith('id') or T[i-2][0]=='num' or T[i-2][1] in')]}?>') and T[i-2][1] not in KEY: i-=2; continue
            break
        return s.chain(i,d,ns_ok)
    def expr(s,i):
        """the type of the expression that begins at i"""
        T=s.T; t=T[i][1]
        if len(s.busy)>60: return None
        if t=='try':
            r=s.expr(i+1); return ('n','Result',[r]) if r else None
        if t in('move','mut','view'): return s.expr(i+1)
        if t=='if' or t=='match':
            k=i+1
            while k<s.b and T[k][1]!='{' or (k in s.match and T[k-1][0]=='id' and T[k-1][1][0].isupper() and t!='match'):
                k=s.match[k]+1 if k in s.match and s.match[k]>k else k+1
            if k>=s.b: return None
            if t=='match':
                e=s.match[k]; x=k+1
                while x<e:
                    if x in s.match and s.match[x]>x: x=s.match[x]+1; continue
                    if T[x][1]=='=>':
                        r=s.block(x+1) if T[x+1][1]=='{' else s.expr(x+1)
                        if r: return r
                    x+=1
                return None
            while 1:
                r=s.block(k)
                if r: return r
                e=s.match[k]
                if T[e+1][1]!='else': return None
                if T[e+2][1]=='if': return s.expr(e+2)
                k=e+2
        if t=='{': return s.block(i)
        if T[i][0]!='id' and t not in('(','['): return None
        return s.chain(i,None)
    def block(s,o):
        """the type of the last expression of a block"""
        T=s.T; e=s.match[o]; k=e-1
        if k==o: return None
        if T[k][1]=='}' and T[s.match[k]-1][0]!='id' or T[k][1]=='}' and T[s.match[k]-1][1]=='else':
            # an if or match at the end: find where it begins
            j=k
            while j>o:
                if j in s.match and s.match[j]<j: j=s.match[j]-1; continue
                if T[j][1] in('if','match') and T[j-1][1]!='else': return s.expr(j)
                if T[j][1]=='=>' or T[j][1]=='let': break
                j-=1
        return s.before(e)
    def chain(s,i,end,ns_ok=False):
        T=s.T; w=s.w; t=T[i]; cur=None
        stop=end if end is not None else s.b
        if t[1]=='(':
            e=s.match[i]
            parts=[]; k=i+1
            while k<e:
                parts.append(k)
                while k<e and T[k][1]!=',': k=s.match[k]+1 if k in s.match and s.match[k]>k else k+1
                k+=1
            cur=s.expr(parts[0]) if len(parts)==1 else ('t',[s.expr(p) for p in parts]); i=e+1
        elif t[1]=='[':
            e=s.match[i]; cur=('n','Vec',[s.expr(i+1) if e>i+1 else None]); i=e+1
        elif t[0].startswith('id'):
            v=s.var(t[1],i) if not t[1][0].isupper() else None
            if v is not None: cur=v; i+=1
            else:
                # a path of a package or type
                path=[t[1]]; k=i+1; best=None
                while k<=stop:
                    p='.'.join(path)
                    fullp=w.full(p,s.ns)
                    if fullp in w.types: best=('ty',fullp,k)
                    elif p in w.nss and best is None or p in w.nss and best and best[0]=='ns': best=('ns',p,k)
                    elif p in('Vec','Map','Set','Option','Result'): best=('ty',p,k)
                    if k<stop and T[k][1]=='.' and T[k+1][0]=='id' and k+1<stop+(0): path.append(T[k+1][1]); k+=2
                    else: break
                if best is None:
                    if T[i+1][1]=='(' and i+1<stop:
                        f=w.fns.get((s.ns,t[1])); cur=s.call(f[0],f[1],{},0,i+1) if f else None; i=s.match[i+1]+1
                        if cur is None: return None
                    else: return w.consts.get(s.ns+'.'+t[1])
                else:
                    kind,p,k=best
                    if kind=='ty':
                        args=[]
                        if k<stop and T[k][1]=='<':
                            r=Reader(T,k,s.ns,w,s.tp); r.i=k+1
                            while r.p()!='>' and r.p():
                                args.append(r.type())
                                if r.p()==',': r.i+=1
                                elif r.p()!='>': break
                            k=r.i+1
                        ty=('n',p,args)
                        if k>=stop: return ('ty',ty) if ns_ok else None
                        if T[k][1]=='{': cur=ty; i=s.match[k]+1
                        elif T[k][1]=='.' and T[k+1][0]=='id':
                            nm=T[k+1][1]
                            f=w.fns.get((p,nm))
                            if f:
                                m=dict(zip(w.tparams.get(p,[]),args))
                                if k+2<stop and T[k+2][1]=='(': cur=s.call(f[0],f[1],m,0,k+2); i=s.match[k+2]+1
                                else: return None
                            elif nm in w.variants.get(p,{}) or p in('Option',):
                                cur=ty; i=k+2
                                if i<stop and T[i][1] in'({' and nm in w.variants.get(p,{}) and w.variants[p][nm]: i=s.match[i]+1
                            elif p in('Vec','Map','Set') : cur=ty; i=s.match[k+2]+1 if k+2 in s.match else k+2
                            else: return None
                        else: return None
                    else:
                        if k>=stop: return ('ns',p) if ns_ok else None
                        nm=T[k+1][1]
                        f=w.fns.get((p,nm))
                        q=k+2
                        if f:
                            m={}
                            if T[q][1]=='<':
                                dd=0
                                while 1:
                                    dd+=(T[q][1]=='<')-(T[q][1]=='>'); q+=1
                                    if dd==0: break
                            if q<stop and T[q][1]=='(': cur=s.call(f[0],f[1],m,0,q); i=s.match[q]+1
                            else: return None
                        elif p+'.'+nm in w.consts: cur=w.consts[p+'.'+nm]; i=k+2
                        else: return None
        else: return None
        while i<stop and cur is not None:
            t=T[i]
            if end is None and i in s.nl and t[1]!='.': return cur
            if t[1]=='?': i+=1; continue
            if t[1]=='[':
                if not any(T[x][1] in('..','..=') for x in range(i,s.match[i])): cur=s.element(cur) if cur[0]!='n' or len(cur[2])==1 else cur[2][-1]
                i=s.match[i]+1; continue
            if t[1]=='.':
                k,nm=T[i+1]
                if k=='num':
                    cur=cur[1][int(nm)] if cur[0]=='t' and nm.isdigit() and int(nm)<len(cur[1]) else None; i+=2; continue
                if k!='id': return None
                q=i+2
                if q<stop and T[q][1]=='<' :
                    x=q; dd=0
                    while x<q+20:
                        dd+=(T[x][1]=='<')-(T[x][1]=='>'); x+=1
                        if dd==0: break
                    if T[x][1]=='(' and x<q+20: q=x
                isf=cur[0]=='n' and nm in w.fields.get(cur[1],{})
                if q<stop and (T[q][1]=='(' or T[q][1]=='{' and not isf) :
                    owner='Vec' if cur[0]=='s' else cur[1] if cur[0]=='n' else None
                    f=w.fns.get((owner,nm))
                    if not f and nm in('clone','to_vec','view','view_of'): i=s.match[q]+1; continue
                    if f and f[0]:
                        m={}; unify(f[0][0][1],('n','Vec',[cur[1]]) if cur[0]=='s' else cur,m)
                        cur=s.call(f[0],f[1],m,1,q)
                        i=s.match[q]+1
                        if T[q][1]=='(' and i<stop and T[i][1]=='{' and i in s.match and end is not None: i=s.match[i]+1
                        elif T[q][1]=='(' and i<s.b and T[i][1]=='{' and len(f[0])-1>s.argno(q,s.match[q])+(q+1<s.match[q]): i=s.match[i]+1
                        continue
                    return None
                if cur[0]=='n':
                    ft=w.fields.get(cur[1],{}).get(nm)
                    cur=subst(ft,dict(zip(w.tparams.get(cur[1],[]),cur[2]))); i+=2; continue
                return None
            if end is None and t[1]=='??': return cur[2][0] if cur[0]=='n' and cur[1]=='Option' and cur[2] else cur
            if end is None:
                if t[1] in('==','!=','<','>','<=','>=','&&','||','is','+','-','*','/','&','|','!','%'): return ('n','bool',[])
                return cur
            return None
        return cur
    def call(s,ps,ret,m,shift,o):
        T=s.T
        if T[o][1]=='(':
            k=o+1; n=0; e=s.match[o]
            while k<e:
                if n+shift<len(ps):
                    pt=ps[n+shift][1]
                    if T[k][1]=='{' and pt and pt[0]=='f': s.closure_result(pt,k,m)
                    elif pt and has_v(pt): unify(pt,s.expr(k),m)
                while k<e and T[k][1]!=',': k=s.match[k]+1 if k in s.match and s.match[k]>k else k+1
                k+=1; n+=1
            if e+1<s.b and T[e+1][1]=='{' and n+shift==len(ps)-1 and ps[-1][1] and ps[-1][1][0]=='f': s.closure_result(ps[-1][1],e+1,m)
        elif T[o][1]=='{' and ps and ps[-1][1] and ps[-1][1][0]=='f': s.closure_result(ps[-1][1],o,m)
        return subst(ret,m)
    def closure_result(s,pt,q,m):
        r=pt[2]
        if r and has_v(r) and subst(r,m) is None or r and r[0]=='v' and r[1] not in m:
            unify(r,s.block(q),m)
def has_v(t):
    if t is None: return False
    if t[0]=='v': return True
    if t[0]=='n': return any(map(has_v,t[2]))
    if t[0]=='t': return any(map(has_v,t[1]))
    if t[0]=='s': return has_v(t[1])
    return any(map(has_v,t[1])) or has_v(t[2])
KEY=set('if else match return let in is for while loop and or not move mut try fail break continue defer assert'.split())
ID = re.compile(r'(?:r#)?[A-Za-z_]\w*')
RAW = re.compile(r'b?r(#*)"')
PLAIN = re.compile(r'(?P<ws>\s+)|(?P<com>//[^\n]*)|(?P<id>(?!b?r#*"|b")(?:r#)?[A-Za-z_]\w*)|(?P<num>\d\w*(?:\.\d\w*)?)|(?P<p>->|=>|\.\.|[=!<>]=|&&|\|\||\?\?|[^\s"\'{}A-Za-z_0-9])')
DONE = {}
def lex(s):
    if s not in DONE: DONE[s]=split(s)
    return DONE[s]
def split(s):
    out=[]; i=0; n=len(s)
    # stack of open interpolations: brace depth and the quote to go on with
    stack=[]; depth=0
    def string(i, quote):
        """reads string text from i (after the opening quote or a closing brace); returns the next index and whether an interpolation opened"""
        b=i
        while i<n:
            c=s[i]
            if c=='\\': i+=2; continue
            if s.startswith(quote,i):
                i+=len(quote); out.append(('str',s[b:i])); return i,False
            if c=='$' and quote[0]=='"':
                if s.startswith('$$',i): i+=2; continue
                if s.startswith('${',i):
                    out.append(('str',s[b:i+2])); return i+2,True
                m=re.compile(r'[A-Za-z_]\w*').match(s,i+1)
                if m:
                    out.append(('str',s[b:i+1])); out.append(('id$',m.group())); i=b=m.end(); continue
            i+=1
        raise SyntaxError('string without end at %d' % s.count('\n',0,b))
    while i<n:
        m=PLAIN.match(s,i)
        if m: out.append((m.lastgroup,m.group())); i=m.end(); continue
        c=s[i]
        if s.startswith('//',i):
            j=s.find('\n',i); j=n if j<0 else j
            out.append(('com',s[i:j])); i=j; continue
        m=RAW.match(s,i)
        if m:
            e='"'+m.group(1); j=s.index(e,m.end())+len(e); out.append(('raw',s[i:j])); i=j; continue
        if c=='"' or s.startswith('b"',i):
            st=i; i+= 1 if c=='"' else 2
            q='"'
            if s.startswith('"""',st if c=='"' else st+1): q='"""'; i=(st if c=='"' else st+1)+3
            out.append(('str',s[st:i])); i,o=string(i,q)
            if o: stack.append((depth,q)); depth=0
            continue
        if c=="'":
            m=re.compile(r"'(?:\\(?:u\{[^}]*\}|x..|.)|[^\\'])'",re.S).match(s,i)
            if not m: raise SyntaxError('char at line %d: %r'%(s.count('\n',0,i)+1,s[i:i+12]))
            out.append(('chr',m.group())); i=m.end(); continue
        if c.isspace():
            j=i
            while j<n and s[j].isspace(): j+=1
            out.append(('ws',s[i:j])); i=j; continue
        m=ID.match(s,i)
        if m: out.append(('id',m.group())); i=m.end(); continue
        m=re.compile(r'\d\w*(?:\.\d\w*)?').match(s,i)
        if m: out.append(('num',m.group())); i=m.end(); continue
        if stack:
            if c=='{': depth+=1
            elif c=='}':
                if depth==0:
                    depth,q=stack.pop(); out.append(('str','}')); i,o=string(i+1,q)
                    if o: stack.append((depth,q)); depth=0
                    continue
                depth-=1
        for p in ('->','=>','..','==','!=','<=','>=','&&','||','??'):
            if s.startswith(p,i): break
        else: p=c
        out.append(('p',p)); i+=len(p)
    assert ''.join(t for _,t in out)==s
    return out

class Files:
    def __init__(s, texts):
        s.texts = texts
        s.w = World(texts, lex)
        s.notes = collections.defaultdict(list)
        s.now = {}  # the new name of each token of a file, the variable's one for `Record { name }`
        s.mine, s.their = collections.defaultdict(set), collections.defaultdict(set)
        s.consts = {c.rsplit('.', 1)[1] for c in s.w.consts}
        s.not_ours = {t.split('.')[-1] for t in s.w.types} | {v for vs in s.w.variants.values() for v in vs} | s.consts
        def add(o, n): (s.their if o.split('.')[0] in THEIR_SPACES else s.mine)[n].add(o)
        for o, n in s.w.fns:
            if is_go(n): add(o, n)
        for o, fields in s.w.fields.items():
            for n in fields:
                if is_go(n): add(o, n)
        for o, variants in s.w.variants.items():
            for v in variants.values():
                for n, _ in v:
                    if is_go(n): add(o, n)

    def note(s, what, f, T, i): s.notes[what].append((f, ' '.join(t[1] for t in T[max(0, i - 12):i + 4])))

    def rename(s, f):
        raw = lex(s.texts[f]); out = [t for _, t in raw]
        where = [i for i, t in enumerate(raw) if t[0] not in ('ws', 'com')]
        T = s.w.toks[f]; nl = s.w.nl[id(T)]
        package = f.rsplit('/', 1)[0]; is_theirs = package in THEIRS
        enums, structs = s.bodies(T)
        s.now[f] = now = [t[1] for t in T]
        ns = ''
        starts = [0] + [i for i, t in enumerate(T) if t[0] == 'id' and t[1] in ('fn', 'test') and i + 1 < len(T) and T[i + 1][0] in ('id', 'str') and T[i - 1][1] != '.'] + [len(T)]
        for a, b in zip(starts, starts[1:]):
            F = None
            for i in range(a, b):
                k, n = T[i]
                if k == 'id' and n == 'namespace':
                    j = i + 1; ns = ''
                    while j < len(T) and (T[j][1] == '.' or T[j][0] == 'id' and (j == i + 1 or T[j - 1][1] == '.')): ns += T[j][1]; j += 1
                if not k.startswith('id') or not is_go(n): continue
                if n[0].isupper() and n not in s.mine and n not in s.consts: continue
                if F is None: F = Function(s.w, T, a, b, ns)
                r = s.decide(f, T, i, ns, F, nl, is_theirs, enums, structs)
                if r: out[where[i]] = r; now[i] = r.split(': ')[-1]
        for i, (k, t) in enumerate(raw):
            if k == 'com': out[i] = s.text(t, f)
            # a field that a tool of ours looks for, like "FunDecl.Once"
            m = re.fullmatch(r'([A-Z]\w*)\.(\w+)"', t) if k == 'str' else None
            if m and is_go(m[2]) and any(x.split('.')[-1] == m[1] and m[2] in fields for x, fields in s.w.fields.items() if x in s.mine[m[2]]):
                out[i] = m[1] + '.' + new_field(m[2], m[1]) + '"'
            # a function that the test of stack traces has as its example
            if f == 'rt/trace.blood' and k in ('com', 'str'): out[i] = out[i].replace('inferProp', new_name('inferProp'))
        return ''.join(out)

    def bodies(s, T):
        enums, structs = set(), set()
        for i, t in enumerate(T):
            if t[0] == 'id' and t[1] in ('enum', 'struct') and T[i - 1][1] != '.' and T[i + 1][0] == 'id':
                j = i + 2
                while T[j][1] not in ('{', ';'): j += 1
                d = 0; k = j
                while True:
                    if T[k][0] == 'p': d += (T[k][1] in '({[') - (T[k][1] in ')}]')
                    k += 1
                    if d == 0: break
                (enums if t[1] == 'enum' else structs).update(range(j, k))
        return enums, structs

    def decide(s, f, T, i, ns, F, nl, is_theirs, enums, structs):
        """the new name for the token, or None"""
        w = s.w; n = T[i][1]; upper = n[0].isupper()
        before = T[i - 1][1]; after = T[i + 1][1] if i + 1 < len(T) else ''
        if before == '.':
            a0 = i
            while T[a0 - 1][1] == '.' and T[a0 - 2][0].startswith('id') and T[a0 - 2][1] not in KEY and T[a0][0] == 'id': a0 -= 2
            pure = T[a0 - 1][1] != '.'
            # the definition of a method
            if T[a0 - 1][1] == 'fn': return None if is_theirs or s.goes_on(T, i) else new_method(n)
            if T[i - 2][1] == '>' and s.defines(T, i): return None if is_theirs or s.goes_on(T, i) else new_method(n)
            if pure:
                path = '.'.join(t[1] for t in T[a0:i:2]); full = path + '.' + n
                root = T[a0][1]
                known = F.var(root, a0) if F and not root[0].isupper() and T[a0][0] == 'id' else None
                if full in w.types or root in ('std', 'cli'): return None
                if full in w.consts and (known is None or not s.member(known, n)): return s.constant(full)
                owner = path if (path, n) in w.fns else w.full(path, ns) if (w.full(path, ns), n) in w.fns else None
                if owner and (known is None or path in w.nss and T[a0][1] in w.nss and not s.member(known, n)):
                    return None if owner.split('.')[0] in THEIR_SPACES else new_method(n) if owner in w.types else new_name(n)
                if w.full(path, ns) in w.types: return None
                if path in w.nss and known is None and F and root not in F.params:
                    if not s.binds(T, F, root): s.note('unknown name of a package', f, T, i); return None
            else:
                q = T[i - 2]
                ends = q[0] in ('num', 'str', 'raw', 'chr') or q[0].startswith('id') and q[1] not in KEY or q[1] in (')', ']', '}', '?', '>')
                if not ends: return None
                if T[i - 2][1] == '>' and s.generic(T, i): return None
            arm = upper and i - 1 in nl
            if arm:
                k = i + 1
                if T[k][1] in ('(', '{'):
                    d = 0
                    while True:
                        d += (T[k][1] in ('(', '{')) - (T[k][1] in (')', '}')); k += 1
                        if d == 0: break
                if T[k][1] in ('=>', '|', 'if'): return None
            if T[i - 2][0] == 'id' and T[i - 2][1] in KEY: return None
            here = n in s.mine; there = n in s.their
            if arm or here and there and (is_theirs or f.startswith('compiler/inline/') or re.search(r'\b(classfile|codegen)\.', s.texts[f])):
                t = F.before(i - 1, True) if F else None
                o = 'Vec' if t and t[0] == 's' else t[1] if t and t[0] == 'n' else None
                if o and (n in w.fields.get(o, {}) or (o, n) in w.fns):
                    return None if o.split('.')[0] in THEIR_SPACES else s.field_or_fn(o, n, after)
                if arm: return None
                side = s.by_members(T, F, i, nl)
                if side is None:
                    s.note('unknown owner, taken as ours', f, T, i)
                elif side: return None
            elif there and not here: return None
            elif not here:
                if not upper: s.note('unknown member', f, T, i)
                return None
            return s.any_kind(n, after, f, T, i, F)
        if before == 'fn':
            return None if is_theirs or s.goes_on(T, i) else new_name(n)
        o = s.opener(T, i)
        if o is not None and T[o][1] == '<' and upper: return None
        if o is not None and T[o][1] == '{':
            label = after == ':' and (before in ('{', ',', 'pub', 'priv') or i in nl or i in structs or i in enums)
            head = T[o - 1]
            literal = head[0] == 'id' and head[1][0].isupper() and i not in enums and i not in structs or head[1] == '>' and i not in enums and i not in structs or T[o - 1][1] == '.'
            short = literal and before in ('{', ',') and after in (',', '}')
            if label and (i in structs or i in enums):
                return None if is_theirs else new_field(n, s.header(T, o))
            if short and not s.is_field(T, o, n, ns): short = False
            if label and literal or short:
                a0 = o - 1
                if head[1] == '>':
                    d = 0
                    while True:
                        d += (T[a0][1] == '>') - (T[a0][1] == '<'); a0 -= 1
                        if d == 0: break
                e = a0
                while T[a0 - 1][1] == '.' and T[a0 - 2][0] == 'id' and T[a0 - 2][1] not in KEY: a0 -= 2
                path = '.'.join(t[1] for t in T[a0:e + 1:2]); t = w.full(path, ns)
                if t not in w.types:
                    v = path.split('.')[-1]; e_ = w.full('.'.join(path.split('.')[:-1]), ns)
                    owners = [e_] if e_ in w.variants else [x for x, vs in w.variants.items() if any(m == n for m, _ in vs.get(v, []))]
                    if T[a0 - 1][1] == '.' and not owners or T[o - 1][1] == '.': owners = list(s.mine.get(n, ())) + list(s.their.get(n, ()))
                    sides = {x.split('.')[0] in THEIR_SPACES for x in owners}
                    if len(sides) != 1: s.note('unknown record', f, T, i)
                    keep = sides == {True}
                else: keep = t.split('.')[0] in THEIR_SPACES
                field = n if keep else new_field(n, t if t in w.types else '')
                if not short: return None if field == n else field
                var = n if is_theirs or upper and n not in s.mine else new_name(n)
                if upper: s.note('a variable with a capital', f, T, i)
                return field if field == var else field + ': ' + var
        if upper:
            if i in enums or i in structs or ns + '.' + n in w.types: return None
            if (ns, n) in w.fns: return None if is_theirs else new_name(n)
            if ns + '.' + n in w.consts and not is_theirs: return s.constant(ns + '.' + n)
            return None
        if is_theirs:
            if after == ':' and n in s.mine: s.note('a label in their files', f, T, i)
            return None
        if ns + '.' + n in w.consts and (before == 'const' or F.var(n, i) is None): return s.constant(ns + '.' + n)
        return new_name(n)

    def is_field(s, T, o, n, ns):
        """whether what stands before the brace at o has a field n. If not, it is a block like `if x is .A { n }`"""
        if T[o - 1][1] in ('>', '.'): return True
        name = T[o - 1][1]
        return any(x.split('.')[-1] == name and n in fields for x, fields in s.w.fields.items()) or any(n == m for vs in s.w.variants.values() for m, _ in vs.get(name, []))
    def constant(s, full):
        space, n = full.rsplit('.', 1)
        return None if space in THEIR_SPACES or space == 'langfeat' and n[0].isupper() or n == n.upper() else snake(n).upper()
    def generic(s, T, i):
        """whether `>.` ends the arguments of a type"""
        d = 0; k = i - 2
        while k > 0:
            d += (T[k][1] == '>') - (T[k][1] == '<'); k -= 1
            if d == 0: break
        return T[k][1][0].isupper()
    def any_kind(s, n, after, f, T, i, F):
        if after == '(' and any((o, n) in s.w.fns and o in s.w.types for o in s.mine[n]): return new_method(n)
        if any(x.endswith('.' + n) for x in CHOSEN_OF):
            t = F.before(i - 1, True)
            if t and t[0] == 'n' and n in s.w.fields.get(t[1], {}): return new_field(n, t[1])
            s.note('one of several records with this field', f, T, i)
        return new_field(n)
    def field_or_fn(s, o, n, after): return new_method(n) if (o, n) in s.w.fns and after in ('(', '{') else new_field(n, o)
    def header(s, T, o):
        """the name of the struct whose body opens at o"""
        k = o
        while k > 0 and T[k][1] not in ('struct', 'enum'): k -= 1
        return T[k + 1][1]
    def member(s, t, n): return t[0] == 'n' and (n in s.w.fields.get(t[1], {}) or (t[1], n) in s.w.fns)
    def binds(s, T, F, name): return any(T[j][1] == name and T[j - 1][1] != '.' and T[j + 1][1] in ('=', '=>', ':', ',', ')', 'in') for j in range(F.a, F.b - 1))
    def goes_on(s, T, i):
        """whether the name is a part of a path in a definition, so a type or a package, and not what is defined"""
        k = i + 1
        if T[k][1] == '<':
            d = 0
            while True:
                d += (T[k][1] == '<') - (T[k][1] == '>'); k += 1
                if d == 0: break
        return T[k][1] == '.'
    def defines(s, T, i):
        d = 0; k = i - 2
        while k > 0:
            d += (T[k][1] == '>') - (T[k][1] == '<'); k -= 1
            if d == 0: break
        return T[k - 1][1] == 'fn'
    def opener(s, T, i):
        """the bracket around the token, also a `<` of type parameters"""
        d = 0; angle = 0; k = i - 1
        while k >= 0 and i - k < 4000:
            t = T[k][1]
            if T[k][0] == 'p':
                if t in ')}]': d += 1
                elif t in '({[':
                    if d == 0: return k
                    d -= 1
                elif d == 0 and t == '>' and T[k - 1][1] != '-': angle += 1
                elif d == 0 and t == '<' and T[k - 1][0] == 'id':
                    if angle: angle -= 1
                    elif T[k - 2][1] in ('fn', 'struct', 'enum', 'trait', 'type', '.') or T[k - 1][1] == 'impl': return k
            elif T[k][0] == 'str':
                if t.startswith('}'): d += 1
                if t.endswith('${'):
                    if d == 0: return k
                    d -= 1
            k -= 1
        return None

    def by_members(s, T, F, i, nl):
        """whether only their types, or only ours, have all the members that this function uses of the same thing"""
        k = i - 2; w = s.w
        while k > F.a and (T[k][1] in ('.', '(', ')', '[', ']') or T[k][0] in ('id', 'num')) and T[k][1] not in KEY and k + 1 not in nl:
            if T[k][1] in ('(', '[') and F.match.get(k, 0) > i: break
            if T[k][0] == 'id' and T[k - 1][1] != '.': k -= 1; break
            k -= 1
        pre = [t[1] for t in T[k + 1:i]]
        if not pre: return None
        seen = {T[x + len(pre)][1] for x in range(F.a, F.b - len(pre)) if [y[1] for y in T[x:x + len(pre)]] == pre and T[x - 1][1] != '.'}
        have = [o for o in w.types if all(m in w.fields.get(o, {}) or (o, m) in w.fns for m in seen)]
        sides = {o.split('.')[0] in THEIR_SPACES for o in have}
        return sides.pop() if len(sides) == 1 else None

    def text(s, t, f):
        """a comment or a document"""
        def one(m):
            owner, n = m.group(1), m.group(2)
            if not is_go(n) or n not in s.mine: return m.group()
            if owner:
                o = owner[:-1].split('.')[-1]
                if o in THEIR_SPACES: return m.group()
                owners = {x for x in s.mine[n] if x in (o, owner[:-1]) or x.split('.')[-1] in (o, o + 'Ptr')}
                if owners and not any(x + '.' + n in s.w.types for x in owners | {o}):
                    return owner + (new_method(n) if any((x, n) in s.w.fns for x in owners) else new_field(n, o))
            if n in KEPT_IN_TEXT or n in s.their: return m.group()
            if n[0].isupper():
                # like `ArrayElems`, but not a type, a variant or a single word
                if not re.search('[a-z].*[A-Z]', n) or n in s.not_ours: return m.group()
                return (owner or '') + (new_name(n) if any((x, n) in s.w.fns for x in s.mine[n]) else new_field(n))
            if n in CHOSEN_METHODS and '.' + n + '(' in s.texts[f]: return (owner or '') + new_method(n)
            s.notes['words in text'].append((n, f))
            return (owner or '') + new_name(n)
        return re.sub(r'(?<![\w/$@:-])((?:[A-Za-z_]\w*\.)+)?([A-Za-z_]\w*)(?![\w/-])', one, t)

def main():
    if subprocess.check_output(['git', 'rev-parse', '--show-prefix'], text=True).strip(): sys.exit('Run it in the root of the checkout')
    listed = subprocess.check_output(['git', 'ls-files'], text=True).split('\n')
    texts = {f: open(f).read() for f in listed if f.endswith('.blood') and not f.startswith('tests/')}
    files = Files(texts); changed = 0; dry = '--dry' in sys.argv
    result = {f: files.rename(f) for f in texts}
    for f in listed:
        if f.endswith('.md') and (f.startswith('docs/') or '/' not in f): texts[f] = open(f).read(); result[f] = files.text(texts[f], f)
    for f, t in result.items():
        if t != texts[f]:
            changed += 1
    problems = check({f: t for f, t in result.items() if f.endswith('.blood')}, files)
    for what, l in files.notes.items():
        if what == 'words in text':
            if '--words' in sys.argv: print(what, dict(collections.Counter(n for n, _ in l)))
            continue
        print(f'{what}: {len(l)}')
        for f, x in l[:200]: print(f'    {f}: {x}')
    for p in problems: print(p)
    if problems: sys.exit('No file was changed. Give one of the two names another one, commit that and run this again.')
    if not dry:
        for f, t in result.items():
            if t != texts[f]: open(f, 'w').write(t)
    print(f'{changed} files changed')

def functions(T):
    """the full name of each function that is defined, without type parameters"""
    ns = ''
    for i, t in enumerate(T):
        if t == ('id', 'namespace'): ns = T[i + 1][1]
        if t != ('id', 'fn') or i + 1 == len(T) or T[i + 1][0] != 'id' or T[i - 1][1] == '.': continue
        j = i + 1; name = ns
        while T[j][0] == 'id' or T[j][1] in ('.', '<'):
            if T[j][1] == '<':
                d = 0
                while True:
                    d += (T[j][1] == '<') - (T[j][1] == '>'); j += 1
                    if d == 0: break
                continue
            if T[j][0] == 'id': name += '/' + T[j][1]
            j += 1
        yield name

def check(result, files):
    """names that became the same as another one, or a word of the language"""
    problems = []; old = files.w; new = World(result, lex)
    now = collections.defaultdict(set)
    for f, T in old.toks.items():
        for a, b in zip(functions(T), functions(new.toks[f])): now[b].add(a)
    # Two files can have a function of their own with one name, so only different names that became one count
    for n, was in sorted(now.items()):
        if len(was) > 1: problems.append(f'two functions are now {n}: {sorted(was)}')
        if n.count('/') == 1 and n.split('/')[1] in NO_FUNCTION and n not in was: problems.append(f'{n} is a word of the language')
    if len(new.consts) != len(old.consts): problems.append('two constants have one name now')
    for o, fields in old.fields.items():
        after = new.fields.get(o, {})
        if len(after) != len(fields): problems.append(f'two fields of {o} have one name now')
        for n in after.keys() - fields.keys():
            if n in KEYWORDS: problems.append(f'{o}.{n} is a word of the language')
    for o, variants in old.variants.items():
        for v, fields in variants.items():
            if len(set(dict(fields))) != len(set(dict(new.variants[o][v]))): problems.append(f'two fields of {o}.{v} have one name now')
    # Two variables, or a variable and a function without an owner, that code of one function or test uses
    for f, T in old.toks.items():
        names = files.now[f]
        starts = [0] + [i for i, t in enumerate(T) if t[0] == 'id' and t[1] in ('fn', 'test') and i + 1 < len(T) and T[i + 1][0] in ('id', 'str') and T[i - 1][1] != '.'] + [len(T)]
        for a, b in zip(starts, starts[1:]):
            seen = collections.defaultdict(set)
            for i in range(a, b):
                if not T[i][0].startswith('id') or T[i - 1][1] == '.': continue
                if T[i + 1 if i + 1 < len(T) else i][1] == ':' and T[i - 1][1] not in ('let', 'mut', 'move', '(') and is_label(files, T, i): continue
                seen[names[i]].add(T[i][1])
                if names[i] != T[i][1] and names[i] in KEYWORDS: problems.append(f'{f}: {T[i][1]} becomes {names[i]}, a word of the language')
            for n, both in seen.items():
                if len(both) > 1: problems.append(f'{f}: {" ".join(t[1] for t in T[a:a + 4])}: {sorted(both)} are one name now')
    return problems

def is_label(files, T, i):
    o = files.opener(T, i)
    return o is not None and T[o][1] == '{'

if __name__ == '__main__': main()
