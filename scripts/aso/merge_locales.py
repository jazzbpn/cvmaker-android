#!/usr/bin/env python3
"""Merge locales_part*.json into locales.json and derive the English variants from en-US."""
import copy, json
from pathlib import Path
D = Path(__file__).resolve().parent
L = {}
for p in sorted(D.glob('locales_part*.json')):
    L.update(json.loads(p.read_text()))
us = L['en-US']
def cvify(spec):
    s = copy.deepcopy(spec)
    s['slots']['1'][0] = '28 CV templates'
    s['feature'][0] = 'CV Maker & <em>Resume Builder</em>'
    return s
L['en-GB'] = cvify(us); L['en-ZA'] = cvify(us); L['en-IN'] = cvify(us)
L['en-IN']['slots']['8'] = ["27 languages", "Your resume in <em>Hindi, Tamil, Telugu</em>", "Hindi, Bengali, Tamil, Telugu, Marathi, Urdu, English and 20 more."]
L['en-IN']['feature'] = ["Resume Maker, <em>CV & Biodata</em>", "28 PDF templates, 190+ cover letters, signature and 27 Indian and world languages. Free to start.", "28 templates", "PDF export", "Cover letters"]
L['en-AU'] = copy.deepcopy(us); L['en-CA'] = copy.deepcopy(us)
(D / 'locales.json').write_text(json.dumps(L, ensure_ascii=False, indent=1))
meta = sorted(p.name for p in (D.parent.parent / 'fastlane/metadata/android').iterdir() if p.is_dir())
missing = [m for m in meta if m not in L]
print(f'{len(L)} locales merged; missing frame copy for: {missing or "none"}')
