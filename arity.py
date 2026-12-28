# the wrappers of the callback table against the functions they call: number of parameters and visibility
import re
from pathlib import Path
fns={}
for f in Path('compiler').rglob('*.blood'):
    s=f.read_text(); ns=re.search(r'^namespace (\S+)',s,re.M)
    if ns:
        for m in re.finditer(r'^(pub |priv )?fn ([\w.#]+)(?:<[^(]*>)?\((.*?)\) (?:->|needs|\{)',s,re.M|re.S):
            d=0;n=1 if m[3].strip() else 0
            for c in m[3]:
                d+=(c in '(<[{')-(c in ')]}'or c=='>'); n+= c==',' and d==0
            fns[ns[1]+'.'+m[2]]=(m[1],n)
s=Path('compiler/gen/call.blood').read_text()
for m in re.finditer(r'^priv fn (call_\w*case\d+)\(.*?needs \{ rt\.Go \} \{ ([\w.#]+)\((.*)\) \}$',s,re.M):
    if m[2] in fns:
        v,n=fns[m[2]]; d=0;k=1 if m[3].strip() else 0
        for c in m[3]: d+=(c in '([{')-(c in ')]}'); k+= c==',' and d==0
        if v!='pub ' or k!=n: print(m[1],m[2],v,n,k)
