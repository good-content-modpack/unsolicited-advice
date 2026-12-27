import contextlib
import io
from pathlib import Path
from tempfile import TemporaryDirectory
import unittest
from unittest.mock import patch

import check_referrals as referrals


class PoolSelectionTests(unittest.TestCase):
    def test_sibling_source_is_opt_in_by_omitting_arguments(self):
        self.assertIsNone(referrals.parse_pool_source([]))

    def test_exact_explicit_path_selected_without_opening_archive(self):
        with TemporaryDirectory() as tree:
            archive = Path(tree) / 'merchant with spaces.jar'
            archive.touch()
            self.assertEqual(archive.resolve(), referrals.parse_pool_source([str(archive)]))

    def test_ambiguous_or_invalid_arguments_fail_before_catalogue_or_compiler(self):
        with TemporaryDirectory() as tree:
            archive = Path(tree) / 'merchant.jar'
            archive.touch()
            not_a_jar = archive.with_suffix('.txt')
            not_a_jar.touch()
            for args in ([str(archive), str(archive)], [str(not_a_jar)], [str(archive.with_name('missing.jar'))]):
                with self.subTest(args=args), contextlib.redirect_stderr(io.StringIO()), \
                        patch.object(referrals, 'ZipFile') as jar, patch.object(referrals.subprocess, 'run') as compile_proof:
                    with self.assertRaises(SystemExit) as failure:
                        referrals.main(args)
                    self.assertEqual(2, failure.exception.code)
                    jar.assert_not_called()
                    compile_proof.assert_not_called()
