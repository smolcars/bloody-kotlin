"""Gives the nodes of syntax trees a type of their own, `syntax.Node`, instead of `rt.Iface` with a type number.

    python3 native_nodes.py [CHECKOUT]

changes the files under compiler/ of a checkout, and tools/verification/entry.blood. It works on any branch, before or after drop_gc.py,
and running it again changes nothing. It takes about 15 seconds. What changes in the code:
  gen.m_Type(x), gen.m_Pos(x), gen.m_SetType(x, t)         ->  syntax.node(x).Type(), .Pos(), .set_Type(t)
  gen.is_Pos_SetType_Type(x.t), gen.is_stmtNode(x.t)       ->  syntax.node(x).is_expression(), .is_statement()
  x.t == typeid.T_syntax_CallPtr                           ->  syntax.node(x) is .Call(_)
  syntax.CallPtr { h: gen.expect(x, ...).d.to_u32() }      ->  syntax.CallPtr.expect(x)
  rt.Iface { t: typeid.T_syntax_CallPtr, d: ... }          ->  call.as_node()
  rt.Iface, where it holds a node, or none                 ->  syntax.Node. `Node.of(iface)` and `node.any()` convert.
  rt.iface_eq(a, b) of nodes                               ->  a == b
  syntax.Node, the enum that syntax.node(x) returns        ->  syntax.NodeKind
"""
import collections, os, pathlib, sys
import re

LEX = re.compile(r'''(?P<skip>[ \t\r]+|//[^\n]*)|(?P<nl>\n)|(?P<num>\d[\w]*(?:\.\d[\w]*)?(?:e[+-]?\d+)?)|(?P<id>(?:r\#)?[A-Za-z_]\w*)|(?P<op>\.\.=|\.\.|=>|->|==|!=|<=|>=|&&|\|\||\?\?|\+=|-=|\*=|/=|%=|\|=|&=|\^=|[-+*/%&|^~!<>=.,:;?@()\[\]{}#$])''')
CHAR = re.compile(r"b?'(?:\\u\{[0-9a-fA-F]+\}|\\x[0-9a-fA-F]{2}|\\.|[^\\'])'")

class Tok:
    __slots__ = ('k', 's', 'a', 'b', 'nl')
    def __init__(t, k, s, a, b, nl): t.k, t.s, t.a, t.b, t.nl = k, s, a, b, nl

def string_end(s, i):
    i += 1
    while s[i] != '"':
        if s[i] == '\\' or s.startswith('$$', i): i += 2; continue
        if s[i] == '$' and s[i + 1] == '{':
            d, i = 1, i + 2
            while d:
                if s[i] == '"': i = string_end(s, i); continue
                d += {'{': 1, '}': -1}.get(s[i], 0); i += 1
            continue
        i += 1
    return i + 1

def lex(s):
    out, i, nl = [], 0, True
    while i < len(s):
        if s.startswith('r#"', i):
            e = s.index('"#', i + 3) + 2; out.append(Tok('str', s[i:e], i, e, nl)); nl, i = False, e; continue
        if s[i] == '"' or s.startswith('b"', i):
            e = string_end(s, i + (s[i] == 'b')); out.append(Tok('str', s[i:e], i, e, nl)); nl, i = False, e; continue
        if m := CHAR.match(s, i):
            out.append(Tok('num', m[0], i, m.end(), nl)); nl, i = False, m.end(); continue
        m = LEX.match(s, i)
        if not m: raise SyntaxError(f'at {i}: {s[i:i+30]!r}')
        i = m.end()
        if m.lastgroup == 'nl': nl = True
        elif m.lastgroup != 'skip': out.append(Tok(m.lastgroup, m[0], m.start(), i, nl)); nl = False
    out.append(Tok('eof', '', len(s), len(s), True))
    return out

# Types: ('N', name, args), ('T', items), ('F', params, ret), ('A', item), ('V', name); None if unknown.
IFACE = 'rt.Iface'
BUILTIN = {'Option', 'Vec', 'Map', 'Set', 'Box', 'Result', 'Self'}

class Fail(Exception): pass

class File:
    def __init__(f, path, text):
        f.path, f.text, f.toks = path, text, lex(text)

class Fn:
    __slots__ = ('name', 'generics', 'params', 'ret', 'file', 'ns', 'body', 'owner', 'text')

class Program:
    def __init__(p):
        p.structs, p.enums, p.fns, p.methods, p.consts, p.spaces = {}, {}, {}, {}, {}, set()
        p.at, p.equal = {}, []
        p.slots, p.edges, p.bodies, p.fails, p.unknown = [], [], [], [], {}

    def slot(p, file, a, b, kind='text'):
        at = p.at.setdefault((file.path, a), len(p.slots))
        if at == len(p.slots): p.slots.append([file, a, b, kind])
        return at

    def edge(p, x, y, file, a, b, depth): p.edges.append((x, y, file, a, b, depth))

    def flow(p, src, dst, file, a, b, depth=0):
        if src is None or dst is None or src is dst: return
        if src[0] == 'N' and dst[0] == 'N':
            if src[1] == dst[1] == IFACE: 
                if src[2][0] != dst[2][0]: p.edge(src[2][0], dst[2][0], file, a, b, depth)
            elif src[1] == dst[1]:
                for x, y in zip(src[2], dst[2]): p.flow(x, y, file, a, b, depth + 1)
        elif src[0] == dst[0] == 'T':
            for x, y in zip(src[1], dst[1]): p.flow(x, y, file, a, b, depth + 1)
        elif src[0] == dst[0] == 'A': p.flow(src[1], dst[1], file, a, b, depth + 1)
        elif src[0] == dst[0] == 'F':
            for x, y in zip(src[1], dst[1]): p.flow(x, y, file, a, b, depth + 1)
            p.flow(src[2], dst[2], file, a, b, depth + 1)

def subst(t, m):
    if t is None or not m: return t
    if t[0] == 'V': return m.get(t[1])
    if t[0] == 'N': return t if t[1] == IFACE else ('N', t[1], tuple(subst(x, m) for x in t[2]))
    if t[0] == 'T': return ('T', tuple(subst(x, m) for x in t[1]))
    if t[0] == 'A': return ('A', subst(t[1], m))
    return ('F', tuple(subst(x, m) for x in t[1]), subst(t[2], m))

def bind(t, a, m):
    """Finds the type variables of t from the argument's type a."""
    if t is None or a is None: return
    if t[0] == 'V':
        if m.get(t[1]) is None: m[t[1]] = a
        return
    if t[0] != a[0]:
        if t[0] == 'A' and a[0] == 'N' and a[1] in ('Vec', 'view') and a[2]: bind(t[1], a[2][0], m)
        return
    if t[0] == 'N':
        if t[1] == a[1] != IFACE:
            for x, y in zip(t[2], a[2]): bind(x, y, m)
    elif t[0] == 'T':
        for x, y in zip(t[1], a[1]): bind(x, y, m)
    elif t[0] == 'A': bind(t[1], a[1], m)
    else:
        for x, y in zip(t[1], a[1]): bind(x, y, m)
        bind(t[2], a[2], m)

class Parser:
    def __init__(q, prog, file, ns='', i=0, generics=()):
        q.p, q.f, q.t, q.i, q.ns, q.g = prog, file, file.toks, i, ns, set(generics)
        q.env, q.ret, q.me, q.h = [{}], None, None, False

    def s(q, o=0): return q.t[min(q.i + o, len(q.t) - 1)].s
    def k(q, o=0): return q.t[min(q.i + o, len(q.t) - 1)].k
    def nl(q, o=0): return q.t[min(q.i + o, len(q.t) - 1)].nl
    def take(q): q.i += 1; return q.t[q.i - 1]
    def opt(q, s):
        if q.s() == s and q.k() != 'str': q.i += 1; return True
        return False
    def need(q, s):
        if not q.opt(s): raise Fail(f'expected {s}, found {q.s()!r}')
    def skip(q):
        """Skips the bracket here and all in it."""
        d = 0
        while True:
            t = q.take()
            if t.k == 'eof': raise Fail('eof')
            if t.k != 'op': continue
            if t.s in '([{': d += 1
            elif t.s in ')]}':
                d -= 1
                if d == 0: return

    # --- types
    def path(q):
        n = [q.take().s]
        while q.s() == '.' and q.k(1) == 'id': q.i += 1; n.append(q.take().s)
        return n
    def full(q, n):
        """The full name of a type."""
        if len(n) == 1:
            if n[0] in BUILTIN: 
                x = q.name(n[0]); 
                return x if x in q.p.structs or x in q.p.enums else n[0]
            return q.name(n[0])
        return '.'.join(n)
    def name(q, x):
        ns = q.ns
        while ns:
            y = ns + '.' + x
            if y in q.p.structs or y in q.p.enums or y in q.p.fns or y in q.p.consts: return y
            ns = ns.rpartition('.')[0]
        return x
    def type(q):
        a = q.atype()
        if q.s() == '->':
            q.i += 1; r = q.type(); return ('F', a[1] if a and a[0] == 'T' else (a,), r)
        return a
    def atype(q):
        t = q.t[q.i]
        if q.opt('('):
            xs = []
            while q.s() != ')':
                while q.s() in ('mut', 'move', 'view'): q.i += 1
                xs.append(q.type()); q.opt(',')
            q.i += 1
            return ('T', tuple(xs))
        if q.opt('['):
            x = q.type()
            if q.opt(';'):
                while q.s() != ']': q.i += 1
            q.need(']'); return ('A', x)
        if t.k != 'id': raise Fail(f'type at {t.s!r}')
        if t.s in ('mut', 'move', 'view'): q.i += 1; return q.atype()
        if t.s == 'fn': q.i += 1; return q.type()
        n = q.path(); end = q.t[q.i - 1].b
        if len(n) == 1 and n[0] in q.g: return ('V', n[0])
        if n[0] == 'Self' and q.me: return q.me
        args = ()
        if q.s() == '<' and not q.nl(): args = q.targs()
        full = q.full(n)
        if full == IFACE: return ('N', IFACE, (q.p.slot(q.f, t.a, end),))
        return ('N', full, args)
    def targs(q):
        q.need('<'); xs = []
        while q.s() != '>':
            if q.k() == 'num': q.i += 1; xs.append(None)
            else: xs.append(q.type())
            q.opt(',')
        q.i += 1
        return tuple(xs)
    def generics(q):
        out = []
        if q.opt('<'):
            while q.s() != '>':
                q.opt('?'); out.append(q.take().s)
                if q.opt(':'):
                    while q.s() not in (',', '>'): q.i += 1
                q.opt(',')
            q.i += 1
        return out

    # --- declarations
    def names(q):
        """The first pass: the names of all declarations of the file."""
        q.i = 0
        while q.k() != 'eof':
            s = q.s()
            if s == 'namespace': q.i += 1; q.ns = '.'.join(q.path()); q.p.spaces.add(q.ns); continue
            if s in ('struct', 'enum', 'type', 'const', 'fn', 'service', 'trait') and q.k(1) == 'id':
                q.i += 1; n = '.'.join(q.path()); n = q.ns + '.' + n
                if s in ('struct', 'type', 'service', 'trait'): q.p.structs.setdefault(n, None)
                elif s == 'enum': q.p.enums.setdefault(n, None)
                elif s == 'const': q.p.consts.setdefault(n, None)
                elif s == 'fn' and n.count('.') == q.ns.count('.') + 1: q.p.fns.setdefault(n, None)
                continue
            if s == '{' : q.skip() ; continue
            q.i += 1
    def fields(q):
        """The fields in braces, with the values they start with checked against their types."""
        q.need('{'); out = {}
        while not q.opt('}'):
            while q.s() == '@':
                q.i += 2
                if q.s() == '(': q.skip()
            while q.s() in ('pub', 'priv', 'mut'): q.i += 1
            n = q.take().s; q.need(':'); t = q.type(); out[n] = t
            if q.opt('='): q.env = [{}]; q.expr(t)
            q.opt(',')
        return out
    def decls(q):
        """The second pass: the types of all declarations, and where the bodies are."""
        q.i = 0; q.block_decls(None)
    def block_decls(q, me):
        P = q.p
        while q.k() != 'eof':
            s = q.s()
            if s == '}' and me is not None: q.i += 1; return
            q.g = set(); q.me = me
            if s == 'namespace': q.i += 1; q.ns = '.'.join(q.path())
            elif s == '@':
                q.i += 2
                if q.s() == '(' and not q.nl(): q.skip()
            elif s in ('pub', 'priv', 'linear', 'extern'): q.i += 1
            elif s == 'struct':
                q.i += 1; n = q.name(q.take().s); g = q.generics(); q.g = set(g)
                P.structs[n] = (g, q.fields() if q.s() == '{' else {})
            elif s == 'enum':
                q.i += 1; n = q.name(q.take().s); g = q.generics(); q.g = set(g); q.need('{'); vs = {}
                while not q.opt('}'):
                    while q.s() == '@':
                        q.i += 2
                        if q.s() == '(': q.skip()
                    v = q.take().s
                    if q.s() == '(' and not q.nl(): t = q.atype(); vs[v] = t[1]
                    elif q.s() == '{' and not q.nl(): vs[v] = q.fields()
                    else: vs[v] = ()
                    if q.opt('='): q.expr(None)
                    q.opt(',')
                P.enums[n] = (g, vs)
            elif s == 'const':
                q.i += 1; n = q.path(); n = q.name(n[0]) if len(n) == 1 else q.full(n[:-1]) + '.' + n[-1]; t = None
                if q.opt(':'): t = q.type()
                P.consts[n] = t; q.need('='); q.env = [{}]; q.at = n; P.bodies.append(('const', q.f, q.ns, q.i, t, n)); q.pass_value()
            elif s == 'fn': q.fn(me)
            elif s == 'impl':
                q.i += 1; g = q.generics(); q.g = set(g); x = q.type()
                if q.opt('for'): x = q.type()
                q.need('{'); q.block_decls(x or ('N', '?', ()))
            elif s == 'test': q.i += 2; P.bodies.append(('test', q.f, q.ns, q.i, None, 'test')); q.skip()
            elif s in ('trait', 'service', 'layer', 'type', 'bundle'):
                while q.s() != '{' and not q.nl(1) or s == 'layer' and q.s() != '{':
                    if q.s() == '(': q.skip()
                    else: q.i += 1
                if q.s() == '{': q.skip()
                else: q.i += 1
            else: raise Fail(f'declaration at {s!r}')
    def pass_value(q):
        """Skips the value of a constant."""
        while True:
            if q.s() in ('(', '[', '{') and q.k() == 'op': q.skip()
            else: q.i += 1
            if q.k() == 'eof' or (q.nl() and q.s() in ('pub', 'priv', 'fn', 'const', 'struct', 'enum', '@', 'namespace', 'impl', 'test', 'trait', 'service', 'linear', 'type', 'layer', '}')): return
    def fn(q, me):
        q.i += 1; x = Fn(); n = q.path(); g = q.generics(); x.generics = g; q.g = set(g) ; x.file, x.ns = q.f, q.ns
        q.need('('); x.params = []
        while not q.opt(')'):
            while q.s() in ('mut', 'move') or q.s() == '@': q.i += 1
            pn = q.take().s
            x.params.append((pn, q.type() if q.opt(':') else None))
            if q.opt('='): q.expr(None)
            q.opt(',')
        x.ret = ('T', ())
        if q.opt('->'): x.ret = q.type()
        while q.s() in ('needs', 'fails', 'requires', 'ensures', 'from'):
            w = q.take().s
            if q.s() == '{': q.skip()
            elif w == 'requires': q.expr(None, True)
            else: q.type()
        x.name, x.body = '.'.join(n), None
        if q.s() == '{': x.body = q.i; q.skip()
        elif q.opt('='): x.body = None; q.pass_value()
        elif q.s() == ';': q.i += 1
        if me is not None: q.p.methods[(me[1] if me[0] == 'N' else '?', n[-1])] = x
        elif len(n) > 1: 
            o = q.full(n[:-1]); q.p.methods[(o, n[-1])] = x
        else: q.p.fns[q.ns + '.' + n[0]] = x
        x.owner = me
        if x.body is not None: q.p.bodies.append(('fn', q.f, q.ns, x.body, x, x.name))

    # --- bodies
    def run(q, kind, x):
        if kind == 'fn':
            q.g = set(x.generics); q.me = x.owner; q.ret = x.ret
            q.env = [{n: t for n, t in x.params}]
            q.block(x.ret if x.ret != ('T', ()) else None)
        elif kind == 'const': q.expr(x)
        else: q.block(None)

    def look(q, n):
        for e in reversed(q.env):
            if n in e: return e
        return None

    def flow(q, t, exp, a):
        q.p.flow(t, exp, q.f, q.t[a].a, q.t[q.i - 1].b)

    def block(q, exp):
        """A block and the type of its value."""
        q.need('{'); q.env.append({}); t = None
        while not q.opt('}'):
            t = q.stmt(exp)
            q.opt(';')
        q.env.pop()
        return t
    def ends_block(q):
        """Whether the expression that starts here is the last of its block."""
        j, d = q.i, 0
        while True:
            t = q.t[j]
            if t.k == 'eof': return True
            if t.k == 'op':
                if t.s in '([{': d += 1
                elif t.s in ')]}':
                    d -= 1
                    if d < 0: return t.s == '}'
            if d == 0 and j + 1 < len(q.t) and q.t[j + 1].nl:
                n = q.t[j + 1]
                if n.s == '}' and n.k == 'op': return True
                if n.s in ('&&', '||', '|', '+', '??', '^', '&', 'is', 'else', 'catch') and n.k != 'str': j += 1; continue
                if n.s == '.' and q.t[j + 2].s[:1].islower(): j += 1; continue
                if t.s in ('=', '&&', '||', '+', ',', '|', '==', '??', '(', '->') and t.k == 'op': j += 1; continue
                return False
            j += 1
    def stmt(q, exp):
        s = q.s()
        if s == 'let' and q.k() == 'id':
            q.i += 1
            a = q.i; pat = None
            # The pattern is read after the value, as it needs its type.
            q.pattern_skip(); t = None
            b = q.i
            if q.opt(':'): t = q.type()
            v = None
            if q.opt('='): v = q.expr(t, True) if False else q.expr(t)
            if q.opt('else'): q.block(None)
            e = q.i; q.i = a; q.pattern(t or v, b); q.i = e
            return None
        if s in ('defer', 'errdefer'): q.i += 1; q.block(None); return None
        if s == '@': 
            q.i += 2
            if q.s() == '(': q.skip()
            return None
        last = q.ends_block()
        a = q.i
        t = q.expr(exp if last else None)
        if q.s() in ('<', '>') and q.s(1) == q.s() + '=': q.i += 1
        if q.s() in ('=', '+=', '-=', '*=', '/=', '%=', '|=', '&=', '^=', '<=', '>=') and q.k() == 'op': q.i += 1; q.expr(t); return None
        return t

    # --- patterns
    def pattern_skip(q):
        while not (q.s() in (':', '=') and q.k() == 'op'):
            if q.s() in ('(', '[', '{'): q.skip()
            else: q.i += 1
    def pattern(q, t, end=None):
        q.pattern1(t)
        while q.s() == '|' and q.k() == 'op': q.i += 1; q.pattern1(t)
    def variant(q, t, v):
        if t and t[0] == 'N':
            if t[1] in ('Option', 'Result') and v in ('Some', 'Ok'): return (t[2][0] if t[2] else None,)
            if t[1] == 'Result' and v == 'Err': return (t[2][1] if len(t[2]) > 1 else None,)
            e = q.p.enums.get(t[1])
            if e and v in e[1]:
                m = dict(zip(e[0], t[2])); x = e[1][v]
                return {k: subst(y, m) for k, y in x.items()} if isinstance(x, dict) else tuple(subst(y, m) for y in x)
        return None
    def pattern1(q, t):
        k, s = q.k(), q.s()
        if s in ('mut', 'move'): q.i += 1; return q.pattern1(t)
        if k in ('num', 'str'): q.i += 1; return
        if s == '-': q.i += 2; return
        if s == '(':
            q.i += 1; n = 0
            while not q.opt(')'):
                q.pattern(t[1][n] if t and t[0] == 'T' and n < len(t[1]) else None); n += 1; q.opt(',')
            return
        if s == '.':
            q.i += 1; return q.payload(q.variant(t, q.s()), q.take())
        if k == 'id':
            n = q.path()
            if n == ['_']: return
            if len(n) > 1 or n[0][:1].isupper():
                full = q.full(n)
                if q.s() in ('(', '{') and not q.nl():
                    if full in q.p.structs and q.p.structs[full]: return q.payload(q.p.structs[full][1], None)
                    o = q.full(n[:-1]) if len(n) > 1 else ''
                    return q.payload(q.variant(t if t and t[0] == 'N' and t[1] == o else ('N', o, ()), n[-1]), None)
                return
            q.env[-1][n[0]] = t
            return
        raise Fail(f'pattern at {s!r}')
    def payload(q, xs, _):
        if q.s() == '(' and not q.nl():
            q.i += 1; n = 0
            vals = list(xs.values()) if isinstance(xs, dict) else xs
            while not q.opt(')'):
                q.pattern(vals[n] if vals and n < len(vals) else None); n += 1; q.opt(',')
        elif q.s() == '{' and not q.nl() and (isinstance(xs, dict) or not q.h) and (q.s(1) in ('..', '}') or (q.k(1) == 'id' and q.s(2) in (',', ':', '}'))):
            q.i += 1
            while not q.opt('}'):
                if q.opt('..'): continue
                q.opt('mut'); n = q.take().s; t = xs.get(n) if isinstance(xs, dict) else None
                if q.opt(':'): q.pattern(t)
                else: q.env[-1][n] = t
                q.opt(',')

    # --- expressions
    BOOL = ('N', 'bool', ())
    STOP = {')', ']', '}', ',', ';', '=>', '=', ':', '+=', '-=', '*=', '/=', '%=', '|=', '&=', '^='}
    BIN = {'+', '-', '*', '/', '%', '&', '|', '^', '<', '>', '<=', '>=', '==', '!=', '&&', '||', '..', '..=', '??'}

    def expr(q, exp=None, head=False):
        """Reads an expression that has to be of the type exp. head: a brace after it starts a block."""
        old, q.h = q.h, head
        try: return q.expr1(exp, head)
        finally: q.h = old
    def expr1(q, exp, head):
        a = q.i
        t, whole = q.operand(exp, head)
        ops, xs = [], [(t, a, q.i)]
        while q.k() == 'op' and q.s() in q.BIN and not (q.nl() and q.s() in ('-', '*', '&', '<')):
            if whole and q.nl(): break
            if q.s() in '<>' and q.s(1) == q.s() + '=' and q.t[q.i].b == q.t[q.i + 1].a: break
            op = q.take().s
            if op == '<' and q.s() == '<' or op == '>' and q.s() == '>': q.i += 1; op += op
            if op in ('..', '..=') and (q.s() in q.STOP or q.s() == '{'): break
            b = q.i
            if op == '??' and ops == []:
                if t and t[0] == 'N' and t[1] in ('Option', 'Result') and t[2]: t = t[2][0]
                u, _ = q.operand(exp, head); q.flow(t, exp, a) if False else None
                q.p.flow(t, exp, q.f, q.t[a].a, q.t[b - 2].b)
                return t or u
            u, _ = q.operand(None, head); ops.append(op); xs.append((u, b, q.i))
        if not ops:
            if not whole: q.flow(t, exp, a)
            return t
        for n, op in enumerate(ops):
            if op in ('==', '!='):
                (l, la, lb), (r, ra, rb) = xs[n], xs[n + 1]
                q.p.flow(r, l, q.f, q.t[ra].a, q.t[rb - 1].b)
        if any(o in ('==', '!=', '&&', '||', '<', '>', '<=', '>=') for o in ops): return q.BOOL
        if ops[0] in ('..', '..='): return ('N', 'range', ())
        return xs[0][0]

    def operand(q, exp, head):
        """Returns the type, and whether exp was already compared with it."""
        s, k = q.s(), q.k()
        if k == 'op' and s in ('!', '-', '~', '&', '*'):
            q.i += 1; t, _ = q.operand(None, head); return (q.BOOL if s == '!' else t), False
        if k == 'id' and s in ('mut', 'move', 'try'): q.i += 1; return q.operand(exp, head)
        a = q.i; whole = False
        if k == 'op' and s in ('..', '..='):
            q.i += 1
            if q.s() not in q.STOP: q.operand(None, head)
            return ('N', 'range', ()), False
        if k in ('num', 'str'): q.i += 1; t = ('N', 'str' if k == 'str' else 'num', ())
        elif k == 'op' and s == '(':
            q.i += 1; xs, n, comma = [], 0, False
            many = exp if exp and exp[0] == 'T' else None
            # A tuple's parts are compared one by one.
            j, d = q.i, 0
            while True:
                c = q.t[j]
                if c.k == 'op':
                    if c.s in '([{': d += 1
                    elif c.s in ')]}':
                        if d == 0: break
                        d -= 1
                    elif c.s == ',' and d == 0: comma = True; break
                j += 1
            while not q.opt(')'):
                xs.append(q.expr((many[1][n] if many and n < len(many[1]) else None) if comma else None)); n += 1; q.opt(',')
            t = ('T', tuple(xs)) if comma or not xs else xs[0]
            whole = comma and bool(many)
            if whole: t = exp
        elif k == 'op' and s == '[':
            q.i += 1; e = exp[1] if exp and exp[0] == 'A' else exp[2][0] if exp and exp[0] == 'N' and exp[1] == 'Vec' and exp[2] else None
            whole = e is not None; first = e
            j, d = q.i, 0
            while not (d == 0 and (q.t[j].s in (']', 'for') and q.t[j].k != 'str')):
                if q.t[j].k == 'op': d += {'(': 1, '[': 1, '{': 1, ')': -1, ']': -1, '}': -1}.get(q.t[j].s, 0)
                j += 1
            if q.t[j].s == 'for':
                b = q.i; q.env.append({}); q.i = j + 1; j = q.i
                while q.s() != 'in':
                    if q.s() == '(': q.skip()
                    else: q.i += 1
                q.i += 1; x = q.expr(None); c = q.i
                q.i = j; q.pattern(x[1] if x and x[0] == 'A' else x[2][0] if x and x[0] == 'N' and x[1] == 'Vec' and x[2] else None); q.i = c
                while q.opt('if') or q.opt('for'): q.expr(None)
                q.need(']'); c = q.i; q.i = b; u = q.expr(first); q.i = c; q.env.pop()
                return (exp if whole else ('A', u)), whole
            while not q.opt(']'):
                u = q.expr(first)
                first = first or u
                if q.opt(';'): q.expr(None)
                q.opt(',')
            t = exp if whole else ('A', first)
        elif k == 'op' and s == '{':
            if not q.h and q.is_closure(): t = q.closure(exp); whole = True
            else: t = q.block(exp); whole = True
        elif k == 'op' and s == '.':
            q.i += 1; v = q.take().s
            if v == '{' : q.i -= 1; q.skip(); t, whole = exp, True
            else:
                q.args_of_variant(q.variant(exp, v)); t, whole = exp, True
        elif k == 'id':
            t, whole = q.word(exp, head)
        elif k == 'op' and s in ('|', '||'): raise Fail('closure bars')
        else: raise Fail(f'expression at {s!r}')
        n0 = q.i
        t2 = q.postfix(t, a, head)
        if q.i != n0: whole = False; t = t2
        return t, whole

    def args_of_variant(q, xs):
        if q.s() == '(' and not q.nl():
            q.i += 1; n = 0; vals = list(xs.values()) if isinstance(xs, dict) else xs
            while not q.opt(')'): q.expr(vals[n] if vals and n < len(vals) else None); n += 1; q.opt(',')
        elif q.s() == '{' and not q.nl() and (isinstance(xs, dict) or not q.h) and (q.s(1) in ('}', '..') or (q.k(1) == 'id' and q.s(2) in (':', ',', '}'))):
            q.literal(xs if isinstance(xs, dict) else {})
    def literal(q, fields):
        q.need('{')
        while not q.opt('}'):
            if q.opt('..'): q.expr(None); q.opt(','); continue
            a = q.i; n = q.take().s
            if q.opt(':'): q.expr(fields.get(n))
            else:
                e = q.look(n)
                if e is not None: q.flow_short(e[n], fields.get(n), a)
            q.opt(',')
    def flow_short(q, t, exp, a):
        # `S { x }`: a conversion has to write the name twice.
        if t and exp: q.p.flow(t, exp, q.f, q.t[a].a, -q.t[a].b)

    def is_closure(q):
        j = q.i + 1
        if q.h or q.t[j].nl: return False
        if q.t[j].s == '=>': return True
        d = 0
        while True:
            t = q.t[j]
            if t.k == 'op' and t.s == '=>': return d == 0
            if t.nl and j > q.i + 1 and d == 0: return False
            if t.k == 'op' and t.s in '([<': d += 1
            elif t.k == 'op' and t.s in ')]>': d -= 1
            elif t.k == 'op' and t.s in (',', ':', '.', '->', '_'): pass
            elif t.k != 'id': return False
            elif t.s in ('match', 'if', 'let', 'return', 'for', 'loop', 'while'): return False
            j += 1
    def closure(q, exp):
        q.need('{'); q.env.append({}); f = exp if exp and exp[0] == 'F' else None
        ret = f[2] if f else None; ps = []; own = None
        if q.s() == '(' :
            q.i += 1; n = 0
            while not q.opt(')'):
                while q.s() in ('mut', 'move'): q.i += 1
                x = q.take().s; t = None
                if q.opt(':'): t = q.type()
                e = f[1][n] if f and n < len(f[1]) else None
                if t and e: q.p.flow(e, t, q.f, q.t[q.i - 1].a, q.t[q.i - 1].b, 1)
                q.env[-1][x] = t or e; ps.append(t or e); n += 1; q.opt(',')
            if q.opt('->'):
                own = q.type()
                if ret: q.p.flow(own, ret, q.f, q.t[q.i - 1].a, q.t[q.i - 1].b, 1)
        else:
            n = 0
            while q.s() != '=>':
                while q.s() in ('mut', 'move'): q.i += 1
                x = q.take().s; e = f[1][n] if f and n < len(f[1]) else None
                if q.opt(':'): e = q.type()
                q.env[-1][x] = e; ps.append(e); n += 1; q.opt(',')
        q.need('=>'); old, q.ret = q.ret, own or ret; t = None
        r = own or ret
        if r and r[0] == 'V' or r == ('T', ()): r = None
        while not q.opt('}'): t = q.stmt(r); q.opt(';')
        q.ret = old; q.env.pop()
        return ('F', tuple(ps), own or (ret if ret and ret[0] != 'V' else None) or t)

    def branches(q, exp, first, t): return exp or first or t

    def word(q, exp, head):
        s = q.s(); nxt = q.s(1)
        if s == 'if':
            q.i += 1; q.env.append({}); q.expr(None, True); first = q.block(exp); q.env.pop()
            while q.s() == 'else':
                q.i += 1
                if q.s() == 'if': q.i += 1; q.env.append({}); q.expr(None, True); u = q.block(exp or first); q.env.pop()
                else: u = q.block(exp or first); first = first or u; break
                first = first or u
            return exp or first, True
        if s == 'match':
            q.i += 1; x = q.expr(None, True); return q.arms(x, exp), True
        if s == 'loop' or s == 'while' or s == 'for':
            q.i += 1; q.env.append({})
            if s == 'while': q.expr(None, True)
            elif s == 'for':
                a = q.i
                while q.s() != 'in':
                    if q.s() in ('(', '{'): q.skip()
                    else: q.i += 1
                q.i += 1; x = q.expr(None, True); e = q.i; el = None
                if x and x[0] == 'A': el = x[1]
                elif x and x[0] == 'N' and x[1] == 'Vec' and x[2]: el = x[2][0]
                elif x and x[0] == 'N' and x[1] == 'range': el = ('N', 'num', ())
                q.i = a; q.pattern(el); q.i = e
            elif q.s() == '(':
                q.i += 1
                while not q.opt(')'):
                    n = q.take().s; t = None
                    if q.opt(':'): t = q.type()
                    if q.opt('='): t = q.expr(t) or t
                    q.env[-1][n] = t; q.opt(',')
            q.block(None); q.env.pop()
            if s == 'for' and q.opt('else'): q.block(None)
            return None, True
        if s in ('return', 'break', 'fail', 'continue'):
            q.i += 1
            if q.nl() or q.s() in q.STOP: return None, True
            q.expr(q.ret if s == 'return' else None); return None, True
        if s == 'provide':
            q.i += 1
            if q.s() == '{': q.skip()
            else: q.expr(None, True)
            return q.block(exp), True
        if s == 'unsafe' and nxt == '{': q.i += 1; return q.block(exp), True
        if s in ('true', 'false'): q.i += 1; return q.BOOL, False
        if (e := q.look(s)) is not None: q.i += 1; return e[s], False
        return q.named(exp, head)

    def arms(q, x, exp):
        q.need('{'); first = None
        while not q.opt('}'):
            q.env.append({}); q.pattern(x)
            if q.opt('if'): q.expr(None, True)
            q.need('=>')
            u = q.expr(exp or first); 
            if q.s() in ('=', '+=', '-=') and q.k() == 'op': q.i += 1; q.expr(u); u = None
            first = first or u
            q.env.pop(); q.opt(',')
        return exp or first

    def named(q, exp, head):
        """A path that starts with a namespace, a type, a function or a constant."""
        a = q.i; n = [q.take().s]
        P = q.p
        while True:
            full = q.name(n[0]) if len(n) == 1 else '.'.join(n)
            here = n[0] if len(n) == 1 and n[0] in BUILTIN and full == n[0] else full
            if here in P.structs or here in P.enums or here in BUILTIN:
                ta = ()
                if q.s() == '<' and not q.nl() and q.type_args_follow(): ta = q.targs()
                if here == IFACE:
                    slot = P.slot(q.f, q.t[a].a, q.t[q.i - 1].b); me = ('N', IFACE, (slot,))
                else: me = ('N', here, ta)
                if here == 'Self' and q.me: me = q.me; here = me[1]
                if q.s() == '{' and not (head and not q.literal_follows()) and not q.nl():
                    st = P.structs.get(here)
                    if here == IFACE:
                        if q.s(1) != '}': P.slots[me[2][0]][3] = 'any'
                        q.literal({}); return me, False
                    if st:
                        m = dict(zip(st[0], ta)) if ta else {}
                        f = {k: subst(v, m) if m or st[0] else v for k, v in st[1].items()}
                        q.literal(f)
                    else: q.skip()
                    return me, False
                if q.s() == '.' and q.k(1) == 'id':
                    q.i += 1; m = q.take().s
                    if (here, m) in P.methods:
                        if here == IFACE and m == 'nil': q.need('('); q.need(')'); return me, False
                        return q.call(P.methods[(here, m)], None, ta, exp), False
                    if here in P.enums or here in BUILTIN:
                        if q.s() == '<' and not q.nl() and q.type_args_follow(): q.targs()
                        v = q.variant(me if ta or not (exp and exp[0] == 'N' and exp[1] == here) else exp, m)
                        q.args_of_variant(v); return (exp if exp and exp[0] == 'N' and exp[1] == here else me), False
                    if f'{here}.{m}' in P.consts: return P.consts[f'{here}.{m}'], False
                    q.miss(f'{here}.{m}')
                    if q.s() == '<' and not q.nl() and q.type_args_follow(): q.targs()
                    q.args(None); return (me if m == 'new' else None), False
                return me, False
            if full in P.fns and (q.s() in ('(', '<', '{') or True) and P.fns[full] is not None:
                return q.call(P.fns[full], None, (), exp), False
            if full in P.consts: return P.consts[full], False
            if q.s() == '.' and q.k(1) == 'id': q.i += 1; n.append(q.take().s); continue
            q.miss('.'.join(n)); q.i = a + 1
            return None, False
    def miss(q, n): q.p.unknown[n] = q.p.unknown.get(n, 0) + 1
    def literal_follows(q):
        return q.k(1) == 'id' and q.s(2) == ':' and q.s(3) != ':' or False
    def type_args_follow(q):
        """Whether `<` here starts type arguments."""
        i = q.i
        try:
            q.targs(); ok = q.s() in ('(', '{', '.') and not q.nl()
        except Fail: ok = False
        except IndexError: ok = False
        q.i = i
        return ok

    def args(q, params):
        """Reads the arguments in brackets and a closure after them."""
        out = []
        if q.s() == '(' and not q.nl():
            q.i += 1
            while not q.opt(')'):
                if q.k() == 'id' and q.s(1) == ':' : q.i += 2
                out.append(q.expr(params[len(out)] if params and len(out) < len(params) else None)); q.opt(',')
        return out

    def call(q, f, recv, ta, exp):
        m = {}
        gs = f.generics
        if q.s() == '<' and not q.nl() and q.type_args_follow(): ta = q.targs()
        for g, t in zip(gs, ta): m[g] = t
        ps = [t for _, t in f.params]
        if recv is not None:
            if ps: bind(ps[0], recv, m)
            ps = ps[1:]
        if not m and exp and gs: 
            pass
        special = f.file.path.endswith('rt/value.blood') and f.name == 'iface_eq'; at = q.i
        n = 0
        if q.s() == '(' and not q.nl():
            q.i += 1; left = None
            while not q.opt(')'):
                if q.k() == 'id' and q.s(1) == ':': q.i += 2
                p = ps[n] if n < len(ps) else None; a = q.i
                if special:
                    t = q.expr(None)
                    if n and left: q.p.flow(t, left, q.f, 0, 0)
                    if n: q.p.equal.append((q.f, at, q.t[a].a, q.t[q.i - 1].b, left_end, left, t))
                    left, left_end = t, q.t[q.i - 1].b
                else:
                    want = subst(p, m) if gs else p
                    t = q.expr(want)
                    if gs: bind(p, t, m)
                n += 1; q.opt(',')
        else:
            if q.s() != '{' or q.nl(): return ('F', tuple(ps), f.ret) if not gs else None
        if q.s() == '{' and not q.nl() and q.is_closure():
            p = ps[n] if n < len(ps) else None; q.closure(subst(p, m) if gs else p)
        return subst(f.ret, m) if gs else f.ret

    def postfix(q, t, a, head):
        P = q.p
        while True:
            s = q.s()
            if q.k() != 'op' and not (q.k() == 'id' and s in ('is', 'catch')): return t
            if s == '.' and (q.k(1) in ('id', 'num')) and not (q.nl() and q.s(1)[:1].isupper()):
                q.i += 1; tok = q.take(); m = tok.s
                if tok.k == 'num':
                    for x in m.split('.'):
                        t = t[1][int(x)] if t and t[0] == 'T' and int(x) < len(t[1]) else None
                    continue
                if t is None: 
                    if q.s() == '<' and not q.nl() and q.type_args_follow(): q.targs()
                    q.args(None); q.trailing(None, head); continue
                if t[0] == 'N':
                    n = t[1]
                    if n == IFACE and m in ('t', 'd', 'k'): P.edges.append((t[2][0], -1, q.f, 0, 0, 0)); t = ('N', 'num', ()); continue
                    if n == IFACE and m == 'is_nil': q.args(None); t = q.BOOL; continue
                    st = P.structs.get(n)
                    if st and m in st[1]:
                        t = subst(st[1][m], dict(zip(st[0], t[2]))) if st[0] else st[1][m]
                        if t and t[0] == 'F' and q.s() == '(' and not q.nl(): q.args(t[1]); t = t[2]
                        continue
                    f = P.methods.get((n, m))
                    if f: t = q.call(f, t, (), None); continue
                    el = t[2][0] if t[2] else None
                    if n in ('Vec', 'Option', 'Box'):
                        if m in ('push', 'or', 'contains', 'insert'): q.args([el] if m != 'insert' else [None, el]); t = el if m == 'or' else None; continue
                        if m in ('pop', 'last', 'first', 'get') and n == 'Vec': q.args(None); t = ('N', 'Option', (el,)); continue
                        if m in ('unwrap', 'expect'): q.args(None); t = el; continue
                    if m in ('clone',): q.args(None); continue
                    if n not in ('num', 'str', 'bool', 'Vec', 'Option', 'Map', 'Set'): q.miss(f'({n}).{m}')
                    el = el if n in ('Vec', 'Option') else None
                    q.args(None); q.trailing(('F', (el,), None) if el else None, head); t = None; continue
                if t[0] == 'A' and m in ('all', 'any', 'iter', 'map', 'filter', 'position', 'find', 'count'):
                    q.args(None); q.trailing(('F', (t[1],), None), head); t = None; continue
                q.args(None); q.trailing(None, head); t = None
                continue
            if q.nl(): return t
            if s == '(':
                if t and t[0] == 'F': q.args(t[1]); t = t[2]
                else: q.args(None); t = None
                continue
            if s == '[':
                q.i += 1; q.expr(None)
                q.need(']')
                t = t[1] if t and t[0] == 'A' else t[2][0] if t and t[0] == 'N' and t[1] == 'Vec' and t[2] else None
                continue
            if s == '?': 
                q.i += 1
                if t and t[0] == 'N' and t[1] in ('Option', 'Result') and t[2]: t = t[2][0]
                continue
            if s == 'is' and q.k() == 'id': q.i += 1; q.pattern(t); return q.BOOL
            if s == 'catch' and q.k() == 'id':
                q.i += 1; q.arms(None, t); continue
            return t
    def trailing(q, exp, head):
        if q.s() == '{' and not q.nl() and q.is_closure(): q.closure(exp)

# --- Which `rt.Iface` are nodes, with as few conversions as possible.

def read():
    P = Program(); fs = []
    for d in ('rt', 'compiler'):
        for p in sorted(pathlib.Path(d).rglob('*.blood')):
            if p.name in ('package.blood', 'workspace.blood') and p.read_text().startswith(('Package', 'Workspace')): continue
            fs.append(File(str(p), p.read_text()))
    for f in fs: Parser(P, f).names()
    for f in fs:
        q = Parser(P, f)
        try: q.decls()
        except Fail as e: print('not read:', f.path, f.text.count('\n', 0, q.t[q.i].a) + 1, e, file=sys.stderr)
    for kind, f, ns, i, x, n in P.bodies:
        if f.path.startswith('rt/'): continue
        q = Parser(P, f, ns, i)
        try: q.run(kind, x)
        except (Fail, IndexError, TypeError, AttributeError, ValueError, KeyError) as e:
            print('not read:', f.path, f.text.count('\n', 0, q.t[min(q.i, len(q.t) - 1)].a) + 1, n, e, file=sys.stderr)
    # A field and the constant that says where it is have the same type.
    for n, t in P.consts.items():
        if t and t[0] == 'N' and t[1] == 'rt.Field' and len(t[2]) == 2 and t[2][0] and t[2][0][0] == 'N':
            st = P.structs.get(t[2][0][1]); f = n.rpartition('.')[2]; o = t[2][0][1].rpartition('.')[2] + '_'
            if st and f.startswith(o) and f[len(o):] in st[1]: P.flow(t[2][1], st[1][f[len(o):]], None, 0, 0, 9)
    return P

INF = 10**9
NODES = 'compiler/syntax/nodes.blood'

def tree_kinds(): return set(re.findall(r'^ +typeid\.T_syntax_(\w+)Ptr => \.\1\(', pathlib.Path(NODES).read_text(), re.M))

def cut(n, arcs, s, t):
    """The nodes on s's side of the smallest cut (Dinic)."""
    g = [[] for _ in range(n)]
    for a, b, c, d in arcs:
        g[a].append([b, c, len(g[b])]); g[b].append([a, d, len(g[a]) - 1])
    while True:
        level = [-1] * n; level[s] = 0; q = collections.deque([s])
        while q:
            v = q.popleft()
            for w, c, _ in g[v]:
                if c > 0 and level[w] < 0: level[w] = level[v] + 1; q.append(w)
        if level[t] < 0: return [l >= 0 for l in level]
        it = [0] * n
        while True:
            path, v = [], s
            while v != t:
                while it[v] < len(g[v]):
                    e = g[v][it[v]]
                    if e[1] > 0 and level[e[0]] == level[v] + 1: break
                    it[v] += 1
                else:
                    if not path: break
                    v = path.pop()[0]; it[v] += 1; continue
                path.append((v, e)); v = e[0]
            if v != t: break
            f = min(e[1] for _, e in path)
            for _, e in path: e[1] -= f; g[e[0]][e[2]][1] += f

def solve(P):
    n = len(P.slots); S, T = n, n + 1; arcs = collections.Counter(); kinds = tree_kinds()
    for i, (f, a, b, kind) in enumerate(P.slots):
        path = f.path
        if path == NODES:
            m = re.match(r'(?:pub )?fn (\w+)Ptr\.|pub fn node\(', f.text[f.text.rfind('\n', 0, a) + 1:])
            arcs[(S, i) if m and (m[1] is None or m[1] in kinds) else (i, T)] += INF
        elif kind == 'any' or path.startswith(('rt/', 'compiler/bridge/', 'compiler/display/', 'compiler/inspect/', 'compiler/typeid/', 'compiler/gen/method', 'compiler/gen/start')): arcs[i, T] += INF
    for x, y, f, a, b, d in P.edges:
        if y == -1: arcs[x, T] += 3
        else: arcs[min(x, y), max(x, y)] += INF if d >= 9 else 10 if d == 0 else 200
    side = cut(n + 2, [(a, b, c, 0 if a == S or b == T else c) for (a, b), c in arcs.items()], S, T)
    return side

def label(x): return x is not None and x[0] == 'N' and x[1] == IFACE

def rewrite(P, side):
    """The new text of each file that changes."""
    puts = collections.defaultdict(list); seen, deep = set(), []
    def put(f, a, b, new):
        if f.path != NODES: puts[f.path].append((a, b, new))
    def simple(t):
        d = 0
        for c in re.sub(r'"(\\.|[^"\\])*"', '""', t):
            if c in '([{<': d += 1
            elif c in ')]}>': d -= 1
            elif d == 0 and c in ' !-~&*\n': return False
        return True
    for i, (f, a, b, kind) in enumerate(P.slots):
        if side[i] and f.path != NODES and f.text[a:b] == 'rt.Iface': put(f, a, b, 'syntax.Node')
    for x, y, f, a, b, d in P.edges:
        if y < 0 or side[x] == side[y] or f is None or b == 0 or (f.path, a) in seen: continue
        seen.add((f.path, a)); t = f.text[a:abs(b)]
        if d: deep.append((f, a, t)); continue
        name = f'{t}: ' if b < 0 else ''
        if side[x]: put(f, a, a, name + ('' if simple(t) else '(')); put(f, abs(b), abs(b), '.any()' if simple(t) else ').any()')
        else: put(f, a, a, name + 'syntax.Node.of('); put(f, abs(b), abs(b), ')')
    for f, at, a, b, left_end, l, r in P.equal:
        if not (label(l) and label(r)): continue
        nl, nr = side[l[2][0]], side[r[2][0]]; start = f.text.rfind('rt.iface_eq', 0, at + 1 << 30 and f.toks[at].a + 1)
        first = f.toks[at].b
        if nl and nr:
            wrap = f.text[start - 1] in '!.' or re.match(r'\)\s*(==|!=|\.)', f.text[b:])
            put(f, start, first, '(' if wrap else ''); put(f, left_end, a, ' == '); put(f, b, b + 1, ')' if wrap else '')
        elif nl: put(f, left_end, left_end, '.any()')
        elif nr: put(f, b, b, '.any()')
    out = {}
    for f in {x.path: x for x in [s[0] for s in P.slots] + [e[2] for e in P.edges if e[2]] + [e[0] for e in P.equal]}.values():
        if f.path not in puts: continue
        t, last, new = f.text, 0, []
        for a, b, x in sorted(puts[f.path], key=lambda p: (p[0], p[1])):
            assert a >= last, (f.path, f.text.count('\n', 0, a) + 1, t[a:b], x)
            new += [t[last:a], x]; last = b
        out[f.path] = ''.join(new) + t[last:]
    return out, deep

def tables(t, kinds):
    """nodes.blood with the type for nodes."""
    if 'pub struct Node ' in t: return t
    t = t.replace('pub enum Node {', 'pub enum NodeKind {').replace('pub fn node(value: rt.Iface) -> Node {', 'pub fn node(value: Node) -> NodeKind {')
    for k in kinds:
        t = t.replace(f'fn {k}Ptr.as_node(p: {k}Ptr) -> rt.Iface {{\n    rt.Iface {{', f'fn {k}Ptr.as_node(p: {k}Ptr) -> Node {{\n    Node {{')
        t = t.replace(f'fn {k}Ptr.narrow(value: rt.Iface)', f'fn {k}Ptr.narrow(value: Node)')
        t = t.replace(f'fn {k}Ptr.expect(value: rt.Iface)', f'fn {k}Ptr.expect(value: Node)').replace(f'gen.expect(value, typeid.T_syntax_{k}Ptr)', f'gen.expect(value.any(), typeid.T_syntax_{k}Ptr)')
    t = t.replace('let absent = rt.Iface {}', 'let absent = Node {}').replace('node(bridge.integer(17))', 'node(Node.of(bridge.integer(17)))')
    at = t.index('/// A borrowed view')
    return t[:at] + """/// A node of a tree, or none. It is laid out as an `rt.Iface`, because reflection still copies and walks trees.
@repr(C)
@derive(Copy, Eq)
pub struct Node {
    t: u32 = 0
    k: u32 = 0
    d: u64 = 0
}

@inline(always)
pub fn Node.is_nil(n: Node) -> bool { n.t == 0 }

/// The node in `x`, or a value of the kind `Other`.
@inline(always)
pub fn Node.of(x: rt.Iface) -> Node { Node { t: x.t, k: x.k, d: x.d } }

@inline(always)
pub fn Node.any(n: Node) -> rt.Iface { rt.Iface { t: n.t, k: n.k, d: n.d } }

impl rt.Key for Node {
    @inline(always) fn parts(k: Self) -> u64 { rt.Key.parts(k.any()) }
    @inline(always) fn part(k: Self, i: u64) -> rt.Part { rt.Key.part(k.any(), i) }
}

""" + t[at:]

# Where a node goes into reflection, which still reads `rt.Iface`.
FIXES = [
    # Both sides of these look at the same place, so nothing shows the difference while a node is laid out as `rt.Iface`.
    ('check/missingdep', 'let samArgs = rt.Map.make<rt.Iface, bool>(0)', 'let samArgs = rt.Map.make<syntax.Node, bool>(0)'),
    ('check/missingdep', 'rt.Func, rt.Func, rt.Map<rt.Iface, bool>, rt.Func', 'rt.Func, rt.Func, rt.Map<syntax.Node, bool>, rt.Func'),
    ('check/stmt', 'inspect.at<rt.Iface>(rt.Ptr<rt.Iface> { h: rt.handle(b.Stmts()', 'inspect.at<syntax.Node>(rt.Ptr<syntax.Node> { h: rt.handle(b.Stmts()'),
    ('check/constexpr', 'known_value(part, is_divisor) }) ?? rt.Iface {}', 'known_value(part, is_divisor) }) ?? syntax.Node {}'),
    ('types/types', 'rt.shared.Target<rt.Iface>', 'rt.shared.Target<syntax.Node>'),
    ('check/bodies', 'c.placeSAMObjects(inspect.of(d))', 'c.placeSAMObjects(inspect.of(d.any()))'),
    ('check/bodies', 'inspect.of(d.as_node())', 'inspect.of(d.as_node().any())'),
    ('check/lambda', 'inspect.type_of(object).implements', 'inspect.type_of(object.any()).implements'),
    ('check/lambda', 'v.set(inspect.of(object))', 'v.set(inspect.of(object.any()))'),
    ('check/pcla', 'w.value(inspect.of(n))', 'w.value(inspect.of(n.any()))'),
    ('check/pclawrite', 'w.value(inspect.of(root))', 'w.value(inspect.of(root.any()))'),
    ('check/pclawrite', 'let v = inspect.of(n)\n', 'let v = inspect.of(n.any())\n'),
    ('check/serialization', 'if n.is_nil() || inspect.of(n).is_nil()', 'if n.is_nil() || inspect.of(n.any()).is_nil()'),
    ('check/trees', 'inspect.at<rt.Iface>(rt.Ptr.new<syntax.Node>(x), t)', 'inspect.at<syntax.Node>(rt.Ptr.new<syntax.Node>(x), t)'),
    ('check/trees', '(copy.read<rt.Iface>(), copies)', '(copy.read<syntax.Node>(), copies)'),
    ('check/trees', 'replace_in(inspect.of(root)', 'replace_in(inspect.of(root.any())'),
    ('check/trial', 'map_clone<rt.Map<syntax.LambdaPtr, rt.Iface>, syntax.LambdaPtr, syntax.Node>', 'map_clone<rt.Map<syntax.LambdaPtr, syntax.Node>, syntax.LambdaPtr, syntax.Node>'),
    ('codegen/inlinefun', 'map_clone<rt.Map<rt.Str, rt.Iface>, rt.Str, syntax.Node>', 'map_clone<rt.Map<rt.Str, syntax.Node>, rt.Str, syntax.Node>'),
]


def fixes():
    for f, a, b in FIXES:
        p = pathlib.Path(f'compiler/{f}.blood'); t = p.read_text()
        p.write_text(t.replace(a, b))


# --- The type and position of a node by its kind.

CALL = re.compile(r'\bgen\.(m_Type|m_Pos|m_SetType|is_Pos_SetType_Type|is_stmtNode)\(')
NAMES = {'m_Type': 'Type', 'm_Pos': 'Pos', 'm_SetType': 'set_Type', 'is_Pos_SetType_Type': 'is_expression', 'is_stmtNode': 'is_statement'}

def arguments(s, i):
    """The arguments of the call whose bracket opens before i, and where it ends."""
    out, depth, start, quote = [], 0, i, False
    while True:
        c = s[i]
        if quote:
            if c == '\\': i += 1
            elif c == '"': quote = False
        elif c == '"': quote = True
        elif c in '([{': depth += 1
        elif c in ')]}':
            if depth == 0:
                out.append(s[start:i]); return out, i + 1
            depth -= 1
        elif c == ',' and depth == 0:
            out.append(s[start:i]); start = i + 1
        i += 1

def by_kind(s):
    while m := CALL.search(s):
        name = m[1]
        args, end = arguments(s, m.end())
        x = args[0].strip()
        if name.startswith('is_'):
            assert x.endswith('.t'), x
            x = x[:-2]
        rest = ', '.join(a.strip() for a in args[1:])
        s = f'{s[:m.start()]}syntax.node({x}).{NAMES[name]}({rest}){s[end:]}'
    return s


# --- The kind of a node by its name.

KINDS = set()

def close(s, i):
    """The index of the bracket that closes the one before i."""
    depth, quote = 0, False
    while True:
        c = s[i]
        if quote:
            if c == '\\': i += 1
            elif c == '"': quote = False
        elif c == '"': quote = True
        elif c in '([{': depth += 1
        elif c in ')]}':
            if depth == 0: return i
            depth -= 1
        i += 1

def expects(s):
    at = 0
    while m := re.compile(r'(\()?(?:syntax\.)?(\w+)Ptr \{ h: gen\.expect\(').search(s, at):
        at, end = m.end(), close(s, m.end())
        body, tail = s[m.end():end], ').d.to_u32() }'
        kind = re.fullmatch(r'(.*), typeid\.T_syntax_(\w+)Ptr', body, re.S)
        if not kind or kind[2] != m[2] or m[2] not in KINDS or not s.startswith(tail, end): continue
        end += len(tail)
        new, start = f'syntax.{m[2]}Ptr.expect({kind[1]})', m.start()
        if m[1]:
            if s[end] == ')' and not re.match(r'[\w>]', s[start - 1]): end += 1
            else: new = '(' + new
        s, at = s[:start] + new + s[end:], start
    return s

NARROW = re.compile(r'\{ if ([\w.()]+)\.t == typeid\.T_syntax_(\w+)Ptr \{ \((?:syntax\.)?\2Ptr \{ h: \1\.d\.to_u32\(\) \}, true\) \} else \{ \((?:syntax\.)?\2Ptr \{\}, false\) \} \}')

def makes(s):
    at = 0
    while m := re.compile(r'rt\.Iface \{ t: typeid\.T_syntax_(\w+)Ptr, d: ').search(s, at):
        end, at = close(s, m.end()), m.end()
        body = s[m.end():end].rstrip()
        if m[1] in KINDS and body.endswith('.h.to_u64()'):
            s, at = s[:m.start()] + body[:-len('.h.to_u64()')] + '.as_node()' + s[end + 1:], m.start()
    return s

TEST = re.compile(r'\b(\w+(?:\.\w+|\((?:[^()]|\([^()]*\))*\))*)\.t (==|!=) typeid\.T_syntax_(\w+)Ptr\b')

def test(m):
    if m[3] not in KINDS: return m[0]
    new = f'syntax.node({m[1]}) is .{m[3]}(_)'
    return new if m[2] == '==' else f'!({new})'

# if x is a call { let call = the call in x
BIND = re.compile(r'syntax\.node\((\w+)\) is \.(\w+)\(_\) \{\n\s+let (\w+) = syntax\.\2Ptr \{ h: \1\.d\.to_u32\(\) \}\n')

def by_name(s):
    s = TEST.sub(test, makes(NARROW.sub(r'syntax.\2Ptr.narrow(\1)', expects(s))))
    return BIND.sub(r'syntax.node(\1) is .\2(\3) {\n', s)


# --- Functions that were changed by hand.

EXPRESSION = '''namespace syntax

/// What all expressions have in common, or `.None` for another node.
pub fn Node.base(n: Node) -> Option<ExprBasePtr> {
    let h = match n {
        .As(p) => p.h
        .Binary(p) => p.h
        .BoolLit(p) => p.h
        .Call(p) => p.h
        .CharLit(p) => p.h
        .Checked(p) => p.h
        .ClassLit(p) => p.h
        .DoubleLit(p) => p.h
        .FloatLit(p) => p.h
        .Ident(p) => p.h
        .If(p) => p.h
        .Index(p) => p.h
        .IntLit(p) => p.h
        .Is(p) => p.h
        .Jump(p) => p.h
        .Lambda(p) => p.h
        .Member(p) => p.h
        .NotNull(p) => p.h
        .NullLit(p) => p.h
        .ObjectExpr(p) => p.h
        .PropRef(p) => p.h
        .Spread(p) => p.h
        .StringLit(p) => p.h
        .Super(p) => p.h
        .This(p) => p.h
        .Try(p) => p.h
        .Unary(p) => p.h
        .When(p) => p.h
        _ => return .None
    }
    .Some(ExprBasePtr { h })
}

pub fn Node.is_expression(n: Node) -> bool { n.base() is .Some(_) }

pub fn Node.is_statement(n: Node) -> bool {
    n is .Assign(_) | .Block(_) | .Destructure(_) | .ExprStmt(_) | .For(_) | .LocalClass(_) | .LocalFun(_) | .LocalTypeAlias(_)
        | .VarStmt(_) | .While(_)
}

/// The type of an expression.
pub fn Node.Type(n: Node) -> types.Type needs { rt.Go } { n.expression_base().T() }
pub fn Node.set_Type(n: Node, t: types.Type) needs { rt.Go } { n.expression_base().set_T(t) }

/// The position of an expression.
pub fn Node.Pos(n: Node) -> Pos needs { rt.Go } { n.expression_base().P() }

priv fn Node.expression_base(n: Node) -> ExprBasePtr needs { rt.Go } {
    if n.base() is .Some(base) { return base }
    gen.nil_call()
    ExprBasePtr {}
}

test "expressions, statements and other nodes" {
    let name = Node.Ident(IdentPtr { h: 17 })
    assert name.base() is .Some(base) && base.h == 17
    assert name.is_expression() && !name.is_statement()
    assert Node.Ident(IdentPtr {}).is_expression()
    let block = Node.Block(BlockPtr { h: 17 })
    assert block.is_statement() && !block.is_expression()
    let function = Node.FunDecl(FunDeclPtr { h: 17 })
    assert !function.is_statement() && !function.is_expression() && !Node.Missing.is_expression()
}
'''

GONE = re.compile(r'(m_Type|m_Pos|m_SetType|m_base_2)(_case\d+|_other)?|is_base|is_stmtNode|is_Pos_SetType_Type')

def functions(t):
    """Where each function starts, with its comment and attributes, where its body starts, and where it ends."""
    for m in re.finditer(r'(?:^(?://|@).*\n)*^(?:pub )?(?:priv )?fn (?:r#)?([\w.]+).*\{(.*\}\n|\n(?:.*\n)*?\}\n)', t, re.M):
        yield m[1], m.start(), m.start(2), m.end()

def without(t, is_gone):
    for name, start, _, end in reversed(list(functions(t))):
        if is_gone(name): t = t[:start].rstrip('\n') + '\n\n' + t[end:].lstrip('\n')
    return t.rstrip('\n') + '\n'

BODIES = {
    'LabelPos': 'if node(x).base() is .Some(b) { b.LabelP() } else { Pos {} }',
    'InParens': 'node(x).base() is .Some(b) && b.InParens()',
    'SetLabelPos': 'if node(x).base() is .Some(b) { b.set_LabelP(p) }',
}

def by_hand():
    def change(p, f):
        p = pathlib.Path('compiler') / p; old = p.read_text(); new = f(old)
        if new != old: p.write_text(new)
    def tree(t):
        t = without(t, lambda n: n in ('ExprBasePtr.inParens', 'ExprBasePtr.labelPos', 'ExprBasePtr.setLabelPos', 'ExprBasePtr.base', 'ExprBasePtr.ClearInParens'))
        for name, _, body, end in reversed(list(functions(t))):
            if name in BODIES: t = f'{t[:body]}\n    {BODIES[name]}\n}}\n{t[end:]}'
        return t
    change('gen/method.blood', lambda t: without(t, GONE.fullmatch))
    change('syntax/ast.blood', tree)
    change('lower/calls.blood', lambda t: t.replace('if gen.is_base(made.t) { gen.m_base_2(made).ClearInParens() }', 'if syntax.node(made).base() is .Some(b) { b.set_InParens(false) }'))
    change('syntax/build.blood', lambda t: t.replace("""    let (b, ok) = { if gen.is_base(x.t) { (x, true) } else { (rt.Iface {}, false) } }
    if ok {
        gen.m_base_2(b).set_InParens(true)
    }
""", '    if node(x).base() is .Some(b) { b.set_InParens(true) }\n').replace('.ClearInParens()', '.set_InParens(false)'))
    change('syntax/build.blood', lambda t: re.sub(r'// Annotate records annotations as of statement.*?\n}\n\n', '', t, flags=re.S))

def expect_functions(t):
    if 'Ptr.expect(' in t: return t
    add = lambda m: m[0] + f'pub fn {m[1]}Ptr.expect(value: rt.Iface) -> {m[1]}Ptr needs {{ rt.Go }} {{\n    {m[1]}Ptr {{ h: gen.expect(value, typeid.T_syntax_{m[1]}Ptr).d.to_u32() }}\n}}\n\n'
    return re.sub(r'pub fn (\w+)Ptr\.narrow\(value: rt\.Iface\).*\{\n(?:.*\n)*?\}\n\n', lambda m: add(m) if m[1] in ['As', 'Binary', 'Call', 'Checked', 'ClassDecl', 'Delegated', 'Destructure', 'ExprStmt', 'For', 'FunDecl', 'Ident', 'Index', 'InitBlock', 'Jump', 'Lambda', 'LocalFun', 'Member', 'PropDecl', 'PropRef', 'Spread', 'This', 'Try', 'TypeAliasDecl', 'VarStmt', 'When'] else m[0], t)

# The plan, and `psi.HasSyntaxErrors`, which only its own test used.
REST = ["diff --git a/docs/PLAN.md b/docs/PLAN.md\nindex ebff70b1f0552e03881774225b015f91b87ffc7d..5325356f269f8ced1a2d3caa88c954c2bc5020ac 100644\n--- a/docs/PLAN.md\n+++ b/docs/PLAN.md\n@@ -110,7 +110,7 @@ package. CI fails when a package gets more of them, unless others lose as many.\n | --- | --- |\n | `gen/data.blood`, `gen/text.blood` | 7,900 lines of startup data. About 130 package variables point into it by a fixed address. The type table still has a record for each of its 1,631 types, but only half of them have a use. |\n | `gen/call.blood` | 5,400 lines that map numbers to about 1,100 functions: deferred calls, callbacks in structs and slots, and those of the plugins and the libraries |\n-| `gen/method.blood` | 41 interface tables with 220 cases. 7 keep `javasrc` independent of the class path. `m_Type` and `m_Pos` have most of the calls. |\n+| `gen/method.blood` | 24 interface tables with 83 cases. 7 keep `javasrc` independent of the class path. |\n | `typeid/ids.blood` | 225 type numbers, all in use |\n \n 1. [x] Name the `anon` structs after what they hold.\n@@ -128,8 +128,15 @@ package. CI fails when a package gets more of them, unless others lose as many.\n      function that called itself through a slot is a plain function that takes\n      what it uses.\n    - [ ] The callbacks that a struct or a slot keeps\n-4. [ ] Replace `m_Type` and `m_Pos` with a match on the kind of node, as part of\n-   native nodes in `syntax`, after the switch to one parser.\n+4. [ ] Native nodes: a tree holds `syntax.Node` values, not `rt.Iface` with a type number.\n+   - [x] `node(x).Type()`, `.Pos()` and `.set_Type(t)` match on the kind of node, in\n+     [expression.blood](../compiler/syntax/expression.blood). `m_Type`, `m_Pos` and `m_SetType` are gone.\n+   - [x] `as_node()`, `narrow()`, `expect()` and `syntax.node(x)` are all that reads or writes a node's type number,\n+     except where trees are copied by reflection.\n+   - [x] `syntax.Node`, a type for nodes, in the trees, the tables and all packages. It is still laid out as `rt.Iface`,\n+     because reflection copies and walks trees. `Node.of(x)` and `.any()` go from one to the other.\n+   - [ ] Copy and walk trees by the kind of node, without reflection.\n+   - [ ] The enum itself, 8 bytes, replaces it. The type numbers of nodes go.\n 5. [ ] Turn the package variables into Blood constants. That removes the\n    startup data. The heap's layout depends on it.\n    - [x] The checker's name tables. `pclaRefs` goes with the code that uses it.\n", "diff --git a/compiler/psi/node.blood b/compiler/psi/node.blood\nindex fd473dde0715face010d6d3523b75b300bebe55d..cbc7fff8a64444d5efd442d49d369cbe4edbf3fd 100644\n--- a/compiler/psi/node.blood\n+++ b/compiler/psi/node.blood\n@@ -230,21 +230,6 @@ pub fn NodeRef.Parameters(n: NodeRef) -> rt.Slice<NodeRef> needs { rt.Go } {\n     slice_or_nil<NodeRef>(parameters)\n }\n \n-/// Whether the node ends in a syntax error, as kotlinc's hasSyntaxErrors decides for the element of a message, which it\n-/// then doesn't print: it is an error, or its last child that isn't a token ends in one.\n-pub fn HasSyntaxErrors(n: NodeRef) -> bool needs { rt.Go } {\n-    let last = n\n-    while last.Valid() && last.NumericKind() != KindERROR_ELEMENT {\n-        let child = last.FirstChild()\n-        last = NodeRef {}\n-        while child.Valid() {\n-            if !child.IsLeaf() { last = child }\n-            child = child.NextSibling()\n-        }\n-    }\n-    last.Valid()\n-}\n-\n /// How many kinds nodes and tokens have.\n priv const KIND_COUNT: u16 = Kind.EolOrSemicolon.index().to_u16()\n \n", 'diff --git a/compiler/psi/syntaxerrors_test_.blood b/compiler/psi/syntaxerrors_test_.blood\ndeleted file mode 100644\nindex ebb9bc855b34f5257947daf49e00c5792e6c5434..0000000000000000000000000000000000000000\n--- a/compiler/psi/syntaxerrors_test_.blood\n+++ /dev/null\n@@ -1,49 +0,0 @@\n-namespace psi\n-\n-// TestHasSyntaxErrors checks which declarations end in a syntax error,\n-// as kotlinc\'s hasSyntaxErrors judges them: through their last child\n-// that isn\'t a token, at any depth, so a function\'s closing brace\n-// doesn\'t hide its last statement\'s error.\n-@overflow(wrap)\n-pub fn TestHasSyntaxErrors(t: harness.Test) needs { rt.Go } {\n-    let src = rt.text("fun a(x: Int): Int {\\n    for (e in 1..x)\\n        x +=\\n}\\nfun b(): Int {\\n    val y = 1 +\\n    ;\\n    return y\\n}\\nfun c(): Int {\\n    return 1\\n}\\nclass D : A<\\n")\n-    let s = psi.Parse(rt.text("a.kt"), src)\n-    let lines = rt.Map.make<i64, bool>(0)\n-    let items = s.Diagnostics()\n-    for index in 0i64..items.len() {\n-        let d = items.at(index)\n-        let (line, _, _) = s.Position(d.Range.Start)\n-        lines.set(line, true)\n-    }\n-    if (!lines.get(3)) || ((!lines.get(6)) && (!lines.get(7))) {\n-        t.report().Fatalf(rt.text("syntax errors on lines %v, want a\'s and b\'s"), rt.slice_of<rt.Iface>([rt.Iface { t: typeid.T_map_int_bool, k: 4, d: lines.h.to_u64() }]))\n-    }\n-    let got = rt.Map.make<rt.Str, bool>(0)\n-    for id in 1u32..s.RootNode().SubtreeEnd() {\n-        let n = s.Node(id)\n-        match n.NumericKind() {\n-            psi.KindFUN | psi.KindCLASS => got.set(n.Name(), psi.HasSyntaxErrors(n))\n-            psi.KindSUPER_TYPE_ENTRY => got.set(rt.text("A<"), psi.HasSyntaxErrors(n))\n-            _ => {}\n-        }\n-    }\n-    let want = { let t5_ = rt.Map.make<rt.Str, bool>(5)\n-t5_.set(rt.text("a"), true)\n-t5_.set(rt.text("b"), false)\n-t5_.set(rt.text("c"), false)\n-t5_.set(rt.text("D"), true)\n-t5_.set(rt.text("A<"), true)\n-t5_ }\n-    let t6_ = want\n-    let t7_ = t6_.first()\n-    while t7_ >= 0 {\n-        let k = t6_.key_at(t7_)\n-        let w = t6_.value_at(t7_)\n-        let (g, ok) = got.get2(k)\n-        if (!ok) || g != w {\n-            t.report().Errorf(rt.text("HasSyntaxErrors(%s) = %v (found %v), want %v"), rt.slice_of<rt.Iface>([bridge.text(k), bridge.boolean(g), bridge.boolean(ok), bridge.boolean(w)]))\n-        }\n-        t7_ = t6_.next(t7_)\n-    }\n-}\n-\n', 'diff --git a/compiler/harness/cases.blood b/compiler/harness/cases.blood\nindex 03e23e213dc0abbc2672c7d3956019aaf6ddf11f..52cccdfc366f3958c62b55f618347376f2170c66 100644\n--- a/compiler/harness/cases.blood\n+++ b/compiler/harness/cases.blood\n@@ -650,7 +650,6 @@ pub enum Case {\n     Psi_TestOffsets,\n     Psi_TestParserReuse,\n     Psi_FuzzParse,\n-    Psi_TestHasSyntaxErrors,\n     Psi_TestSourceText,\n     // interop\n     Interop_TestCorpusDigest,\n@@ -1341,7 +1340,6 @@ pub fn select(group: rt.Str) -> rt.Slice<Entry> needs { rt.Go } {\n         chosen = chosen.push(Entry { name: rt.Str.of("TestOffsets"), body: .Psi_TestOffsets })\n         chosen = chosen.push(Entry { name: rt.Str.of("TestParserReuse"), body: .Psi_TestParserReuse })\n         chosen = chosen.push(Entry { name: rt.Str.of("FuzzParse"), body: .Psi_FuzzParse })\n-        chosen = chosen.push(Entry { name: rt.Str.of("TestHasSyntaxErrors"), body: .Psi_TestHasSyntaxErrors })\n         chosen = chosen.push(Entry { name: rt.Str.of("TestSourceText"), body: .Psi_TestSourceText })\n     }\n     if group.is_empty() || rt.Str.eq(group, rt.Str.of("interop")) {\n@@ -2021,7 +2019,6 @@ pub fn execute(body: Case, t: Test) needs { rt.Go } {\n         .Psi_TestOffsets => psi.TestOffsets(t)\n         .Psi_TestParserReuse => psi.TestParserReuse(t)\n         .Psi_FuzzParse => psi.FuzzParse(Fuzzer.start(t))\n-        .Psi_TestHasSyntaxErrors => psi.TestHasSyntaxErrors(t)\n         .Psi_TestSourceText => psi.TestSourceText(t)\n         // interop\n         .Interop_TestCorpusDigest => interop.TestCorpusDigest(t)\n', 'diff --git a/tests/baseline/packages.tsv b/tests/baseline/packages.tsv\nindex ab4ead802dba7ac2aa217cc18f1707cb7db61426..123ac9c04c5843086a8b50227fc60c1e3864ec81 100644\n--- a/tests/baseline/packages.tsv\n+++ b/tests/baseline/packages.tsv\n@@ -4092,7 +4092,6 @@ psi\tpass\tTestGoldenTrees/syntax24.kt\n psi\tpass\tTestGoldenTrees/syntax25.kt\n psi\tpass\tTestGoldenTrees/unclosed.kt\n psi\tpass\tTestGoldenTrees/unicode.kt\n-psi\tpass\tTestHasSyntaxErrors\n psi\tpass\tTestInvariantsOnOddInput\n psi\tpass\tTestObjectNames\n psi\tpass\tTestOffsets\n', 'diff --git a/tests/baseline/removed.tsv b/tests/baseline/removed.tsv\nindex 4442a3516a87ea9c7c4f5b5535bc301a505195fd..efe1a4858445d6250953d50789796b8331f9e862 100644\n--- a/tests/baseline/removed.tsv\n+++ b/tests/baseline/removed.tsv\n@@ -71,3 +71,4 @@ internal/syntax\tTestDiffFinds\n internal/syntax\tTestEqualSelf\n internal/syntax\tTestNewlinesSuppressedInParens\n internal/syntax\tTestTokens\n+psi\tTestHasSyntaxErrors\n']

def the_rest():
    import subprocess
    if 'fn SnapshotPtr.HasSyntaxErrors' not in pathlib.Path('compiler/psi/node.blood').read_text() and 'fn HasSyntaxErrors' not in pathlib.Path('compiler/psi/node.blood').read_text(): return
    for patch in REST:
        done = subprocess.run(['git', 'apply', '--3way', '-'], input=patch, capture_output=True, text=True)
        if done.returncode or 'conflicts' in done.stderr: print('to do by hand:', patch.split()[2][2:], 'has a conflict or was not changed')

if __name__ == '__main__':
    os.chdir(next((a for a in sys.argv[1:] if a != '-v'), '.')); sys.setrecursionlimit(20000)
    if '-v' not in sys.argv: sys.stderr = open(os.devnull, 'w')
    files = [p for p in [*sorted(pathlib.Path('compiler').rglob('*.blood')), pathlib.Path('tools/verification/entry.blood')] if p.is_file()]
    before = {p: p.read_text() for p in files}
    the_rest(); files = [p for p in files if p.is_file()]
    KINDS |= tree_kinds(); assert len(KINDS) == 50
    if 'pub struct Node ' not in pathlib.Path(NODES).read_text():
        # Until now this was the name of the enum with the kinds.
        for p in files:
            old = p.read_text(); new = re.sub(r'\bsyntax\.Node\b', 'syntax.NodeKind', old)
            if new != old: p.write_text(new)
    by_hand()
    p = pathlib.Path('compiler/syntax/expression.blood')
    if not p.exists(): p.write_text(EXPRESSION)
    for p in files:
        if p.parent.name in ('gen', 'typeid', 'verification'): continue
        old = p.read_text(); new = by_kind(old)
        if p.name != 'nodes.blood': new = by_name(new)
        else: new = expect_functions(new)
        if new != old: p.write_text(new)
    P = read(); side = solve(P); out, deep = rewrite(P, side)
    for p, t in out.items(): pathlib.Path(p).write_text(t)
    p = pathlib.Path(NODES); p.write_text(tables(p.read_text(), KINDS))
    p = pathlib.Path('compiler/syntax/expression.blood'); p.write_text(re.sub(r'\bNode(?=\)|\.|, )', 'NodeKind', p.read_text()))
    fixes()
    # It takes the place of compiler/entry.blood in the tests.
    p = pathlib.Path('tools/verification/entry.blood'); p.write_text(p.read_text().replace('x: rt.Iface, want: types.Type', 'x: syntax.Node, want: types.Type'))
    for f, a, t in deep: print('to do by hand:', f.path, f.text.count('\n', 0, a) + 1, t[:100])
    print(sum(not p.is_file() or before[p] != p.read_text() for p in before), 'files changed')

