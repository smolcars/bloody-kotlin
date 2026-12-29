#!/usr/bin/env python3
"""Turns a handle that may be nil into an Option.

    python3 nil_to_option.py syntax.BlockPtr           in a checkout: changes the files
    python3 nil_to_option.py syntax.BlockPtr --dry     only says what it would do

It gives `Option<T>` to the fields, parameters, results and locals of type T that are tested with `is_nil`, given `T {}` or
left out where a record is made, and rewrites what uses them. What it can't decide it leaves as it is and lists, so that the
checker refuses it: above all a `.get()` with no check in sight. The handle itself becomes one that is never 0.
"""
import ast, collections, gc, os, re, subprocess, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import go_names as g

TYPE = sys.argv[1]
SPACE, SHORT = TYPE.rsplit('.', 1)
T0 = ('n', TYPE, [])
OPT = ('n', 'Option', [T0])
LEAVES = ('return', 'continue', 'break', 'rt', 'fail')
WORDS = g.KEYWORDS | set('assert fail scope try is in catch needs ref'.split())

def named(x): return '.'.join(x[1:]) if x[0] == 'field' else '.'.join(x[1])
def is_t(t): return bool(t) and t[0] == 'n' and t[1] == TYPE
def is_opt(t): return bool(t) and t[0] == 'n' and t[1] == 'Option' and bool(t[2]) and is_t(t[2][0])

class Fn:
    """One function: its tokens a..b in T, with the types from go_names."""
    def __init__(s, P, f, a, b, ns):
        s.P, s.f, s.a, s.b, s.ns = P, f, a, b, ns
        s.T = P.w.toks[f]; s.F = g.Function(P.w, s.T, a, b, ns); s.m = s.F.match; s.nl = s.F.nl
    def tx(s, i): return s.T[i][1] if 0 <= i < len(s.T) else ''
    def before(s, d):
        try: return s.F.before(d, True)
        except Exception: return None
    def expr(s, i):
        try: return s.F.expr(i)
        except Exception: return None
    def start(s, d):
        """where the chain that ends before token d begins"""
        T = s.T; i = d - 1
        while True:
            if T[i][0] == 'p' and T[i][1] in ')]}' and i in s.m:
                o = s.m[i]; p = T[o - 1]
                if T[i][1] == ')' and p[0] == 'id' and p[1] not in g.KEY or T[i][1] == ']' and (p[0] == 'id' and p[1] not in g.KEY or p[1] in ')]') or T[i][1] == '}' and p[0] == 'id' and p[1][0].isupper():
                    i = o - 1; continue
                if T[i][1] == '}' and p[1] == ')': i = o - 1; continue
                if T[i][1] == ')' and p[1] == '>':
                    k = o - 1; d_ = 0
                    while True:
                        d_ += (T[k][1] == '>') - (T[k][1] == '<'); k -= 1
                        if d_ == 0: break
                    i = k; continue
                i = o
            elif T[i][1] == '?': i -= 1; continue
            if T[i - 1][1] == '.' and (T[i - 2][0].startswith('id') and T[i - 2][1] not in g.KEY or T[i - 2][0] == 'num' or T[i - 2][1] in ')]}?'): i -= 2; continue
            return i
    def text(s, i, j): return s.P.text(s.f, i, j)
    def toks(s, i, j): return [t[1] for t in s.T[i:j]]
    def up(s, i):
        """the innermost open bracket around i"""
        j = i - 1
        while j > s.a:
            if j in s.m:
                if s.m[j] < j: j = s.m[j] - 1; continue
                return j
            j -= 1
    def end(s, i, stop):
        """the first token from i at this depth that is in stop, closes a bracket or begins a line that doesn't go on"""
        k = i
        while k < s.b:
            t = s.tx(k)
            if k > i and k in s.nl and (t not in ('.', '&&', '||', '??') or s.tx(k + 1)[:1].isupper()) and s.tx(k - 1) not in ('&&', '||', '=', '=>', '??', '+', '=='): return k
            if s.T[k][0] == 'p' or s.T[k][0] == 'id':
                if t in stop: return k
            if k in s.m:
                if s.m[k] < k: return k
                k = s.m[k]
            k += 1
        return k
    def block_open(s, i):
        """the `{` of the block that belongs to the `if`, `while` or `match` whose condition holds i"""
        k = i
        while k < s.b:
            if k in s.m:
                if s.m[k] < k: return None
                if s.tx(k) == '{' and not (s.T[k - 1][0] == 'id' and s.tx(k - 1)[0].isupper() and s.tx(k - 2) == '.' and s.is_record(k)): return k
                k = s.m[k]
            elif k in s.nl and k > i and s.tx(k) not in ('&&', '||', '.', '??') and s.tx(k - 1) not in ('&&', '||'): return None
            k += 1
    def is_record(s, k): return s.tx(k + 1) == '}' or s.T[k + 1][0] == 'id' and s.tx(k + 2) in (':', ',', '}')
    def uses(s, words, i, j):
        """where the tokens `words` stand as a whole expression in i..j"""
        r = []; n = len(words)
        for k in range(i, j - n + 1):
            if s.tx(k) == words[0] and s.toks(k, k + n) == words and s.tx(k - 1) != '.' and s.tx(k + n) not in ('(', '{' if len(words) > 1 else '') and s.T[k][0].startswith('id'):
                if s.tx(k + n) == ':' and s.tx(k - 1) in ('{', ','): continue
                if s.tx(k + n) == '=' : continue
                r.append(k)
        return r
    def is_field(s, k): return s.tx(k - 1) in ('{', ',') and s.tx(k + 1) in (',', '}') and s.tx(s.up(k) - 1)[:1].isupper() and s.tx(s.up(k)) == '{'
    def changed(s, words, i, j):
        """what may set the expression `words` between i and j, or None"""
        root = words[0]; last = next((w for w in reversed(words) if re.match(r'\w', w)), '')
        for k in range(i, j):
            if s.T[k][0] != 'id': continue
            t = s.tx(k)
            if t == root and s.tx(k - 1) != '.' and (s.tx(k + 1) == '=' or s.tx(k - 1) in ('let', 'mut') and s.tx(k - 2) != ','): return 'set again'
            if s.tx(k - 1) == '.' and s.tx(k + 1) == '=' and t in words: return 'field set again'
            if len(words) > 1 and s.tx(k + 1) == '(' and last in s.P.setters and t in s.P.setters[last]: return 'may be set in ' + t
        return None
    def fresh(s, words, i, j):
        """a name for the value of `words` that nothing in the function has"""
        named = [w for w in words if re.fullmatch(r'[a-z_]\w*', w) and w not in ('get', 'at', 'of', 'c', 'it')]
        root = words[0]
        if len(words) == 1: return root
        used = {t for q, t in s.T[s.a:s.b] if q.startswith('id')} - set()
        used = {s.tx(k) for k in range(s.a, s.b) if s.T[k][0].startswith('id') and s.tx(k - 1) != '.' and not (s.tx(k + 1) == ':' and s.tx(k - 1) in '{,')}
        base = named[-1] if named else 'found'
        for n in (NAMES.get(base, base), {'then': 'branch', 'otherwise': 'other', 'finally': 'last'}.get(base, 'written_' + base), 'its_' + base):
            if n not in used and n not in WORDS: return n

NAMES = {'otherwise': 'other', 'then': 'branch', 'finally': 'final_block', 'b': 'block'}

def f_(F): return F.f

class Program:
    def __init__(s, texts, w=None):
        s.texts = dict(texts); s.done = collections.Counter(); s.left = {}; s.touched = set(); s.setters = {}
        s.real = {}; s.calls = collections.defaultdict(set); s.wanted = set(); s.sources = collections.Counter()
        s.load(w=w)
        s.nil = {}             # the slots that may be nil, and why
    def load(s, only=None, w=None):
        """reads the files; those in `only` have changed in function bodies alone, so what they declare is known"""
        if only is None:
            s.w = w or g.World(s.texts, g.lex); s.pos = {}; s.fns = {}; only = s.w.toks
            for x, n in MUST.items(): r = x.rsplit('.', 1)[0]; s.w.fns[r, n] = ([('v', ('n', r, []))], T0)
        else:
            for f in only:
                T = []; nl = set(); new = False
                for t in g.lex(s.texts[f]):
                    if t[0] == 'ws': new = new or '\n' in t[1]
                    elif t[0] != 'com':
                        if new: nl.add(len(T)); new = False
                        T.append(t)
                s.w.nl.pop(id(s.w.toks[f]), None); s.w.toks[f] = T; s.w.nl[id(T)] = nl; s.pos.pop(f, None)
        for f in only:
            T = s.w.toks[f]
            starts = [i for i, t in enumerate(T) if t[0] == 'id' and t[1] in ('fn', 'test') and i + 1 < len(T) and T[i + 1][0] in ('id', 'str') and T[i - 1][1] != '.']
            ns = ''.join(t[1] for t in T[1:next((i for i in range(1, len(T)) if T[i][1] != '.' and T[i - 1][1] != '.' and i > 1), 1)])
            s.fns[f] = [(f, a, b, ns) for a, b in zip(starts, starts[1:] + [len(T)])]
    def offsets(s, f):
        if f not in s.pos:
            p = []; at = 0
            for k, t in g.lex(s.texts[f]):
                if k not in ('ws', 'com'): p.append((at, at + len(t)))
                at += len(t)
            s.pos[f] = p
        return s.pos[f]
    def text(s, f, i, j): p = s.offsets(f); return s.texts[f][p[i][0]:p[j - 1][1]]
    def line(s, f, i): return s.texts[f].count('\n', 0, s.offsets(f)[i][0]) + 1
    def edit(s, edits):
        """edits: file -> [(first token, token after the last, text)]; the later of two that overlap waits for the next round"""
        n = 0; s.last = set()
        for f, es in edits.items():
            p = s.offsets(f); t = s.texts[f]; out = []
            taken = []
            for i, j, new, what in es:
                a, b = p[i][0], p[j - 1][1] if j > i else p[i][0]
                if any(a < d and c < b or (a, b) == (c, d) for c, d, *_ in taken): continue
                taken.append((a, b, new, what))
            for a, b, new, what in sorted(taken, key=lambda e: -e[0]):
                if not new and t[a - 1] == ' ' == t[b:b + 1]: b += 1
                t = t[:a] + new + t[b:]; s.done[what] += 1; n += 1
            if out is not None and taken: s.texts[f] = t; s.touched.add(f); s.last.add(f)
        return n
    def functions(s, words, only=None):
        """the functions of the files that have one of the words"""
        for f, a, b, ns in [x for f in (s.fns if only is None else sorted(only)) for x in s.fns[f]]:
            if any(t[1] in words for t in s.w.toks[f][a:b]): yield Fn(s, f, a, b, ns)

    # ---- which may be nil
    def slot(s, F, d):
        """the slot that the value before token d comes from"""
        T = F.T; i = d - 1
        if T[i][0].startswith('id'):
            if F.tx(i - 1) == '.':
                t = F.before(i - 1)
                return ('field', t[1], T[i][1]) if t and t[0] == 'n' else None
            if T[i][1] in F.F.params: 
                # a local of the same name hides it
                return ('param', s.key(F), T[i][1])
            return ('local', F.f, T[i][1])
        if T[i][1] == ')' and i in F.m:
            c = F.m[i] - 1
            if T[c][0] == 'id': k = s.callee(F, c); return ('ret', k) if k else None
    def key(s, F):
        j = F.a + 1; own = []
        while F.tx(j + 1) == '.': own.append(F.tx(j)); j += 2
        o = '.'.join(own); return (s.w.full(o, F.ns) if o else F.ns, F.tx(j))
    def callee(s, F, c):
        n = F.tx(c)
        if F.tx(c - 1) != '.': k = (F.ns, n); return k if k in s.w.fns else None
        r = F.before(c - 1)
        if not r: return None
        if r[0] == 'ns': k = (r[1], n)
        elif r[0] == 'ty': k = (r[1][1], n)
        elif r[0] == 'n': k = (r[1], n)
        else: return None
        return k if k in s.w.fns else None
    def let_of(s, F, d, name):
        """the expression that the local `name` before d is given: (first token, after the last), or the slot of the part of a tuple"""
        for k in range(d, F.a, -1):
            if F.tx(k) != 'let' : continue
            n = k + 1 + (F.tx(k + 1) == 'mut')
            if F.tx(n) == name: return (F.end(n + 2, ()) and (n + 2, F.end(n + 2, ()))) if F.tx(n + 1) == '=' else None
            if F.tx(n) == '(' and F.tx(F.m[n] + 1) == '=':
                names = [[x for x in part if x != 'mut'] for part in s.parts(F, n)]
                at = [i for i, x in enumerate(names) if x == [name]]
                if not at: continue
                a = F.m[n] + 2; b = F.end(a, ())
                if F.tx(a) == '(' and F.m[a] == b - 1: return s.ranges(F, a)[at[0]]
                x = s.slot(F, b)
                return ('part', x[1], at[0]) if x and x[0] == 'ret' else None
        return None
    def ranges(s, F, o):
        """the parts of the brackets at o: (first token, after the last)"""
        r = []; b = o + 1; k = b
        while k < F.m[o]:
            if F.tx(k) == ',': r.append((b, k)); b = k + 1
            k = F.m[k] + 1 if F.m.get(k, 0) > k else k + 1
        return r + [(b, F.m[o])] * (b < F.m[o])
    def parts(s, F, o): return [F.toks(a, b) for a, b in s.ranges(F, o)]
    def behind(s, F, d, deep=0):
        """the slot that the value before d comes from, behind the locals that hold it"""
        x = s.slot(F, d)
        if not x or x[0] != 'local' or deep > 5: return x
        r = s.let_of(F, d - 2, x[2])
        return x if not r else r if r[0] == 'part' else s.behind(F, r[1], deep + 1)
    def type_of(s, slot):
        if not slot: return None
        if slot[0] == 'part':
            t = s.w.fns[slot[1]][1]; return t[1][slot[2]] if t and t[0] == 't' and slot[2] < len(t[1]) else None
        if slot[0] == 'field': return s.w.fields.get(slot[1], {}).get(slot[2])
        if slot[0] == 'param': return dict(s.w.fns[slot[1]][0]).get(slot[2])
        if slot[0] == 'ret': return s.w.fns[slot[1]][1]
    def nil_at(s, F, i): 
        """T {} at i: its length, or 0"""
        n = 3 if F.toks(i, i + 2) == [SHORT, '{'] and F.tx(i + 2) == '}' and F.tx(i - 1) != '.' and F.ns == SPACE else 0
        p = SPACE.split('.'); q = [x for a in p for x in (a, '.')] + [SHORT, '{', '}']
        return len(q) if F.toks(i, i + len(q)) == q and F.tx(i - 1) != '.' else n
    def find_nil(s):
        fieldnames = {n for fs in s.w.fields.values() for n, t in fs.items() if is_t(t)}
        records = {o for o, fs in s.w.fields.items() if any(is_t(t) for t in fs.values())}
        shorts = {r.split('.')[-1] for r in records}
        for F in s.functions(fieldnames | shorts | {'is_nil', SHORT}):
            T = F.T
            for i in range(F.a, F.b):
                t = F.tx(i)
                if t == '.' and F.tx(i + 1) == 'is_nil' and is_t(F.before(i)): s.mark(s.behind(F, i), 'tested')
                elif t in (SPACE.split('.')[0], SHORT) and s.nil_at(F, i): s.mark(s.target(F, i, i + s.nil_at(F, i)), 'given nil')
                elif t == '{' and F.tx(i - 1) in shorts and i in F.m:
                    o = w_full = s.w.full(''.join(x[1] for x in T[F.start(i):i]), F.ns)
                    if o not in records or F.tx(F.start(i) - 1) in ('struct', 'for'): continue
                    given, rest = s.given(F, i)
                    if not rest:
                        for n, ft in s.w.fields[o].items():
                            if is_t(ft) and n not in given: s.mark(('field', o, n), 'left out at %s:%d' % (f_(F), s.line(F.f, i)))
        for x in MAYBE:
            x, _, n = x.partition('#'); o, _, last = x.rpartition('.')
            s.nil.setdefault(('part', (o, last), int(n)) if n else ('ret', (o, last)) if (o, last) in s.w.fns else ('field', o, last), collections.Counter())['given nil'] += 1
        # records that are made outside of functions, and defaults
        for f, T in s.w.toks.items():
            for i, t in enumerate(T):
                if t[1] == '{' and T[i + 1][1] == '}' and T[i - 1][1] in shorts:
                    for r in records:
                        if r.split('.')[-1] == T[i - 1][1]:
                            for n, ft in s.w.fields[r].items():
                                if is_t(ft): s.mark(('field', r, n), 'left out at %s' % f)
    def mark(s, slot, why):
        if slot and slot[0] != 'local' and is_t(s.type_of(slot)): s.nil.setdefault(slot, collections.Counter())[why] += 1
    def given(s, F, o):
        """the fields that are given in the record at o: name -> (first token, after the last), and whether `..` fills the rest"""
        r = {}; k = o + 1; e = F.m[o]; rest = False
        while k < e:
            if F.tx(k) in ('..',): return r, True
            n = F.tx(k)
            if F.tx(k + 1) == ':':
                j = F.end(k + 2, (',',)) if F.tx(k + 2) != '{' else F.m[k + 2] + 1
                j = min(j, e); r[n] = (k + 2, j)
                k = j + (F.tx(j) == ',')
            else:
                r[n] = (k, k); k += 1
                while k < e and F.tx(k) != ',' and k not in F.nl: k += 1
                k += F.tx(k) == ','
        return r, rest
    def target(s, F, i, j):
        """the slot that the expression i..j goes to, or a type if there is none"""
        T = F.T; p = F.tx(i - 1); 
        if p == 'return': return ('ret', s.key(F))
        if p == '=' and F.tx(i - 2) not in ('!', '='):
            if F.tx(i - 3) == '.':
                t = F.before(i - 3); return ('field', t[1], F.tx(i - 2)) if t and t[0] == 'n' else None
            return ('local', F.f, F.tx(i - 2))
        if p == ':' and F.tx(i - 3) in '{,' or p == ':' and i - 2 in F.nl:
            o = F.up(i)
            if F.tx(o) == '{' and F.tx(o - 1)[:1].isupper(): return ('field', s.w.full(''.join(F.toks(F.start(o), o)), F.ns), F.tx(i - 2))
        if p in ('(', ',') and F.up(i) is not None and F.tx(F.up(i)) == '(' and F.T[F.up(i) - 1][0] == 'id':
            o = F.up(i); k = s.callee(F, o - 1)
            if k:
                ps = s.w.fns[k][0]; n = F.F.argno(o, i)
                r = F.before(o - 2) if F.tx(o - 2) == '.' else None
                n += bool(r and r[0] not in ('ns', 'ty'))
                if n < len(ps): return ('param', k, ps[n][0])
            return None
        if p == '=>' and F.tx(j) in ('}',) or p == '=>' and j in F.nl or p == '{' and F.tx(j) == '}' or i in F.nl and F.tx(j) == '}':
            # the last expression of a block: go out to the `if`, `match` or function it is the value of
            o = F.up(i)
            while p == '=>' and False: pass
            if o is None or F.tx(o) != '{': return None
            h = s.head(F, o)
            if h is None: return None
            if h == 'fn': return ('ret', s.key(F))
            if h[0] == 'value': return s.target(F, h[1], h[2])
        return None
    def head(s, F, o):
        """what the block at o is: 'fn', or ('value', first token, after the last) of the `if` or `match` it is a branch of"""
        T = F.T; d = 0; k = o - 1
        if F.up(o) is None and o == s.body_of(F): return 'fn'
        # back to the keyword on this level
        while k > F.a:
            if k in F.m:
                if F.m[k] > k: break
                k = F.m[k] - 1; continue
            t = F.tx(k)
            if t in ('if', 'match'):
                if F.tx(k - 1) == 'else': 
                    k -= 2; continue
                j = o
                e = F.m[o] + 1
                while F.tx(e) == 'else':
                    q = F.block_open(e + 1) if F.tx(e + 1) == 'if' else e + 1
                    if q is None: return None
                    e = F.m[q] + 1
                return ('value', k, e)
            if t in ('while', 'for', 'let', 'return', 'loop', '=>', ',') or F.tx(k) == '=' and k in F.nl: break
            if t == 'else': k -= 1; continue
            k -= 1
        if F.tx(o - 1) == '=>': return s.head(F, F.up(o)) if F.up(o) else None
    def body_of(s, F):
        """the `{` of the function's body"""
        k = F.a + 1
        while k < F.b:
            if F.tx(k) == '(' : break
            k += 1
        k = F.m.get(k, k) + 1; needs = False
        while k < F.b:
            if F.tx(k) == '{':
                if F.tx(k - 1) in ('needs', 'fails'): k = F.m[k] + 1; continue
                return k
            if F.tx(k) == '(' : k = F.m[k]
            k += 1

    # ---- declarations
    def declare(s):
        """gives Option to the types of the slots, and .None to their defaults"""
        edits = collections.defaultdict(list); n = 0
        for f, T in s.w.toks.items():
            i = 0; ns = ''
            while i < len(T):
                t = T[i][1]
                if t == 'namespace' and T[i][0] == 'id':
                    j = i + 1; ns = ''
                    while T[j][1] == '.' or T[j][0] == 'id' and (j == i + 1 or T[j - 1][1] == '.'): ns += T[j][1]; j += 1
                if T[i][0] == 'id' and t == 'struct' and T[i + 1][0] == 'id' and T[i - 1][1] != '.':
                    full = ns + '.' + T[i + 1][1]; j = i + 2
                    while T[j][1] == '.': full += '.' + T[j + 1][1]; j += 2
                    if full in s.w.fields:
                        while T[j][1] != '{': j += 1
                        e = j; d = 0
                        while True:
                            d += (T[e][1] == '{') - (T[e][1] == '}')
                            if d == 0: break
                            e += 1
                        for k in range(j, e):
                            if T[k][0] == 'id' and T[k + 1][1] == ':' and is_t(s.w.fields[full].get(T[k][1])) and (T[k - 1][1] in ('{', ',', 'pub', '}') or k in s.w.nl[id(T)]):
                                if ('field', full, T[k][1]) in s.nil: s.wrap(edits, f, k + 2, ns)
                                else: s.always(edits, f, k + 2)
                        i = e
                if T[i][0] == 'id' and t == 'fn' and T[i + 1][0] == 'id' and T[i - 1][1] != '.':
                    j = i + 1; own = []
                    while T[j + 1][1] == '.': own.append(T[j][1]); j += 2
                    o = '.'.join(own); key = (s.w.full(o, ns) if o else ns, T[j][1])
                    while T[j][1] not in ('(',): j += 1
                    d = 0
                    while True:
                        if T[j][1] in '([{': d += 1
                        elif T[j][1] in ')]}': d -= 1
                        if d == 0: break
                        if d == 1 and T[j][0] == 'id' and T[j + 1][1] == ':' and ('param', key, T[j][1]) in s.nil: s.wrap(edits, f, j + 2, ns)
                        j += 1
                    if T[j + 1][1] == '->' and ('ret', key) in s.nil: s.wrap(edits, f, j + 2, ns)
                    if T[j + 1][1] == '->' and T[j + 2][1] == '(':
                        k = j + 3; n = d = 0
                        while d >= 0:
                            if d == 0 and T[k - 1][1] in '(,' and ('part', key, n) in s.nil: s.wrap(edits, f, k, ns)
                            d += (T[k][1] in '([<') - (T[k][1] in ')]>'); n += d == 0 and T[k][1] == ','; k += 1
                    i = j
                i += 1
        return s.edit(edits)
    def always(s, edits, f, k):
        """a field that is always there has no default"""
        T = s.w.toks[f]; j = k + 1
        while T[j][1] == '.': j += 2
        if T[j][1] != '=': return
        e = j
        while T[e][1] != '}': e += 1
        edits[f].append((j - 1, e + 1, T[j - 1][1], 'no default'))
    def wrap(s, edits, f, k, ns):
        T = s.w.toks[f]; j = k + 1
        while T[j][1] == '.': j += 2
        if ''.join(t[1] for t in T[k:j]) not in (TYPE, SHORT): return
        if T[j][1] == '=':
            e = j + 1
            while T[e][1] != '}': e += 1
            edits[f].append((k, e + 1, 'Option<' + s.text(f, k, j) + '> = .None', 'declaration'))
        else: edits[f].append((k, j, 'Option<' + s.text(f, k, j) + '>', 'declaration'))
    def accessors(s):
        """the functions of --must, behind the records, and what they stop with"""
        for x, name in MUST.items():
            space, record, field = x.split('.'); has = s.w.fields[space + '.' + record]
            what = '${v.name.to_str()}' if (has.get('name') or (0, 0))[1] == 'arena.Bytes' else 'in line ${v.p.line}' if 'p' in has else 'in line ${v.expr_base.p.line}' if 'expr_base' in has else ''
            for f, t in s.texts.items():
                if not re.search(r'^namespace ' + space + '$', t, re.M): continue
                m = re.search(r'^(pub |priv |)struct ' + record + r' \{.*?^\}\n', t, re.M | re.S)
                if not m: continue
                s.texts[f] = t[:m.end()] + '/// The `%s` where there has to be one\n%sfn %s.%s(v: %s) -> %s needs { arena.Memory } { v.%s ?? rt.known(v.%s, "%s of %s%s") }\n' % (
                    field, m[1], record, name, record, TYPE, field, field, field, record, ' ' + what if what else '') + t[m.end():]
                s.touched.add(f)
    def handle(s):
        """the handle is one that is never 0"""
        ns = SPACE
        for f in list(s.texts):
            t = s.texts[f]
            if not re.search(r'\b' + SHORT + r'\b', t): continue
            u = t
            own = re.search(r'^namespace ' + re.escape(SPACE) + r'$', t, re.M)
            if own:
                # transparent, its Option would take 8 bytes and not 4
                u = re.sub(r'(?:@repr\(transparent\)\n)?((?:@.*\n)*pub struct ' + SHORT + r' \{ h: )u32 = 0 \}', r'\1std.NonZeroU32 }', u)
                u = re.sub(r'pub fn ' + SHORT + r'\.is_nil\(p: ' + SHORT + r'\) -> bool \{ p\.h == 0 \}\n', '', u)
            u = re.sub(r'(?<!struct )(?<![\w.])((?:' + re.escape(SPACE) + r'\.)' + ('?' if own else '') + SHORT + r' \{ h: )(?!std\.)((?:[^{}]|\{[^{}]*\})*?) \}', r'\1std.NonZeroU32(\2) }', u)
            if s.done['as_node']:
                u = re.sub(r'(?<=\n)(@inline\(always\)\n)?pub fn ' + SHORT + r'\.as_node\(', '/// The node of `p`, or none.\npub fn ' + SHORT + '.node_of(p: Option<' + SHORT + '>) -> Node { if p is .Some(p) { p.as_node() } else { Node {} } }\n\n\\g<0>', u)
            if u != t: s.texts[f] = u; s.touched.add(f); s.done['handle'] += 1

    # ---- what sets a field
    def passes_on(s, slot):
        """whether a function only gives its parameter to what takes an Option, or asks for its node"""
        for v in s.fns.values():
            for x in v:
                F = None
                if s.w.toks[x[0]][x[1]][1] != 'fn' or not any(s.w.toks[x[0]][i][1] == slot[1][1] for i in range(x[1], min(x[1] + 8, x[2]))): continue
                F = Fn(s, *x)
                if s.key(F) != slot[1]: continue
                o = s.body_of(F); uses = [i for i in range(o, F.b) if F.tx(i) == slot[2] and F.T[i][0].startswith('id') and F.tx(i - 1) != '.' and F.tx(i + 1) != ':']
                return bool(uses) and all(F.toks(i - 3, i) == ['.', 'Some', '('] and F.tx(i + 1) == ')' or F.toks(i + 1, i + 5) == ['.', 'as_node', '(', ')'] for i in uses)
        return False
    def find_setters(s):
        names = {x[2] for x in s.nil if x[0] == 'field'}
        calls = collections.defaultdict(set); own = {n: set() for n in names}
        for f, a, b, ns in [x for v in s.fns.values() for x in v]:
            T = s.w.toks[f]; j = a + 1
            if f.endswith('_tests.blood') or T[a][1] == 'test': continue
            while T[j + 1][1] == '.': j += 2
            me = T[j][1]
            for i in range(j + 2, b):
                if T[i][0] == 'id':
                    if T[i + 1][1] == '(' : calls[T[i][1]].add(me)
                    if T[i][1] in names and T[i - 1][1] == '.' and T[i + 1][1] == '=': own[T[i][1]].add(me)
        for n in names:
            todo = list(own[n]) ; s.setters[n] = set(own[n])
            while DEEP and todo:
                for c in calls[todo.pop()] - s.setters[n]: s.setters[n].add(c); todo.append(c)
DEEP = '--deep' in sys.argv
# fields that are always there, says who runs it: --real syntax.If.then
# fields that have a value wherever it is read without a check: --must syntax.Lambda.body=code makes `Lambda.code`, which stops without one
# results and fields that may be nil though nothing here says so: --maybe check.CheckerPtr.sam, --maybe check.context_accessor#0 for a part of a tuple
MAYBE = [sys.argv[i + 1] for i, a in enumerate(sys.argv) if a == '--maybe']
MUST = dict(sys.argv[i + 1].split('=') for i, a in enumerate(sys.argv) if a == '--must')
# with `!` behind the name, a local that is given the field may stop too, though what reads it comes later or not at all
EARLY = {x for x, n in MUST.items() if n.endswith('!')}; MUST = {x: n.rstrip('!') for x, n in MUST.items()}
REAL = [sys.argv[i + 1] for i, a in enumerate(sys.argv) if a == '--real']

class Rewriter(Program):
    def locals(s):
        """a local that is nil at first, or in one of the branches that give it its value, is an Option"""
        edits = collections.defaultdict(list)
        for F in s.functions({SHORT}):
            for i in range(F.a, F.b):
                n = s.nil_at(F, i) if F.tx(i) in (SHORT, SPACE.split('.')[0]) else 0
                if not n: continue
                a = i
                while F.tx(a - 1) not in ('=', 'return', '(', ',', ':') and (x := F.up(a)) is not None and F.tx(x) == '{':
                    h = s.head(F, x)
                    if not h or h == 'fn': break
                    a = h[1]
                k = a - 2
                if F.tx(a - 1) == '=' and F.tx(k - 1) in ('let', 'mut') and F.tx(k - 2) != ',' and F.T[k][0] == 'id':
                    edits[F.f].append((k, k + 1, F.tx(k) + ': Option<' + F.text(i, i + n - 2).strip() + '>', 'local'))
        s.edit(edits)
    def rounds(s):
        only = None; s.left = {}; s.last = set(); s.load(); s.locals()
        for _ in range(40):
            s.load(only); s.forget(only)
            s.words = {n for fs in s.w.fields.values() for n, t in fs.items() if is_opt(t)} | {k[1] for k, v in s.w.fns.items() if is_opt(v[1])} | {'is_nil', SHORT}
            s.words |= {n for k, v in s.w.fns.items() for n, t in v[0] if is_opt(t)}
            edits = collections.defaultdict(list)
            for F in s.functions(s.words, only): s.tests(F, edits)
            if not s.edit(edits): break
            only = s.last
        # what the values go to
        only = set(); tests = s.left; s.left = {}
        for _ in range(10):
            s.load(only); s.forget(only); edits = collections.defaultdict(list)
            for F in s.functions(s.words, only or None): s.values(F, edits)
            if not s.edit(edits): break
            only = s.last
        s.left.update(tests)
    def forget(s, only): s.left = {} if only is None else {k: v for k, v in s.left.items() if k[0] not in only}
    def leave(s, F, i, kind, why): s.left[(F.f, s.line(F.f, i), F.start(i) if F.tx(i) == '.' else i)] = (kind, why, ' '.join(F.toks(max(F.a, i - 10), i + 8)))

    def tests(s, F, edits):
        T = F.T; out = edits[F.f]; busy = -1
        for d in range(F.a, F.b - 3):
            if F.tx(d) != '.' or F.tx(d + 1) != 'is_nil' or d < busy: continue
            t = F.before(d)
            if is_t(t):
                r = s.never(F, d)
                if r: out.append(r)
                else: s.leave(F, d, 'test', 'a test of a value that is never nil')
                continue
            if not is_opt(t): continue
            r = s.test(F, d)
            if isinstance(r, str): s.leave(F, d, 'test', r); continue
            # all edits of a test or none: what overlaps waits for the next round
            if any(i < y and x < j for i, j, *_ in r[0] for x, y, *_ in out): continue
            out += r[0]; busy = r[1]

    def never(s, F, d):
        """drops the test of a value that a pattern gives or that --real names, where something else is asked with it. Any other test may matter for a nil that isn't seen here, so the checker is to refuse it"""
        x = s.slot(F, d)
        if not (s.by_pattern(F, d) or x and x[0] == 'field' and '.'.join(x[1:]) in REAL): return None
        a = F.start(d); z = d + 4; no = F.tx(a - 1) == '!'; a -= no; op = '&&' if no else '||'; other = '||' if no else '&&'
        if F.tx(z) == op and F.tx(a - 1) != other: return (a, z + 1, '', 'test of a value that is never nil')
        if F.tx(a - 1) == op: return (a - 1, z, '', 'test of a value that is never nil')

    def by_pattern(s, F, d):
        """whether the name before d is one that a pattern binds: `is .Block(b)`, `.Block(b) =>`"""
        if F.start(d) != d - 1: return False
        for k in range(d - 2, F.a, -1):
            if F.tx(k) != F.tx(d - 1) or F.tx(k - 1) == '.': continue
            if F.tx(k - 1) == 'let' or F.tx(k + 1) == ':': return False
            if F.tx(k - 1) == '(' and F.tx(k + 1) == ')' and F.tx(k - 3) == '.' and (F.tx(k - 4) == 'is' or F.tx(k + 2) in ('=>', '|')): return True
        return False

    def negated(s, F, i, j):
        """the opposite of the condition i..j"""
        if F.tx(i) == '!' and F.end(i + 1, ('&&', '||', '==', '!=', 'is', '<', '>', '<=', '>=')) >= j: return F.text(i + 1, j)
        ops = [k for k in range(i, j) if F.tx(k) in ('==', '!=') and F.up(k) == F.up(i)]
        if len(ops) == 1 and not any(F.tx(k) in ('&&', '||') and F.up(k) == F.up(i) for k in range(i, j)):
            return F.text(i, ops[0]) + (' != ' if F.tx(ops[0]) == '==' else ' == ') + F.text(ops[0] + 1, j)
        return '!(' + F.text(i, j) + ')'

    def test(s, F, d):
        """the edits for the test `E.is_nil()` whose dot is d and the token they reach to, or why there are none"""
        T = F.T; a = F.start(d); z = d + 4; words = F.toks(a, d); E = F.text(a, d); no = F.tx(a - 1) == '!'
        first = a - 1 if no else a
        if no:
            # the rest of the `&&` chain, and the block if that is the whole condition
            stop = z
            while F.tx(stop) == '&&':
                stop = F.end(stop + 1, ('&&', '||', ',', '=>', '{', 'else') if s.in_condition(F, first) else ('&&', '||', ',', '=>', 'else'))
            uses = F.uses(words, z, stop); block = None; c = s.condition(F, first)
            if c and F.tx(stop) == '{' and stop == c[1]: block = stop
            inside = F.uses(words, block, F.m[block]) if block else []
            alluses = uses + inside
            if not alluses: return [(first, z, E + '.is_some()', 'is_some')], z
            why = F.changed(words, z, max(alluses))
            loops = block and any(F.tx(k) in ('while', 'for', '=>') for k in range(block, max(alluses)))
            if why is None and loops: why = F.changed(words, block, F.m[block])
            if why and inside and not F.changed(words, z, max(uses) if uses else z) and uses: return 'later uses: ' + why
            if why: return why
            if c and c[2] == 'while' and len(words) == 1 and F.changed(words, block or z, F.m.get(block, z)): return 'loop variable'
            v = F.fresh(words, F.a, F.b)
            if not v: return 'no name'
            if len(words) == 1 and any(F.tx(k - 1) == 'mut' for k in alluses): return 'given as mut'
            es = [(first, z, E + ' is .Some(' + v + ')', 'is .Some')]
            es += s.put(F, alluses, words, v)
            return es, (F.m[block] if block else stop)
        # E.is_nil()
        c = s.condition(F, a)
        ors = s.chain(F, c[0] + 1, c[1], '||') if c and c[2] == 'if' else None
        if ors and c[2] == 'if' and F.tx(c[0] - 1) != 'else' and any(i == a and j == z for i, j in ors) and s.leaves(F, c[1]) and F.tx(F.m[c[1]] + 1) != 'else' and s.is_statement(F, c[0]):
            return s.guard(F, a, d, words, c, ors)
        if c and c[2] == 'if' and ors == [(a, z)] and F.tx(F.m[c[1]] + 1) == 'else':
            A = c[1]; B = F.m[A] + 2
            if F.tx(B) == '{':
                uses = F.uses(words, B, F.m[B])
                if not uses: return [(a, z, E + '.is_none()', 'is_none')], z
                why = F.changed(words, B, F.m[B])
                if why: return why
                v = F.fresh(words, F.a, F.b)
                if not v: return 'no name'
                body = s.replaced(F, B, F.m[B] + 1, uses, words, v)
                return [(a, F.m[B] + 1, E + ' is .Some(' + v + ') ' + body + ' else ' + F.text(A, F.m[A] + 1), 'if swapped')], F.m[B]
            return 'else if'
        if c and c[2] == 'if' and ors and ors[0] == (a, z) and len(ors) > 1 and F.tx(F.m[c[1]] + 1) == 'else' and F.tx(F.m[c[1]] + 2) == '{':
            A = c[1]; B = F.m[A] + 2; uses = F.uses(words, z, A) + F.uses(words, B, F.m[B])
            if not F.uses(words, A, F.m[A]) and uses and not F.changed(words, z, A) and not F.changed(words, B, F.m[B]):
                v = F.fresh(words, F.a, F.b)
                if not v: return 'no name'
                if v == words[0] or all(F.text(i, j).count(E) == 0 for i, j in ors[1:]):
                    more = ' && '.join(s.negated(F, i, j) for i, j in ors[1:])
                    return [(a, F.m[B] + 1, E + ' is .Some(' + v + ') && ' + more + ' ' + s.replaced(F, B, F.m[B] + 1, [k for k in uses if k > B], words, v) + ' else ' + F.text(A, F.m[A] + 1), 'if swapped')], F.m[B]
        if F.tx(z) == '||':
            stop = z
            while F.tx(stop) in ('||', '&&'): stop = F.end(stop + 1, ('&&', '||', ',', '=>', '{', 'else') if s.in_condition(F, a) else ('&&', '||', ',', '=>', 'else'))
            uses = F.uses(words, z, stop)
            if uses:
                if F.changed(words, z, max(uses)): return 'set again'
                p = F.tx(a - 1)
                if p == '&&' or s.in_condition(F, a): return 'nil || f(E) in a condition'
                v = F.fresh(words, F.a, F.b)
                if not v: return 'no name'
                return [(a, stop, 'if ' + E + ' is .Some(' + v + ') { ' + s.replaced(F, z + 1, stop, uses, words, v) + ' } else { true }', 'value of nil ||')], stop
        return [(a, z, E + '.is_none()', 'is_none')], z

    def guard(s, F, a, d, words, c, ors):
        """if P || E.is_nil() || R { leaves }"""
        E = F.text(a, d); z = d + 4; start = c[0]; block = c[1]; e = F.m[block]
        up = F.up(start); scope = F.m[up] if up is not None else F.b
        after = [k for i, j in ors if i > a for k in F.uses(words, i, j)]; later = F.uses(words, e + 1, scope); uses = after + later
        inblock = F.uses(words, block, e)
        if not uses: return [(a, z, E + '.is_none()', 'is_none')], z
        why = F.changed(words, z, block)
        if why: return why
        # uses after the value may have changed keep the expression, and are listed when they are reached
        for k in later:
            if F.changed(words, e, k): return 'later uses: ' + F.changed(words, e, k)
        for k in later:
            o = F.up(k)
            while o is not None and o != up:
                if s.repeats(F, o) and F.changed(words, o, F.m[o]): return 'set again in a loop'
                o = F.up(o)
        if any(F.tx(k - 1) == 'mut' for k in uses): return 'given as mut'
        before = [F.text(i, j) for i, j in ors if j <= a]; rest = [(i, j) for i, j in ors if i > a]
        leave = F.text(block, e + 1)
        root = len(words) == 1
        # `let v = X` right before it
        let = None
        if root and not before and not inblock:
            q = start - 1
            for k in range(start - 1, F.a, -1):
                if k in F.m and F.m[k] < k: continue
                if F.tx(k) == 'let' and F.tx(k + 1) == words[0] and F.tx(k + 2) == '=' and F.up(k) == up:
                    let = k if F.end(k + 3, ()) == start else None; break
                if F.tx(k) == 'let' and F.up(k) == up: break
        v = words[0] if root else F.fresh(words, F.a, F.b)
        if not v: return 'no name'
        if inblock and not root and False: return 'used in the block'
        ind = '\n' + re.search(r'[ \t]*$', s.texts[F.f][:s.offsets(F.f)[start][0]].rsplit('\n', 1)[-1]).group() if start in F.nl else '\n    '
        if start not in F.nl: return 'guard on one line'
        r = ''
        if rest:
            q = ' || '.join(s.replaced(F, i, j, [k for k in after if i <= k < j], words, v) for i, j in rest)
            if len(rest) == 1 and q.startswith('(') and F.m.get(rest[0][0]) == rest[0][1] - 1: q = q[1:-1]
            r = ind + 'if ' + q + ' ' + leave
        es = []
        if let is not None: es.append((let + 3, e + 1, F.text(let + 3, start) + ' ?? ' + leave + r, 'let ??'))
        else: es.append((start, e + 1, ('if ' + ' || '.join(before) + ' ' + leave + ind if before else '') + 'let ' + v + ' = ' + E + ' ?? ' + leave + r, 'let ?? of an expression'))
        es += s.put(F, later, words, v) if not root else []
        return es, scope if later else e
    def repeats(s, F, o):
        k = o
        while k > F.a and k not in F.nl: k -= 1
        return any(F.tx(i) in ('for', 'while', 'loop') for i in range(k, o)) or any(F.tx(i) == '=>' for i in range(o, min(o + 8, F.b)))
    def put(s, F, uses, words, v):
        if len(words) == 1 and v == words[0]: return []
        return [(k, k + len(words), v, 'use') for k in uses]
    def replaced(s, F, i, j, uses, words, v):
        p = s.offsets(F.f); t = s.texts[F.f]; out = ''; at = p[i][0]
        for k in sorted(uses): out += t[at:p[k][0]] + v; at = p[k + len(words) - 1][1]
        return out + t[at:p[j - 1][1]]
    def condition(s, F, i):
        """(the keyword, the `{` of its block, 'if' or 'while') when i stands at the top level of a condition"""
        k = i - 1
        while k > F.a:
            if k in F.m:
                if F.m[k] > k: return None
                k = F.m[k] - 1; continue
            t = F.tx(k)
            if t in ('if', 'while'):
                o = F.block_open(i)
                return (k, o, t) if o else None
            if t in ('let', '=', '=>', 'return', 'else', ',', 'match', 'for') and t != '=': return None
            if k in F.nl and t not in ('&&', '||', '.') and F.tx(k - 1) not in ('&&', '||'): return None
            k -= 1
    def in_condition(s, F, i): return s.condition(F, i) is not None
    def chain(s, F, i, j, op):
        """the parts of i..j joined by op, or None if they are joined by something weaker"""
        r = []; k = b = i
        while k < j:
            if k in F.m and F.m[k] > k: k = F.m[k] + 1; continue
            if F.tx(k) == op: r.append((b, k)); b = k + 1
            k += 1
        r.append((b, j)); return r
    def leaves(s, F, o):
        """whether the block at o always ends by leaving"""
        e = F.m[o]; k = o + 1; last = k
        while k < e:
            if k in F.nl or k == o + 1: last = k
            if k in F.m and F.m[k] > k: k = F.m[k]
            k += 1
        return F.tx(last) in ('return', 'continue', 'break') or F.toks(last, last + 3) == ['rt', '.', 'panic']
    def is_statement(s, F, i): return F.tx(i - 1) in ('{', '}', ')') or i in F.nl

    # ---- values that go where the other type is wanted
    def values(s, F, edits):
        T = F.T; out = edits[F.f]
        for i in range(F.a, F.b):
            t = F.tx(i)
            if t == '.' and i > F.a and T[i + 1][0] == 'id' and (T[i - 1][0].startswith('id') or F.tx(i - 1) in ')]}'):
                n = F.tx(i + 1)
                if n in ('get', 'update', 'h', 'as_node') and is_opt(F.before(i)):
                    if n == 'as_node': a = F.start(i); out.append((a, i + 4, TYPE + '.node_of(' + F.text(a, i) + ')', 'as_node'))
                    elif not s.must(F, i, out): s.leave(F, i, 'read', '.' + n + ' without a check'); s.source(F, i)
            n = s.nil_at(F, i) if t in (SHORT, SPACE.split('.')[0]) else 0
            if n:
                slot = s.target(F, i, i + n)
                if is_opt(s.type_of(slot)): out.append((i, i + n, '.None', '.None'))
                elif slot and slot[0] == 'local' and F.tx(i - 3) == 'let': out.append((i - 1, i + n, ': Option<' + F.text(i, i + n - 2).strip() + '> = .None', 'local .None')); out[-1] = (i - 2, i + n, F.tx(i - 2) + out[-1][2], 'local .None')
                else: s.leave(F, i, 'nil', 'a nil with no Option to go to')
            if t == '{' and F.tx(i - 1)[:1].isupper() and T[i - 1][0] == 'id' and i in F.m:
                o = s.w.full(''.join(F.toks(F.start(i), i)), F.ns)
                if any(is_opt(x) or is_t(x) for x in s.w.fields.get(o, {}).values()) and F.tx(F.start(i) - 1) not in ('is', 'struct', 'for'):
                    for name, (a, b) in s.given(F, i)[0].items():
                        ft = s.w.fields[o].get(name)
                        if a == b:
                            if is_opt(ft) and is_t(s.var(F, a)): out.append((a, a + 1, name + ': .Some(' + name + ')', '.Some'))
                        else: s.fit(F, a, b, ft, out, ('field', o, name))
            if t == 'for' and F.tx(i - 1) != '[' and (o := F.up(i)) is not None and F.tx(o) == '[' and F.end(o + 1, (',', 'for')) == i and is_opt(F.expr(o + 1)): s.must(F, i, out)
            if t == '=' and F.tx(i - 2) == '.' and T[i - 1][0] == 'id' and F.tx(i + 1) != '=':
                r = F.before(i - 2)
                if r and r[0] == 'n': s.fit(F, i + 1, F.end(i + 1, (',',)), s.w.fields.get(r[1], {}).get(F.tx(i - 1)), out, ('field', r[1], F.tx(i - 1)))
            elif t == '=' and T[i - 1][0] == 'id' and F.tx(i - 2) not in ('.', 'let', 'mut', ':', ',') and F.tx(i + 1) != '=' and (i - 1 in F.nl or F.tx(i - 2) == '{'): s.fit(F, i + 1, F.end(i + 1, (',',)), s.var(F, i - 1), out)
            if t == 'return' and F.tx(i + 1) != '}' and i + 1 not in F.nl: s.fit(F, i + 1, F.end(i + 1, (',',)), s.ret(F), out, ('ret', s.key(F)))
            if t == '(' and T[i - 1][0] == 'id' and F.tx(i - 2) != 'fn' and i in F.m and F.m[i] > i + 1:
                k = s.callee(F, i - 1)
                if k and i > (s.body_of(F) or F.b) and any(is_opt(p[1]) or is_t(p[1]) for p in s.w.fns[k][0]):
                    ps = s.w.fns[k][0]; r = F.before(i - 2) if F.tx(i - 2) == '.' else None
                    n = int(bool(r and r[0] not in ('ns', 'ty'))); b = i + 1
                    while b < F.m[i] and n < len(ps):
                        e = b
                        while e < F.m[i] and F.tx(e) != ',': e = F.m[e] + 1 if e in F.m and F.m[e] > e else e + 1
                        if is_opt(ps[n][1]): 
                            got = s.var(F, b) if e == b + 1 else F.expr(b)
                            s.calls[('param', k, ps[n][0])].add('wrapped' if F.toks(b, b + 3) == ['.', 'Some', '('] or is_t(got) else s.giver(F, e))
                        elif is_t(ps[n][1]) and is_opt(s.var(F, b) if e == b + 1 else F.expr(b)): s.wanted.add(('param', k, ps[n][0]))
                        s.fit(F, b, e, ps[n][1], out); b = e + 1; n += 1
            if t in ('==', '!='):
                a = F.before(i); b = F.expr(i + 1); e = F.end(i + 1, ('&&', '||', '{', ',', ')', 'else', '=>'))
                if is_opt(a) and is_t(b): out.append((i + 1, e, '.Some(' + F.text(i + 1, e) + ')', '.Some of a comparison'))
                elif is_t(a) and is_opt(b): x = F.start(i); out.append((x, e, F.text(i + 1, e) + ' ' + t + ' .Some(' + F.text(x, i) + ')', '.Some of a comparison'))
            if t == 'let' and T[i + 1][0] == 'id' and F.tx(i + 2) == ':' :
                e = F.end(i + 3, ('=',))
                if F.tx(e) == '=': s.fit(F, e + 1, F.end(e + 1, ()), g.Reader(T, i + 3, F.ns, s.w).type(), out)
        o = s.body_of(F)
        if o and T[F.a][1] == 'fn': s.tail(F, o, s.ret(F), out, ('ret', s.key(F)))
    def var(s, F, i):
        try: return F.F.var(F.tx(i), i)
        except Exception: return None
    def ret(s, F): return s.w.fns.get(s.key(F), (None, None))[1]
    def tail(s, F, o, want, out, to=None):
        """the last expression of the block at o"""
        e = F.m[o]; k = last = o + 1
        if k == e: return
        while k < e:
            if (k in F.nl and (F.tx(k) not in ('.', '&&', '||', '??', 'else') or F.tx(k + 1)[:1].isupper()) and F.tx(k - 1) not in ('&&', '||', '=', '=>', '??', '(', ',')) or k == o + 1: last = k
            if k in F.m and F.m[k] > k: k = F.m[k]
            k += 1
        if F.tx(last) in ('return', 'let', 'for', 'while', 'continue', 'break') or F.toks(last, last + 3) == ['rt', '.', 'panic']: return
        s.fit(F, last, e, want, out, to)
    def must(s, F, d, out, deep=0):
        """the value before d comes from a field of --must: reads it with the function that stops without one"""
        x = s.slot(F, d)
        if not x or not MUST: return False
        if x[0] == 'field' and '.'.join(x[1:]) in MUST:
            out.append((d - 1, d, MUST['.'.join(x[1:])] + '()', 'read that must have a value')); return True
        if x[0] == 'local' and deep < 5:
            r = s.let_of(F, d - 2, x[2])
            # not if the local is asked for a value somewhere
            if r and r[0] != 'part' and not any(F.tx(j) == x[2] and F.tx(j - 1) != '.' and (F.toks(j + 1, j + 3) in (['.', 'is_some'], ['.', 'is_none'], ['.', 'is_nil']) or F.tx(j + 1) in ('is', '??')) for j in range(r[1], F.b)) and ((y := s.behind(F, d)) and y[0] == 'field' and '.'.join(y[1:]) in EARLY or s.read_first(F, r[1], x[2])):
                return s.must(F, r[1], out, deep + 1)
        return False
    def read_first(s, F, a, name):
        """whether the next thing after a that is done with the local `name` is to read it, whatever happens: only then it may stop where it gets its value"""
        k = a
        while k < F.b:
            t = F.tx(k)
            if t == name and F.tx(k - 1) != '.' and F.tx(k + 1) != ':': break
            if k in F.m and F.m[k] > k and not any(F.tx(j) == name and F.tx(j - 1) != '.' for j in range(k, F.m[k])):
                if t == '{' and any(F.tx(j) in ('return', 'continue', 'break', '?') for j in range(k, F.m[k])): return False
                k = F.m[k] + 1; continue
            if t in ('{', '}', '=>', '&&', '||', '??', '?', 'return', 'continue', 'break', 'else') and not (t == 'return' and k in F.nl): return False
            k += 1
        else: return False
        if F.tx(k + 1) == '.': return True
        o = F.up(k)
        if o is None or F.tx(o) != '(' or F.tx(k - 1) not in '(,' or F.tx(k + 1) not in ',)': return False
        c = s.callee(F, o - 1) if F.T[o - 1][0] == 'id' else None
        if not c: return False
        r = F.before(o - 2) if F.tx(o - 2) == '.' else None; n = F.F.argno(o, k) + int(bool(r and r[0] not in ('ns', 'ty'))); ps = s.w.fns[c][0]
        return n < len(ps) and is_t(ps[n][1])
    def giver(s, F, d):
        """the slot that gives the Option before d, or 'given' if that isn't known"""
        x = s.behind(F, d); return x if x in s.nil else 'given'
    def source(s, F, d):
        """notes the slot that the value before d comes from, behind the locals that hold it"""
        x = s.behind(F, d)
        s.sources[x] += 1
    def fit(s, F, a, b, want, out, to=None):
        """makes the expression a..b one of the type that is wanted, for the slot `to`"""
        if want and want[0] == 't' and any(is_opt(x) or is_t(x) for x in want[1]) and F.tx(a) == '(' and F.m.get(a) == b - 1:
            for n, (i, j) in enumerate(s.ranges(F, a)):
                if n < len(want[1]): s.fit(F, i, j, want[1][n], out, to and ('part', to[1], n))
            return
        if not (is_opt(want) or is_t(want) or want and want[0] == 't' and any(is_opt(x) or is_t(x) for x in want[1])) or a >= b: return
        t = F.tx(a)
        if t in ('if', 'match'):
            k = F.block_open(a + 1)
            if k is None: return s.leave(F, a, 'value', 'a branch that is not understood')
            if t == 'if':
                while True:
                    s.tail(F, k, want, out, to); k = F.m[k] + 1
                    if F.tx(k) != 'else': return
                    k = F.block_open(k + 2) if F.tx(k + 1) == 'if' else k + 1
                    if k is None: return
            x = k + 1
            while x < F.m[k]:
                if F.tx(x) == '=>':
                    if F.tx(x + 1) == '{': s.tail(F, x + 1, want, out, to); x = F.m[x + 1]
                    else:
                        e = x + 1
                        while e < F.m[k] and not (e in F.nl and F.tx(e) not in ('else',) and e > x + 1): e = F.m[e] + 1 if e in F.m and F.m[e] > e else e + 1
                        if F.tx(x + 1) != 'return': s.fit(F, x + 1, e, want, out, to)
                        x = e; continue
                elif x in F.m and F.m[x] > x: x = F.m[x]
                x += 1
            return
        if t == '.':
            if to and is_opt(want): s.calls[to].add('wrapped' if F.tx(a + 1) == 'Some' else 'given')
            return
        got = F.expr(a) if not (F.T[a][0] == 'id' and b == a + 1) else s.var(F, a)
        if to and is_opt(want): s.calls[to].add('wrapped' if is_t(got) and s.nil_at(F, a) != b - a else s.giver(F, b))
        if s.nil_at(F, a) == b - a:
            if is_opt(want): out.append((a, b, '.None', '.None'))
            return
        if is_opt(want) and is_t(got):
            x = s.behind(F, b)
            if x and x[0] in ('field', 'ret', 'part'): s.wanted.add(x)
            out.append((a, b, '.Some(' + F.text(a, b) + ')', '.Some'))
        elif is_t(want) and is_opt(got):
            if not s.must(F, b, out): s.leave(F, a, 'value', 'an Option where the handle is wanted'); s.source(F, b)
        elif got is None and is_opt(want) and s.unknown(F, a, b): s.leave(F, a, 'type', 'type not known')
    def unknown(s, F, a, b): return F.tx(a) not in ('.', 'return')

def finds(old, w):
    """a table without the key gives a nil handle: asks it with `find`"""
    p = Program(old, w); edits = collections.defaultdict(list)
    for F in p.functions({'get'}):
        for i in range(F.a, F.b - 3):
            if F.tx(i) == '.' and F.toks(i + 1, i + 3) == ['get', '('] and F.tx(i + 3) != ')':
                t = F.before(i)
                if t and t[0] == 'n' and t[1].endswith('Table') and len(t[2]) == 2 and is_t(t[2][1]): edits[F.f].append((i + 1, i + 2, 'find', 'find in a table'))
    n = p.edit(edits); print('finds in tables:', n); return p.texts

def main():
    fs = [f for f in subprocess.check_output(['git', 'ls-files'], text=True).split('\n') if f.endswith('.blood') and not f.startswith('tests/')]
    old = {f: open(f).read() for f in fs}
    gc.disable(); was = old; old = finds(old, None); never = set(); first = None; rounds = 0
    plan = sys.argv[sys.argv.index('--plan') + 1] if '--plan' in sys.argv else None
    known = plan and os.path.exists(plan) and {ast.literal_eval(l) for l in open(plan)}
    while True:
        p = Rewriter(old, first and first.w); rounds += 1
        if first: p.nil = {k: v.copy() for k, v in nil.items()}
        else:
            p.find_nil(); passing = set(); nil = {k: v.copy() for k, v in p.nil.items()}
            before = sum(1 for F in p.functions({'is_nil'}) for i in range(F.a, F.b) if F.tx(i) == '.' and F.tx(i + 1) == 'is_nil' and is_t(F.before(i)))
            first = Program.__new__(Program); first.w = p.w
        if known:
            for x in list(p.nil):
                if x not in known: p.real[x] = [w for w in p.nil.pop(x) if w.startswith('left out')]
            for x in known:
                if is_t(p.type_of(x)): p.nil.setdefault(x, collections.Counter())
        for x in passing: p.nil.setdefault(x, collections.Counter())['passed on'] += 1
        for x, why in list(p.nil.items()):
            if known: break
            if x in passing: continue
            if x in never or named(x) in REAL or x[0] == 'field' and (not {'tested', 'given nil'} & set(why)):
                p.real[x] = [w for w in p.nil.pop(x) if w.startswith('left out')]
        p.find_setters()
        p.declare(); p.rounds()
        if known: break
        # what goes to a slot that may be nil may be nil itself, until all that goes to it is seen to be there
        on = {x for x in p.wanted if x not in never and x not in passing and x not in p.nil and is_t(p.type_of(x)) and not (x[0] == 'ret' and any(x[1] == (m.rsplit('.', 1)[0], n) for m, n in MUST.items())) and (x[0] != 'param' or p.passes_on(x)) and named(x) not in REAL}
        if on: passing |= on; continue
        # a test alone doesn't make it nil: some value that may be has to go there
        stay = {x for x, why in p.nil.items() if not set(why) <= {'tested', 'passed on'} or not p.calls[x] or 'given' in p.calls[x]}
        while n := {x for x in p.nil if x not in stay and p.calls[x] & stay}: stay |= n
        more = set(p.nil) - stay - never
        if '-v' in sys.argv: print('round', rounds, len(on), len(more), file=sys.stderr)
        if not more: break
        never |= more; passing -= more
    if plan and not known: open(plan, 'w').write(''.join(sorted(repr(x) + '\n' for x in p.nil)))
    p.pos = {}; p.handle(); p.accessors()
    print('may be nil:', len(p.nil)); 
    if '-v' in sys.argv: 
        for x, why in sorted(p.nil.items(), key=str): print('  ', x, dict(why))
    for x, w in p.real.items(): print('always there: %s %s' % ('.'.join((*x[1], x[2]) if x[0] == 'param' else x[1:] if x[0] == 'field' else x[1]), ', '.join(w)))
    print('tests before:', before)
    for k, v in p.done.most_common(): print('%5d %s' % (v, k))
    kinds = collections.Counter((k, w) for k, w, _ in p.left.values())
    print('left for a person:', sum(kinds.values()))
    for (k, w), v in kinds.most_common(): print('%5d %s: %s' % (v, k, w))
    if '-v' in sys.argv:
        for x, n in p.sources.most_common(25): print('from %4d %s %s' % (n, x, dict(p.nil.get(x, {})).keys() & {'tested', 'given nil', 'passed on'} if x else ''))
    for (f, l, _), (k, w, x) in sorted(p.left.items()): print('%s:%d: %s: %s' % (f, l, w, x))
    if '--dry' not in sys.argv:
        for f in p.texts:
            if p.texts[f] != was[f]: open(f, 'w').write(p.texts[f])

if __name__ == '__main__': main()
