"""Check the proof's actual referrals against sibling source or a staged merchant JAR."""
import argparse
from collections import Counter
import json
from pathlib import Path
import subprocess
import sys
from zipfile import ZipFile

ROOT = Path(__file__).resolve().parents[1]
RESOURCE = 'data/spirit_shard_trading/spiritcommerce/wandering_pool.json'
SOURCE_POOL = ROOT.parent / 'malum-spirit-shard-trading/src/main/resources' / RESOURCE


def parse_pool_source(argv=None):
    def merchant_jar(value):
        path = Path(value)
        if path.suffix.lower() != '.jar' or not path.is_file():
            raise argparse.ArgumentTypeError(f'expected one existing merchant JAR: {path}')
        return path.resolve()

    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('merchant_jar', nargs='?', type=merchant_jar, help='omit only for sibling-source mode')
    return parser.parse_args(argv).merchant_jar


def main(argv=None):
    merchant_jar = parse_pool_source(argv)
    if merchant_jar is not None:
        with ZipFile(merchant_jar) as jar:
            pool = json.loads(jar.read(RESOURCE))
        selection = f'JAR {merchant_jar}!/{RESOURCE}'
    else:
        pool = json.loads(SOURCE_POOL.read_text())
        selection = f'source {SOURCE_POOL}'
    themes = dict(infernal='power', arcane='power', earthen='endurance', aqueous='endurance',
                  aerial='motion', tempo='motion', sacred='renewal', wicked='control')
    products = {row['result']['id']: row for row in pool['rows']}
    subprocess.run(['javac', '-encoding', 'UTF-8', '-d', 'build/proof', 'src/main/java/com/goodcontent/advice/Circular.java',
                    'authoring/Proof.java'], cwd=ROOT, check=True)
    lines = subprocess.check_output(['java', '-cp', 'build/proof', 'com.goodcontent.advice.Proof', '--referrals'],
                                    cwd=ROOT, encoding='utf-8').splitlines()
    counts = Counter()
    for line in lines:
        edition, signal, threshold, dealer, item = line.split('\t')
        row = products.get(item)
        if not row or themes.get(row['spirit'], row['spirit']) != dealer.lower() or row['maxUses'] < 1:
            sys.exit(f'{edition}: {dealer} cannot sell {item}')
        counts[dealer] += 1
    if counts != dict.fromkeys(['Power', 'Motion', 'Endurance', 'Control', 'Renewal'], 12):
        sys.exit(f'Unexpected utility coverage: {counts}')
    print(f'Verified 60 referrals, 12 per Spiritmonger, against {selection}. This checks catalogue membership, not live stock.')


if __name__ == '__main__':
    main()
