#!/usr/bin/env python3
"""One read-only, minimal IME/rotation check. Does not grant, rotate, launch or install."""
import argparse, json, re, subprocess
from pathlib import Path

def main():
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('--adb',default='adb');p.add_argument('--serial');p.add_argument('--out',type=Path,default=Path('ime-capabilities.json'))
    a=p.parse_args();base=[a.adb]+(['-s',a.serial] if a.serial else [])
    def read(*args):
        proc=subprocess.run([*base,'shell',*args],capture_output=True,text=True,timeout=25)
        if proc.returncode:raise RuntimeError('Read failed: '+args[0])
        return proc.stdout
    def extract(text,patterns):
        # Only fixed diagnostic fields. Never persist raw dumps, window titles,
        # editor text, candidates, clipboard or package/UID inventories.
        return [m.group(0) for pattern in patterns for m in re.finditer(pattern,text,re.M)]
    result={'read_only':True,'device':read('getprop','ro.product.device').strip(),
            'api':read('getprop','ro.build.version.sdk').strip(),
            'default_ime':read('settings','get','secure','default_input_method').strip(),
            'enabled_ime_services':read('ime','list','-s').strip().splitlines(),
            'user_rotation':read('settings','get','system','user_rotation').strip(),
            'accelerometer_rotation':read('settings','get','system','accelerometer_rotation').strip()}
    help_text=read('wm','help')
    result['rotation_help']=[line.strip() for line in help_text.splitlines() if re.search(r'user-rotation|fixed-to-user-rotation|ignore-orientation|rotation.*display|display.*rotation',line,re.I)]
    result['ime_fields']=extract(read('dumpsys','input_method'),[
        r'\bmInputShown=(?:true|false)',r'\bmShowRequested=(?:true|false)',r'\bmIsInteractive=(?:true|false)',r'\bmCurTokenDisplayId=\d+',
        r'\bmCurMethodId=[A-Za-z0-9_.$/]+'])
    result['display_fields']=extract(read('dumpsys','display'),[r'\brotation\s+[0-3](?=\D|$)'])[:16]
    windows=read('dumpsys','window','windows')
    blocks=re.split(r'(?m)^\s{2}Window #\d+ Window\{',windows)[1:]
    result['ime_window_fields']=[]
    for block in blocks:
        if not re.search(r'\bty=INPUT_METHOD(?:\s|$)',block):continue
        result['ime_window_fields'].append(extract(block,[
            r'\bmOwnerUid=\d+',r'\bscreenOrientation=[A-Z_0-9-]+',r'\bdisplayId=\d+',
            r'\bmHasSurface=(?:true|false)',r'\bisOnScreen=(?:true|false)',r'\bisVisible=(?:true|false)',
            r'\bmFrame=\[[0-9, -]+\]\[[0-9, -]+\]',r'\bmFrame=\([0-9, -]+\)\([0-9, -]+\)']))
    a.out.write_text(json.dumps(result,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    print('Saved minimal read-only fields to',a.out)
if __name__=='__main__':main()
