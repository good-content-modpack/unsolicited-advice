"""Check the proof's actual referrals against sibling source or a staged merchant JAR."""
from collections import Counter
import json
from pathlib import Path
import subprocess
import sys
from zipfile import ZipFile

ROOT = Path(__file__).resolve().parents[1]
RESOURCE = 'data/spirit_shard_trading/spiritcommerce/wandering_pool.json'
if len(sys.argv) == 2:
    with ZipFile(sys.argv[1]) as jar:
        pool = json.loads(jar.read(RESOURCE))
else:
    pool = json.loads((ROOT.parent / 'malum-spirit-shard-trading/src/main/resources' / RESOURCE).read_text())
themes = dict(infernal='power', arcane='power', earthen='endurance', aqueous='endurance',
              aerial='motion', tempo='motion', sacred='renewal', wicked='control')
products = {row['result']['id']: row for row in pool['rows']}
subprocess.run(['javac', '-d', 'build/proof', 'src/main/java/com/goodcontent/advice/Circular.java',
                'authoring/Proof.java'], cwd=ROOT, check=True)
lines = subprocess.check_output(['java', '-cp', 'build/proof', 'com.goodcontent.advice.Proof', '--referrals'],
                                cwd=ROOT, text=True).splitlines()
counts = Counter()
for line in lines:
    edition, signal, threshold, dealer, item = line.split('\t')
    row = products.get(item)
    if not row or themes.get(row['spirit'], row['spirit']) != dealer.lower() or row['maxUses'] < 1:
        sys.exit(f'{edition}: {dealer} cannot sell {item}')
    counts[dealer] += 1
if counts != dict.fromkeys(['Power', 'Motion', 'Endurance', 'Control', 'Renewal'], 12):
    sys.exit(f'Unexpected utility coverage: {counts}')
print('Verified 60 referrals, 12 per Spiritmonger. This checks catalogue membership, not live stock.')
