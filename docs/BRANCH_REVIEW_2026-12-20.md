# Sprich branch decisions

Checked 20 December 2026 against the public GitHub remote. No tags or GitHub releases were advertised. The base is [main](https://github.com/mariusschober/sprich/tree/main) at `20be03c`. Counts describe remote history before the local work. A branch can contain useful behavior even with no identical patch on main.

| Branch | Tip | Unique vs main | Recommendation |
|---|---|---:|---|
| main | 20be03c | — | Keep as the default. It predates the Canary Automatic transition. |
| release-1.0-prep | d389be2 | 54 | [PR #2](https://github.com/mariusschober/sprich/pull/2) is mergeable and its host gate passed. Main has no unique commits against this head. Land this line, including the reviewed RC21 and RC22 fixes, after device approval. Keep the public privacy page in sync. |
| agent/sprich-integrity-sprint | 830cec5 | 33 | Safe to delete while PR #2 is retained. Every commit is an ancestor of d389be2, which adds 21 more. |
| security/2026-10-22 | 75e39f0 | 5 | No separate merge. Four code patches have matching patch IDs on improve/2026-10-22. Those changes are adapted here. Preserve the remaining handover document before deleting if needed. |
| improve/2026-10-22 | 713be7b | 32 | Keep pending a final comparison. RC21 ports key health and cleanup, screen protection, vocabulary search, corruption handling, picker continuity and language memory. Setup, model readiness, audio-path work and accessibility were adapted to the new pipeline. Do not merge the retired FastConformer assumptions. |
| audit/transcription-reliability | 40c291b | 23 | Close [draft PR #1](https://github.com/mariusschober/sprich/pull/1) as superseded. It is 86 commits behind main and predates the current queue, field safeguards and Automatic pipeline. Its explicit-language-only direction conflicts with Automatic. Archive before deletion. |
| codex/senior-production-review | b75d661 | 3 | Retire after archiving any needed CI evidence. The net change is a temporary workflow, with no production code. |
| codex/sprich-checkpoint-1 | 3ea8ff1 | 12 | Archive before deletion. The workflow and nine transport chunks contain a seven-patch series. The decoded checksum matched the workflow. None of the seven patch IDs matched the subsequent release history exactly. Later implementations address overlapping issues. Do not run that old workflow or merge the transport branch. |
| backup-main-noapk | 6d0031c | 4 | Independent root with no common ancestor. Keep as an archive until a verified backup exists. Never merge unrelated histories for cleanup. |

## Integration order

The local branch `codex/sprich-rc21-review` starts at the exact PR #2 head and now includes RC22. Incorporate the reviewed commits on that branch into PR #2 before merging, or land PR #2 with history preserved and then merge the review branch. If PR #2 is squashed first, replay only the local commits after d389be2 to avoid replaying the entire release history. Run GitHub's host gate again on the resulting head. The existing green check covers RC20 only.

Keep the October branch's optional vocabulary import/export and storage controls separate. They require a conflict and retention policy for imported vocabulary and a deletion policy for the recognizer shared by both modes. A language chip also needs a width and accessibility check when Undo and Correct are visible. Revisit spoken sentence deletion against current exact-span safeguards before accepting it. The debug-localhost exception is unnecessary for public distribution.

Local-only `backup-main` at 15b6c4e and the original checkout were left intact. No push, merge, PR change, tag, branch deletion or publication was performed.
