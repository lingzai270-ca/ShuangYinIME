import struct
import sys

# 用列 x 上"同色连续段"的方式打印条带边界，避免硬编码颜色。
def bands(path, x):
    d = open(path, "rb").read()
    w, h, fmt = struct.unpack("<III", d[:12])
    off = 16 if fmt == 1 else 12
    out = []
    cur = None
    start = 0
    n = 0
    for y in range(h):
        p = off + (y * w + x) * 4
        c = (d[p], d[p + 1], d[p + 2])
        if cur is None:
            cur, start = c, y
        elif c != cur:
            if y - start >= 6:
                out.append((start, y - 1, cur))
            cur, start = c, y
    if h - start >= 6:
        out.append((start, h - 1, cur))
    print(path, f"{w}x{h} fmt={fmt}")
    for s, e, c in out:
        if e >= h * 0.5:
            print(f"   y {s:>5} .. {e:>5}  h={e - s + 1:>4}  rgb=#{c[0]:02X}{c[1]:02X}{c[2]:02X}")
    return out


for p in sys.argv[1:]:
    bands(p, 10)
    print()
