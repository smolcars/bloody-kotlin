import unittest
from unittest import mock

import ci_store


class Store(unittest.TestCase):
    def test_only_this_repository_and_this_run_are_trusted(self):
        def artifact(created, head=1, run=5, expired=False):
            return dict(created_at=created, expired=expired, workflow_run=dict(id=run, repository_id=1, head_repository_id=head))
        mine, fork, old = artifact("2"), artifact("3", head=2), artifact("4", expired=True)
        self.assertEqual(ci_store.usable([artifact("1"), mine, fork, old], 7), [mine, artifact("1")])
        self.assertEqual(ci_store.usable([mine, fork], 5), [fork, mine])
        self.assertEqual(ci_store.usable([fork], 7), [])

    def test_only_a_run_of_ci_that_passed_counts(self):
        runs = {1: ("success", "ci.yml"), 2: ("failure", "ci.yml"), 3: (None, "ci.yml"), 4: ("success", "outputs.yml")}
        with mock.patch.object(ci_store, "api", lambda path: dict(zip(("id", "conclusion", "path"), (int(path[5:]), runs[int(path[5:])][0], ".github/workflows/" + runs[int(path[5:])][1])))):
            for ids, expected in (([4, 3, 2, 1], 1), ([4, 3, 2], "")):
                with mock.patch.object(ci_store, "find", return_value=[dict(workflow_run=dict(id=i)) for i in ids]):
                    self.assertEqual(ci_store.passed("tree"), expected)


if __name__ == "__main__":
    unittest.main()
