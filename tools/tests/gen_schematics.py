#!/usr/bin/env python3
"""Writes small .schem / .nbt / .litematic test files plus the blocks each should contain.
usage: gen_schematics.py <output dir>"""
import gzip, os, random, struct, sys

out = sys.argv[1]
os.makedirs(out, exist_ok=True)


def s16(v): return struct.pack('>H', len(v.encode())) + v.encode()
def tag(t, name, payload): return bytes([t]) + s16(name) + payload
def byte(v): return struct.pack('>b', v)
def short(v): return struct.pack('>h', v)
def integer(v): return struct.pack('>i', v)
def string(v): return s16(v)
def bytearr(b): return integer(len(b)) + bytes(b)
def longarr(l): return integer(len(l)) + b''.join(struct.pack('>q', x) for x in l)
def lst(t, items): return bytes([t]) + integer(len(items)) + b''.join(items)
def comp(fields): return b''.join(fields) + b'\x00'
def w(name, data): open(os.path.join(out, name), 'wb').write(gzip.compress(data))
def expect(name, lines): open(os.path.join(out, name + '.expected'), 'w').write('\n'.join(sorted(lines)) + '\n')


# Sponge v2: index = x + z*Width + y*Width*Length
data = [0, 1, 2, 0, 1, 1, 0, 2]
root = comp([tag(3, 'Version', integer(2)), tag(2, 'Width', short(2)), tag(2, 'Height', short(2)), tag(2, 'Length', short(2)),
             tag(10, 'Palette', comp([tag(3, 'minecraft:stone', integer(0)), tag(3, 'minecraft:air', integer(1)), tag(3, 'minecraft:dirt[snowy=false]', integer(2))])),
             tag(7, 'BlockData', bytearr(data))])
w('a.schem', tag(10, 'Schematic', root))
expect('a.schem', ['0,0,0 minecraft:stone', '0,0,1 minecraft:dirt', '1,0,1 minecraft:stone', '0,1,1 minecraft:stone', '1,1,1 minecraft:dirt'])

# vanilla structure
root = comp([tag(9, 'size', lst(3, [integer(2), integer(1), integer(1)])),
             tag(9, 'palette', lst(10, [comp([tag(8, 'Name', string('minecraft:oak_planks'))]), comp([tag(8, 'Name', string('minecraft:air'))])])),
             tag(9, 'blocks', lst(10, [comp([tag(9, 'pos', lst(3, [integer(0), integer(0), integer(0)])), tag(3, 'state', integer(0))]),
                                       comp([tag(9, 'pos', lst(3, [integer(1), integer(0), integer(0)])), tag(3, 'state', integer(1))])]))])
w('c.nbt', tag(10, '', root))
expect('c.nbt', ['0,0,0 minecraft:oak_planks'])


def litematic(name, palette, sx, sy, sz, seed):
    random.seed(seed)
    bits = max(2, (len(palette) - 1).bit_length())
    total = sx * sy * sz
    vals = [random.randrange(len(palette)) for _ in range(total)]
    longs = [0] * ((total * bits + 63) // 64)
    for i, v in enumerate(vals):
        bi = i * bits
        st, off = bi >> 6, bi & 63
        longs[st] |= (v << off) & 0xFFFFFFFFFFFFFFFF
        if off + bits > 64:
            longs[st + 1] |= v >> (64 - off)
    longs = [x - (1 << 64) if x >= (1 << 63) else x for x in longs]
    region = comp([tag(10, 'Position', comp([tag(3, 'x', integer(0)), tag(3, 'y', integer(0)), tag(3, 'z', integer(0))])),
                   tag(10, 'Size', comp([tag(3, 'x', integer(sx)), tag(3, 'y', integer(sy)), tag(3, 'z', integer(sz))])),
                   tag(9, 'BlockStatePalette', lst(10, [comp([tag(8, 'Name', string(n))]) for n in palette])),
                   tag(12, 'BlockStates', longarr(longs))])
    w(name, tag(10, '', comp([tag(10, 'Regions', comp([tag(10, 'r', region)]))])))
    expect(name, ['%d,%d,%d %s' % (i % sx, i // (sx * sz), (i // sx) % sz, palette[v]) for i, v in enumerate(vals) if v])


litematic('b.litematic', ['minecraft:air', 'minecraft:stone', 'minecraft:dirt', 'minecraft:glass', 'minecraft:oak_planks'], 3, 2, 2, 1)
# 7 palette entries -> 3 bits, so some values straddle two 64-bit words
litematic('wide.litematic', ['minecraft:air'] + ['minecraft:b%d' % i for i in range(1, 7)], 5, 4, 3, 11)
# 12 palette entries -> 4 bits
litematic('four.litematic', ['minecraft:air'] + ['minecraft:b%d' % i for i in range(1, 12)], 5, 4, 3, 7)


# ---- hostile files: every one must be rejected with an error, never crash, hang or eat all the memory ----
os.makedirs(os.path.join(out, 'bad'), exist_ok=True)
def bad(name, data, zipped=True): open(os.path.join(out, 'bad', name), 'wb').write(gzip.compress(data) if zipped else data)
def sponge(w_, h_, l_, data=(0,), extra=()):
    return tag(10, 'Schematic', comp([tag(2, 'Width', short(w_)), tag(2, 'Height', short(h_)), tag(2, 'Length', short(l_)),
        tag(10, 'Palette', comp([tag(3, 'minecraft:stone', integer(0))])), tag(7, 'BlockData', bytearr(list(data)))] + list(extra)))
bad('huge-size.schem', sponge(32767, 32767, 32767))
bad('negative-size.schem', sponge(-5, 2, 2))
bad('zero-width.schem', sponge(0, 2, 2))
bad('truncated-varint.schem', sponge(2, 2, 2, data=[0x80, 0x80]))
bad('negative-array.schem', tag(10, 'Schematic', comp([tag(7, 'BlockData', integer(-1))])))
bad('giant-array.schem', tag(10, 'Schematic', comp([tag(7, 'BlockData', integer(2000000000))])))
deep = b''
for i in range(5000): deep += bytes([10]) + s16('a')
bad('deeply-nested.nbt', bytes([10]) + s16('') + deep + b'\x00' * 5001)
bad('zip-bomb.schem', tag(10, 'Schematic', comp([tag(7, 'BlockData', bytearr(bytes(8000000)))] * 10)))
bad('not-nbt.schem', b'hello world, definitely not a schematic', zipped=False)
bad('truncated-file.schem', gzip.compress(sponge(2, 2, 2))[:20], zipped=False)
short_states = comp([tag(10, 'Position', comp([tag(3, 'x', integer(0)), tag(3, 'y', integer(0)), tag(3, 'z', integer(0))])),
    tag(10, 'Size', comp([tag(3, 'x', integer(64)), tag(3, 'y', integer(64)), tag(3, 'z', integer(64))])),
    tag(9, 'BlockStatePalette', lst(10, [comp([tag(8, 'Name', string('minecraft:stone'))])])), tag(12, 'BlockStates', longarr([0]))])
bad('short-states.litematic', tag(10, '', comp([tag(10, 'Regions', comp([tag(10, 'r', short_states)]))])))
bad('wrong-types.schem', tag(10, 'Schematic', comp([tag(8, 'Width', string('wide'))])))
