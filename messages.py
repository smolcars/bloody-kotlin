"""Writes messages with string interpolation instead of Go's Printf. Run it at the root of a checkout, as often as needed.
messages.py [tests]: prints the calls that it leaves alone."""
import re,subprocess,sys
from pathlib import Path
TESTS='tests' in sys.argv[1:]
def close(s,i):
    d=1
    while d:
        ch=s[i]
        if ch=='"': i=string(s,i)
        elif ch=="'" and re.match(r"'(\\.|[^\\'])'",s[i:i+4]): i+=2 if s[i+1]!='\\' else 3
        elif ch in '([{': d+=1
        elif ch in ')]}': d-=1
        i+=1
    return i-1
def string(s,i):
    """The end of the literal that starts at i, with its interpolations."""
    i+=1
    while s[i]!='"':
        if s[i]=='\\': i+=2
        elif s.startswith('$$',i): i+=2
        elif s.startswith('${',i): i=close(s,i+2)+1
        else: i+=1
    return i
def split(s):
    out=[];i=st=0
    while i<len(s):
        ch=s[i]
        if ch=='"': i=string(s,i)
        elif ch in '([{': i=close(s,i+1)
        elif ch=='<' and (m:=re.match(r'<[\w.:]+(<[\w.:, ()<>]*>)?(, ?[\w.]+(<[\w., ]*>)?)*>[({]?',s[i:])) and i and s[i-1].isalnum() and m[0][-1] in '({': i+=len(m[0])-2
        elif ch==',': out.append(s[st:i].strip()); st=i+1
        i+=1
    if s[st:].strip(): out.append(s[st:].strip())
    return out
def literal(x):
    x=x.strip()
    return x[1:-1] if x[:1]=='"' and string(x,0)==len(x)-1 else None
def whole(x,start):
    """What the call in x that starts with start takes, if x is nothing else."""
    if x.startswith(start) and close(x,len(start))==len(x)-1: return x[len(start):-1]
def chained(x):
    """x can be followed by a method."""
    i=0
    while i<len(x):
        if x[i]=='"': i=string(x,i)
        elif x[i] in '([{': i=close(x,i+1)
        elif x[i] in ' \n!-' : return False
        i+=1
    return not x.startswith(('{','if ','match '))
def on(x,call): return (x if chained(x) else f'({x})')+call
class Odd(Exception): pass
def hole(x):
    if '\n' in x: raise Odd('more than one line: '+x[:80])
    if x[:1]=='(' and close(x,1)==len(x)-1 and len(split(x[1:-1]))==1: x=x[1:-1]
    return '${'+x+'}'
def text(x):
    """The inside of a literal with the text of x, an rt.Str."""
    x=x.strip()
    if x in('rt.Str { v: 0 }','rt.Str {}','rt.Str.empty()'): return ''
    if (a:=whole(x,'rt.text('))is not None and literal(a)is not None: return literal(a)
    if (a:=whole(x,'rt.Str.of('))is not None: return literal(a) if literal(a)is not None else hole(a)
    if (a:=whole(x,'rt.Str.from_i64('))is not None: return hole(a)
    if x.endswith(')'):
        i=x.rfind('.concat(')
        while i>0:
            if close(x,i+8)==len(x)-1 and chained(x[:i]): return text(x[:i])+text(x[i+8:-1])
            i=x.rfind('.concat(',0,i)
    return hole(on(x,'.to_str()'))
def plain(x):
    """The same as a str."""
    t=text(x)
    if x.strip().startswith('rt.Str.from_i64('): return f'"{t}"'
    if t.startswith('${') and close(t,2)==len(t)-1: return t[2:-1]
    return f'"{t}"'
BOX=re.compile(r'rt\.Iface \{ t: typeid\.T_(\w+)(?:, k: \d+)?, d: (.*) \}$',re.S)
THING='\x01' # What a test prints with reflection
DUMP=re.compile(r'typeid\.T_(syntax_|classfile_|inline_|psi_|types_|map_|__|_\d)')
def seen(v,x):
    """What a failed test says about x, or nothing if value knows better."""
    kind=v[-1]
    if (m:=re.match(r'syntax\.ErrorPtr\.as_node\((.*)\)$',x)): return hole(m[1]+'.Error().to_str()')
    if x in('e','failed','missing','cause','error','problem') or re.fullmatch(r'\w*[eE]rr\w*',x) or re.match(r'(archive\.message_of|disk\.failure)\(',x): return hole(f'harness.text_of({x})')
    if kind=='x' and (a:=whole(x,'bridge.bytes('))is not None: return hole(f'harness.hex({a})')
    if v=='%v' and (a:=whole(x,'bridge.bytes('))is not None: return hole(f'harness.hex({a})')
    if (a:=whole(x,'bridge.integer('))is not None and v in('%02d','%03d'): return hole(f'harness.digits({a}, {v[2]})')
    if re.search(r'\.(any|as_node)\(\)$',x) or re.match(r'syntax\.\w+\.as_node\(',x): return THING
    m=BOX.match(x)
    if not m: return None
    t,d=m[1],m[2]; n=d[:-9] if d.endswith('.to_u64()') else d
    p=re.match(r'rt\.Ptr\.new<(.*?)>\((.*)\)\.h\.to_u64\(\)$',d)
    if t=='bool' and (a:=whole(d,'gen.bool_bits('))is not None: return hole(a)
    if t in('float32','float64') and (a:=whole(d,'std.f64.to_bits('))is not None and kind=='v': return hole(a[:-9] if a.endswith('.to_f64()') else a)
    if p and t in('___syntax_Error','__syntax_Error','____syntax_Error'): return hole(f'harness.problems({p[2]})')
    if p and t in('__int','___int'): return hole(f'harness.numbers({p[2]})')
    if p and t in('__int32','___int32'): return hole(f'harness.short_numbers({p[2]})')
    if p and t=='_32_uint8' and kind=='x': return hole(f'harness.digest({p[2]})')
    if t in('uint8','int32') and kind in 'qc':
        one=f'rt.Str.from_rune({n if t=="int32" else on(n,".to_i32()")}).to_str()'
        return hole(f'display.quote({one})' if kind=='q' else one)
    if (h:=re.fullmatch(r'%(#?)(?:0(\d+))?([xX])',v)) and re.match(r'u?int',t):
        number=on(n,'.to_u32().to_u64()') if t=='int32' else on(n,'.to_u64()') if d.endswith('.to_u64()') else n
        return ('0x' if h[1] else '')+hole(f'std.text.fmt_hex_u64({number}, {h[2] or 1})')
    if t in('types_ReturnValue','syntax_Visibility','psi_NodeID'): return hole(n)
    if DUMP.match('typeid.T_'+t): return THING
def value(v,x,named):
    if re.search(r'\w\(?\)?\.shown\(\)$',x) and v in('%v','%+v','%s'): return hole(x)
    if TESTS and x.startswith('class_summary('): return hole(x)
    if x.startswith('shown_time(') and v=='%v': return hole(x)
    if TESTS and x=='e.value()' and v=='%v': return hole('harness.text_of(e.value())')
    if TESTS and v=='%+v' and x.startswith('bridge.text('): v='%v'
    if TESTS and (r:=seen(v,x)): return r
    kind=v[-1]; flags=v[1:-1]
    def quoted(t): return hole(f'display.quote({t})')
    if (a:=whole(x,'bridge.text('))is None and (m:=BOX.match(x)) and m[1]=='string' and m[2].endswith('.v'): a=m[2][:-2]
    if a is not None:
        if kind in 'sv' and not flags: return text(a)
        if kind=='q' and not flags: return quoted(plain(a))
        if kind=='s' and re.match(r'-\d+$',flags) and '$' not in text(a) and '\\' not in text(a): return text(a).ljust(int(flags[1:]))
        raise Odd(v+' '+x)
    if (a:=whole(x,'bridge.integer('))is not None and v in('%d','%v'): return hole(a)
    if TESTS and (a:=whole(x,'bridge.strings('))is not None and v in('%v','%q','%s'): return hole(f'harness.listed{"_quoted" if v=="%q" else ""}({a})')
    if TESTS and re.fullmatch(r'\w*[eE]rr\w*|error|problem',x) and v in('%v','%s'): return hole(f'harness.text_of({x})')
    if (a:=whole(x,'bridge.boolean('))is not None and v in('%t','%v'): return hole(a)
    if (a:=whole(x,'bridge.kotlin_type('))is not None and v in('%s','%v'):
        return hole(f'{named}.shown({a})') if named else hole(on(a,'.String().to_str()'))
    if m and v in('%s','%v','%d'):
        t,d=m[1],m[2]
        if t=='fs_FileMode': raise Odd(x)
        n=d[:-9] if d.endswith('.to_u64()') else d
        if t=='types_Variance': return hole(f'types.Variance_String({n}).to_str()')
        if t=='syntax_Kind' and v!='%d': return hole(f'syntax.Kind_String({n}).to_str()')
        if t=='syntax_Pos' and v!='%d' and (p:=re.match(r'rt\.Ptr\.new<syntax\.Pos>\((.*)\)\.h\.to_u64\(\)$',d)): return hole(on(p[1],'.String().to_str()'))
        if t=='time_Duration' and v!='%d': return hole(f'rt.duration.format({n})')
        if t in('int','int64','int32','int8','int16','uint8','uint16','uint32','uint64') and v!='%s': return hole(n)
    if (a:=whole(x,'bridge.bytes('))is not None and v in('%s','%q'):
        if v=='%q': return hole(f'display.quote(rt.Str.from_bytes({a}).to_str())')
    if a is not None and v=='%s': return hole(f'rt.Str.from_bytes({a}).to_str()')
    if x in('err','error','cause','wrong','shared_error') and v in('%v','%s'): return hole(f'gen.m_Error({x}).to_str()')
    raise Odd(v+' '+x[:100])
VERB=re.compile(r'%[-+# 0-9.*\[\]]*[a-zA-Z%]')
def message(fmt,words,named=None,talks=False):
    f=None
    for start in('rt.text(','rt.Str.of('):
        if (a:=whole(fmt,start))is not None: f=literal(a)
    if f is None: f=literal(fmt)
    if f is None:
        raise Odd('format '+fmt[:80])
    if words in(None,'rt.Slice<rt.Iface> {}','[]'): xs=[]
    else:
        w=words
        for start in('rt.slice_of<rt.Iface>(','rt.slice_of('):
            if (a:=whole(w,start))is not None: w=a
        if not(w[:1]=='[' and close(w,1)==len(w)-1): raise Odd('list '+w[:80])
        xs=split(w[1:-1])
    out='';at=n=0
    for v in VERB.finditer(f):
        if TESTS and (k:=re.fullmatch(r'%\[(\d)\](.)',v[0])): out+=f[at:v.start()]+value('%'+k[2],xs[int(k[1])-1],named)
        elif v[0].endswith('%'): out+=f[at:v.start()]+'%'
        else:
            if n==len(xs) or '[' in v[0]: raise Odd('count '+f[:60])
            out+=f[at:v.start()]+value(v[0],xs[n],named); n+=1
        at=v.end()
    if n!=len(xs) and not(TESTS and '%[' in f): raise Odd('count '+f[:60])
    out+=f[at:]
    if THING in out:
        if not talks: raise Odd('reflection '+fmt[:80])
        out=re.sub(f'(?:[,;] | \\()?(?:want|errors) {THING}\\)?$','',out)
        if re.search(r"\b(not|unexpected|without|wrong)\b|n't ",out): out=re.sub(f'(?: =|:)? {THING}$','',out)
        out=re.sub(f'(?: =|:)? (?:got )?{THING}(?:,? {THING})*$',' is wrong',out)
        out=out.replace(THING,'something else')
        if out==' is wrong': out='wrong result'
    return '"'+out+'"'
NAMES={'errorf':'report','warnf':'warning','robustWarnf':'warn','unsupported':'unsupported','warning':'warning','serial_unsupported':'serial_unsupported','report_conflict':'report','report_about':'report','report_use':'report_use','report':'report','warn':'warn'}
CALLS=[r'\bdisplay\.()(format)\(', r'\bcheck\.()(pclaLogf)\(', r'\bdisplay\.()(failure|join)\(', r'([\w)])\.(errorf|warnf|robustWarnf|unsupported|warning|serial_unsupported|report_conflict|report_about|report_use|report|warn|refuse|refuse_type|report_alias|report_local_class|report_inner|report_const)\(']
if TESTS: CALLS.append(r'([\w)])\.(Errorf|Fatalf|Logf|Skipf|Fatal|Error|Log|Skip)\('); CALLS.append(r'\bgen\.()m_(Fatalf|Fatal|Logf|Errorf)\(')
def start_of(s,i):
    """Where the receiver starts that ends before i."""
    while i>0:
        if s[i-1]==')':
            d=0
            while True:
                i-=1
                if s[i]==')': d+=1
                elif s[i]=='(':
                    d-=1
                    if d==0: break
        elif s[i-1].isalnum() or s[i-1] in '_.#': i-=1
        else: return i
    return i
TEST={'Error':'error','Fatal':'fatal','Log':'note','Skip':'skip'}
PLAIN=[*TEST,*(x+'f' for x in TEST)]
left=[];count=0
def run(f,s):
    global count
    for call in CALLS if TESTS or '_test' not in f else [r'\bdisplay\.()(failure)\(']:
        at=0;pat=re.compile(call)
        # The last one first: an inner call comes after the outer one's start.
        for m in reversed(list(pat.finditer(s))):
            line=s[s.rfind('\n',0,m.start())+1:m.start()]
            if re.match(r'\s*(//|(pub |priv )?fn )',line) and m[2]!='format' and '{' not in line: continue
            e=close(s,m.end()); a=split(s[m.end():e]); k=m[2]
            try:
                if k in PLAIN and not a: continue
                via=a.pop(0) if m[0].startswith('gen.m_') else ''
                if k in PLAIN:
                    r=re.sub('f$','',k); b=m.start()+len(m[1])
                    if k[-1]=='f': new=f'.{TEST[r]}({message(*a,talks=True)})'
                    else:
                        w='[]' if a[0]=='rt.Slice<rt.Iface> {}' else whole(a[0],'rt.slice_of<rt.Iface>(') or whole(a[0],'rt.slice_of(')
                        if w is None: raise Odd('passes on '+a[0][:80])
                        new=f'.{TEST[r]}("'+' '.join(value('%v',x,None) for x in split(w[1:-1])).replace(THING,'wrong result')+'")'
                    new=via+new
                elif k=='join':
                    w=whole(a[0],'rt.slice_of<rt.Iface>('); xs=split(w[1:-1]) if w else []
                    if len(xs)!=1 and not TESTS: raise Odd(a[0])
                    b=m.start(); new='rt.Str.of("'+''.join(value('%v',x,None) for x in xs)+'")'
                    if THING in new: raise Odd(a[0])
                    if (t:=re.match(r'rt\.Str\.of\("\$\{(.*)\.to_str\(\)\}"\)$',new)): new=t[1]
                elif k=='failure':
                    a=[x for x in a if x]
                    f=next((literal(b) for t in('rt.text(','rt.Str.of(') if (b:=whole(a[0],t))is not None),None)
                    w='[]' if a[1]=='rt.Slice<rt.Iface> {}' else whole(a[1],'rt.slice_of<rt.Iface>(')
                    if f is None or w is None: raise Odd('passes on '+a[1][:80])
                    xs=split(w[1:-1])
                    if f.endswith(': %w'): new=f'failures.about({message(chr(34)+f[:-4]+chr(34),"["+", ".join(xs[:-1])+"]")}, {xs[-1]})'
                    elif f.startswith('%w'): new=f'failures.extended({xs[0]}, {message(chr(34)+f[2:]+chr(34),"["+", ".join(xs[1:])+"]")})'
                    else: new='failures.message(rt.Str.of('+message(*a)+'))'
                    b=m.start()
                elif k=='pclaLogf':
                    new='check.pcla_log('+message(*a)+')'; b=m.start()
                elif k=='format':
                    if len(a)!=2: raise Odd('arguments')
                    new='rt.Str.of('+message(*a)+')'; b=m.start()
                elif k in('refuse','refuse_type','report_alias','report_local_class','report_inner','report_const'):
                    # The text is in a table of `checks`, or beside the name.
                    if not a or a[-1][:1]!='[' or not(a[-1]=='[]' or re.search(r'rt\.Iface|bridge\.',a[-1])): raise Odd('passes on '+(a[-1] if a else ''))
                    b=m.start()+len(m[1]); receiver=s[start_of(s,b):b]
                    pair=split(a[1][1:-1]) if k=='refuse' and a[1][:1]=='(' and close(a[1],1)==len(a[1])-1 else []
                    if len(pair)==2 and literal(pair[1])is not None: new=f'.report({a[0]}, {pair[0]}, {message(pair[1],a[2],receiver)})'
                    elif a[-1]=='[]': continue
                    else:
                        words=[value('%v',x,receiver) for x in split(a[-1][1:-1])]
                        words=[w[2:-1] if w[:2]=='${' and close(w,2)==len(w)-1 and not whole(x,'bridge.integer(') else f'"{w}"' for w,x in zip(words,split(a[-1][1:-1]))]
                        new=f'.{k}('+', '.join(a[:-1]+['['+', '.join(words)+']'])+')'
                else:
                    if k in('report_conflict','report_about') and len(a)==4:
                        # The words are plain strings.
                        w=[a[3]] if k=='report_conflict' else split(a[3][1:-1]) if a[3][:1]=='[' and close(a[3],1)==len(a[3])-1 else None
                        if w is None: raise Odd('passes on '+a[3])
                        a[3]='['+', '.join(f'bridge.text({x})' for x in w)+']'
                    if k=='report' and not(len(a)==4 and re.match(r'\[(bridge|rt\.Iface|\])',a[3])): continue
                    r=start_of(s,m.start()+len(m[1])); receiver=s[r:m.start()+len(m[1])]
                    if not a: continue
                    words=a[-1] if re.match(r'rt\.Slice<rt\.Iface>|rt\.slice_of|\[|\w+$',a[-1]) and len(a)>1 else None
                    if words is None or literal(a[-1])is not None: continue
                    if not re.search(r'rt\.Iface|bridge\.|^\[\]$|\[',words): raise Odd('passes on '+words)
                    named=receiver if k=='errorf' and len(a)==4 and not(f.endswith('optin.blood') and receiver=='w') else None
                    if k=='warn' and len(a)!=5: continue
                    a[-2:]=[message(a[-2],words,named)]
                    j=len(a)-2
                    if j>=0 and re.match(r'rt\.(text|Str)\b',a[j]) or k in('errorf','warnf','robustWarnf','warn') and len(a)>=3 and literal(a[j])is None: a[j]=plain(a[j])
                    elif k=='unsupported' and len(a)==3 and literal(a[1])is None and 'syntax' not in a[1] and not re.search(r'pos|P\(\)|Pos\(\)|^p$|^at$',a[1]): a[1]=plain(a[1])
                    if k=='warn': a=a[1:]+a[:1]
                    if k=='robustWarnf': a.append('true')
                    new=f'.{NAMES[k]}('+', '.join(a)+')'; b=m.start()+len(m[1])
            except Odd as o: left.append((f,k,str(o))); continue
            s=s[:b]+new+s[e+1:]; count+=1
    return s
def tidy(s):
    s=re.sub(r'rt\.Iface \{ t: typeid\.T_testing_TPtr, d: ([\w.()]+?)\.h\.to_u64\(\) \}',r'\1.report()',s)
    s=re.sub(r'\n *gen\.m_Helper\(\w+\);?(?=\n)','',s)
    s=re.sub(r'\n *[\w.()]+\.(Helper|Parallel)\(\);?(?=\n)','',s)
    if 'gen.m_' in s: s=re.sub(r'\bt: rt\.Iface(?=[,)])','t: harness.Report',s)
    return s
def file(f):
    global count
    p=Path(f); left.clear(); count=0
    if not f.endswith('.blood') or not p.exists() or f.startswith('compiler/display/') or f=='compiler/harness/report.blood' or not TESTS and f.startswith('compiler/harness/') or f=='compiler/gen/text.blood': return 0,[]
    s=p.read_text(); t=run(f,tidy(s) if TESTS else s)
    if s!=t: p.write_text(t)
    return count,left[:]
from multiprocessing import Pool
if __name__=='__main__':
    with Pool(6) as pool: done=pool.map(file,subprocess.check_output(['git','ls-files','compiler'],text=True).split(),chunksize=8)
    left=[x for _,xs in done for x in xs]
    print(sum(n for n,_ in done),'calls written,',len(left),'left')
    for x in left: print(*x)
