import sys,subprocess,collections,pickle,os
import os; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import go_names as g
fs=[f for f in subprocess.check_output(['git','ls-files'],text=True).split('\n') if f.endswith('.blood') and not f.startswith('tests/')]
w=g.World({f:open(f).read() for f in fs},g.lex)
want=sys.argv[1]
cnt=collections.Counter(); out=[]
for f,T in w.toks.items():
    ns=next((''.join(x[1] for x in T[i+1:i+2]) for i,t in enumerate(T) if t==('id','namespace')),'')
    st=[i for i,t in enumerate(T) if t[0]=='id' and t[1] in('fn','test') and i+1<len(T) and T[i+1][0] in('id','str') and T[i-1][1]!='.']+[len(T)]
    for a,b in zip(st,st[1:]):
        F=None
        for i in range(a,b):
            if T[i][1]=='.' and T[i+1][0]=='id' and i>a and (T[i-1][0]=='id' or T[i-1][1] in')]}') :
                if F is None: F=g.Function(w,T,a,b,ns)
                try: t=F.before(i,True)
                except Exception as e: cnt['ERR']+=1; continue
                if t and t[0]=='n' and t[1]==want: cnt[T[i+1][1]]+=1; out.append((f,' '.join(x[1] for x in T[max(a,i-14):i+16])))
                if t is None: cnt['?']+=1
print(cnt.most_common(40))
for o in out: print(*o)
