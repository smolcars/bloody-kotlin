"""hand.py FILE: runs the edits of FILE, and leaves out one that doesn't fit because the code there has changed."""
import ast,re,sys
from pathlib import Path
src=open(sys.argv[1]).read(); env={'__name__':'hand'}; skip=False
for st in ast.parse(src).body:
    seg=ast.get_source_segment(src,st)
    starts=seg.startswith(('p=','ed(','fn(','edit(','def ','import','from','for ','if ','f=')) or seg.startswith('s=Path')
    if skip and not starts: continue
    skip=False
    try: exec(compile(ast.Module([st],[]),sys.argv[1],'exec'),env)
    except (ValueError,FileNotFoundError,AssertionError,IndexError,AttributeError) as e: skip=True; print('LEFT OUT',seg[:110].replace('\n','|'),'--',type(e).__name__,str(e)[:60])
