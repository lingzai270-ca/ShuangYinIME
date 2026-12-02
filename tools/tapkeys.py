"""按精确几何点击软键盘字母键（一加12 1080x2376 / density 420 / keyboardTop 由参数传入）。

用法: python tools/tapkeys.py "cankao"
      python tools/tapkeys.py "DEL DEL c a n"
"""
import subprocess
import sys
import time

ADB = r"C:\Users\Administrator.DESKTOP-M2UEP40\im-buildtools\platform-tools\adb.exe"

W = 1080.0
DP = 2.625            # density 420 -> 1dp = 2.625px
PAD = 4 * DP
GAP = 5 * DP
KEY_H = 52 * DP
ROW_GAP_EXTRA = 4 * DP
KB_TOP = 1635.0       # 实测：动作栏 1409..1510，候选栏 1514..1631，键盘顶边 1635

ROW1 = "qwertyuiop"
ROW2 = "asdfghjkl"
ROW3 = "zxcvbnm"


def row_centers(weights):
    """按 Keyboard 的权重算法返回每个键的中心 x。"""
    usable = W - PAD * 2
    row_w = usable - GAP * (len(weights) - 1)
    total = sum(weights)
    x = PAD
    out = []
    for w in weights:
        box = row_w * (w / total)
        out.append(x + box / 2)
        x += box + GAP
    return out


def build_map():
    m = {}
    c1 = row_centers([1.0] * len(ROW1))
    for i, ch in enumerate(ROW1):
        m[ch] = (c1[i], KB_TOP + PAD + KEY_H / 2)
    c2 = row_centers([1.0] * len(ROW2))
    for i, ch in enumerate(ROW2):
        m[ch] = (c2[i], KB_TOP + PAD + (KEY_H + GAP) + KEY_H / 2)
    # 第三行：punct(1.35) + zxcvbnm(1.0 each) + ⌫(1.35)
    weights = [1.35] + [1.0] * len(ROW3) + [1.35]
    c3 = row_centers(weights)
    for i, ch in enumerate(ROW3):
        m[ch] = (c3[i + 1], KB_TOP + PAD + 2 * (KEY_H + GAP) + KEY_H / 2)
    m["DEL"] = (c3[-1], KB_TOP + PAD + 2 * (KEY_H + GAP) + KEY_H / 2)
    # 底行大致位置：空格居中、Enter 靠右
    m["SPACE"] = (W / 2, KB_TOP + PAD + 3 * (KEY_H + GAP) + ROW_GAP_EXTRA + KEY_H / 2)
    m["ENTER"] = (W - 60, m["SPACE"][1])
    return m


def tap(x, y, delay=0.25):
    subprocess.run([ADB, "shell", "input", "tap", str(int(round(x)), ), str(int(round(y)))],
                   capture_output=True)
    time.sleep(delay)


def main():
    keys = build_map()
    tokens = sys.argv[1].split()
    for t in tokens:
        if len(t) > 1 and t not in keys:
            # 连续字母串，逐个点
            for ch in t:
                if ch == " ":
                    tap(*keys["SPACE"], delay=0.2)
                else:
                    tap(*keys[ch.lower()], delay=0.2)
        else:
            name = t if t in keys else t.lower()
            tap(*keys[name])


main()
